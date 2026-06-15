package org.example.service;

import org.example.model.Task;
import java.util.List;

public interface Manageable {

    void add(Task task);

    void update(String id, Task updatedTask);

    void delete(String id);

    Task findById(String id);

    List<Task> findAll();
}
