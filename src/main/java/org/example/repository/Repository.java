package org.example.repository;

import org.example.model.BaseEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Repository<T extends BaseEntity> {

    private final List<T> items = new ArrayList<>();

    // Add a new item
    public void add(T item) {
        items.add(item);
    }

    // Find by ID
    public Optional<T> findById(String id) {
        return items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    // Get all items
    public List<T> findAll() {
        return new ArrayList<>(items); // return a copy, not the original
    }

    // Delete by ID — returns true if deleted, false if not found
    public boolean deleteById(String id) {
        return items.removeIf(item -> item.getId().equals(id));
    }

    // Update: replace item with same ID
    public boolean update(T updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(updatedItem.getId())) {
                items.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    // Count items
    public int size() {
        return items.size();
    }

    // Check if empty
    public boolean isEmpty() {
        return items.isEmpty();
    }
}
