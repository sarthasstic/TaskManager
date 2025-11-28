package com.example.taskmanager.supermoney.services.impl;



import com.example.taskmanager.supermoney.dto.CategorySummary;
import com.example.taskmanager.supermoney.dto.ProductivityRecord;
import com.example.taskmanager.supermoney.exceptions.BadRequestException;
import com.example.taskmanager.supermoney.exceptions.NotFoundException;
import com.example.taskmanager.supermoney.models.Category;
import com.example.taskmanager.supermoney.models.Task;
import com.example.taskmanager.supermoney.models.TaskStatus;
import com.example.taskmanager.supermoney.models.User;
import com.example.taskmanager.supermoney.repositories.InMemoryDB;
import com.example.taskmanager.supermoney.repositories.TaskRepository;
import com.example.taskmanager.supermoney.repositories.UserRepository;
import com.example.taskmanager.supermoney.services.TaskService;
import com.example.taskmanager.supermoney.utils.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;

public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskServiceImpl() {
        InMemoryDB db = InMemoryDB.getInstance();
        this.taskRepository = db;
        this.userRepository = db;
    }

    // For DI/testing
    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Task addTask(String creator, String assignee, String title, String category, int hours) {
        if (creator == null || creator.isBlank()) throw new BadRequestException("Creator required");
        if (assignee == null || assignee.isBlank()) throw new BadRequestException("Assignee required");
        if (title == null || title.isBlank()) throw new BadRequestException("Title required");
        if (hours <= 0) throw new BadRequestException("Hours must be positive");

        // ensureing users exist
        User c = userRepository.saveIfAbsent(creator);
        User a = userRepository.saveIfAbsent(assignee);

        // checking if duplicate for same title + assignee
        //look into this again
        Optional<Task> existing = taskRepository.findByTitleAndAssignee(title, assignee);
        if (existing.isPresent()) {
            throw new BadRequestException("Task with same title already exists for the assignee");
        }

        String id = IdGenerator.generate("T");
        Category cat = Category.from(category);
        Task task = new Task(id, title.trim(), c.getName(), a.getName(), cat, hours);
        taskRepository.save(task);
        return task;
    }

    @Override
    public Task completeTask(String completedBy, String title) {
        if (completedBy == null || completedBy.isBlank()) throw new BadRequestException("CompletedBy required");
        if (title == null || title.isBlank()) throw new BadRequestException("Title required");


        //I can find the task by titile
        //also title can be unique per assignee

        List<Task> candidates = taskRepository.findAll().stream()
                .filter(t -> t.getTitle().equalsIgnoreCase(title.trim()) && t.getStatus() == TaskStatus.PENDING)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new NotFoundException("Task not found or already completed: " + title);
        }

        Optional<Task> match = candidates.stream()
                .filter(t -> t.getAssignee().equalsIgnoreCase(completedBy.trim()))
                .findFirst();

        if (match.isEmpty()) {
            match = Optional.of(candidates.get(0));
        }

        Task task = match.get();
        task.markCompleted();
        taskRepository.save(task);
        userRepository.saveIfAbsent(completedBy);
        return task;
    }

    @Override
    public List<Task> listTasks(String username, String filter) {
        if (username == null || username.isBlank()) throw new BadRequestException("Username required");
        String f = (filter == null) ? "ALL" : filter.trim().toUpperCase();
        List<Task> tasks = taskRepository.findByAssignee(username);
        switch (f) {
            case "PENDING":
                return tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).collect(Collectors.toList());
            case "COMPLETED":
                return tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).collect(Collectors.toList());
            case "ALL":
                return tasks;
            default:
                throw new BadRequestException("Unknown filter: " + filter + ". Use ALL/PENDING/COMPLETED");
        }
    }

    @Override
    public List<ProductivityRecord> productivityReport() {

        Set<User> users = userRepository.findAllUsers();
        Map<String, ProductivityRecord> map = new HashMap<>();
        for (User u : users) {
            map.put(u.getName().toLowerCase(), new ProductivityRecord(u.getName(), 0, 0, 0.0));
        }

        for (Task t : taskRepository.findAll()) {
            String assignee = t.getAssignee();
            ProductivityRecord rec = map.computeIfAbsent(assignee.toLowerCase(),
                    k -> new ProductivityRecord(assignee, 0, 0, 0.0));
            rec.setTotalTasks(rec.getTotalTasks() + 1);
            if (t.getStatus() == TaskStatus.COMPLETED) {
                rec.setCompletedTasks(rec.getCompletedTasks() + 1);
            }
        }

        List<ProductivityRecord> list = new ArrayList<>(map.values());
        for (ProductivityRecord r : list) {
            int total = r.getTotalTasks();
            int comp = r.getCompletedTasks();
            double pct = (total == 0) ? 0.0 : ((double) comp * 100.0) / total;
            r.setCompletionPercent(Math.round(pct * 100.0) / 100.0); // round to 2 decimals
        }

        list.sort(Comparator.comparing(ProductivityRecord::getUserName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    @Override
    public List<CategorySummary> categorySummary() {
        Map<Category, Integer> hours = new EnumMap<>(Category.class);
        for (Task t : taskRepository.findAll()) {
            hours.merge(t.getCategory(), t.getHoursEstimate(), Integer::sum);
        }
        List<CategorySummary> res = hours.entrySet().stream()
                .map(e -> new CategorySummary(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(cs -> cs.getCategory().name()))
                .collect(Collectors.toList());
        return res;
    }
}
