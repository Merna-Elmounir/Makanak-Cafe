package com.makanak.dao;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.makanak.model.MenuItem;
import com.makanak.service.SharedMenuStore;

public class InMemoryMenuItemDAO implements MenuItemDAO {

    private final SharedMenuStore store = SharedMenuStore.getInstance();

    @Override
    public List<MenuItem> findAll() {
        return store.findAllItems();
    }

    @Override
    public List<MenuItem> findByCategoryId(int categoryId) {
        return store.findAllItems().stream()
                .filter(item -> item.getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MenuItem> findById(int id) {
        return store.findItemById(id);
    }

    @Override
    public MenuItem insert(MenuItem item) {
        return store.addItem(item);
    }

    @Override
    public void update(MenuItem item) {
        store.replaceItem(item);
    }

    @Override
    public void updateAvailability(int id, boolean available) {
        store.setItemAvailable(id, available);
    }
}
