package org.example.ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.example.enums.TaskStatus;
import org.example.exception.TaskNotFoundException;
import org.example.model.Task;
import org.example.service.TaskService;
import org.example.util.FileManager;

import java.time.LocalDate;
import java.util.List;

public class TaskApp extends Application {

    private final TaskService service = new TaskService();
    private ObservableList<Task> taskList;
    private TableView<Task> table;

    @Override
    public void start(Stage stage) {

        List<Task> saved = FileManager.loadTasks();
        saved.forEach(service::add);
        taskList = FXCollections.observableArrayList(service.findAll());

        // ── Table ─────────────────────────────────────────────
        table = new TableView<>(taskList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Task, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Task, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Task, String> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));

        TableColumn<Task, String> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        table.getColumns().addAll(titleCol, descCol, statusCol, priorityCol, dateCol);

        // ── Form ──────────────────────────────────────────────
        TextField titleField = new TextField();
        titleField.setPromptText("Title");
        titleField.setPrefWidth(180);

        TextField descField = new TextField();
        descField.setPromptText("Description");
        descField.setPrefWidth(180);

        ComboBox<org.example.enums.Priority> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(org.example.enums.Priority.values());
        priorityBox.setValue(org.example.enums.Priority.MEDIUM);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button addBtn = new Button("➕ Add Task");

        HBox form = new HBox(10, titleField, descField, priorityBox, datePicker, addBtn);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(10));

        // ── Filter bar ────────────────────────────────────────
        Label filterLabel = new Label("Filter by:");
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll(
                "All",
                "Status: To Do",
                "Status: In Progress",
                "Status: Done",
                "Priority: Low",
                "Priority: Medium",
                "Priority: High"
        );
        filterBox.setValue("All");
        Button filterBtn = new Button("🔍 Apply");

        HBox filterBar = new HBox(10, filterLabel, filterBox, filterBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(0, 10, 5, 10));

        // ── Action buttons ────────────────────────────────────
        Button doneBtn       = new Button("✔ Mark as Done");
        Button inProgressBtn = new Button("⏳ In Progress");
        Button updateBtn     = new Button("✏️ Update");
        Button deleteBtn     = new Button("🗑 Delete");
        Button saveBtn       = new Button("💾 Save");

        HBox actions = new HBox(10, doneBtn, inProgressBtn, updateBtn, deleteBtn, saveBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(0, 10, 10, 10));

        // ── Header ────────────────────────────────────────────
        Label header = new Label("📋 To-Do List Manager");
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        header.setPadding(new Insets(15, 10, 5, 10));

        // ── Root layout ───────────────────────────────────────
        VBox root = new VBox(8, header, form, filterBar, table, actions);
        root.setStyle("-fx-background-color: #f4f4f4;");
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        // ── Button actions ────────────────────────────────────

        addBtn.setOnAction(e -> {
            String title = titleField.getText().trim();
            String desc  = descField.getText().trim();
            if (title.isEmpty()) { showAlert("Title cannot be empty!"); return; }
            Task task = new Task(title, desc, priorityBox.getValue(), datePicker.getValue());
            service.add(task);
            refreshTable();
            titleField.clear();
            descField.clear();
        });

        doneBtn.setOnAction(e -> {
            Task selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showAlert("Please select a task first."); return; }
            try {
                service.markAsDone(selected.getId());
                refreshTable();
            } catch (TaskNotFoundException ex) {
                showAlert(ex.getMessage());
            }
        });

        inProgressBtn.setOnAction(e -> {
            Task selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showAlert("Please select a task first."); return; }
            try {
                service.markAsInProgress(selected.getId());
                refreshTable();
            } catch (TaskNotFoundException ex) {
                showAlert(ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Task selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showAlert("Please select a task first."); return; }

            // Title dialog
            TextInputDialog titleDialog = new TextInputDialog(selected.getTitle());
            titleDialog.setTitle("Update Task");
            titleDialog.setHeaderText("Edit Title");
            titleDialog.setContentText("Title:");
            titleDialog.showAndWait().ifPresent(val -> {
                if (!val.isBlank()) selected.setTitle(val);
            });

            // Description dialog
            TextInputDialog descDialog = new TextInputDialog(selected.getDescription());
            descDialog.setTitle("Update Task");
            descDialog.setHeaderText("Edit Description");
            descDialog.setContentText("Description:");
            descDialog.showAndWait().ifPresent(val -> {
                if (!val.isBlank()) selected.setDescription(val);
            });

            // Priority dialog
            ChoiceDialog<org.example.enums.Priority> priorityDialog =
                    new ChoiceDialog<>(selected.getPriority(),
                            org.example.enums.Priority.values());
            priorityDialog.setTitle("Update Task");
            priorityDialog.setHeaderText("Edit Priority");
            priorityDialog.setContentText("Priority:");
            priorityDialog.showAndWait().ifPresent(selected::setPriority);

            // Date dialog
            Dialog<LocalDate> dateDialog = new Dialog<>();
            dateDialog.setTitle("Update Task");
            dateDialog.setHeaderText("Edit Due Date");
            DatePicker dp = new DatePicker(selected.getDueDate());
            dateDialog.getDialogPane().setContent(dp);
            dateDialog.getDialogPane().getButtonTypes().addAll(
                    ButtonType.OK, ButtonType.CANCEL);
            dateDialog.setResultConverter(btn ->
                    btn == ButtonType.OK ? dp.getValue() : null);
            dateDialog.showAndWait().ifPresent(newDate -> {
                if (newDate != null) selected.setDueDate(newDate);
            });

            try {
                service.update(selected.getId(), selected);
                refreshTable();
                showInfo("Task updated successfully!");
            } catch (TaskNotFoundException ex) {
                showAlert(ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Task selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showAlert("Please select a task first."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + selected.getTitle() + "\"?",
                    ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    try {
                        service.delete(selected.getId());
                        refreshTable();
                    } catch (TaskNotFoundException ex) {
                        showAlert(ex.getMessage());
                    }
                }
            });
        });

        filterBtn.setOnAction(e -> {
            String selected = filterBox.getValue();
            List<Task> filtered = switch (selected) {
                case "Status: To Do"       -> service.filterByStatus(TaskStatus.TODO);
                case "Status: In Progress" -> service.filterByStatus(TaskStatus.IN_PROGRESS);
                case "Status: Done"        -> service.filterByStatus(TaskStatus.DONE);
                case "Priority: Low"       -> service.filterByPriority(org.example.enums.Priority.LOW);
                case "Priority: Medium"    -> service.filterByPriority(org.example.enums.Priority.MEDIUM);
                case "Priority: High"      -> service.filterByPriority(org.example.enums.Priority.HIGH);
                default                    -> service.findAll();
            };
            taskList.setAll(filtered);
        });

        saveBtn.setOnAction(e -> {
            FileManager.saveTasks(service.findAll());
            showInfo("Tasks saved successfully!");
        });

        stage.setOnCloseRequest(e -> FileManager.saveTasks(service.findAll()));

        Scene scene = new Scene(root, 950, 580);
        stage.setTitle("To-Do List Manager");
        stage.setScene(scene);
        stage.show();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void refreshTable() {
        taskList.clear();
        taskList.addAll(service.findAll());
        table.refresh();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.showAndWait();
    }
}