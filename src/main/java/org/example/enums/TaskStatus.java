package org.example.enums;

public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE;

    @Override
    public String toString() {
        return switch (this) {
            case TODO        -> "To Do";
            case IN_PROGRESS -> "In Progress";
            case DONE        -> "Done";
        };
    }
}