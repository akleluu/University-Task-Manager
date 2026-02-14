package com.unitask.service;

import com.unitask.dao.TaskDao;
import com.unitask.dao.TaskRepository;
import com.unitask.model.Task;

import java.util.List;

public class TaskService {
    private final CourseService courseService = new CourseService();
    private final TaskRepository taskDao;

    public TaskService() {
        this.taskDao = new TaskDao();
    }

    public TaskService(TaskRepository taskDao) {
        this.taskDao = taskDao;
    }

    public Task addTask(long userId, Long courseId, String title, String desc, String dueDate, int priority) throws Exception {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Title is required");

        if (courseId != null) {
            boolean ok = courseService.courseExists(userId, courseId);
            if (!ok) throw new IllegalArgumentException("Course not found");
        }

        if (priority < 1 || priority > 3)
            throw new IllegalArgumentException("Priority must be 1..3");

        if (dueDate != null && !dueDate.isBlank() && !dueDate.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Due date format must be yyyy-MM-dd");

        String dd = (dueDate == null || dueDate.isBlank()) ? null : dueDate.trim();
        String d = (desc == null || desc.isBlank()) ? null : desc.trim();

        return taskDao.create(userId, courseId, title.trim(), d, dd, priority);
    }

    public List<Task> myTasks(long userId) throws Exception {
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
            Long courseId,
            String title,
            String description,
            String dueDate,
            int priority,
            String status
    ) throws Exception {

        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Title is required");

        if (courseId != null && !courseService.courseExists(userId, courseId)) {
            throw new IllegalArgumentException("Course not found");
        }

        String t = title.trim();

        String d = (description == null || description.isBlank()) ? null : description.trim();

        String dd = (dueDate == null || dueDate.isBlank()) ? null : dueDate.trim();
        if (dd != null && !dd.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Due date format must be yyyy-MM-dd");

        if (priority < 1 || priority > 3)
            throw new IllegalArgumentException("Priority must be 1..3");

        if (!status.equals("TODO") && !status.equals("IN_PROGRESS") && !status.equals("DONE"))
            throw new IllegalArgumentException("Status must be TODO / IN_PROGRESS / DONE");

        return taskDao.updateTask(taskId, userId, courseId, t, d, dd, priority, status);
    }

    public List<Task> searchTasks(long userId, Long courseId, String status, String query) throws Exception {
        if (courseId != null && !courseService.courseExists(userId, courseId)) {
            throw new IllegalArgumentException("Course not found");
        }

        String st = (status == null || status.isBlank()) ? null : status.trim();
        if (st != null) {
            boolean ok = st.equals("TODO") || st.equals("IN_PROGRESS") || st.equals("DONE");
            if (!ok) throw new IllegalArgumentException("Status must be TODO / IN_PROGRESS / DONE");
        }

        String q = (query == null || query.isBlank()) ? null : query.trim();

        return taskDao.search(userId, courseId, st, q);
    }
}
