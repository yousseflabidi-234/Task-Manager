package org.example.enums;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    @Override
    public String toString() {
        return switch (this) {
            case LOW    -> "Low";
            case MEDIUM -> "Medium";
            case HIGH   -> "High";
        };
    }
}