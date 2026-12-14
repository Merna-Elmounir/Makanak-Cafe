package com.makanak.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.makanak.model.Category;

/**
 * Employer category rules. Controllers should call this instead of writing
 * validation or storage code themselves.
 */
public class CategoryService {

    private final SharedMenuStore store = SharedMenuStore.getInstance();

    public List<Category> findAll() {
        return store.findAllCategories();
    }

    public List<Category> search(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return findAll();
        }
        return findAll().stream()
                .filter(category -> category.getName().toLowerCase(Locale.ROOT).contains(needle)
                        || category.getDescription().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }

    public int productCount(Category category) {
        return store.countProducts(category.getId());
    }

    public Category add(String name, String description) {
        validateName(name, null);
        return store.addCategory(name, description);
    }

    public void update(int id, String name, String description) {
        validateName(name, id);
        store.updateCategory(id, name, description);
    }

    public void setActive(int id, boolean active) {
        store.setCategoryActive(id, active);
    }

    private void validateName(String name, Integer excludeId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        if (store.categoryNameExists(name, excludeId)) {
            throw new IllegalArgumentException("A category with this name already exists.");
        }
    }
}
