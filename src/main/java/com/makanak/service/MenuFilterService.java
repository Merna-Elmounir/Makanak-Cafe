package com.makanak.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.makanak.model.MenuItem;

/**
 * Filters the in-memory product list for search, category, and availability.
 * This stays independent of JavaFX so it can be reused with database results.
 */
public class MenuFilterService {

    public static final int ALL_CATEGORIES_ID = 0;

    public enum AvailabilityFilter {
        ALL,
        AVAILABLE,
        UNAVAILABLE
    }

    public List<MenuItem> filter(
            List<MenuItem> items,
            int categoryId,
            String searchText,
            AvailabilityFilter availability) {
        return items.stream()
                .filter(item -> matches(item, categoryId, searchText, availability))
                .collect(Collectors.toList());
    }

    public boolean matches(
            MenuItem item,
            int categoryId,
            String searchText,
            AvailabilityFilter availability) {
        String query = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
        boolean categoryOk = categoryId == ALL_CATEGORIES_ID || item.getCategoryId() == categoryId;
        boolean searchOk = query.isEmpty() || item.getName().toLowerCase(Locale.ROOT).contains(query);
        return categoryOk && searchOk && matchesAvailability(item, availability);
    }

    private boolean matchesAvailability(MenuItem item, AvailabilityFilter availability) {
        if (availability == null || availability == AvailabilityFilter.ALL) {
            return true;
        }
        if (availability == AvailabilityFilter.AVAILABLE) {
            return item.isAvailable();
        }
        return !item.isAvailable();
    }
}
