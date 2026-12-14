package com.makanak.person8;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.chart.*;
import javafx.geometry.*;
import javafx.scene.text.Font;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleStringProperty;

import java.sql.Connection;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.time.YearMonth;

import com.makanak.person8.service.SalesReportService;
import com.makanak.person8.database.DatabaseConnection;
import com.makanak.person8.model.Offer;
import com.makanak.person8.model.Order;
import com.makanak.person8.model.Payment;
import com.makanak.person8.service.OfferService;
import com.makanak.person8.service.OrderService;
import com.makanak.person8.service.PaymentService;

import com.makanak.person3.LoginView;
import com.makanak.person3.Employee;
import com.makanak.person3.UserSession;
import com.makanak.person3.RoleManager;

public class Main extends Application {

    private BorderPane root;
    private Stage primaryStage;
    private Employee currentEmployee;

    private final String brown = "#713F20";
    private final String dark = "#382719";
    private final String cream = "#F7F0E9";
    private final String white = "#FFFFFF";

    // START APPLICATION
    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        Connection connection = DatabaseConnection.getConnection();

        if (connection != null) {
            System.out.println("Connection test passed!");

            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Database connection failed!");
        }

        stage.setTitle("Makanak Café Management System");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);

        showLoginScreen();

        stage.show();
    }

    // LOGIN SCREEN
    private void showLoginScreen() {

        LoginView loginView = new LoginView(this::handleLoginSuccess);

        Scene scene = new Scene(loginView, 950, 600);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Makanak Café - Login");
    }

    // HANDLE SUCCESSFUL LOGIN
    private void handleLoginSuccess(Employee employee) {

        currentEmployee = employee;

        if (!RoleManager.EMPLOYER.equalsIgnoreCase(employee.getRole())) {

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Dashboard Not Available",
                    "Your account is authenticated successfully, but the " +
                            employee.getRole() +
                            " dashboard is not available yet."
            );

            UserSession.logout();
            currentEmployee = null;

            showLoginScreen();
            return;
        }

        showEmployerDashboard();
    }

    // EMPLOYER DASHBOARD
    private void showEmployerDashboard() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: " + cream + ";");

        root.setLeft(createSidebar());
        root.setTop(createHeader());
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1350, 850);

        var stylesheet = getClass().getResource(
                "/styles/design-system.css"
        );

        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        primaryStage.setTitle("Makanak Café Management System");
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
    }

    // SIDEBAR
    private VBox createSidebar() {

        VBox sidebar = new VBox(25);
        sidebar.setPadding(new Insets(30, 15, 25, 15));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: #EBD6C7;");

        Label logo = new Label("☕\nMakanak\nC A F E");
        logo.setFont(Font.font("Arial", 25));
        logo.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );
        logo.setMaxWidth(Double.MAX_VALUE);
        logo.setAlignment(Pos.CENTER);

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        sidebar.getChildren().add(logo);

        sidebar.getChildren().addAll(
                navButton("⌂", "Home", true),
                navButton("◇", "Offers & Discounts", false),
                navButton("▤", "Order History", false),
                navButton("▣", "Payment History", false),
                navButton("▥", "Sales Reports", false)
        );

        sidebar.getChildren().add(space);
        sidebar.getChildren().add(navButton("⇥", "Logout", false));

        return sidebar;
    }

    private Button navButton(String icon, String name, boolean active) {

        Button button = new Button(icon + "     " + name);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(15));

        String background = active ? brown : "transparent";
        String color = active ? white : dark;

        button.setStyle(
                "-fx-background-color: " + background + ";" +
                        "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );

        button.setOnAction(e -> {

            if (name.equals("Logout")) {

                UserSession.logout();
                currentEmployee = null;

                showLoginScreen();
                return;
            }

            if (name.equals("Home")) {
                root.setCenter(createDashboard());
            } else {
                showPage(name);
            }
        });

        return button;
    }

    // HEADER
    private HBox createHeader() {

        HBox header = new HBox(25);
        header.setPadding(new Insets(25, 30, 20, 30));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: " + cream + ";");

        VBox welcome = new VBox(5);

        String employeeName = currentEmployee != null
                ? currentEmployee.getFullName()
                : "User";

        Label title = new Label("Welcome, " + employeeName + "!");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label("Choose The Category");
        subtitle.setStyle("-fx-text-fill: #777777;");

        welcome.getChildren().addAll(title, subtitle);

        TextField search = new TextField();
        search.setPromptText("⌕  Search something...");
        search.setPrefWidth(300);
        search.setPrefHeight(45);
        search.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String username = currentEmployee != null
                ? currentEmployee.getUsername()
                : "User";

        String role = currentEmployee != null
                ? currentEmployee.getRole()
                : "Employee";

        Label profile = new Label(
                "👤    " + username + "\n         " + role
        );

        profile.setFont(Font.font("Arial", 16));
        profile.setStyle("-fx-text-fill: " + brown + ";");

        Label notification = new Label("♧");
        notification.setFont(Font.font(25));

        header.getChildren().addAll(
                welcome, spacer, search, profile, notification
        );

        return header;
    }

    // DASHBOARD
    private VBox createDashboard() {

        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(10, 25, 25, 25));

        HBox cards = new HBox(18);

        cards.getChildren().addAll(
                createCard("Total Orders", "21,375", "+2.33%"),
                createCard("New Customers", "1,012", "+32.40%"),
                createCard("Total Sales", "$24,254", "+25%")
        );

        HBox analyticsSection = new HBox(18);

        VBox chartCard = createChart();
        VBox trendingCard = createTrending();

        HBox.setHgrow(chartCard, Priority.ALWAYS);
        trendingCard.setPrefWidth(310);

        analyticsSection.getChildren().addAll(
                chartCard, trendingCard
        );

        VBox ordersCard = createRecentOrders();

        dashboard.getChildren().addAll(
                cards, analyticsSection, ordersCard
        );

        ScrollPane scroll = new ScrollPane(dashboard);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background: " + cream +
                        "; -fx-background-color: " + cream + ";"
        );

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return wrapper;
    }

    // SUMMARY CARD
    private VBox createCard(
            String title,
            String value,
            String percentage) {

        VBox card = new VBox(12);

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", 17));
        heading.setStyle("-fx-font-weight: bold;");

        Label amount = new Label(value);
        amount.setFont(Font.font("Arial", 27));
        amount.setStyle("-fx-text-fill: " + brown + ";");

        Label change = new Label(percentage);
        change.setStyle("-fx-text-fill: #47864C;");

        card.getChildren().addAll(heading, change, amount);

        card.setPadding(new Insets(22));
        card.setPrefHeight(145);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: #EEE5DF;" +
                        "-fx-border-radius: 20;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // SALES CHART
    private VBox createChart() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));

        Label title = new Label("Sales Analytics");
        title.setFont(Font.font("Arial", 19));
        title.setStyle("-fx-font-weight: bold;");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Time");
        yAxis.setLabel("Sales");

        LineChart<String, Number> chart =
                new LineChart<>(xAxis, yAxis);

        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCreateSymbols(true);
        chart.setPrefHeight(300);

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.getData().add(new XYChart.Data<>("09:00", 40));
        series.getData().add(new XYChart.Data<>("12:00", 140));
        series.getData().add(new XYChart.Data<>("16:00", 110));
        series.getData().add(new XYChart.Data<>("18:00", 230));
        series.getData().add(new XYChart.Data<>("20:00", 90));
        series.getData().add(new XYChart.Data<>("22:00", 160));

        chart.getData().add(series);

        card.getChildren().addAll(title, chart);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // TRENDING PRODUCTS
    private VBox createTrending() {

        VBox card = new VBox(20);
        card.setPadding(new Insets(20));

        Label title = new Label("Trending Coffee");
        title.setFont(Font.font("Arial", 19));
        title.setStyle("-fx-font-weight: bold;");

        card.getChildren().add(title);

        String[][] products = {
                {"☕", "Cappuccino", "$85.00", "240"},
                {"☕", "Latte", "$70.50", "220"},
                {"🥤", "Frappuccino", "$82.50", "200"},
                {"☕", "Mocha", "$40.50", "100"},
                {"☕", "Mocha", "$40.50", "100"}
        };

        for (String[] product : products) {

            HBox item = new HBox(10);
            item.setAlignment(Pos.CENTER_LEFT);

            Label icon = new Label(product[0]);
            Label name = new Label(product[1] + "\n" + product[2]);
            Label quantity = new Label(product[3]);

            name.setStyle("-fx-font-size: 13px;");
            quantity.setStyle("-fx-font-weight: bold;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            item.getChildren().addAll(
                    icon, name, spacer, quantity
            );

            card.getChildren().add(item);
        }

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;"
        );

        return card;
    }

    // RECENT ORDERS
    private VBox createRecentOrders() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));

        Label title = new Label("Recent Orders");
        title.setFont(Font.font("Arial", 19));
        title.setStyle("-fx-font-weight: bold;");

        TableView<String[]> table = new TableView<>();

        String[] headers = {
                "Order", "Items", "Date & Time",
                "Table", "Price", "Payment"
        };

        for (int i = 0; i < headers.length; i++) {

            final int index = i;

            TableColumn<String[], String> column =
                    new TableColumn<>(headers[i]);

            column.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue()[index])
            );

            column.setPrefWidth(140);
            table.getColumns().add(column);
        }

        table.setItems(FXCollections.observableArrayList(
                new String[]{"01", "Cappuccino", "27 Oct 2023", "2B", "$200", "Cash"},
                new String[]{"02", "Americano", "28 Oct 2023", "8B", "$80", "Card"},
                new String[]{"03", "Mocha", "29 Oct 2023", "4A", "$120", "Cash"}
        ));

        table.setPrefHeight(180);

        card.getChildren().addAll(title, table);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;"
        );

        return card;
    }

    // OFFERS & DISCOUNTS PAGE
    private VBox createOffersPage() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: " + cream + ";");

        Label title = new Label("Offers & Discounts");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Manage cafe offers and discounts"
        );

        TableView<Offer> table = new TableView<>();
        OfferService service = new OfferService();

        TableColumn<Offer, Integer> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getOfferId()
                )
        );

        TableColumn<Offer, String> nameColumn =
                new TableColumn<>("Offer Name");

        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getOfferName()
                )
        );

        TableColumn<Offer, String> typeColumn =
                new TableColumn<>("Discount Type");

        typeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getDiscountType()
                )
        );

        TableColumn<Offer, String> valueColumn =
                new TableColumn<>("Discount Value");

        valueColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getDiscountValue().toString()
                )
        );

        TableColumn<Offer, String> startColumn =
                new TableColumn<>("Start Date");

        startColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getStartDate().toString()
                )
        );

        TableColumn<Offer, String> endColumn =
                new TableColumn<>("End Date");

        endColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getEndDate().toString()
                )
        );

        TableColumn<Offer, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().isActive() ? "Active" : "Inactive"
                )
        );

        // ACTIONS COLUMN
        TableColumn<Offer, Void> actionColumn =
                new TableColumn<>("Actions");

        actionColumn.setCellFactory(column ->
                new TableCell<Offer, Void>() {

                    private final Button actionButton = new Button();
                    private final Button editButton = new Button();
                    private final HBox buttons = new HBox(5);

                    {
                        buttons.setAlignment(Pos.CENTER);

                        editButton.setText("Edit");
                        editButton.setStyle(
                                "-fx-background-color: #D69B54;" +
                                        "-fx-text-fill: white;"
                        );

                        editButton.setOnAction(event -> {

                            Offer selectedOffer = getTableView()
                                    .getItems().get(getIndex());

                            showEditOfferDialog(
                                    table, service, selectedOffer
                            );
                        });

                        actionButton.setOnAction(event -> {

                            Offer selectedOffer = getTableView()
                                    .getItems().get(getIndex());

                            boolean newStatus = !selectedOffer.isActive();

                            try {
                                service.updateOfferStatus(
                                        selectedOffer.getOfferId(),
                                        newStatus
                                );

                                table.setItems(
                                        FXCollections.observableArrayList(
                                                service.getAllOffers()
                                        )
                                );

                            } catch (Exception ex) {
                                ex.printStackTrace();

                                showAlert(
                                        Alert.AlertType.ERROR,
                                        "Error",
                                        "Could not update offer status: " +
                                                ex.getMessage()
                                );
                            }
                        });

                        buttons.getChildren().addAll(
                                editButton, actionButton
                        );
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty || getIndex() < 0 ||
                                getIndex() >= getTableView().getItems().size()) {
                            setGraphic(null);
                        } else {

                            Offer offer = getTableView()
                                    .getItems().get(getIndex());

                            actionButton.setText(
                                    offer.isActive() ? "Deactivate" : "Activate"
                            );

                            actionButton.setStyle(
                                    offer.isActive()
                                            ? "-fx-background-color: #C65D4B; -fx-text-fill: white;"
                                            : "-fx-background-color: #47864C; -fx-text-fill: white;"
                            );

                            setGraphic(buttons);
                        }
                    }
                }
        );

        table.getColumns().addAll(
                idColumn, nameColumn, typeColumn, valueColumn,
                startColumn, endColumn, statusColumn, actionColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // LOAD OFFERS
        try {
            table.setItems(
                    FXCollections.observableArrayList(
                            service.getAllOffers()
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not load offers: " + e.getMessage()
            );
        }

        // REFRESH BUTTON
        Button refreshButton = new Button("↻ Refresh");

        refreshButton.setStyle(
                "-fx-background-color: " + brown + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        refreshButton.setOnAction(e -> {
            try {
                table.setItems(
                        FXCollections.observableArrayList(
                                service.getAllOffers()
                        )
                );
            } catch (Exception ex) {
                ex.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Refresh Error",
                        "Could not refresh offers: " + ex.getMessage()
                );
            }
        });

        // ADD OFFER BUTTON
        Button addButton = new Button("+ Add Offer");

        addButton.setStyle(
                "-fx-background-color: #47864C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        addButton.setOnAction(e ->
                showAddOfferDialog(table, service)
        );

        HBox actions = new HBox(10, addButton, refreshButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        page.getChildren().addAll(
                title, subtitle, actions, table
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        return page;
    }

    // PAGE NAVIGATION
    private void showPage(String pageName) {

        if (pageName.equals("Offers & Discounts")) {
            root.setCenter(createOffersPage());
            return;
        }

        if (pageName.equals("Order History")) {
            root.setCenter(createOrderHistoryPage());
            return;
        }

        if (pageName.equals("Payment History")) {
            root.setCenter(createPaymentHistoryPage());
            return;
        }

        if (pageName.equals("Sales Reports")) {
            root.setCenter(createSalesReportsPage());
            return;
        }

        VBox content = new VBox(15);
        content.setPadding(new Insets(35));

        Label title = new Label(pageName);
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );

        Label description = new Label("Welcome to " + pageName);

        content.getChildren().addAll(title, description);
        content.setStyle("-fx-background-color: " + cream + ";");

        root.setCenter(content);
    }

    // ORDER HISTORY PAGE
    private VBox createOrderHistoryPage() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: " + cream + ";");

        Label title = new Label("Order History");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "View and search previous cafe orders"
        );

        TextField searchField = new TextField();
        searchField.setPromptText("Search by Order Number...");
        searchField.setPrefWidth(280);

        TableView<Order> table = new TableView<>();

        TableColumn<Order, String> orderNumberColumn =
                new TableColumn<>("Order Number");

        orderNumberColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getOrderNumber()
                )
        );

        TableColumn<Order, String> dateColumn =
                new TableColumn<>("Order Date");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getOrderDate())
                )
        );

        TableColumn<Order, String> typeColumn =
                new TableColumn<>("Order Type");

        typeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getOrderType()
                )
        );

        TableColumn<Order, String> tableColumn =
                new TableColumn<>("Table Number");

        tableColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getTableNumber() == null
                                ? "Takeaway"
                                : String.valueOf(data.getValue().getTableNumber())
                )
        );

        TableColumn<Order, String> employeeColumn =
                new TableColumn<>("Employee");

        employeeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getEmployeeName()
                )
        );

        TableColumn<Order, String> amountColumn =
                new TableColumn<>("Total Amount");

        amountColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getTotalAmount().toString()
                )
        );

        TableColumn<Order, String> statusColumn =
                new TableColumn<>("Order Status");

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getOrderStatus()
                )
        );

        TableColumn<Order, String> paymentColumn =
                new TableColumn<>("Payment Status");

        paymentColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentStatus()
                )
        );

        table.getColumns().addAll(
                orderNumberColumn,
                dateColumn,
                typeColumn,
                tableColumn,
                employeeColumn,
                amountColumn,
                statusColumn,
                paymentColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        OrderService service = new OrderService();

        // LOAD ORDERS
        try {
            table.setItems(
                    FXCollections.observableArrayList(
                            service.getAllOrders()
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not load orders: " + e.getMessage()
            );
        }

        // REFRESH BUTTON
        Button refreshButton = new Button("Refresh");

        refreshButton.setOnAction(e -> {
            try {
                table.setItems(
                        FXCollections.observableArrayList(
                                service.getAllOrders()
                        )
                );
            } catch (Exception ex) {
                ex.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Refresh Error",
                        "Could not refresh order history: " +
                                ex.getMessage()
                );
            }
        });

        // SEARCH ORDERS
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    try {
                        table.setItems(
                                FXCollections.observableArrayList(
                                        service.searchOrders(newValue)
                                )
                        );
                    } catch (Exception ex) {
                        ex.printStackTrace();

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Search Error",
                                "Could not search orders: " +
                                        ex.getMessage()
                        );
                    }
                }
        );

        HBox controls = new HBox(10, searchField, refreshButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        page.getChildren().addAll(
                title, subtitle, controls, table
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        return page;
    }

    // PAYMENT HISTORY PAGE
    private VBox createPaymentHistoryPage() {

        VBox page = new VBox(15);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: " + cream + ";");

        Label title = new Label("Payment History");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );

        TextField searchField = new TextField();
        searchField.setPromptText("Search by Order Number...");
        searchField.setPrefWidth(250);

        Button searchButton = new Button("Search");
        Button refreshButton = new Button("Refresh");

        HBox searchBox = new HBox(
                10, searchField, searchButton, refreshButton
        );
        searchBox.setAlignment(Pos.CENTER_LEFT);

        TableView<Payment> table = new TableView<>();

        TableColumn<Payment, Integer> idColumn =
                new TableColumn<>("Payment ID");

        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getPaymentId()
                )
        );

        TableColumn<Payment, String> orderColumn =
                new TableColumn<>("Order Number");

        orderColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getOrderNumber()
                )
        );

        TableColumn<Payment, String> dateColumn =
                new TableColumn<>("Payment Date");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentDate().toString().replace("T", " ")
                )
        );

        TableColumn<Payment, String> cashierColumn =
                new TableColumn<>("Cashier Name");

        cashierColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCashierName()
                )
        );

        TableColumn<Payment, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getAmount().toString()
                )
        );

        TableColumn<Payment, String> methodColumn =
                new TableColumn<>("Payment Method");

        methodColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentMethod()
                )
        );

        table.getColumns().addAll(
                idColumn, orderColumn, dateColumn,
                cashierColumn, amountColumn, methodColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        PaymentService paymentService = new PaymentService();

        Runnable loadPayments = () -> {
            try {
                table.getItems().setAll(
                        paymentService.getAllPayments()
                );
            } catch (Exception e) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Could not load payments: " + e.getMessage()
                );
            }
        };

        searchButton.setOnAction(e -> {
            try {
                table.getItems().setAll(
                        paymentService.searchPayments(searchField.getText())
                );
            } catch (Exception ex) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Search Error",
                        ex.getMessage()
                );
            }
        });

        refreshButton.setOnAction(e -> {
            searchField.clear();
            loadPayments.run();
        });

        loadPayments.run();

        page.getChildren().addAll(title, searchBox, table);

        VBox.setVgrow(table, Priority.ALWAYS);

        return page;
    }

    // SALES REPORTS PAGE
    private VBox createSalesReportsPage() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: " + cream + ";");

        Label title = new Label("Sales Reports");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: " + brown +
                        "; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Daily and monthly sales performance"
        );

        ComboBox<String> periodBox = new ComboBox<>();
        periodBox.getItems().addAll("Daily", "Monthly");
        periodBox.setValue("Daily");

        DatePicker datePicker = new DatePicker(LocalDate.now());

        Button generateButton = new Button("Generate Report");
        generateButton.setStyle(
                "-fx-background-color: " + brown +
                        "; -fx-text-fill: white;"
        );

        HBox filters = new HBox(
                12,
                new Label("Report Period:"),
                periodBox,
                new Label("Date:"),
                datePicker,
                generateButton
        );
        filters.setAlignment(Pos.CENTER_LEFT);

        // SUMMARY CARDS
        Label totalSalesValue = new Label("—");
        Label paidOrdersValue = new Label("—");
        Label discountsValue = new Label("Pending");

        HBox summaryCards = new HBox(15);

        summaryCards.getChildren().addAll(
                createReportCard("Total Sales", totalSalesValue),
                createReportCard("Paid Orders", paidOrdersValue),
                createReportCard("Total Discounts", discountsValue)
        );

        // PAYMENT METHODS TABLE
        Label paymentTitle = new Label("Sales by Payment Method");
        paymentTitle.setFont(Font.font("Arial", 19));

        TableView<String[]> paymentTable = new TableView<>();

        TableColumn<String[], String> methodColumn =
                new TableColumn<>("Payment Method");

        methodColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0])
        );

        TableColumn<String[], String> salesColumn =
                new TableColumn<>("Total Sales");

        salesColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1])
        );

        paymentTable.getColumns().addAll(
                methodColumn, salesColumn
        );

        paymentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // BEST SELLING ITEMS TABLE
        Label bestSellerTitle = new Label("Best-Selling Items");
        bestSellerTitle.setFont(Font.font("Arial", 19));

        TableView<String[]> bestSellerTable = new TableView<>();

        TableColumn<String[], String> itemColumn =
                new TableColumn<>("Item Name");

        itemColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0])
        );

        TableColumn<String[], String> quantityColumn =
                new TableColumn<>("Quantity Sold");

        quantityColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1])
        );

        bestSellerTable.getColumns().addAll(
                itemColumn, quantityColumn
        );

        bestSellerTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // DAILY SALES CHART
        Label chartTitle = new Label("Daily Sales Chart");
        chartTitle.setFont(Font.font("Arial", 19));

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Date");
        yAxis.setLabel("Sales");

        LineChart<String, Number> chart =
                new LineChart<>(xAxis, yAxis);

        chart.setTitle("Sales Performance");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(300);

        // REPORT SERVICE
        SalesReportService reportService =
                new SalesReportService();

        // GENERATE REPORT
        generateButton.setOnAction(event -> {

            if (datePicker.getValue() == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Missing Date",
                        "Please select a date."
                );
                return;
            }

            LocalDate selectedDate = datePicker.getValue();
            LocalDate startDate;
            LocalDate endDate;

            if ("Monthly".equals(periodBox.getValue())) {

                YearMonth month = YearMonth.from(selectedDate);

                startDate = month.atDay(1);
                endDate = month.atEndOfMonth();

            } else {

                startDate = selectedDate;
                endDate = selectedDate;
            }

            try {

                // TOTAL SALES
                BigDecimal totalSales =
                        reportService.getTotalSales(startDate, endDate);

                totalSalesValue.setText(
                        totalSales.toPlainString()
                );

                // PAID ORDERS
                int paidOrders =
                        reportService.getPaidOrdersCount(
                                startDate, endDate
                        );

                paidOrdersValue.setText(
                        String.valueOf(paidOrders)
                );

                // SALES BY PAYMENT METHOD
                Map<String, BigDecimal> paymentResults =
                        reportService.getSalesByPaymentMethod(
                                startDate, endDate
                        );

                paymentTable.getItems().clear();

                for (Map.Entry<String, BigDecimal> entry
                        : paymentResults.entrySet()) {

                    paymentTable.getItems().add(
                            new String[]{
                                    entry.getKey(),
                                    entry.getValue().toPlainString()
                            }
                    );
                }

                // BEST SELLING ITEMS
                Map<String, Integer> bestSellers =
                        reportService.getBestSellingItems(
                                startDate, endDate
                        );

                bestSellerTable.getItems().clear();

                for (Map.Entry<String, Integer> entry
                        : bestSellers.entrySet()) {

                    bestSellerTable.getItems().add(
                            new String[]{
                                    entry.getKey(),
                                    String.valueOf(entry.getValue())
                            }
                    );
                }

                // DAILY SALES CHART
                Map<LocalDate, BigDecimal> dailySales =
                        reportService.getDailySales(
                                startDate, endDate
                        );

                XYChart.Series<String, Number> series =
                        new XYChart.Series<>();

                for (Map.Entry<LocalDate, BigDecimal> entry
                        : dailySales.entrySet()) {

                    series.getData().add(
                            new XYChart.Data<>(
                                    entry.getKey().toString(),
                                    entry.getValue().doubleValue()
                            )
                    );
                }

                chart.getData().clear();
                chart.getData().add(series);

                discountsValue.setText("Pending");

            } catch (Exception ex) {

                ex.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Report Error",
                        "Could not generate report: " +
                                ex.getMessage()
                );
            }
        });

        VBox paymentCard = new VBox(
                12, paymentTitle, paymentTable
        );
        paymentCard.setPadding(new Insets(20));
        paymentCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        VBox bestSellerCard = new VBox(
                12, bestSellerTitle, bestSellerTable
        );
        bestSellerCard.setPadding(new Insets(20));
        bestSellerCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        VBox chartCard = new VBox(
                12, chartTitle, chart
        );
        chartCard.setPadding(new Insets(20));
        chartCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        Label pendingMessage = new Label(
                "Total Discounts will be connected after confirming " +
                        "the shared database structure."
        );
        pendingMessage.setWrapText(true);
        pendingMessage.setStyle("-fx-text-fill: #777777;");

        page.getChildren().addAll(
                title,
                subtitle,
                filters,
                summaryCards,
                paymentCard,
                bestSellerCard,
                chartCard,
                pendingMessage
        );

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background: " + cream +
                        "; -fx-background-color: " + cream + ";"
        );

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return wrapper;
    }

    // REPORT SUMMARY CARD
    private VBox createReportCard(
            String title, Label value) {

        VBox card = new VBox(12);

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", 16));
        heading.setStyle("-fx-font-weight: bold;");

        value.setFont(Font.font("Arial", 24));
        value.setStyle("-fx-text-fill: " + brown + ";");

        card.getChildren().addAll(heading, value);

        card.setPadding(new Insets(22));
        card.setPrefHeight(120);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ADD NEW OFFER
    private void showAddOfferDialog(
            TableView<Offer> table,
            OfferService service) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Add New Offer");
        dialog.setHeaderText("Enter Offer Details");

        ButtonType saveButton = new ButtonType(
                "Save Offer",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Offer Name");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Description");
        descriptionField.setPrefRowCount(3);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("percentage", "fixed");
        typeBox.setValue("percentage");

        TextField valueField = new TextField();
        valueField.setPromptText("Discount Value");

        DatePicker startDatePicker = new DatePicker();
        DatePicker endDatePicker = new DatePicker();

        CheckBox activeCheckBox = new CheckBox("Active");
        activeCheckBox.setSelected(true);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.addRow(0, new Label("Offer Name:"), nameField);
        form.addRow(1, new Label("Description:"), descriptionField);
        form.addRow(2, new Label("Discount Type:"), typeBox);
        form.addRow(3, new Label("Discount Value:"), valueField);
        form.addRow(4, new Label("Start Date:"), startDatePicker);
        form.addRow(5, new Label("End Date:"), endDatePicker);
        form.add(activeCheckBox, 1, 6);

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(response -> {

            if (response != saveButton) {
                return;
            }

            try {
                String name = nameField.getText().trim();
                String description = descriptionField.getText().trim();
                String type = typeBox.getValue();
                String valueText = valueField.getText().trim();

                if (name.isEmpty() || valueText.isEmpty()
                        || type == null
                        || startDatePicker.getValue() == null
                        || endDatePicker.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please fill in all required fields."
                    );
                }

                BigDecimal value = new BigDecimal(valueText);

                Offer offer = new Offer(
                        0,
                        name,
                        description,
                        type,
                        value,
                        startDatePicker.getValue(),
                        endDatePicker.getValue(),
                        activeCheckBox.isSelected()
                );

                int generatedId = service.addOffer(offer);

                table.setItems(
                        FXCollections.observableArrayList(
                                service.getAllOffers()
                        )
                );

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Offer added successfully! ID: " + generatedId
                );

            } catch (Exception ex) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Add Offer Error",
                        "Could not add offer: " + ex.getMessage()
                );
            }
        });
    }

    // EDIT EXISTING OFFER
    private void showEditOfferDialog(
            TableView<Offer> table,
            OfferService service,
            Offer offer) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Offer");
        dialog.setHeaderText("Update Offer Details");

        ButtonType saveButton = new ButtonType(
                "Save Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );

        TextField nameField = new TextField(offer.getOfferName());

        TextArea descriptionField =
                new TextArea(offer.getDescription());

        descriptionField.setPrefRowCount(3);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("percentage", "fixed");
        typeBox.setValue(offer.getDiscountType());

        TextField valueField =
                new TextField(offer.getDiscountValue().toString());

        DatePicker startDatePicker =
                new DatePicker(offer.getStartDate());

        DatePicker endDatePicker =
                new DatePicker(offer.getEndDate());

        CheckBox activeCheckBox = new CheckBox("Active");
        activeCheckBox.setSelected(offer.isActive());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.addRow(0, new Label("Offer Name:"), nameField);
        form.addRow(1, new Label("Description:"), descriptionField);
        form.addRow(2, new Label("Discount Type:"), typeBox);
        form.addRow(3, new Label("Discount Value:"), valueField);
        form.addRow(4, new Label("Start Date:"), startDatePicker);
        form.addRow(5, new Label("End Date:"), endDatePicker);
        form.add(activeCheckBox, 1, 6);

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(response -> {

            if (response != saveButton) {
                return;
            }

            try {
                String name = nameField.getText().trim();
                String description = descriptionField.getText().trim();
                String type = typeBox.getValue();
                String valueText = valueField.getText().trim();

                if (name.isEmpty() || valueText.isEmpty()
                        || type == null
                        || startDatePicker.getValue() == null
                        || endDatePicker.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please fill in all required fields."
                    );
                }

                Offer updatedOffer = new Offer(
                        offer.getOfferId(),
                        name,
                        description,
                        type,
                        new BigDecimal(valueText),
                        startDatePicker.getValue(),
                        endDatePicker.getValue(),
                        activeCheckBox.isSelected()
                );

                service.updateOffer(updatedOffer);

                table.setItems(
                        FXCollections.observableArrayList(
                                service.getAllOffers()
                        )
                );

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Offer updated successfully!"
                );

            } catch (Exception ex) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Edit Offer Error",
                        "Could not update offer: " + ex.getMessage()
                );
            }
        });
    }

    // GENERAL ALERT METHOD
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // MAIN METHOD
    public static void main(String[] args) {
        launch(args);
    }
}