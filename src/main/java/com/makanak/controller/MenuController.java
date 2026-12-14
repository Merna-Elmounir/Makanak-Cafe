package com.makanak.controller;

import java.io.IOException;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;
import com.makanak.model.StaffContext;
import com.makanak.navigation.ProductSelectionListener;
import com.makanak.service.MenuCatalog;
import com.makanak.service.MenuFilterService;
import com.makanak.service.MenuFilterService.AvailabilityFilter;
import com.makanak.service.SharedMenuStore;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/**
 * Shared Waiter and Cashier Menu Display.
 *
 * Dashboards should load this screen through
 * {@link com.makanak.navigation.MenuViewFactory} and then call
 * {@link #configureSession(StaffContext)}.
 */
public class MenuController {

    private final MenuCatalog catalog;
    private final MenuFilterService filterService = new MenuFilterService();
    private final ObservableList<MenuItem> catalogItems = FXCollections.observableArrayList();
    private final FilteredList<MenuItem> visibleItems = new FilteredList<>(catalogItems, item -> true);

    private StaffContext session;
    private ProductSelectionListener productSelectionListener;
    private int selectedCategoryId = MenuFilterService.ALL_CATEGORIES_ID;

    @FXML
    private HBox appHeader;
    @FXML
    private ImageView headerLogoView;
    @FXML
    private Label cafeNameLabel;
    @FXML
    private Label employeeNameLabel;
    @FXML
    private Label employeeRoleLabel;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> availabilityFilter;
    @FXML
    private VBox categoryList;
    @FXML
    private TilePane productGrid;
    @FXML
    private ScrollPane productScroll;
    @FXML
    private VBox emptyState;
    @FXML
    private Label resultCountLabel;

    public MenuController() {
        this(SharedMenuStore.getInstance());
    }

    public MenuController(MenuCatalog catalog) {
        this.catalog = catalog;
    }

    @FXML
    private void initialize() {
        cafeNameLabel.setText("Makanak Café");
        if (headerLogoView != null) {
            headerLogoView.setImage(new Image(
                    getClass().getResource("/com/makanak/images/icons/makank-logo.jpg").toExternalForm(),
                    40, 40, true, true));
        }
        if (session == null) {
            session = StaffContext.demonstrationWaiter();
        }
        applySessionToHeader();

        availabilityFilter.getItems().setAll("All items", "Available only", "Unavailable only");
        availabilityFilter.getSelectionModel().selectFirst();
        availabilityFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        visibleItems.addListener((ListChangeListener<MenuItem>) change -> renderVisibleProducts());

        reloadFromCatalog();
    }

    /**
     * Reloads categories and products from the shared catalog. Call this when
     * returning from Employer management so new items appear.
     */
    public void reloadFromCatalog() {
        selectedCategoryId = MenuFilterService.ALL_CATEGORIES_ID;
        buildCategoryButtons();
        catalogItems.setAll(catalog.findAllItems());
        applyFilters();
    }

    /**
     * Sets the logged-in employee shown in the header.
     * Waiter and Cashier dashboards both call this with their own session.
     */
    public void configureSession(StaffContext staff) {
        if (staff == null) {
            return;
        }
        this.session = staff;
        applySessionToHeader();
    }

    /**
     * When true, the local header is hidden so the shared application shell
     * can display navigation, employee identity, and logout.
     */
    public void setEmbeddedInShell(boolean embedded) {
        if (appHeader == null) {
            return;
        }
        appHeader.setVisible(!embedded);
        appHeader.setManaged(!embedded);
    }

    /**
     * Optional hook for the order module. If unset, Add to Order shows a
     * temporary confirmation only.
     */
    public void setProductSelectionListener(ProductSelectionListener listener) {
        this.productSelectionListener = listener;
    }

    @FXML
    private void onLogoutPlaceholder() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Login is handled by another module");
        alert.setContentText("This button is a placeholder so the menu can sit inside the shared application later.");
        styleDialog(alert);
        alert.showAndWait();
    }

    private void applySessionToHeader() {
        if (employeeNameLabel == null || session == null) {
            return;
        }
        employeeNameLabel.setText(session.getEmployeeName());
        employeeRoleLabel.setText(session.getRole());
    }

    private void buildCategoryButtons() {
        categoryList.getChildren().clear();
        categoryList.getChildren().add(createCategoryButton("All Products", MenuFilterService.ALL_CATEGORIES_ID, true));

        for (Category category : catalog.findActiveCategories()) {
            categoryList.getChildren().add(createCategoryButton(category.getName(), category.getId(), false));
        }
    }

    private Button createCategoryButton(String label, int categoryId, boolean selected) {
        Button button = new Button(label);
        button.getStyleClass().add("category-chip");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        if (selected) {
            button.getStyleClass().add("category-chip-active");
        }
        button.setFocusTraversable(false);
        button.setOnAction(event -> selectCategory(button, categoryId));
        return button;
    }

    private void selectCategory(Button selectedButton, int categoryId) {
        for (Node node : categoryList.getChildren()) {
            node.getStyleClass().remove("category-chip-active");
        }
        if (!selectedButton.getStyleClass().contains("category-chip-active")) {
            selectedButton.getStyleClass().add("category-chip-active");
        }
        selectedCategoryId = categoryId;
        applyFilters();
    }

    private void applyFilters() {
        if (searchField == null) {
            return;
        }
        AvailabilityFilter availability = currentAvailabilityFilter();
        String searchText = searchField.getText();
        int categoryId = selectedCategoryId;
        visibleItems.setPredicate(item -> filterService.matches(item, categoryId, searchText, availability));
        renderVisibleProducts();
    }

    private void renderVisibleProducts() {
        productGrid.getChildren().clear();
        boolean empty = visibleItems.isEmpty();
        emptyState.setVisible(empty);
        emptyState.setManaged(empty);
        productGrid.setVisible(!empty);
        productGrid.setManaged(!empty);

        resultCountLabel.setText(empty
                ? "No products match these filters"
                : visibleItems.size() + (visibleItems.size() == 1 ? " product" : " products"));

        for (MenuItem item : visibleItems) {
            productGrid.getChildren().add(loadProductCard(item));
        }
    }

    private Node loadProductCard(MenuItem item) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/makanak/view/product-card.fxml"));
            Node card = loader.load();
            ProductCardController controller = loader.getController();
            controller.bind(item, this::onProductChosen);
            return card;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load product-card.fxml", exception);
        }
    }

    /**
     * Passes item ID, name, and unit price to the order module when connected.
     * No cart is created here.
     */
    private void onProductChosen(MenuItem item) {
        if (!item.isAvailable()) {
            return;
        }
        if (productSelectionListener != null) {
            productSelectionListener.onProductSelected(item.getId(), item.getName(), item.getUnitPrice());
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "", ButtonType.OK);
        alert.setTitle("Add to Order");
        alert.setHeaderText(item.getName() + " selected");
        alert.setContentText(
                "Item ID: " + item.getId() + "\n"
                        + "Item name: " + item.getName() + "\n"
                        + "Unit price: " + item.getUnitPrice() + " EGP\n\n"
                        + "This confirmation is temporary. The order module will receive these details next.");
        styleDialog(alert);
        alert.showAndWait();
    }

    private AvailabilityFilter currentAvailabilityFilter() {
        String selected = availabilityFilter.getValue();
        if ("Available only".equals(selected)) {
            return AvailabilityFilter.AVAILABLE;
        }
        if ("Unavailable only".equals(selected)) {
            return AvailabilityFilter.UNAVAILABLE;
        }
        return AvailabilityFilter.ALL;
    }

    private void styleDialog(Alert alert) {
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/makanak/css/main.css").toExternalForm());
        alert.getDialogPane().getStyleClass().add("mcms-dialog");
    }
}
