package com.example.taskmanager.supermoney.repositories;

import com.example.taskmanager.supermoney.models.Task;
import com.example.taskmanager.supermoney.models.User;



import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

public class InMemoryDB implements TaskRepository, UserRepository {

    private static volatile InMemoryDB INSTANCE;


    private final ConcurrentMap<String, Task> tasksById = new ConcurrentHashMap<>();

    private final ConcurrentMap<String, String> titleAssigneeIndex = new ConcurrentHashMap<>();

    private final ConcurrentMap<String, User> usersByName = new ConcurrentHashMap<>();

    private InMemoryDB() {}

    public static InMemoryDB getInstance() {
        if (INSTANCE == null) {
            synchronized (InMemoryDB.class) {
                if (INSTANCE == null) {
                    INSTANCE = new InMemoryDB();
                }
            }
        }
        return INSTANCE;
    }

    @Override
    public void save(Task task) {
        tasksById.put(task.getId(), task);
        String key = makeIndexKey(task.getTitle(), task.getAssignee());
        titleAssigneeIndex.put(key, task.getId());
    }

    @Override
    public Optional<Task> findByTitleAndAssignee(String title, String assignee) {
        String key = makeIndexKey(title, assignee);
        String id = titleAssigneeIndex.get(key);
        if (id == null) return Optional.empty();
        return Optional.ofNullable(tasksById.get(id));
    }

    @Override
    public List<Task> findByAssignee(String assignee) {
        String lower = assignee.toLowerCase();
        return tasksById.values().stream()
                .filter(t -> t.getAssignee().toLowerCase().equals(lower))
                .sorted(Comparator.comparing(Task::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasksById.values());
    }

    @Override
    public Optional<Task> findById(String id) {
        return Optional.ofNullable(tasksById.get(id));
    }

    // UserRepository impl
    @Override
    public User saveIfAbsent(String name) {
        String lower = name.trim().toLowerCase();
        return usersByName.computeIfAbsent(lower, k -> new User(UUID.randomUUID().toString(), name.trim()));
    }

    @Override
    public Optional<User> findByName(String name) {
        return Optional.ofNullable(usersByName.get(name.trim().toLowerCase()));
    }

    @Override
    public Set<User> findAllUsers() {
        return new HashSet<>(usersByName.values());
    }

    // helper
    private String makeIndexKey(String title, String assignee) {
        return title.trim().toLowerCase() + "::" + assignee.trim().toLowerCase();
    }
}

