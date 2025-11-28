package com.example.taskmanager.supermoney.services;

import com.example.taskmanager.supermoney.dto.CategorySummary;
import com.example.taskmanager.supermoney.dto.ProductivityRecord;
import com.example.taskmanager.supermoney.models.Task;
import com.example.taskmanager.supermoney.models.User;

import com.example.taskmanager.supermoney.models.TaskStatus;

import java.util.List;


public interface TaskService {
    Task addTask(String creator, String assignee, String title, String category, int hours);
    Task completeTask(String completedBy, String title);
    List<Task> listTasks(String username, String filter); // filter: ALL/PENDING/COMPLETED
    List<ProductivityRecord> productivityReport();
    List<CategorySummary> categorySummary();
}

