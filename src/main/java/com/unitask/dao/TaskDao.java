package com.unitask.dao;

import com.unitask.db.Db;
import com.unitask.model.Task;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskDao implements TaskRepository {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Task create(long userId, Long courseId, String title, String desc, String dueDate, int priority) throws SQLException {
        String sql = """
            INSERT INTO tasks(user_id, course_id, title, description, due_date, priority, status, created_at)
            VALUES(?, ?, ?, ?, ?, ?, 'TODO', ?)
        """;
        String createdAt = LocalDateTime.now().format(TS);

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            if (courseId == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setLong(2, courseId);
            }
            ps.setString(3, title);
            ps.setString(4, desc);
            ps.setString(5, dueDate);
            ps.setInt(6, priority);
            ps.setString(7, createdAt);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    return new Task(id, userId, courseId, title, desc, dueDate, priority, "TODO", createdAt);
                }
            }
        }
        throw new SQLException("Failed to create task");
    }

    public ArrayList<Task> listByUser(long userId) throws SQLException {
        String sql = """
    SELECT id, user_id, course_id, title, description, due_date, priority, status, created_at
    FROM tasks
    WHERE user_id = ?
    ORDER BY
        priority DESC,                       -- HIGH(3) → MED(2) → LOW(1)
        (due_date IS NULL), due_date ASC,    -- сначала с дедлайном
        id ASC
""";

        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object obj = rs.getObject("course_id");
                    Long courseId = (obj == null) ? null : ((Number) obj).longValue();
                    tasks.add(new Task(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            courseId,
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("due_date"),
                            rs.getInt("priority"),
                            rs.getString("status"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
        return tasks;
    }

    public boolean updateStatus(long taskId, long userId, String status) throws SQLException {
        String sql = "UPDATE tasks SET status=? WHERE id=? AND user_id=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, taskId);
            ps.setLong(3, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long taskId, long userId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id=? AND user_id=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, taskId);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateTask(
            long taskId,
            long userId,
            Long courseId,
            String title,
            String description,
            String dueDate,
            int priority,
            String status
    ) throws SQLException {

        String sql = """
        UPDATE tasks
        SET course_id = ?,
            title = ?,
            description = ?,
            due_date = ?,
            priority = ?,
            status = ?
        WHERE id = ? AND user_id = ?
    """;

        try (var conn = Db.getConnection();
             var ps = conn.prepareStatement(sql)) {

            if (courseId == null) ps.setNull(1, java.sql.Types.INTEGER);
            else ps.setLong(1, courseId);
            ps.setString(2, title);
            ps.setString(3, description);
            ps.setString(4, dueDate);
            ps.setInt(5, priority);
            ps.setString(6, status);
            ps.setLong(7, taskId);
            ps.setLong(8, userId);

            return ps.executeUpdate() == 1;
        }
    }
    public List<Task> search(long userId, Long courseId, String status, String query) throws SQLException {
        StringBuilder sql = new StringBuilder("""
        SELECT id, user_id, course_id, title, description, due_date, priority, status, created_at
        FROM tasks
        WHERE user_id = ?
    """);

        ArrayList<Object> params = new ArrayList<>();
        params.add(userId);

        if (courseId != null) {
            sql.append(" AND course_id = ?");
            params.add(courseId);
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(COALESCE(description, '')) LIKE ?)");
            String q = "%" + query.toLowerCase() + "%";
            params.add(q);
            params.add(q);
        }

        sql.append("""
        ORDER BY
            priority DESC,
            (due_date IS NULL), due_date ASC,
            id ASC
    """);

        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object obj = rs.getObject("course_id");
                    Long cid = (obj == null) ? null : ((Number) obj).longValue();
                    tasks.add(new Task(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            cid,
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("due_date"),
                            rs.getInt("priority"),
                            rs.getString("status"),
                            rs.getString("created_at")
                    ));
                }
            }
        }

        return tasks;
    }

}
