package com.example.taskmanager.supermoney.cli;



import com.example.taskmanager.supermoney.models.Task;

import com.example.taskmanager.supermoney.reports.ReportFactory;
import com.example.taskmanager.supermoney.reports.ReportStrategy;
import com.example.taskmanager.supermoney.services.TaskService;
import com.example.taskmanager.supermoney.services.impl.TaskServiceImpl;
import com.example.taskmanager.supermoney.utils.CommandParser;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

@Component
public class CliController implements CommandLineRunner {

    private final TaskService taskService = new TaskServiceImpl();


    private final String[] demoCommands = new String[] {
            "ADD_TASK Alice Bob FixLoginIssue BugFix 3",
            "ADD_TASK Bob Charlie WriteDocs Documentation 2",
            "ADD_TASK Alice Bob AddSignupFeature Feature 5",
            "ADD_TASK Charlie Bob UpdateReadme Documentation 1",
            "COMPLETE_TASK Bob FixLoginIssue",
            "COMPLETE_TASK Bob AddSignupFeature",
            "SHOW_TASKS Bob ALL",
            "SHOW_PRODUCTIVITY",
            "CATEGORY_SUMMARY"
    };

    @Override
    public void run(String... args) throws Exception {

        System.out.println("TaskManager");
        for (String cmd : demoCommands) {
            System.out.println("> " + cmd);
            processLine(cmd);
            System.out.println();
        }
        System.out.println("Enddd");
        System.out.println("\nAbove was the input test case now you can add your own command");


        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            String line = reader.readLine();
            if (line == null) break;
            if (line.trim().equalsIgnoreCase("EXIT") || line.trim().equalsIgnoreCase("QUIT")) {

                break;
            }
            if (line.trim().isEmpty()) continue;
            try {
                processLine(line);
            } catch (Exception ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private void processLine(String line) {
        List<String> tokens = CommandParser.parse(line);
        if (tokens.isEmpty()) return;
        String cmd = tokens.get(0).toUpperCase();
        switch (cmd) {
            case "ADD_TASK":
                handleAddTask(tokens);
                break;
            case "COMPLETE_TASK":
                handleComplete(tokens);
                break;
            case "SHOW_TASKS":
                handleShowTasks(tokens);
                break;
            case "SHOW_PRODUCTIVITY":
            case "PRODUCTIVITY":
                handleReport("PRODUCTIVITY");
                break;
            case "CATEGORY_SUMMARY":
            case "CATEGORY":
                handleReport("CATEGORY_SUMMARY");
                break;
            default:
                System.out.println("Unknown command: " + cmd);
        }
    }

    private void handleAddTask(List<String> tokens) {

        if (tokens.size() < 6) {
            System.out.println("Usage: ADD_TASK <Creator> <Assignee> <Title> <Category> <Hours>");
            return;
        }
        String creator = tokens.get(1);
        String assignee = tokens.get(2);
        String title = tokens.get(3);
        String category = tokens.get(4);
        int hours;
        try {
            hours = Integer.parseInt(tokens.get(5));
        } catch (NumberFormatException ex) {
            System.out.println("Hours must be an integer.");
            return;
        }
        try {
            Task t = taskService.addTask(creator, assignee, title, category, hours);
            System.out.println("TASK_ADDED " + t.getTitle() + " -> " + t.getAssignee());
        } catch (Exception ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void handleComplete(List<String> tokens) {

        if (tokens.size() < 3) {
            System.out.println("Usage: COMPLETE_TASK <CompletedBy> <Title>");
            return;
        }
        String completedBy = tokens.get(1);

        String title = tokens.get(2);
        try {
            Task t = taskService.completeTask(completedBy, title);
            System.out.printf("TASK_COMPLETED %s by %s\n", t.getTitle(), completedBy);
        } catch (Exception ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void handleShowTasks(List<String> tokens) {

        if (tokens.size() < 2) {
            System.out.println("Usage: SHOW_TASKS <username> <ALL|PENDING|COMPLETED>");
            return;
        }
        String user = tokens.get(1);
        String filter = (tokens.size() >= 3) ? tokens.get(2) : "ALL";
        try {
            List<Task> tasks = taskService.listTasks(user, filter);
            System.out.println("TASKS_FOR " + user + " (" + filter.toUpperCase() + ")");
            if (tasks.isEmpty()) {
                System.out.println("NO_TASKS");
            } else {
                System.out.println("Title | Category | Hours | Status | CreatedBy");
                for (Task t : tasks) {
                    System.out.printf("%s | %s | %d | %s | %s\n",
                            t.getTitle(), t.getCategory().name(), t.getHoursEstimate(), t.getStatus().name(), t.getCreatedBy());
                }
            }
        } catch (Exception ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void handleReport(String name) {
        ReportStrategy strategy = ReportFactory.getStrategy(name, taskService);
        strategy.generate();
    }
}

