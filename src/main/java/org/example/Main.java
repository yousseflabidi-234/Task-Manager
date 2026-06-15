package org.example;

import org.example.enums.Priority;
import org.example.enums.TaskStatus;
import org.example.exception.InvalidTaskException;
import org.example.exception.TaskNotFoundException;
import org.example.model.Task;
import org.example.service.TaskService;
import org.example.util.FileManager;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final TaskService service = new TaskService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        List<Task> savedTasks = FileManager.loadTasks();
        savedTasks.forEach(service::add);

        System.out.println("╔══════════════════════════════╗");
        System.out.println("║     TO-DO LIST MANAGER       ║");
        System.out.println("╚══════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addTask();
                case "2" -> viewAllTasks();
                case "3" -> markTaskDone();
                case "4" -> markTaskInProgress();
                case "5" -> updateTask();
                case "6" -> deleteTask();
                case "7" -> filterTasks();
                case "8" -> saveTasks();
                case "0" -> {
                    saveTasks();
                    System.out.println("Goodbye! 👋");
                    running = false;
                }
                default -> System.out.println("✘ Invalid option. Please try again.");
            }
        }

        scanner.close();
    }

    // ── Menu ──────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("\n┌──────────────────────────────┐");
        System.out.println("│           MAIN MENU          │");
        System.out.println("├──────────────────────────────┤");
        System.out.println("│  1. Add a task               │");
        System.out.println("│  2. View all tasks           │");
        System.out.println("│  3. Mark task as done        │");
        System.out.println("│  4. Mark task as in progress │");
        System.out.println("│  5. Update a task            │");
        System.out.println("│  6. Delete a task            │");
        System.out.println("│  7. Filter tasks             │");
        System.out.println("│  8. Save tasks               │");
        System.out.println("│  0. Exit                     │");
        System.out.println("└──────────────────────────────┘");
        System.out.print("Your choice: ");
    }

    // ── Helper: pick task by number instead of ID ─────────────────

    private static String pickTaskId(String action) {
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return null;
        }

        System.out.println("\n── Select a task to " + action + " ──");
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + tasks.get(i));
        }

        System.out.print("Enter number: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index < 0 || index >= tasks.size()) {
                System.out.println("✘ Invalid number.");
                return null;
            }
            return tasks.get(index).getId();
        } catch (NumberFormatException e) {
            System.out.println("✘ Please enter a number.");
            return null;
        }
    }

    // ── Actions ───────────────────────────────────────────────────

    private static void addTask() {
        System.out.println("\n── Add New Task ──");
        try {
            System.out.print("Title: ");
            String title = scanner.nextLine().trim();

            System.out.print("Description: ");
            String description = scanner.nextLine().trim();

            System.out.print("Priority (LOW / MEDIUM / HIGH): ");
            Priority priority = Priority.valueOf(scanner.nextLine().trim().toUpperCase());

            System.out.print("Due date (YYYY-MM-DD): ");
            LocalDate dueDate = LocalDate.parse(scanner.nextLine().trim());

            Task task = new Task(title, description, priority, dueDate);
            service.add(task);

        } catch (InvalidTaskException e) {
            System.out.println("✘ " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("✘ Invalid priority. Use LOW, MEDIUM, or HIGH.");
        } catch (DateTimeParseException e) {
            System.out.println("✘ Invalid date format. Use YYYY-MM-DD.");
        }
    }

    private static void viewAllTasks() {
        System.out.println("\n── All Tasks ──");
        service.printAll();
    }

    private static void markTaskDone() {
        String id = pickTaskId("mark as done");
        if (id == null) return;
        try {
            service.markAsDone(id);
        } catch (TaskNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    private static void markTaskInProgress() {
        String id = pickTaskId("mark as in progress");
        if (id == null) return;
        try {
            service.markAsInProgress(id);
        } catch (TaskNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    private static void updateTask() {
        String id = pickTaskId("update");
        if (id == null) return;

        try {
            Task existing = service.findById(id);
            System.out.println("(Press Enter to keep current value)\n");

            System.out.print("New title [" + existing.getTitle() + "]: ");
            String title = scanner.nextLine().trim();
            if (!title.isEmpty()) existing.setTitle(title);

            System.out.print("New description [" + existing.getDescription() + "]: ");
            String desc = scanner.nextLine().trim();
            if (!desc.isEmpty()) existing.setDescription(desc);

            System.out.print("New priority LOW/MEDIUM/HIGH [" + existing.getPriority() + "]: ");
            String p = scanner.nextLine().trim();
            if (!p.isEmpty()) {
                try {
                    existing.setPriority(Priority.valueOf(p.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    System.out.println("✘ Invalid priority, kept original.");
                }
            }

            System.out.print("New due date YYYY-MM-DD [" + existing.getDueDate() + "]: ");
            String d = scanner.nextLine().trim();
            if (!d.isEmpty()) {
                try {
                    existing.setDueDate(LocalDate.parse(d));
                } catch (DateTimeParseException e) {
                    System.out.println("✘ Invalid date, kept original.");
                }
            }

            service.update(id, existing);

        } catch (TaskNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    private static void deleteTask() {
        String id = pickTaskId("delete");
        if (id == null) return;
        try {
            service.delete(id);
        } catch (TaskNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    private static void filterTasks() {
        System.out.println("\n── Filter Tasks ──");
        System.out.println("1. By status");
        System.out.println("2. By priority");
        System.out.print("Your choice: ");
        String choice = scanner.nextLine().trim();

        try {
            if (choice.equals("1")) {
                System.out.print("Status (TODO / IN_PROGRESS / DONE): ");
                TaskStatus status = TaskStatus.valueOf(scanner.nextLine().trim().toUpperCase());
                List<Task> filtered = service.filterByStatus(status);
                filtered.forEach(t -> System.out.println("  " + t));
                if (filtered.isEmpty()) System.out.println("No tasks with that status.");

            } else if (choice.equals("2")) {
                System.out.print("Priority (LOW / MEDIUM / HIGH): ");
                Priority priority = Priority.valueOf(scanner.nextLine().trim().toUpperCase());
                List<Task> filtered = service.filterByPriority(priority);
                filtered.forEach(t -> System.out.println("  " + t));
                if (filtered.isEmpty()) System.out.println("No tasks with that priority.");

            } else {
                System.out.println("✘ Invalid filter option.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✘ Invalid value entered.");
        }
    }

    private static void saveTasks() {
        FileManager.saveTasks(service.findAll());
    }
}
