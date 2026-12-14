package com.makanak.navigation;

import com.makanak.controller.MenuController;

import javafx.scene.Parent;

/**
 * Loaded Menu Display, ready to place in a Scene or in a dashboard content area.
 */
public class MenuView {

    private final Parent root;
    private final MenuController controller;

    public MenuView(Parent root, MenuController controller) {
        this.root = root;
        this.controller = controller;
    }

    public Parent getRoot() {
        return root;
    }

    public MenuController getController() {
        return controller;
    }
}
