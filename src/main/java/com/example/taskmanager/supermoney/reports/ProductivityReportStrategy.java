package com.example.taskmanager.supermoney.reports;



import com.example.taskmanager.supermoney.dto.ProductivityRecord;
import com.example.taskmanager.supermoney.services.TaskService;

import java.util.List;

public class ProductivityReportStrategy implements ReportStrategy {

    private final TaskService taskService;

    public ProductivityReportStrategy(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void generate() {
        List<ProductivityRecord> recs = taskService.productivityReport();
        System.out.println("USER | TOTAL_TASKS | COMPLETED_TASKS | COMPLETION_PERCENT");
        for (ProductivityRecord r : recs) {
            System.out.printf("%s | %d | %d | %.2f%%\n",
                    r.getUserName(), r.getTotalTasks(), r.getCompletedTasks(), r.getCompletionPercent());
        }
    }

    @Override
    public String name() {
        return "PRODUCTIVITY";
    }
}

