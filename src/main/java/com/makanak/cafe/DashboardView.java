package com.makanak.cafe;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DashboardView {

    private final ThemeManager theme;

    public DashboardView(ThemeManager theme) {
        this.theme = theme;
    }

    public Node buildView() {
        VBox container = new VBox(22);
        container.setPadding(new Insets(24, 28, 24, 28));
        container.setStyle("-fx-background-color: " + theme.appBackground() + ";");

        Label heading = new Label("Welcome to Makanak Café");
        heading.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + theme.textPrimary() + ";"
        );

        Label subtitle = new Label("Here's what's happening at Makanak Café today.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: " + theme.textMuted() + ";");

        VBox headerBox = new VBox(4, heading, subtitle);

        HBox topRow = new HBox(16);
        VBox salesCard = createKpiCard("Today's Sales", "--", "Awaiting database connection");
        VBox ordersCard = createKpiCard("Total Orders", "--", "Awaiting database connection");
        VBox paidCard = createKpiCard("Paid Orders", "--", "Awaiting database connection");
        VBox empCard = createKpiCard("Active Employees", "--", "Awaiting database connection");

        HBox.setHgrow(salesCard, Priority.ALWAYS);
        HBox.setHgrow(ordersCard, Priority.ALWAYS);
        HBox.setHgrow(paidCard, Priority.ALWAYS);
        HBox.setHgrow(empCard, Priority.ALWAYS);
        topRow.getChildren().addAll(salesCard, ordersCard, paidCard, empCard);

        HBox bottomRow = new HBox(16);
        VBox recentOrdersCard = createSectionCard(
                "Recent Orders",
                "Recent orders will appear here."
        );
        VBox quickOverviewCard = createSectionCard(
                "Quick Overview",
                "Your café activity summary will appear here."
        );

        HBox.setHgrow(recentOrdersCard, Priority.ALWAYS);
        recentOrdersCard.setMaxWidth(Double.MAX_VALUE);

        quickOverviewCard.setPrefWidth(360);
        quickOverviewCard.setMinWidth(280);

        bottomRow.getChildren().addAll(recentOrdersCard, quickOverviewCard);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);

        container.getChildren().addAll(headerBox, topRow, bottomRow);
        return container;
    }

    private VBox createKpiCard(String title, String value, String subtitle) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setMinHeight(125);
        card.setStyle(
                "-fx-background-color: " + theme.cardBackground() + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + theme.borderColor() + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;"
        );

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + theme.textPrimary() + ";"
        );

        Label valueLbl = new Label(value);
        valueLbl.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + theme.textPrimary() + ";"
        );

        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + theme.textMuted() + ";");

        card.getChildren().addAll(titleLbl, valueLbl, subLbl);
        return card;
    }

    private VBox createSectionCard(String title, String placeholderText) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setMinHeight(190);
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(
                "-fx-background-color: " + theme.cardBackground() + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + theme.borderColor() + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;"
        );

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + theme.textPrimary() + ";"
        );

        Label descLbl = new Label(placeholderText);
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + theme.textMuted() + ";");

        card.getChildren().addAll(titleLbl, descLbl);
        return card;
    }
}