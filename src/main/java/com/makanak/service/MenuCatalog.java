package com.makanak.service;

import java.util.List;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;

/**
 * Reads categories and products for the Menu Display.
 *
 * {@link SampleMenuCatalog} is a temporary implementation.
 * A JDBC implementation can replace it once the shared database is ready.
 */
public interface MenuCatalog {

    List<Category> findActiveCategories();

    List<MenuItem> findAllItems();
}
