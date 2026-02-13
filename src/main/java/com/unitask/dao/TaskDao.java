package com.unitask.dao;

import com.unitask.db.Db;
import com.unitask.model.Task;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TaskDao {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Task create(long userId, String title, String desc, String dueDate, int priority) throws SQLException {
        String sql = """
            INSERT INTO tasks(user_id, title, description, due_date, priority, status, created_at)
            VALUES(?, ?, ?, ?, ?, 'TODO', ?)
        """;
        String createdAt = LocalDateTime.now().format(TS);

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            ps.setString(2, title);
            ps.setString(3, desc);
            ps.setString(4, dueDate);
            ps.setInt(5, priority);
            ps.setString(6, createdAt);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    return new Task(id, userId, title, desc, dueDate, priority, "TODO", createdAt);
                }
            }
        }
        throw new SQLException("Failed to create task");
    }

    public ArrayList<Task> listByUser(long userId) throws SQLException {
        String sql = """
    SELECT id, user_id, title, description, due_date, priority, status, created_at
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
                    tasks.add(new Task(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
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
            String title,
            String description,
            String dueDate,
            int priority,
            String status
    ) throws SQLException {

        String sql = """
        UPDATE tasks
        SET title = ?,
            description = ?,
            due_date = ?,
            priority = ?,
            status = ?
        WHERE id = ? AND user_id = ?
    """;

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, dueDate);
            ps.setInt(4, priority);
            ps.setString(5, status);
            ps.setLong(6, taskId);
            ps.setLong(7, userId);

            return ps.executeUpdate() == 1;
        }
    }
}
