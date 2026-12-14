package com.makanak.dao;

import java.util.List;
import java.util.Optional;

import com.makanak.model.MenuItem;

/**
 * Product persistence. The in-memory implementation is used until the
 * shared MySQL column names are confirmed.
 */
public interface MenuItemDAO {

    List<MenuItem> findAll();

    List<MenuItem> findByCategoryId(int categoryId);

    Optional<MenuItem> findById(int id);

    MenuItem insert(MenuItem item);

    void update(MenuItem item);

    void updateAvailability(int id, boolean available);
}
