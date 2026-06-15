package org.example.util;

import org.example.enums.Priority;
import org.example.enums.TaskStatus;
import org.example.model.Task;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String FILE_PATH = "tasks.csv";
    private static final String SEPARATOR = ",";
    private static final String HEADER    = "id,title,description,status,priority,dueDate";

    // ── Save all tasks to CSV ─────────────────────────────────────

    public static void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {

            writer.write(HEADER);
            writer.newLine();

            for (Task task : tasks) {
                String line = String.join(SEPARATOR,
                        task.getId(),
                        escapeCsv(task.getTitle()),
                        escapeCsv(task.getDescription()),
                        task.getStatus().name(),
                        task.getPriority().name(),
                        task.getDueDate().toString()
                );
                writer.write(line);
                writer.newLine();
            }

            System.out.println("✔ Tasks saved to " + FILE_PATH);

        } catch (IOException e) {
            System.err.println("✘ Error saving tasks: " + e.getMessage());
        }
    }

    // ── Load all tasks from CSV ───────────────────────────────────

    public static List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            System.out.println("No saved tasks found. Starting fresh.");
            return tasks;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header
                if (line.isBlank()) continue;

                String[] parts = line.split(SEPARATOR, -1);
                if (parts.length < 6) continue; // skip malformed rows

                String      id          = parts[0];
                String      title       = parts[1];
                String      description = parts[2];
                TaskStatus  status      = TaskStatus.valueOf(parts[3]);
                Priority    priority    = Priority.valueOf(parts[4]);
                LocalDate   dueDate     = LocalDate.parse(parts[5]);

                Task task = new Task(title, description, priority, dueDate);
                applyStatus(task, status);
                tasks.add(task);
            }

            System.out.println("✔ Loaded " + tasks.size() + " task(s) from " + FILE_PATH);

        } catch (IOException e) {
            System.err.println("✘ Error loading tasks: " + e.getMessage());
        }

        return tasks;
    }

    // ── Helpers ───────────────────────────────────────────────────

    // Wrap values that contain commas in quotes
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(SEPARATOR) || value.contains("\"")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }

    // Re-apply the saved status after reconstructing a Task object
    private static void applyStatus(Task task, TaskStatus status) {
        switch (status) {
            case DONE        -> task.markAsDone();
            case IN_PROGRESS -> task.markAsInProgress();
            default          -> { /* TODO is the default in Task constructor */ }
        }
    }
}