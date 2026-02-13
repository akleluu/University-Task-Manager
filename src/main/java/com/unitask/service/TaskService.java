package com.unitask.service;

import com.unitask.dao.TaskDao;
import com.unitask.model.Task;

import java.util.ArrayList;

public class TaskService {
    private final TaskDao taskDao = new TaskDao();

    public Task addTask(long userId, String title, String desc, String dueDate, int priority) throws Exception {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title is required");
        if (priority < 1 || priority > 3) throw new IllegalArgumentException("Priority must be 1..3");
        if (dueDate != null && !dueDate.isBlank() && !dueDate.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Due date format must be yyyy-MM-dd");

        String dd = (dueDate == null || dueDate.isBlank()) ? null : dueDate.trim();
        String d = (desc == null) ? null : desc.trim();
        return taskDao.create(userId, title.trim(), d, dd, priority);
    }

    public ArrayList<Task> myTasks(long userId) throws Exception {
        return taskDao.listByUser(userId);
    }

    public boolean setStatus(long userId, long taskId, String status) throws Exception {
        if (!status.equals("TODO") && !status.equals("IN_PROGRESS") && !status.equals("DONE"))
            throw new IllegalArgumentException("Status must be TODO / IN_PROGRESS / DONE");
        return taskDao.updateStatus(taskId, userId, status);
    }

    public boolean remove(long userId, long taskId) throws Exception {
        return taskDao.delete(taskId, userId);
    }

    public boolean editTaskFull(
            long userId,
            long taskId,
            String title,
            String description,
            String dueDate,
            int priority,
            String status
    ) throws Exception {

        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Title is required");

        String t = title.trim();

        String d = (description == null) ? null : description.trim();
        if (d != null && d.isEmpty()) d = null;

        String dd = (dueDate == null) ? null : dueDate.trim();
        if (dd != null && dd.isEmpty()) dd = null;
        if (dd != null && !dd.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Due date format must be yyyy-MM-dd");

        if (priority < 1 || priority > 3)
            throw new IllegalArgumentException("Priority must be 1..3");

        if (!status.equals("TODO") && !status.equals("IN_PROGRESS") && !status.equals("DONE"))
            throw new IllegalArgumentException("Status must be TODO / IN_PROGRESS / DONE");

        return taskDao.updateTask(taskId, userId, t, d, dd, priority, status);
    }
}
