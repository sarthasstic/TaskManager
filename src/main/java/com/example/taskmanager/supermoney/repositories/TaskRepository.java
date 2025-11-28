package com.example.taskmanager.supermoney.repositories;

import com.example.taskmanager.supermoney.models.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    void save(Task task);
    Optional<Task> findByTitleAndAssignee(String title, String assignee);
    List<Task> findByAssignee(String assignee);
    List<Task> findAll();
    Optional<Task> findById(String id);
}

