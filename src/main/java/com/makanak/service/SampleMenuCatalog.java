package com.makanak.service;

import java.util.List;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;

/**
 * Compatibility wrapper around {@link SharedMenuStore}.
 */
public class SampleMenuCatalog implements MenuCatalog {

    @Override
    public List<Category> findActiveCategories() {
        return SharedMenuStore.getInstance().findActiveCategories();
    }

    @Override
    public List<MenuItem> findAllItems() {
        return SharedMenuStore.getInstance().findAllItems();
    }
}
