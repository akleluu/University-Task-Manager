package com.unitask.dao;

import com.unitask.db.Db;
import com.unitask.model.Course;

import java.sql.*;
import java.util.ArrayList;

public class CourseDao {

    public Course create(long userId, String name) throws SQLException {
        String sql = "INSERT INTO courses(user_id, name) VALUES(?, ?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            ps.setString(2, name);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new Course(rs.getLong(1), userId, name);
                }
            }
        }
        throw new SQLException("Failed to create course");
    }

    public ArrayList<Course> listByUser(long userId) throws SQLException {
        String sql = "SELECT id, user_id, name FROM courses WHERE user_id=? ORDER BY name";
        ArrayList<Course> out = new ArrayList<>();

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Course(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getString("name")
                    ));
                }
            }
        }
        return out;
    }

    public boolean existsForUser(long courseId, long userId) throws SQLException {
        String sql = "SELECT 1 FROM courses WHERE id=? AND user_id=? LIMIT 1";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(long courseId, long userId) throws SQLException {
        String sql = "DELETE FROM courses WHERE id=? AND user_id=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }
}
