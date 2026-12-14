package com.makanak.navigation;

import java.io.IOException;

import com.makanak.controller.MenuController;
import com.makanak.model.StaffContext;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * Loads the shared Waiter/Cashier Menu Display.
 *
 * The login and dashboard teammate should use this class instead of creating
 * another menu FXML or opening a second Stage.
 *
 * Standalone (until the shared shell exists):
 * {@code MenuViewFactory.loadStandalone(staffContext)}
 *
 * Inside the future dashboard content area:
 * {@code contentPane.getChildren().setAll(MenuViewFactory.loadEmbedded(staffContext).getRoot());}
 */
public final class MenuViewFactory {

    private static final String MENU_FXML = "/com/makanak/view/menu.fxml";

    private MenuViewFactory() {
        // Factory class.
    }

    /**
     * Full page, including the menu's own header. Use this while the shared
     * application shell is not ready.
     */
    public static MenuView loadStandalone(StaffContext staff) {
        return load(staff, false);
    }

    /**
     * Menu content only. Hides the local header so the shared shell can show
     * navigation, employee name, role, and logout.
     */
    public static MenuView loadEmbedded(StaffContext staff) {
        return load(staff, true);
    }

    private static MenuView load(StaffContext staff, boolean embedded) {
        try {
            FXMLLoader loader = new FXMLLoader(MenuViewFactory.class.getResource(MENU_FXML));
            Parent root = loader.load();
            MenuController controller = loader.getController();
            controller.configureSession(staff);
            controller.setEmbeddedInShell(embedded);
            return new MenuView(root, controller);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load the Menu Display from menu.fxml", exception);
        }
    }
}
