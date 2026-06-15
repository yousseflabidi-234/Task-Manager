package org.example.model;

import org.example.enums.Priority;
import java.time.LocalDate;

public class PriorityTask extends Task {

    private String assignedTo;
    private boolean isUrgent;

    public PriorityTask(String title, String description,
                        Priority priority, LocalDate dueDate,
                        String assignedTo, boolean isUrgent) {
        super(title, description, priority, dueDate);
        this.assignedTo = assignedTo;
        this.isUrgent = isUrgent;
    }

    public String getAssignedTo() { return assignedTo; }
    public boolean isUrgent()     { return isUrgent; }

    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public void setUrgent(boolean urgent)        { this.isUrgent = urgent; }

    @Override
    public String toString() {
        String base = super.toString();
        String urgentTag = isUrgent ? " *** URGENT ***" : "";
        return base + urgentTag + " → Assigned to: " + assignedTo;
    }
}
