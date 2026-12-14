package com.makanak.dao;

import java.util.List;
import java.util.Optional;

import com.makanak.model.Category;
import com.makanak.service.SharedMenuStore;

public class InMemoryCategoryDAO implements CategoryDAO {

    private final SharedMenuStore store = SharedMenuStore.getInstance();

    @Override
    public List<Category> findAll() {
        return store.findAllCategories();
    }

    @Override
    public List<Category> findActive() {
        return store.findActiveCategories();
    }

    @Override
    public Optional<Category> findById(int id) {
        return store.findCategoryById(id);
    }

    @Override
    public Category insert(Category category) {
        return store.addCategory(category.getName(), category.getDescription());
    }

    @Override
    public void update(Category category) {
        store.updateCategory(category.getId(), category.getName(), category.getDescription());
    }

    @Override
    public void updateActive(int id, boolean active) {
        store.setCategoryActive(id, active);
    }
}
