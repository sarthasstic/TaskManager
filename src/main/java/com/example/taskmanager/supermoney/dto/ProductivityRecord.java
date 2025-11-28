package com.example.taskmanager.supermoney.dto;

public class ProductivityRecord {
    private String userName;
    private int totalTasks;
    private int completedTasks;
    private double completionPercent;

    public ProductivityRecord(String userName, int totalTasks, int completedTasks, double completionPercent) {
        this.userName = userName;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.completionPercent = completionPercent;
    }

    public String getUserName() {
        return userName;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(int totalTasks) {
        this.totalTasks = totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(int completedTasks) {
        this.completedTasks = completedTasks;
    }

    public double getCompletionPercent() {
        return completionPercent;
    }

    public void setCompletionPercent(double completionPercent) {
        this.completionPercent = completionPercent;
    }
}
