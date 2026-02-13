package com.unitask.service;

import com.unitask.dao.CourseDao;
import com.unitask.model.Course;

import java.util.ArrayList;

public class CourseService {
    private final CourseDao dao = new CourseDao();

    public Course addCourse(long userId, String name) throws Exception {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Course name is required");
        return dao.create(userId, name.trim());
    }

    public ArrayList<Course> myCourses(long userId) throws Exception {
        return dao.listByUser(userId);
    }

    public boolean courseExists(long userId, long courseId) throws Exception {
        return dao.existsForUser(courseId, userId);
    }

    public boolean deleteCourse(long userId, long courseId) throws Exception {
        return dao.delete(courseId, userId);
    }
}
