package com.example.taskmanager.supermoney.reports;


import com.example.taskmanager.supermoney.services.TaskService;

public class ReportFactory {

    public static ReportStrategy getStrategy(String name, TaskService service) {
        if (name == null) return new ProductivityReportStrategy(service);
        switch (name.trim().toUpperCase()) {
            case "PRODUCTIVITY":
            case "SHOW_PRODUCTIVITY":
                return new ProductivityReportStrategy(service);
            case "CATEGORY_SUMMARY":
            case "CATEGORY":
            case "CATEGORYSUMMARY":
                return new CategorySummaryStrategy(service);
            default:

                return new ProductivityReportStrategy(service);
        }
    }
}

