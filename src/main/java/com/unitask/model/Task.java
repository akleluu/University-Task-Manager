package com.unitask.model;

public record Task(
        long id,
        long userId,
        String title,
        String description,
        String dueDate,
        int priority,
        String status,
        String createdAt
) {}
