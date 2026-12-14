package com.makanak.controller;

import java.io.IOException;

import com.makanak.model.StaffContext;
import com.makanak.navigation.MenuView;
import com.makanak.navigation.MenuViewFactory;
import com.makanak.navigation.TemporaryOrderBridge;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * Preview shell for Person 4 pages only.
 *
 * Person 1 owns the real website layout and role-based navigation.
 * Person 3 decides Waiter vs Employer after login.
 * This sidebar exists so Person 4 can open and test their three pages.
 */
public class WorkbenchController {

    @FXML
    private ImageView logoView;
    @FXML
    private Label headerTitleLabel;
    @FXML
    private Label headerUserLabel;
    @FXML
    private StackPane contentHost;
    @FXML
    private Button menuButton;
    @FXML
    private Button categoryButton;
    @FXML
    private Button productButton;

    private Button activeNav;

    @FXML
    private void initialize() {
        Image logo = new Image(getClass().getResource("/com/makanak/images/icons/makank-logo.jpg").toExternalForm(), 72, 72, true, true);
        logoView.setImage(logo);
        showMenuDisplay();
    }

    @FXML
    private void showMenuDisplay() {
        StaffContext staff = StaffContext.demonstrationWaiter();
        MenuView view = MenuViewFactory.loadEmbedded(staff);
        view.getController().setProductSelectionListener(new TemporaryOrderBridge());
        view.getController().reloadFromCatalog();
        show(view.getRoot(), menuButton, "Menu Display", staff);
    }

    @FXML
    private void showCategoryManagement() {
        StaffContext staff = new StaffContext("Laila Mansour", "Employer");
        show(load("/com/makanak/view/category-management.fxml"), categoryButton, "Category Management", staff);
    }

    @FXML
    private void showProductManagement() {
        StaffContext staff = new StaffContext("Laila Mansour", "Employer");
        show(load("/com/makanak/view/product-management.fxml"), productButton, "Product Management", staff);
    }

    private void show(Node page, Button nav, String title, StaffContext staff) {
        contentHost.getChildren().setAll(page);
        headerTitleLabel.setText(title);
        headerUserLabel.setText(staff.getEmployeeName() + " · " + staff.getRole());
        if (activeNav != null) {
            activeNav.getStyleClass().remove("nav-button-active");
        }
        if (!nav.getStyleClass().contains("nav-button-active")) {
            nav.getStyleClass().add("nav-button-active");
        }
        activeNav = nav;
    }

    private Node load(String fxml) {
        try {
            return FXMLLoader.load(getClass().getResource(fxml));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load " + fxml, exception);
        }
    }
}
