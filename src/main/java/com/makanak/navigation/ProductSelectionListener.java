package com.makanak.navigation;

import java.math.BigDecimal;

/**
 * Integration point for the order module.
 *
 * The Menu Display reports the selected product. It does not create a cart,
 * calculate totals, or submit an order.
 */
@FunctionalInterface
public interface ProductSelectionListener {

    void onProductSelected(int itemId, String itemName, BigDecimal unitPrice);
}
