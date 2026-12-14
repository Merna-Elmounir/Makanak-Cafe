package com.makanak.controller;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

import com.makanak.model.MenuItem;
import com.makanak.service.ProductImageStorage;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * One product card in the Menu Display grid.
 */
public class ProductCardController {

    private static final NumberFormat EGP_FORMAT = NumberFormat.getNumberInstance(new Locale("en", "EG"));

    static {
        EGP_FORMAT.setMinimumFractionDigits(0);
        EGP_FORMAT.setMaximumFractionDigits(2);
    }

    @FXML
    private VBox cardRoot;
    @FXML
    private ImageView productImage;
    @FXML
    private StackPane imagePlaceholder;
    @FXML
    private Label placeholderLetter;
    @FXML
    private Label nameLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private Label availabilityLabel;
    @FXML
    private Button addToOrderButton;
    @FXML
    private Region cardSpacer;

    private MenuItem item;
    private Consumer<MenuItem> onAddToOrder;

    @FXML
    private void initialize() {
        Rectangle clip = new Rectangle();
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        clip.widthProperty().bind(cardRoot.widthProperty());
        clip.setHeight(150);
        productImage.getParent().setClip(clip);
        cardRoot.setMinHeight(420);
        cardRoot.setPrefHeight(420);
        cardRoot.setMaxHeight(420);
        if (cardSpacer != null) {
            VBox.setVgrow(cardSpacer, Priority.ALWAYS);
        }
    }

    public void bind(MenuItem item, Consumer<MenuItem> onAddToOrder) {
        this.item = item;
        this.onAddToOrder = onAddToOrder;

        nameLabel.setText(item.getName());
        descriptionLabel.setText(item.getDescription());
        categoryLabel.setText(item.getCategoryName());
        priceLabel.setText(EGP_FORMAT.format(item.getUnitPrice()) + " EGP");

        Image image = loadImage(item.getImageFileName());
        if (image != null && !image.isError()) {
            productImage.setImage(image);
            productImage.setVisible(true);
            imagePlaceholder.setVisible(false);
        } else {
            productImage.setVisible(false);
            imagePlaceholder.setVisible(true);
            placeholderLetter.setText(item.getName().substring(0, 1));
        }

        if (item.isAvailable()) {
            availabilityLabel.setText("Available");
            availabilityLabel.getStyleClass().setAll("status-pill", "status-available");
            addToOrderButton.setDisable(false);
            addToOrderButton.setText("Add to Order");
            cardRoot.getStyleClass().remove("product-card-unavailable");
        } else {
            availabilityLabel.setText("Unavailable");
            availabilityLabel.getStyleClass().setAll("status-pill", "status-unavailable");
            addToOrderButton.setDisable(true);
            addToOrderButton.setText("Unavailable");
            if (!cardRoot.getStyleClass().contains("product-card-unavailable")) {
                cardRoot.getStyleClass().add("product-card-unavailable");
            }
        }
    }

    @FXML
    private void onAddToOrder() {
        if (item != null && item.isAvailable() && onAddToOrder != null) {
            onAddToOrder.accept(item);
        }
    }

    private Image loadImage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        return ProductImageStorage.load(fileName, 320, 200);
    }
}
