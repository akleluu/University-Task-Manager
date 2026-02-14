package com.unitask.dao;

import com.unitask.model.Task;

import java.sql.SQLException;
import java.util.List;

public interface TaskRepository {
    Task create(long userId, Long courseId, String title, String desc, String dueDate, int priority) throws SQLException;

    List<Task> listByUser(long userId) throws SQLException;

    boolean updateStatus(long taskId, long userId, String status) throws SQLException;

    boolean delete(long taskId, long userId) throws SQLException;

    boolean updateTask(long taskId, long userId, Long courseId,
                       String title, String description, String dueDate,
                       int priority, String status) throws SQLException;

    List<Task> search(long userId, Long courseId, String status, String query) throws SQLException;
}
