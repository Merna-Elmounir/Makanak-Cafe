package com.makanak.navigation;

import java.math.BigDecimal;

import javafx.scene.control.Alert;

/**
 * Temporary stand-in for the Order module.
 *
 * The order teammate should replace this with their real listener, for example:
 * {@code menuController.setProductSelectionListener(orderController::addMenuItem);}
 */
public class TemporaryOrderBridge implements ProductSelectionListener {

    @Override
    public void onProductSelected(int itemId, String itemName, BigDecimal unitPrice) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order module");
        alert.setHeaderText(itemName + " sent to the order module");
        alert.setContentText(
                "Item ID: " + itemId + "\n"
                        + "Item name: " + itemName + "\n"
                        + "Unit price: " + unitPrice + " EGP\n\n"
                        + "This is a temporary bridge. The order developer should implement "
                        + "ProductSelectionListener and must not build a second cart here.");
        alert.showAndWait();
    }
}
