package com.makanak.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;

/**
 * Employer product rules. Deactivating a product keeps it in the catalog;
 * it is only hidden from new orders on the staff menu.
 */
public class MenuItemService {

    private final SharedMenuStore store = SharedMenuStore.getInstance();

    public List<MenuItem> findAll() {
        return store.findAllItems();
    }

    public List<Category> findAssignableCategories() {
        return store.findAllCategories();
    }

    public List<MenuItem> filter(String search, Integer categoryId) {
        String needle = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(item -> needle.isEmpty() || item.getName().toLowerCase(Locale.ROOT).contains(needle))
                .filter(item -> categoryId == null || categoryId == 0 || item.getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    public MenuItem add(String name, String description, Category category, String priceText, boolean available, String imageFileName) {
        MenuItem item = buildItem(0, name, description, category, priceText, available, imageFileName);
        return store.addItem(item);
    }

    public void update(int id, String name, String description, Category category, String priceText, boolean available, String imageFileName) {
        MenuItem item = buildItem(id, name, description, category, priceText, available, imageFileName);
        store.replaceItem(item);
    }

    public void setAvailable(int id, boolean available) {
        store.setItemAvailable(id, available);
    }

    private MenuItem buildItem(
            int id,
            String name,
            String description,
            Category category,
            String priceText,
            boolean available,
            String imageFileName) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Please select a category.");
        }
        BigDecimal price;
        try {
            price = new BigDecimal(priceText == null ? "" : priceText.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Price must be a valid number in EGP.");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        String image = imageFileName == null || imageFileName.isBlank() ? "" : imageFileName;
        return new MenuItem(
                id,
                name.trim(),
                description == null ? "" : description.trim(),
                category.getId(),
                category.getName(),
                price,
                available,
                image);
    }
}
