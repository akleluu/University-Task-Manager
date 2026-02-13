package com.unitask.dao;

import com.unitask.db.Db;
import com.unitask.model.User;

import java.sql.*;

public class UserDao {

    public User createUser(String email, String password) throws SQLException {
        String sql = "INSERT INTO users(email, password) VALUES(?, ?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new User(rs.getLong(1), email.trim().toLowerCase());
                }
            }
        }
        throw new SQLException("Failed to create user");
    }

    public User findByEmailAndPassword(String email, String password) throws SQLException {
        String sql = "SELECT id, email FROM users WHERE email=? AND password=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getLong("id"), rs.getString("email"));
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email=? LIMIT 1";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
