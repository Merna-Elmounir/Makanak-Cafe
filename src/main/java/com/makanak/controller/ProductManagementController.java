package com.makanak.controller;

import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;
import com.makanak.service.MenuItemService;
import com.makanak.service.ProductImageStorage;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class ProductManagementController {

    private static final NumberFormat EGP = NumberFormat.getNumberInstance(new Locale("en", "EG"));

    private final MenuItemService productService = new MenuItemService();

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<Category> categoryFilter;
    @FXML
    private TableView<MenuItem> productTable;
    @FXML
    private TableColumn<MenuItem, MenuItem> imageColumn;
    @FXML
    private TableColumn<MenuItem, String> nameColumn;
    @FXML
    private TableColumn<MenuItem, String> descriptionColumn;
    @FXML
    private TableColumn<MenuItem, String> categoryColumn;
    @FXML
    private TableColumn<MenuItem, String> priceColumn;
    @FXML
    private TableColumn<MenuItem, String> statusColumn;
    @FXML
    private TableColumn<MenuItem, MenuItem> actionsColumn;
    @FXML
    private VBox formPane;
    @FXML
    private Label formTitleLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<Category> categoryField;
    @FXML
    private TextField priceField;
    @FXML
    private CheckBox availableBox;
    @FXML
    private Label imageNameLabel;
    @FXML
    private Label formErrorLabel;

    private Integer editingId;
    private String selectedImageName;

    @FXML
    private void initialize() {
        Category all = new Category(0, "All categories", "", true);
        categoryFilter.setItems(FXCollections.observableArrayList());
        categoryFilter.getItems().add(all);
        categoryFilter.getItems().addAll(productService.findAssignableCategories());
        categoryFilter.getSelectionModel().selectFirst();

        imageColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        imageColumn.setCellFactory(column -> new TableCell<>() {
            private final ImageView view = new ImageView();

            {
                view.setFitWidth(52);
                view.setFitHeight(40);
                view.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(MenuItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Image image = ProductImageStorage.load(item.getImageFileName(), 52, 40);
                view.setImage(image);
                setGraphic(view);
            }
        });
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        descriptionColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getDescription()));
        categoryColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCategoryName()));
        priceColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(EGP.format(data.getValue().getUnitPrice()) + " EGP"));
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().isAvailable() ? "Available" : "Unavailable"));
        actionsColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button statusButton = new Button();
            private final HBox box = new HBox(8, editButton, statusButton);

            {
                editButton.getStyleClass().add("ghost-button");
                statusButton.getStyleClass().add("ghost-button");
                editButton.setOnAction(event -> openEdit(getTableView().getItems().get(getIndex())));
                statusButton.setOnAction(event -> toggleAvailability(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(MenuItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                statusButton.setText(item.isAvailable() ? "Deactivate" : "Activate");
                setGraphic(box);
            }
        });

        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshTable());
        categoryFilter.valueProperty().addListener((obs, oldValue, newValue) -> refreshTable());
        hideForm();
        refreshTable();
    }

    @FXML
    private void onAddProduct() {
        editingId = null;
        selectedImageName = "";
        formTitleLabel.setText("Add Product");
        nameField.clear();
        descriptionField.clear();
        priceField.clear();
        availableBox.setSelected(true);
        imageNameLabel.setText("No image selected");
        formErrorLabel.setText("");
        reloadCategoryChoices();
        formPane.setVisible(true);
        formPane.setManaged(true);
    }

    @FXML
    private void onChooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose product image");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(formPane.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            selectedImageName = ProductImageStorage.save(file);
            imageNameLabel.setText(file.getName());
            formErrorLabel.setText("");
        } catch (RuntimeException exception) {
            formErrorLabel.setText(exception.getMessage());
        }
    }

    @FXML
    private void onCancelForm() {
        hideForm();
    }

    @FXML
    private void onSaveProduct() {
        try {
            Category category = categoryField.getValue();
            if (editingId == null) {
                productService.add(
                        nameField.getText(),
                        descriptionField.getText(),
                        category,
                        priceField.getText(),
                        availableBox.isSelected(),
                        selectedImageName);
                showInfo("Product saved", "The product now appears on the Waiter and Cashier menus after you open those pages.");
            } else {
                productService.update(
                        editingId,
                        nameField.getText(),
                        descriptionField.getText(),
                        category,
                        priceField.getText(),
                        availableBox.isSelected(),
                        selectedImageName);
                showInfo("Product updated", "Price and availability changes are used the next time the staff menu loads.");
            }
            hideForm();
            refreshTable();
        } catch (IllegalArgumentException exception) {
            formErrorLabel.setText(exception.getMessage());
        }
    }

    private void openEdit(MenuItem item) {
        editingId = item.getId();
        selectedImageName = item.getImageFileName();
        formTitleLabel.setText("Edit Product");
        nameField.setText(item.getName());
        descriptionField.setText(item.getDescription());
        priceField.setText(item.getUnitPrice().toPlainString());
        availableBox.setSelected(item.isAvailable());
        imageNameLabel.setText(item.getImageFileName() == null || item.getImageFileName().isBlank() ? "No image selected" : item.getImageFileName());
        formErrorLabel.setText("");
        reloadCategoryChoices();
        for (Category category : categoryField.getItems()) {
            if (category.getId() == item.getCategoryId()) {
                categoryField.getSelectionModel().select(category);
                break;
            }
        }
        formPane.setVisible(true);
        formPane.setManaged(true);
    }

    private void toggleAvailability(MenuItem item) {
        productService.setAvailable(item.getId(), !item.isAvailable());
        refreshTable();
    }

    private void reloadCategoryChoices() {
        categoryField.setItems(FXCollections.observableArrayList(productService.findAssignableCategories()));
        if (!categoryField.getItems().isEmpty()) {
            categoryField.getSelectionModel().selectFirst();
        }
    }

    private void refreshTable() {
        Category selected = categoryFilter.getValue();
        Integer categoryId = selected == null ? 0 : selected.getId();
        productTable.setItems(FXCollections.observableArrayList(productService.filter(searchField.getText(), categoryId)));
        productTable.refresh();
    }

    private void hideForm() {
        formPane.setVisible(false);
        formPane.setManaged(false);
        editingId = null;
        formErrorLabel.setText("");
    }

    private void showInfo(String header, String body) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, body, ButtonType.OK);
        alert.setHeaderText(header);
        alert.setTitle("Product Management");
        alert.showAndWait();
    }
}
