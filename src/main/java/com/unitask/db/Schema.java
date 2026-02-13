package com.unitask.db;

import java.sql.Connection;
import java.sql.Statement;

public class Schema {

    public static void init() {
        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    email TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL
                );
            """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    due_date TEXT,             -- ISO: yyyy-MM-dd
                    priority INTEGER NOT NULL,  -- 1=LOW,2=MED,3=HIGH
                    status TEXT NOT NULL,       -- TODO/IN_PROGRESS/DONE
                    created_at TEXT NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);

        } catch (Exception e) {
            throw new RuntimeException("DB init failed: " + e.getMessage(), e);
        }
    }
}
