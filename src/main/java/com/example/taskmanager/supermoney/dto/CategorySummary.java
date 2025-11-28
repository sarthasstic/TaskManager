package com.example.taskmanager.supermoney.dto;

import com.example.taskmanager.supermoney.models.Category;

public class CategorySummary {
    private Category category;
    private int totalHours;

    public CategorySummary(Category category, int totalHours) {
        this.category = category;
        this.totalHours = totalHours;
    }

    public Category getCategory() {
        return category;
    }

    public int getTotalHours() {
        return totalHours;
    }
}

