package org.example.model;

import org.example.enums.Priority;
import org.example.enums.TaskStatus;
import java.time.LocalDate;

public class Task extends BaseEntity {

    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;

    public Task(String title, String description, Priority priority, LocalDate dueDate) {
        super();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;
    }

    public void markAsDone() {
        this.status = TaskStatus.DONE;
    }

    public void markAsInProgress() {
        this.status = TaskStatus.IN_PROGRESS;
    }

    // Getters
    public String getTitle()           { return title; }
    public String getDescription()     { return description; }
    public TaskStatus getStatus()      { return status; }
    public Priority getPriority()      { return priority; }
    public LocalDate getDueDate()      { return dueDate; }

    // Setters
    public void setTitle(String title)             { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(Priority priority)     { this.priority = priority; }
    public void setDueDate(LocalDate dueDate)      { this.dueDate = dueDate; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Due: %s",
                status, title, priority, dueDate);
    }
}