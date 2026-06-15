package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.enums.Priority;
import org.example.enums.TaskStatus;
import org.example.exception.TaskNotFoundException;
import org.example.model.Task;
import org.example.service.TaskService;
import org.example.util.FileManager;

import java.time.LocalDate;
import java.util.List;

/**
 * MenuScreen — Version Finale (Anglais + Mode Sombre Complet + Exit sans sauvegarde)
 */
public class MenuScreen extends javafx.application.Application {

    // ── Theme ─────────────────────────────────────────────────────
    private boolean darkMode = true;

    // Dark Theme
    private static final String BG_DARK = "#1a1a2e";
    private static final String BG_CARD_DARK = "#16213e";
    private static final String TEXT_MAIN_DARK = "#e8e8f0";
    private static final String TEXT_MUTED_DARK = "#9090a8";
    private static final String ACCENT_DARK = "#534AB7";

    // Light Theme
    private static final String BG_LIGHT = "#f8f9fc";
    private static final String BG_CARD_LIGHT = "#ffffff";
    private static final String TEXT_MAIN_LIGHT = "#1f2937";
    private static final String TEXT_MUTED_LIGHT = "#64748b";
    private static final String ACCENT_LIGHT = "#6366f1";

    // Common Colors
    private static final String SUCCESS = "#27c93f";
    private static final String DANGER = "#ff5f56";
    private static final String ACCENT2 = "#7f77dd";

    // Dynamic Colors
    private String BG;
    private String BG_CARD;
    private String TEXT_MAIN;
    private String TEXT_MUTED;
    private String ACCENT;

    private final TaskService service = new TaskService();
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        updateThemeColors();

        List<Task> saved = FileManager.loadTasks();
        saved.forEach(service::add);

        showMainMenu();

        stage.setOnCloseRequest(e -> FileManager.saveTasks(service.findAll()));
        stage.setTitle("To-Do List Manager");
        stage.show();
    }

    private void updateThemeColors() {
        if (darkMode) {
            BG = BG_DARK; BG_CARD = BG_CARD_DARK; TEXT_MAIN = TEXT_MAIN_DARK;
            TEXT_MUTED = TEXT_MUTED_DARK; ACCENT = ACCENT_DARK;
        } else {
            BG = BG_LIGHT; BG_CARD = BG_CARD_LIGHT; TEXT_MAIN = TEXT_MAIN_LIGHT;
            TEXT_MUTED = TEXT_MUTED_LIGHT; ACCENT = ACCENT_LIGHT;
        }
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        updateThemeColors();
        showMainMenu();
    }

    // ==================== MAIN MENU ====================
    private void showMainMenu() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");

        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(25, 25, 20, 25));
        header.setStyle("-fx-background-color: " + BG_CARD + ";");

        VBox titleBox = new VBox(3);
        Label title = new Label("📋 TO-DO LIST MANAGER");
        title.setFont(Font.font("Monospace", FontWeight.BOLD, 21));
        title.setTextFill(Color.web(TEXT_MAIN));

        Label subtitle = new Label("Manage your tasks efficiently");
        subtitle.setFont(Font.font("System", 12.5));
        subtitle.setTextFill(Color.web(TEXT_MUTED));

        titleBox.getChildren().addAll(title, subtitle);

        ToggleButton themeToggle = createThemeToggle();
        HBox.setHgrow(titleBox, javafx.scene.layout.Priority.ALWAYS);

        header.getChildren().addAll(titleBox, themeToggle);

        // Menu
        VBox menuBox = new VBox(9);
        menuBox.setPadding(new Insets(30, 40, 30, 40));
        menuBox.setStyle("-fx-background-color: " + BG + ";");

        String[][] items = {
                {"1", "Add New Task", "➕"},
                {"2", "View All Tasks", "📋"},
                {"3", "Mark as Completed", "✔"},
                {"4", "Mark as In Progress", "⏳"},
                {"5", "Edit Task", "✏️"},
                {"6", "Delete Task", "🗑"},
                {"7", "Filter Tasks", "🔍"},
                {"8", "Save Tasks", "💾"},
        };

        for (String[] item : items) {
            Button btn = menuButton(item[0], item[2] + " " + item[1]);
            btn.setOnAction(e -> handleMenuChoice(item[0]));
            menuBox.getChildren().add(btn);
        }

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #333350;");
        menuBox.getChildren().add(sep);

        Button exitBtn = menuButton("0", "🚪 Exit");
        exitBtn.setStyle(exitBtn.getStyle() + "-fx-border-color: " + DANGER + "; -fx-text-fill: " + DANGER + ";");
        exitBtn.setOnAction(e -> exitApp());
        menuBox.getChildren().add(exitBtn);

        // Footer
        Label footer = new Label("Click an option");
        footer.setFont(Font.font("System", 11));
        footer.setTextFill(Color.web(TEXT_MUTED));

        VBox footerBox = new VBox(footer);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(15, 20, 20, 20));
        footerBox.setStyle("-fx-background-color: " + BG_CARD + ";");

        root.getChildren().addAll(header, menuBox, footerBox);

        applyScene(root);
    }

    private ToggleButton createThemeToggle() {
        ToggleButton toggle = new ToggleButton();
        toggle.setSelected(!darkMode);
        toggle.setText(darkMode ? "☀️" : "🌙");
        toggle.setStyle(
                "-fx-background-color: #2c2c44;" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-radius: 30;" +
                        "-fx-border-color: #55556f;" +
                        "-fx-padding: 4 8 4 8;" +
                        "-fx-font-size: 15px;" +
                        "-fx-cursor: hand;"
        );
        toggle.setMinWidth(62);
        toggle.setMinHeight(32);

        toggle.selectedProperty().addListener((obs, old, newVal) -> {
            if (newVal != !darkMode) toggleTheme();
        });

        return toggle;
    }

    private void handleMenuChoice(String choice) {
        switch (choice) {
            case "1" -> showAddTask();
            case "2" -> showAllTasks();
            case "3" -> showMarkDone();
            case "4" -> showMarkInProgress();
            case "5" -> showUpdateTask();
            case "6" -> showDeleteTask();
            case "7" -> showFilterTasks();
            case "8" -> { saveTasks(); showInfo("Tasks saved successfully!"); }
        }
    }

    // ==================== EXIT WITHOUT SAVING ====================
    private void exitApp() {
        Alert confirm = new Alert(Alert.AlertType.WARNING,
                "Are you sure you want to exit?\n\n" +
                        "⚠ WARNING: Nothing will be saved!\n" +
                        "All unsaved changes will be lost.",
                ButtonType.YES, ButtonType.NO);

        confirm.setTitle("Exit Without Saving");
        styleDialog(confirm);

        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                primaryStage.close();   // Fermeture sans sauvegarde
            }
        });
    }

    // ==================== SCENE (Background Fix) ====================
    private void applyScene(VBox root) {
        applyScene(root, 440, 680);
    }

    private void applyScene(VBox root, double w, double h) {
        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: " + BG + "; -fx-background: " + BG + ";");

        Scene scene = new Scene(scroll, w, h);
        scene.setFill(Color.web(BG));
        primaryStage.setScene(scene);
    }

    // ==================== FILTER ====================
    private void showFilterTasks() {
        VBox root = screenRoot("🔍 Filter Tasks");

        Label byStatus = sectionLabel("── By Status ──");
        Button todoBtn = filterButton("📝 TODO");
        Button progBtn = filterButton("⏳ IN PROGRESS");
        Button doneBtn = filterButton("✔ COMPLETED");

        Label byPriority = sectionLabel("── By Priority ──");
        Button lowBtn = filterButton("🔵 LOW");
        Button medBtn = filterButton("🟡 MEDIUM");
        Button hiBtn = filterButton("🔴 HIGH");

        todoBtn.setOnAction(e -> showFiltered("Status: TODO", service.filterByStatus(TaskStatus.TODO)));
        progBtn.setOnAction(e -> showFiltered("Status: IN PROGRESS", service.filterByStatus(TaskStatus.IN_PROGRESS)));
        doneBtn.setOnAction(e -> showFiltered("Status: COMPLETED", service.filterByStatus(TaskStatus.DONE)));

        lowBtn.setOnAction(e -> showFiltered("Priority: LOW", service.filterByPriority(Priority.LOW)));
        medBtn.setOnAction(e -> showFiltered("Priority: MEDIUM", service.filterByPriority(Priority.MEDIUM)));
        hiBtn.setOnAction(e -> showFiltered("Priority: HIGH", service.filterByPriority(Priority.HIGH)));

        root.getChildren().addAll(
                byStatus, todoBtn, progBtn, doneBtn,
                spacer(15),
                byPriority, lowBtn, medBtn, hiBtn,
                spacer(20),
                backButton()
        );
        applyScene(root);
    }

    private void showFiltered(String title, List<Task> tasks) {
        VBox root = screenRoot(title);
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks found for this filter."));
        } else {
            TableView<Task> table = buildTable();
            table.getItems().addAll(tasks);
            VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
            root.getChildren().add(table);
        }

        Button backToFilter = actionButton("← Back to Filters", "#444460");
        backToFilter.setOnAction(e -> showFilterTasks());

        root.getChildren().addAll(spacer(10), backToFilter, backButton());
        applyScene(root, 780, 560);
    }

    // ==================== ADD TASK ====================
    private void showAddTask() {
        VBox root = screenRoot("➕ Add New Task");
        TextField titleField = styledField("Task Title");
        TextField descField = styledField("Description");

        ComboBox<Priority> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setValue(Priority.MEDIUM);
        styleCombo(priorityBox);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle(fieldStyle());

        Label errorLbl = errorLabel();
        Button addBtn = actionButton("➕ Add Task", ACCENT);

        addBtn.setOnAction(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) { errorLbl.setText("⚠ Title is required."); return; }
            LocalDate due = datePicker.getValue();
            if (due == null) { errorLbl.setText("⚠ Please select a due date."); return; }

            Task task = new Task(title, descField.getText().trim(), priorityBox.getValue(), due);
            service.add(task);
            showInfo("Task \"" + title + "\" added successfully!");
            showMainMenu();
        });

        root.getChildren().addAll(
                formLabel("Title"), titleField,
                formLabel("Description"), descField,
                formLabel("Priority"), priorityBox,
                formLabel("Due Date"), datePicker,
                spacer(10), errorLbl, spacer(5), addBtn,
                backButton()
        );
        applyScene(root);
    }

    private void showAllTasks() {
        VBox root = screenRoot("📋 All Tasks");
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks yet."));
        } else {
            TableView<Task> table = buildTable();
            table.getItems().addAll(tasks);
            root.getChildren().add(table);
        }
        root.getChildren().add(backButton());
        applyScene(root, 780, 560);
    }

    private void showMarkDone() {
        VBox root = screenRoot("✔ Mark as Completed");
        root.getChildren().add(infoLabel("Select a task to mark as COMPLETED:"));
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks available."));
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                Button btn = taskRowButton((i+1) + ". " + t.getTitle() + " [" + t.getStatus() + "]");
                btn.setOnAction(e -> {
                    try {
                        service.markAsDone(t.getId());
                        showInfo("Task marked as completed!");
                        showMainMenu();
                    } catch (TaskNotFoundException ex) {
                        showError(ex.getMessage());
                    }
                });
                root.getChildren().add(btn);
            }
        }
        root.getChildren().add(backButton());
        applyScene(root);
    }

    private void showMarkInProgress() {
        VBox root = screenRoot("⏳ Mark as In Progress");
        root.getChildren().add(infoLabel("Select a task to mark as IN PROGRESS:"));
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks available."));
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                Button btn = taskRowButton((i+1) + ". " + t.getTitle() + " [" + t.getStatus() + "]");
                btn.setOnAction(e -> {
                    try {
                        service.markAsInProgress(t.getId());
                        showInfo("Task marked as in progress!");
                        showMainMenu();
                    } catch (TaskNotFoundException ex) {
                        showError(ex.getMessage());
                    }
                });
                root.getChildren().add(btn);
            }
        }
        root.getChildren().add(backButton());
        applyScene(root);
    }

    private void showUpdateTask() {
        VBox root = screenRoot("✏️ Edit Task");
        root.getChildren().add(infoLabel("Choose a task to edit:"));
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks available."));
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                Button btn = taskRowButton((i+1) + ". " + t.getTitle());
                btn.setOnAction(e -> showUpdateForm(t));
                root.getChildren().add(btn);
            }
        }
        root.getChildren().add(backButton());
        applyScene(root);
    }

    private void showUpdateForm(Task existing) {
        VBox root = screenRoot("✏️ Edit: " + existing.getTitle());
        TextField titleField = styledField("Task Title");
        titleField.setText(existing.getTitle());
        TextField descField = styledField("Description");
        descField.setText(existing.getDescription());

        ComboBox<Priority> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setValue(existing.getPriority());
        styleCombo(priorityBox);

        DatePicker datePicker = new DatePicker(existing.getDueDate());
        datePicker.setStyle(fieldStyle());

        Label errorLbl = errorLabel();
        Button saveBtn = actionButton("💾 Save Changes", ACCENT);

        saveBtn.setOnAction(e -> {
            String newTitle = titleField.getText().trim();
            if (newTitle.isEmpty()) { errorLbl.setText("⚠ Title is required."); return; }

            existing.setTitle(newTitle);
            existing.setDescription(descField.getText().trim());
            existing.setPriority(priorityBox.getValue());
            if (datePicker.getValue() != null) existing.setDueDate(datePicker.getValue());

            try {
                service.update(existing.getId(), existing);
                showInfo("Task updated successfully!");
                showMainMenu();
            } catch (TaskNotFoundException ex) {
                showError(ex.getMessage());
            }
        });

        root.getChildren().addAll(
                formLabel("Title"), titleField,
                formLabel("Description"), descField,
                formLabel("Priority"), priorityBox,
                formLabel("Due Date"), datePicker,
                spacer(10), errorLbl, spacer(5), saveBtn,
                backButton()
        );
        applyScene(root);
    }

    private void showDeleteTask() {
        VBox root = screenRoot("🗑 Delete Task");
        root.getChildren().add(infoLabel("Select a task to delete:"));
        List<Task> tasks = service.findAll();
        if (tasks.isEmpty()) {
            root.getChildren().add(emptyLabel("No tasks available."));
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                Button btn = taskRowButton((i+1) + ". " + t.getTitle());
                btn.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete \"" + t.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
                    styleDialog(confirm);
                    confirm.showAndWait().ifPresent(resp -> {
                        if (resp == ButtonType.YES) {
                            try {
                                service.delete(t.getId());
                                showInfo("Task deleted successfully.");
                                showMainMenu();
                            } catch (TaskNotFoundException ex) {
                                showError(ex.getMessage());
                            }
                        }
                    });
                });
                root.getChildren().add(btn);
            }
        }
        root.getChildren().add(backButton());
        applyScene(root);
    }

    // ==================== UI HELPERS ====================
    private VBox screenRoot(String titleText) {
        VBox root = new VBox(10);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(28, 32, 28, 32));

        Label title = new Label(titleText);
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web(TEXT_MAIN));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + ACCENT + "55;");

        root.getChildren().addAll(title, sep, spacer(4));
        return root;
    }

    private Button menuButton(String num, String label) {
        Button btn = new Button(String.format(" %-4s%s", "[" + num + "]", label));
        btn.setFont(Font.font("Monospace", 14));
        btn.setTextFill(Color.web(TEXT_MAIN));
        btn.setStyle("-fx-background-color: " + BG_CARD + "; -fx-border-color: " + ACCENT + "44; -fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(13, 16, 13, 16));
        btn.setAlignment(Pos.CENTER_LEFT);

        String normal = "-fx-border-color: " + ACCENT + "44;";
        String hover = "-fx-border-color: " + ACCENT + ";";
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle().replace(normal, hover)));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace(hover, normal)));
        return btn;
    }

    private Button actionButton(String label, String color) {
        Button btn = new Button(label);
        btn.setFont(Font.font("System", FontWeight.BOLD, 13));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(11, 16, 11, 16));
        return btn;
    }

    private Button taskRowButton(String label) {
        Button btn = new Button(label);
        btn.setFont(Font.font("Monospace", 13));
        btn.setTextFill(Color.web(TEXT_MAIN));
        btn.setStyle("-fx-background-color: " + BG_CARD + "; -fx-border-color: #33334a; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(10, 14, 10, 14));
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private Button filterButton(String label) {
        Button btn = new Button(label);
        btn.setFont(Font.font("System", 13));
        btn.setTextFill(Color.web(TEXT_MAIN));
        btn.setStyle("-fx-background-color: " + BG_CARD + "; -fx-border-color: " + ACCENT2 + "66; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(11, 14, 11, 14));
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private Button backButton() {
        Button btn = actionButton("← Back to Main Menu", "#333350");
        btn.setOnAction(e -> showMainMenu());
        return btn;
    }

    private TextField styledField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(fieldStyle());
        f.setMaxWidth(Double.MAX_VALUE);
        return f;
    }

    private String fieldStyle() {
        return "-fx-background-color: " + BG_CARD + ";" +
                "-fx-text-fill: " + TEXT_MAIN + ";" +
                "-fx-prompt-text-fill: " + TEXT_MUTED + ";" +
                "-fx-border-color: #33334a; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 9 12 9 12;";
    }

    private <T> void styleCombo(ComboBox<T> cb) {
        cb.setStyle(fieldStyle());
        cb.setMaxWidth(Double.MAX_VALUE);
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", 12));
        l.setTextFill(Color.web(TEXT_MUTED));
        VBox.setMargin(l, new Insets(6, 0, 2, 0));
        return l;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Monospace", FontWeight.BOLD, 13));
        l.setTextFill(Color.web(ACCENT2));
        VBox.setMargin(l, new Insets(8, 0, 5, 0));
        return l;
    }

    private Label infoLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", 13));
        l.setTextFill(Color.web(TEXT_MUTED));
        return l;
    }

    private Label emptyLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", 13));
        l.setTextFill(Color.web(TEXT_MUTED));
        l.setAlignment(Pos.CENTER);
        l.setPadding(new Insets(60, 0, 60, 0));
        return l;
    }

    private Label errorLabel() {
        Label l = new Label("");
        l.setFont(Font.font("System", 12));
        l.setTextFill(Color.web(DANGER));
        return l;
    }

    private Region spacer(double h) {
        Region r = new Region();
        r.setPrefHeight(h);
        return r;
    }

    private TableView<Task> buildTable() {
        TableView<Task> table = new TableView<>();
        table.setStyle("-fx-background-color: " + BG_CARD + "; -fx-text-fill: " + TEXT_MAIN + ";");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getColumns().addAll(
                createColumn("Title", "title"),
                createColumn("Description", "description"),
                createColumn("Status", "status"),
                createColumn("Priority", "priority"),
                createColumn("Due Date", "dueDate")
        );
        return table;
    }

    private TableColumn<Task, String> createColumn(String header, String property) {
        TableColumn<Task, String> col = new TableColumn<>(header);
        col.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(property));
        return col;
    }

    private void styleDialog(Dialog<?> d) {
        d.getDialogPane().setStyle("-fx-background-color: " + BG + "; -fx-text-fill: " + TEXT_MAIN + ";");
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        styleDialog(a);
        a.showAndWait();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        styleDialog(a);
        a.showAndWait();
    }

    private void saveTasks() {
        FileManager.saveTasks(service.findAll());
    }
}