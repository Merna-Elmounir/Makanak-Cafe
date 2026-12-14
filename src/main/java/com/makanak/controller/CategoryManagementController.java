package com.makanak.controller;

import com.makanak.model.Category;
import com.makanak.service.CategoryService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CategoryManagementController {

    private final CategoryService categoryService = new CategoryService();

    @FXML
    private TextField searchField;
    @FXML
    private TableView<Category> categoryTable;
    @FXML
    private TableColumn<Category, String> nameColumn;
    @FXML
    private TableColumn<Category, String> descriptionColumn;
    @FXML
    private TableColumn<Category, String> statusColumn;
    @FXML
    private TableColumn<Category, Number> productCountColumn;
    @FXML
    private TableColumn<Category, Category> actionsColumn;
    @FXML
    private VBox formPane;
    @FXML
    private Label formTitleLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Label formErrorLabel;

    private Integer editingId;

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        descriptionColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getDescription()));
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().isActive() ? "Active" : "Inactive"));
        productCountColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(categoryService.productCount(data.getValue())));
        actionsColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button statusButton = new Button();
            private final HBox box = new HBox(8, editButton, statusButton);

            {
                editButton.getStyleClass().add("ghost-button");
                statusButton.getStyleClass().add("ghost-button");
                editButton.setOnAction(event -> openEdit(getTableView().getItems().get(getIndex())));
                statusButton.setOnAction(event -> toggleStatus(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);
                if (empty || category == null) {
                    setGraphic(null);
                    return;
                }
                statusButton.setText(category.isActive() ? "Deactivate" : "Activate");
                setGraphic(box);
            }
        });

        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshTable());
        hideForm();
        refreshTable();
    }

    @FXML
    private void onAddCategory() {
        editingId = null;
        formTitleLabel.setText("Add Category");
        nameField.clear();
        descriptionField.clear();
        formErrorLabel.setText("");
        formPane.setVisible(true);
        formPane.setManaged(true);
    }

    @FXML
    private void onCancelForm() {
        hideForm();
    }

    @FXML
    private void onSaveCategory() {
        try {
            if (editingId == null) {
                categoryService.add(nameField.getText(), descriptionField.getText());
                showInfo("Category saved", "The new category is available for products and the staff menu.");
            } else {
                categoryService.update(editingId, nameField.getText(), descriptionField.getText());
                showInfo("Category updated", "The category details were saved.");
            }
            hideForm();
            refreshTable();
        } catch (IllegalArgumentException exception) {
            formErrorLabel.setText(exception.getMessage());
        }
    }

    private void openEdit(Category category) {
        editingId = category.getId();
        formTitleLabel.setText("Edit Category");
        nameField.setText(category.getName());
        descriptionField.setText(category.getDescription());
        formErrorLabel.setText("");
        formPane.setVisible(true);
        formPane.setManaged(true);
    }

    private void toggleStatus(Category category) {
        categoryService.setActive(category.getId(), !category.isActive());
        refreshTable();
    }

    private void refreshTable() {
        categoryTable.setItems(FXCollections.observableArrayList(categoryService.search(searchField.getText())));
        categoryTable.refresh();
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
        alert.setTitle("Category Management");
        alert.showAndWait();
    }
}
