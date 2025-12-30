package com.example.taskmanagement.controller;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private List<String> tasks = new ArrayList<>();

    public TaskController() {
        tasks.add("Learn Spring Boot");
        tasks.add("Build a REST API");
    }

    @GetMapping
    public List<String> getAllTasks() {
        return tasks;
    }

    @PostMapping
    public String createTask(@RequestBody String task) {
        tasks.add(task);
        return "Task added: " + task;
    }

    @DeleteMapping("/{index}")
    public String deleteTask(@PathVariable int index) {
        if (index >= 0 && index < tasks.size()) {
            String removed = tasks.remove(index);
            return "Removed: " + removed;
        }
        return "Task not found";
    }
}
