package org.example.service;

import org.example.enums.Priority;
import org.example.enums.TaskStatus;
import org.example.exception.InvalidTaskException;
import org.example.exception.TaskNotFoundException;
import org.example.model.Task;
import org.example.repository.Repository;

import java.util.List;
import java.util.stream.Collectors;

public class TaskService implements Manageable {

    private final Repository<Task> repository = new Repository<>();

    @Override
    public void add(Task task) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new InvalidTaskException("Task title cannot be empty.");
        }
        repository.add(task);
        System.out.println("✔ Task added: " + task.getTitle());
    }

    @Override
    public void update(String id, Task updatedTask) {
        Task existing = findById(id); // throws if not found
        existing.setTitle(updatedTask.getTitle());
        existing.setDescription(updatedTask.getDescription());
        existing.setPriority(updatedTask.getPriority());
        existing.setDueDate(updatedTask.getDueDate());
        System.out.println("✔ Task updated: " + existing.getTitle());
    }

    @Override
    public void delete(String id) {
        boolean removed = repository.deleteById(id);
        if (!removed) {
            throw new TaskNotFoundException("No task found with ID: " + id);
        }
        System.out.println("✔ Task deleted.");
    }

    @Override
    public Task findById(String id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException("No task found with ID: " + id));
    }

    @Override
    public List<Task> findAll() {
        return repository.findAll();
    }

    public void markAsDone(String id) {
        Task task = findById(id);
        task.markAsDone();
        System.out.println("✔ Marked as done: " + task.getTitle());
    }

    public void markAsInProgress(String id) {
        Task task = findById(id);
        task.markAsInProgress();
        System.out.println("✔ In progress: " + task.getTitle());
    }

    public List<Task> filterByStatus(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Task> filterByPriority(Priority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public int countByStatus(TaskStatus status) {
        return (int) repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .count();
    }

    public void printAll() {
        List<Task> tasks = repository.findAll();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        System.out.println("\n──────────────── TASKS ────────────────");
        tasks.forEach(t -> System.out.println("  " + t));
        System.out.println("────────────────────────────────────────\n");
    }
}