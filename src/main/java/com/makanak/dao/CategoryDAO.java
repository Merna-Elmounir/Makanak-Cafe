package com.makanak.dao;

import java.util.List;
import java.util.Optional;

import com.makanak.model.Category;

/**
 * Category persistence. The in-memory implementation is used until the
 * shared MySQL column names are confirmed.
 */
public interface CategoryDAO {

    List<Category> findAll();

    List<Category> findActive();

    Optional<Category> findById(int id);

    Category insert(Category category);

    void update(Category category);

    void updateActive(int id, boolean active);
}
