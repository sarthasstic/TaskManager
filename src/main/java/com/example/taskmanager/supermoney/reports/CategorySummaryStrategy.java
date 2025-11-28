package com.example.taskmanager.supermoney.reports;



import com.example.taskmanager.supermoney.dto.CategorySummary;

import com.example.taskmanager.supermoney.services.TaskService;


import java.util.List;

public class CategorySummaryStrategy implements ReportStrategy {

    private final TaskService taskService;

    public CategorySummaryStrategy(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void generate() {
        List<CategorySummary> summaries = taskService.categorySummary();
        System.out.println("CATEGORY | TOTAL_HOURS");
        for (CategorySummary s : summaries) {
            System.out.printf("%s | %d\n", s.getCategory().name(), s.getTotalHours());
        }
    }

    @Override
    public String name() {
        return "CATEGORY_SUMMARY";
    }
}

