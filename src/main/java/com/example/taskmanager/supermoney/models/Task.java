package com.example.taskmanager.supermoney.models;


import java.time.Instant;
import java.util.Objects;

public class Task {
    private final String id;
    private final String title;
    private final String createdBy; // user name
    private final String assignee;  // user name
    private final Category category;
    private final int hoursEstimate;
    private TaskStatus status;
    private final Instant createdAt;
    private Instant completedAt;

    public Task(String id, String title, String createdBy, String assignee, Category category, int hoursEstimate) {
        this.id = id;
        this.title = title;
        this.createdBy = createdBy;
        this.assignee = assignee;
        this.category = category;
        this.hoursEstimate = hoursEstimate;
        this.status = TaskStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getAssignee() {
        return assignee;
    }

    public Category getCategory() {
        return category;
    }

    public int getHoursEstimate() {
        return hoursEstimate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void markCompleted() {
        this.status = TaskStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    @Override
    public String toString() {
        return String.format("Task[id=%s,title=%s,assignee=%s,category=%s,hours=%d,status=%s]",
                id, title, assignee, category, hoursEstimate, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Task task = (Task) o;
        // uniqueness based on title + assignee
        return Objects.equals(title.toLowerCase(), task.title.toLowerCase())
                && Objects.equals(assignee.toLowerCase(), task.assignee.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(title.toLowerCase(), assignee.toLowerCase());
    }
}

