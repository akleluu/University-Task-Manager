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
                CREATE TABLE IF NOT EXISTS courses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    UNIQUE(user_id, name),
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
        """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    course_id INTEGER,
                    title TEXT NOT NULL,
                    description TEXT,
                    due_date TEXT,             -- ISO: yyyy-MM-dd
                    priority INTEGER NOT NULL,  -- 1=LOW,2=MED,3=HIGH
                    status TEXT NOT NULL,       -- TODO/IN_PROGRESS/DONE
                    created_at TEXT NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(id),
                    FOREIGN KEY(course_id) REFERENCES courses(id)
                );
            """);

            try {
                st.executeUpdate("ALTER TABLE tasks ADD COLUMN course_id INTEGER;");
            } catch (java.sql.SQLException ignored) {

            }

        } catch (Exception e) {
            throw new RuntimeException("DB init failed: " + e.getMessage(), e);
        }
    }
}
