package com.makanak.cashier;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.math.BigDecimal;
import java.util.List;

public class CashierView {

    private final String cashierName;

    private final ObservableList<OrderRow> orders =
            FXCollections.observableArrayList();

    private TableView<OrderRow> ordersTable;
    private BorderPane root;

    public CashierView(String cashierName) {
        this.cashierName = cashierName;
    }

    // Main entry point for embedding this view inside MainView
    public Parent buildView() {

        root = new BorderPane();
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #F7F5F0;");

        root.setTop(buildHeader());
        root.setCenter(buildPendingOrdersPage());

        return root;
    }

    // =========================
    // Header
    // =========================

    private VBox buildHeader() {

        Label title = new Label("Cashier Dashboard");
        title.setFont(Font.font("Arial", 25));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #3B2418;");

        Label subtitle = new Label(
                "Welcome, " + cashierName + " | Manage payments and receipts"
        );

        subtitle.setStyle("-fx-text-fill: #777777; -fx-font-size: 13px;");

        VBox header = new VBox(7, title, subtitle);
        header.setPadding(new Insets(0, 0, 25, 0));

        return header;
    }

    // =========================
    // Pending Orders
    // =========================

    private VBox buildPendingOrdersPage() {

        Label sectionTitle = new Label("Pending Bills");
        sectionTitle.setFont(Font.font("Arial", 19));
        sectionTitle.setStyle("-fx-font-weight: bold;");

        Label countLabel = new Label();
        countLabel.textProperty().bind(
                javafx.beans.binding.Bindings.createStringBinding(
                        () -> "Pending orders: " + orders.size(),
                        orders
                )
        );

        ordersTable = new TableView<>();
        ordersTable.setItems(orders);
        ordersTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        ordersTable.setPlaceholder(
                new Label("No pending orders available.")
        );

        TableColumn<OrderRow, String> idColumn =
                new TableColumn<>("Order #");
        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().orderId()
                )
        );

        TableColumn<OrderRow, String> tableColumn =
                new TableColumn<>("Table / Type");
        tableColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().tableName()
                )
        );

        TableColumn<OrderRow, String> dateColumn =
                new TableColumn<>("Order Date");
        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().date()
                )
        );

        TableColumn<OrderRow, String> totalColumn =
                new TableColumn<>("Total");
        totalColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().total().toPlainString() + " EGP"
                )
        );

        ordersTable.getColumns().addAll(
                idColumn,
                tableColumn,
                dateColumn,
                totalColumn
        );

        Button checkoutButton = new Button("Checkout");
        checkoutButton.setStyle(
                "-fx-background-color: #3B2418;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 25;"
        );

        checkoutButton.setOnAction(event -> openCheckout());

        VBox content = new VBox(
                15,
                sectionTitle,
                countLabel,
                ordersTable,
                checkoutButton
        );

        VBox.setVgrow(ordersTable, Priority.ALWAYS);

        return content;
    }

    // =========================
    // Checkout
    // =========================

    private void openCheckout() {

        OrderRow selected = ordersTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Select an Order",
                    "Please select an order before checkout."
            );
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Checkout");
        dialog.setHeaderText("Order #" + selected.orderId());

        Label totalLabel = new Label(
                "Total: " + selected.total() + " EGP"
        );

        ComboBox<String> paymentMethod = new ComboBox<>();
        paymentMethod.getItems().addAll(
                "Cash",
                "Card",
                "Mobile Wallet"
        );
        paymentMethod.setValue("Cash");

        TextField receivedField = new TextField();
        receivedField.setPromptText("Amount received");

        VBox content = new VBox(
                12,
                totalLabel,
                new Label("Payment Method"),
                paymentMethod,
                new Label("Amount Received"),
                receivedField
        );

        content.setPadding(new Insets(15));

        dialog.getDialogPane().setContent(content);

        ButtonType confirmButton = new ButtonType(
                "Confirm Payment",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                confirmButton,
                ButtonType.CANCEL
        );

        dialog.setResultConverter(button -> button);

        dialog.showAndWait().ifPresent(result -> {

            if (result != confirmButton) {
                return;
            }

            try {

                BigDecimal received = new BigDecimal(
                        receivedField.getText().trim()
                );

                if (received.compareTo(BigDecimal.ZERO) < 0) {
                    throw new NumberFormatException();
                }

                if (received.compareTo(selected.total()) < 0) {
                    showAlert(
                            Alert.AlertType.ERROR,
                            "Insufficient Amount",
                            "Received amount is less than the order total."
                    );
                    return;
                }

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Checkout Interface",
                        "Payment validation succeeded.\n\n" +
                                "Order: " + selected.orderId() + "\n" +
                                "Method: " + paymentMethod.getValue() + "\n" +
                                "Change: " +
                                received.subtract(selected.total()) + " EGP\n\n" +
                                "Payment is not saved yet. " +
                                "Database integration is pending."
                );

            } catch (NumberFormatException exception) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Invalid Amount",
                        "Please enter a valid payment amount."
                );
            }
        });
    }

    // =========================
    // Data Interface
    // =========================

    public void setPendingOrders(List<OrderRow> pendingOrders) {
        orders.setAll(pendingOrders);
    }

    public record OrderRow(
            String orderId,
            String tableName,
            String date,
            BigDecimal total
    ) {}

    // =========================
    // Helpers
    // =========================

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}