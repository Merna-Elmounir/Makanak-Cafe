package com.makanak.cafe;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class UiComponents {

    private final ThemeManager theme;

    public UiComponents(ThemeManager theme) {
        this.theme = theme;
    }

    public Label sectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("section-title");
        lbl.setStyle("-fx-text-fill: " + theme.textPrimary() + ";");
        return lbl;
    }

    public Label mutedText(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("muted-text");
        lbl.setStyle("-fx-text-fill: " + theme.textMuted() + ";");
        return lbl;
    }

    public Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("primary-btn");
        btn.setStyle(
                "-fx-background-color: " + (theme.isDarkMode() ? ThemeManager.BRAND_ACCENT : ThemeManager.BRAND_PRIMARY) + ";" +
                        "-fx-text-fill: #FFFFFF;"
        );
        return btn;
    }

    public VBox cardContainer(double spacing) {
        VBox box = new VBox(spacing);
        box.setPadding(new Insets(16));
        box.getStyleClass().add("surface-card");
        box.setStyle(
                "-fx-background-color: " + theme.cardBackground() + ";" +
                        "-fx-border-color: " + theme.borderColor() + ";"
        );
        return box;
    }
}