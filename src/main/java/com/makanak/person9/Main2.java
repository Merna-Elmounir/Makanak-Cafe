
package com.makanak.person9;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.scene.text.Font;
import javafx.collections.FXCollections;

public class Main2 extends Application {

    private final String brown = "#51372D";
    private final String navy = "#123451";
    private final String cream = "#F7F3EC";
    private BorderPane root;

private final javafx.collections.ObservableList<Employee> employees =
    FXCollections.observableArrayList();

private final javafx.collections.ObservableList<Shift> shifts =
    FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {

        root = new BorderPane();
        String today = java.time.LocalDate.now().toString();

shifts.addAll(
    new Shift("Ahmed Mohamed", "Cashier", today,
        "09:00", "17:00", "Completed", "8 Hours"),

    new Shift("Sara Ali", "Manager", today,
        "10:00", "18:00", "Completed", "8 Hours"),

    new Shift("Omar Hassan", "Employee", today,
        "14:00", "22:00", "In Progress", "Not Completed")
);
        root.setStyle("-fx-background-color: " + cream + ";");

        root.setLeft(createSidebar());
        root.setTop(createHeader());
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1350, 850);

        scene.getStylesheets().add(
            getClass().getResource("/styles/design-system.css").toExternalForm()
        );

        stage.setTitle("Makanak Cafe - Employer Dashboard");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    // SIDEBAR
    private VBox createSidebar() {

        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(25, 15, 25, 15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #EAE2D7;");

        Label logo = new Label("☕ MAKANAK\nEMPLOYER");
        logo.setFont(Font.font("Arial", 22));
        logo.setStyle("-fx-text-fill: " + brown + "; -fx-font-weight: bold;");
        logo.setAlignment(Pos.CENTER);
        logo.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(
            logo,
            new Separator(),
            navButton("Dashboard"),
            navButton("Employee Management"),
            navButton("Shift Management"),
            navButton("Daily Business Summary"),
            navButton("System Settings")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = navButton("Logout");
        sidebar.getChildren().addAll(spacer, logout);

        return sidebar;
    }

    
private Button navButton(String name) {

    Button button = new Button(name);
    button.setMaxWidth(Double.MAX_VALUE);
    button.setAlignment(Pos.CENTER_LEFT);
    button.setPadding(new Insets(13));
    button.getStyleClass().add("secondary-button");

    button.setOnAction(e -> {
        switch (name) {
            case "Dashboard":
                root.setCenter(createDashboard());
                break;

            case "Employee Management":
                root.setCenter(createEmployeeManagementPage());
                break;
            case "Shift Management":
                root.setCenter(createShiftManagementPage());
                break;
            case "Daily Business Summary":
                root.setCenter(createDailyBusinessSummaryPage());
                break;
            case "System Settings":
                root.setCenter(createSystemSettingsPage());
                break;
            default:
                showMessage(name);
                break;
        }
    });

    return button;
}


    // HEADER
    private HBox createHeader() {

        HBox header = new HBox(20);
        header.setPadding(new Insets(22, 30, 22, 30));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox heading = new VBox(5);

        Label title = new Label("Employer Dashboard");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Overview of your cafe operations");
        subtitle.setStyle("-fx-text-fill: #777777;");

        heading.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label profile = new Label("👤  Employer");
        profile.setFont(Font.font(15));

        header.getChildren().addAll(heading, spacer, profile);

        return header;
    }

    // DASHBOARD
    private VBox createDashboard() {

        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20, 25, 25, 25));

        Label title = new Label("Today's Overview");
        title.getStyleClass().add("section-title");

        HBox firstRow = new HBox(15);
        firstRow.getChildren().addAll(
            createStatCard("Today's Total Sales", "EGP 0"),
            createStatCard("Total Orders", "0"),
            createStatCard("Paid Orders", "0")
        );

        HBox secondRow = new HBox(15);
        secondRow.getChildren().addAll(
            createStatCard("Unpaid Orders", "0"),
            createStatCard("Active Employees", "0"),
            createStatCard("Current Shift", "Not Available")
        );

        HBox.setHgrow(firstRow, Priority.ALWAYS);
        HBox.setHgrow(secondRow, Priority.ALWAYS);

        VBox bestSelling = createBestSellingItems();
        VBox recentOrders = createRecentOrders();

        HBox lowerSection = new HBox(15);
        HBox.setHgrow(bestSelling, Priority.ALWAYS);
        HBox.setHgrow(recentOrders, Priority.ALWAYS);

        lowerSection.getChildren().addAll(bestSelling, recentOrders);

Label quickAccessTitle = new Label("Quick Access");
quickAccessTitle.getStyleClass().add("section-title");

HBox quickAccess = new HBox(12);
quickAccess.setAlignment(Pos.CENTER_LEFT);

Button reportsButton = new Button("Reports");
Button employeesButton = new Button("Employee Management");
Button menuButton = new Button("Menu Management");
Button offersButton = new Button("Offers & Discounts");

reportsButton.getStyleClass().add("secondary-button");
employeesButton.getStyleClass().add("secondary-button");
menuButton.getStyleClass().add("secondary-button");
offersButton.getStyleClass().add("secondary-button");

reportsButton.setOnAction(e -> showMessage("Reports"));
employeesButton.setOnAction(e ->
    root.setCenter(createEmployeeManagementPage())
);
menuButton.setOnAction(e -> showMessage("Menu Management"));
offersButton.setOnAction(e -> showMessage("Offers & Discounts"));

quickAccess.getChildren().addAll(
    reportsButton,
    employeesButton,
    menuButton,
    offersButton
);

        Label note = new Label(
            "Demo values are temporary. Live database data will be connected later."
        );
        note.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

        dashboard.getChildren().addAll(
            title, firstRow, secondRow, lowerSection,  quickAccessTitle,quickAccess,note
        );

        ScrollPane scroll = new ScrollPane(dashboard);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + cream + "; -fx-background-color: " + cream + ";");

        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return wrapper;
    }


private VBox createEmployeeManagementPage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(25));

    Label title = new Label("Employee Management");
    title.getStyleClass().add("page-title");

    Label subtitle = new Label("Manage employee accounts and permissions.");
    subtitle.setStyle("-fx-text-fill: #777777;");

    TextField searchField = new TextField();
    searchField.setPromptText("Search by name or username...");
    searchField.setPrefWidth(300);

    Button addButton = new Button("Add Employee");
    addButton.getStyleClass().add("primary-button");

    HBox topRow = new HBox(15, searchField, addButton);
    topRow.setAlignment(Pos.CENTER_LEFT);

    TableView<Employee> table = new TableView<>();
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

    TableColumn<Employee, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            String.valueOf(data.getValue().id)
        )
    );

    TableColumn<Employee, String> nameCol = new TableColumn<>("Full Name");
    nameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().name)
    );

    TableColumn<Employee, String> usernameCol = new TableColumn<>("Username");
    usernameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().username)
    );

    TableColumn<Employee, String> roleCol = new TableColumn<>("Role");
    roleCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().role)
    );

    TableColumn<Employee, String> statusCol = new TableColumn<>("Account Status");
    statusCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().status)
    );

    table.getColumns().addAll(
        idCol, nameCol, usernameCol, roleCol, statusCol
    );

    table.setItems(employees);
    table.setPrefHeight(450);

    searchField.textProperty().addListener((obs, oldValue, newValue) -> {
        String search = newValue.toLowerCase();

        table.setItems(FXCollections.observableArrayList(
            employees.stream()
                .filter(emp ->
                    emp.name.toLowerCase().contains(search) ||
                    emp.username.toLowerCase().contains(search)
                )
                .toList()
        ));
    });

    Button editButton = new Button("Edit Employee");
    Button statusButton = new Button("Activate / Deactivate");
    Button resetButton = new Button("Reset Password");

    editButton.getStyleClass().add("secondary-button");
    statusButton.getStyleClass().add("secondary-button");
    resetButton.getStyleClass().add("secondary-button");

    editButton.setOnAction(e -> editEmployee(table));
    statusButton.setOnAction(e -> toggleEmployeeStatus(table));
    resetButton.setOnAction(e -> resetEmployeePassword(table));
    addButton.setOnAction(e -> addEmployee());

    HBox actions = new HBox(10,
        editButton, statusButton, resetButton
    );

    page.getChildren().addAll(
        title, subtitle, topRow, table, actions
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


private void addEmployee() {

    TextField nameField = new TextField();
    nameField.setPromptText("Full Name");

    TextField usernameField = new TextField();
    usernameField.setPromptText("Username");

    ComboBox<String> roleBox = new ComboBox<>();
    roleBox.getItems().addAll("Manager", "Employee", "Cashier");
    roleBox.setPromptText("Select Role");

    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("Add Employee");

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(12);
    grid.addRow(0, new Label("Full Name:"), nameField);
    grid.addRow(1, new Label("Username:"), usernameField);
    grid.addRow(2, new Label("Role:"), roleBox);

    dialog.getDialogPane().setContent(grid);
    dialog.getDialogPane().getButtonTypes().addAll(
        ButtonType.OK, ButtonType.CANCEL
    );

    dialog.showAndWait().ifPresent(result -> {
        if (result == ButtonType.OK) {

            if (nameField.getText().isBlank() ||
                usernameField.getText().isBlank() ||
                roleBox.getValue() == null) {

                showMessage("Please complete all fields.");
                return;
            }

            int id = employees.stream()
                .mapToInt(emp -> emp.id)
                .max().orElse(0) + 1;

            employees.add(new Employee(
                id,
                nameField.getText(),
                usernameField.getText(),
                roleBox.getValue(),
                "Active"
            ));
        }
    });
}

private void editEmployee(TableView<Employee> table) {

    Employee selected = table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        showMessage("Please select an employee first.");
        return;
    }

    TextInputDialog nameDialog = new TextInputDialog(selected.name);
    nameDialog.setTitle("Edit Employee");
    nameDialog.setHeaderText("Update Full Name");

    nameDialog.showAndWait().ifPresent(name -> {

        if (name.isBlank()) {
            showMessage("Name cannot be empty.");
            return;
        }

        TextInputDialog usernameDialog =
            new TextInputDialog(selected.username);

        usernameDialog.setTitle("Edit Employee");
        usernameDialog.setHeaderText("Update Username");

        usernameDialog.showAndWait().ifPresent(username -> {

            if (username.isBlank()) {
                showMessage("Username cannot be empty.");
                return;
            }

            ChoiceDialog<String> roleDialog = new ChoiceDialog<>(
                selected.role,
                "Manager", "Employee", "Cashier"
            );

            roleDialog.setTitle("Assign Role");
            roleDialog.setHeaderText("Select Employee Role");

            roleDialog.showAndWait().ifPresent(role -> {
                selected.name = name;
                selected.username = username;
                selected.role = role;
                table.refresh();
            });
        });
    });
}

private void toggleEmployeeStatus(TableView<Employee> table) {

    Employee selected = table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        showMessage("Please select an employee first.");
        return;
    }

    selected.status = selected.status.equals("Active")
        ? "Inactive"
        : "Active";

    table.refresh();
}

private void resetEmployeePassword(TableView<Employee> table) {

    Employee selected = table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        showMessage("Please select an employee first.");
        return;
    }

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Enter new password");

    Dialog<String> dialog = new Dialog<>();
    dialog.setTitle("Reset Password");
    dialog.setHeaderText(
        "Reset password for " + selected.name
    );

    dialog.getDialogPane().setContent(passwordField);

    dialog.getDialogPane().getButtonTypes().addAll(
        ButtonType.OK, ButtonType.CANCEL
    );

    dialog.setResultConverter(button ->
        button == ButtonType.OK ? passwordField.getText() : null
    );

    dialog.showAndWait().ifPresent(password -> {
        if (password.isBlank()) {
            showMessage("Password cannot be empty.");
        } else {
            showMessage(
                "Password reset demo completed. Database integration is pending."
            );
        }
    });
}


private VBox createShiftManagementPage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(25));

    Label title = new Label("Shift Management");
    title.getStyleClass().add("page-title");

    Label subtitle = new Label("View employee shifts and working hours.");
    subtitle.setStyle("-fx-text-fill: #777777;");

    HBox filterRow = new HBox(12);
    filterRow.setAlignment(Pos.CENTER_LEFT);

    DatePicker datePicker = new DatePicker(java.time.LocalDate.now());

    Button showButton = new Button("Show Shifts");
    showButton.getStyleClass().add("primary-button");

    filterRow.getChildren().addAll(
        new Label("Select Date:"), datePicker, showButton
    );

    TableView<Shift> table = new TableView<>();
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

    TableColumn<Shift, String> nameCol = new TableColumn<>("Employee Name");
    nameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().employeeName)
    );

    TableColumn<Shift, String> roleCol = new TableColumn<>("Role");
    roleCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().role)
    );

    TableColumn<Shift, String> dateCol = new TableColumn<>("Shift Date");
    dateCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().date)
    );

    TableColumn<Shift, String> startCol = new TableColumn<>("Start Time");
    startCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().startTime)
    );

    TableColumn<Shift, String> endCol = new TableColumn<>("End Time");
    endCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().endTime)
    );

    TableColumn<Shift, String> statusCol = new TableColumn<>("Status");
    statusCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().status)
    );

    TableColumn<Shift, String> hoursCol = new TableColumn<>("Working Hours");
    hoursCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue().hours)
    );

    table.getColumns().addAll(
        nameCol, roleCol, dateCol, startCol,
        endCol, statusCol, hoursCol
    );

    table.setItems(shifts);
    table.setPrefHeight(450);

    showButton.setOnAction(e -> {
        String selectedDate = datePicker.getValue() == null
            ? ""
            : datePicker.getValue().toString();

        table.setItems(FXCollections.observableArrayList(
            shifts.stream()
                .filter(shift -> shift.date.equals(selectedDate))
                .toList()
        ));
    });

    Label note = new Label(
        "Demo data only. Employee shift records will be connected to the database later."
    );
    note.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

    page.getChildren().addAll(title, subtitle, filterRow, table, note);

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


private VBox createDailyBusinessSummaryPage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(25));

    Label title = new Label("Daily Business Summary");
    title.getStyleClass().add("page-title");

    Label subtitle = new Label("Review your cafe's daily performance.");
    subtitle.setStyle("-fx-text-fill: #777777;");

    HBox dateRow = new HBox(12);
    dateRow.setAlignment(Pos.CENTER_LEFT);

    DatePicker datePicker =
        new DatePicker(java.time.LocalDate.now());

    Button generateButton = new Button("Generate Summary");
    generateButton.getStyleClass().add("primary-button");

    dateRow.getChildren().addAll(
        new Label("Report Date:"), datePicker, generateButton
    );

    HBox salesRow = new HBox(15,
        createStatCard("Total Sales", "EGP 0"),
        createStatCard("Number of Orders", "0"),
        createStatCard("Total Discounts", "EGP 0")
    );

    HBox paymentRow = new HBox(15,
        createStatCard("Cash Payments", "EGP 0"),
        createStatCard("Card Payments", "EGP 0"),
        createStatCard("Wallet Payments", "EGP 0")
    );

    VBox employeesCard = new VBox(12);
    employeesCard.setPadding(new Insets(20));
    employeesCard.getStyleClass().add("stat-card");

    Label employeesTitle = new Label("Employees Who Worked");
    employeesTitle.getStyleClass().add("section-title");

    TableView<Shift> employeeTable = new TableView<>();
    employeeTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TableColumn<Shift, String> employeeNameCol =
        new TableColumn<>("Employee Name");

    employeeNameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue().employeeName
        )
    );

    TableColumn<Shift, String> roleCol =
        new TableColumn<>("Role");

    roleCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue().role
        )
    );

    TableColumn<Shift, String> hoursCol =
        new TableColumn<>("Working Hours");

    hoursCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue().hours
        )
    );

    employeeTable.getColumns().addAll(
        employeeNameCol, roleCol, hoursCol
    );

    employeeTable.setPrefHeight(180);

    VBox bestSellingCard = new VBox(12);
    bestSellingCard.setPadding(new Insets(20));
    bestSellingCard.getStyleClass().add("stat-card");

    Label bestSellingTitle = new Label("Best-Selling Items");
    bestSellingTitle.getStyleClass().add("section-title");

    TableView<String[]> itemsTable = new TableView<>();

    addColumn(itemsTable, "Item Name", 0);
    addColumn(itemsTable, "Quantity Sold", 1);

    itemsTable.setItems(FXCollections.observableArrayList(
        new String[][]{
            {"Cappuccino", "0"},
            {"Latte", "0"},
            {"Mocha", "0"}
        }
    ));

    itemsTable.setPrefHeight(160);

    bestSellingCard.getChildren().addAll(
        bestSellingTitle, itemsTable
    );

    VBox activityCard = new VBox(12);
    activityCard.setPadding(new Insets(20));
    activityCard.getStyleClass().add("stat-card");

    Label activityTitle = new Label("Daily Activity Summary");
    activityTitle.getStyleClass().add("section-title");

    Label activityText = new Label(
        "No daily activity data available yet."
    );

    activityCard.getChildren().addAll(
        activityTitle, activityText
    );

    generateButton.setOnAction(e -> {

        if (datePicker.getValue() == null) {
            showMessage("Please select a report date.");
            return;
        }

        String selectedDate = datePicker.getValue().toString();

        employeeTable.setItems(
            FXCollections.observableArrayList(
                shifts.stream()
                    .filter(shift -> shift.date.equals(selectedDate))
                    .toList()
            )
        );

        activityText.setText(
            "Employees who worked: " + employeeTable.getItems().size()
        );
    });

    employeesCard.getChildren().addAll(
        employeesTitle, employeeTable
    );

    Label note = new Label(
        "Demo values only. Financial data will be connected to the database later."
    );
    note.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

    page.getChildren().addAll(
        title, subtitle, dateRow,
        salesRow, paymentRow,
        employeesCard, bestSellingCard,
        activityCard, note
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

private VBox createSystemSettingsPage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(25));

    Label title = new Label("System Settings");
    title.getStyleClass().add("page-title");

    Label subtitle = new Label("Manage general cafe preferences.");
    subtitle.setStyle("-fx-text-fill: #777777;");

    VBox settingsCard = new VBox(18);
    settingsCard.setPadding(new Insets(25));
    settingsCard.getStyleClass().add("stat-card");

    Label generalTitle = new Label("General Settings");
    generalTitle.getStyleClass().add("section-title");

    TextField cafeNameField = new TextField("Makanak Cafe");
    cafeNameField.setPromptText("Cafe Name");
    cafeNameField.getStyleClass().add("form-field");

    ComboBox<String> currencyBox = new ComboBox<>();
    currencyBox.getItems().addAll(
        "EGP - Egyptian Pound",
        "USD - US Dollar",
        "EUR - Euro"
    );
    currencyBox.setValue("EGP - Egyptian Pound");

    CheckBox notificationsBox =
        new CheckBox("Enable System Notifications");
    notificationsBox.setSelected(true);

    CheckBox confirmationBox =
        new CheckBox("Confirm Before Deleting Records");
    confirmationBox.setSelected(true);

    Button saveButton = new Button("Save Settings");
    saveButton.getStyleClass().add("primary-button");

    Label message = new Label("");
    message.setStyle("-fx-text-fill: #287A45;");

    saveButton.setOnAction(e -> {

        if (cafeNameField.getText().isBlank()) {
            showMessage("Cafe name cannot be empty.");
            return;
        }

        message.setText("Settings saved successfully (Demo Mode).");
    });

    settingsCard.getChildren().addAll(
        generalTitle,
        new Label("Cafe Name"),
        cafeNameField,
        new Label("Currency"),
        currencyBox,
        notificationsBox,
        confirmationBox,
        saveButton,
        message
    );

    Label note = new Label(
        "Settings are temporary demo values and are not saved to the database yet."
    );
    note.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

    page.getChildren().addAll(
        title, subtitle, settingsCard, note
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

    // STAT CARDS
    private VBox createStatCard(String title, String value) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setMinHeight(115);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("stat-card");

        Label heading = new Label(title);
        heading.getStyleClass().add("stat-title");

        Label amount = new Label(value);
        amount.getStyleClass().add("stat-value");

        card.getChildren().addAll(heading, amount);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // BEST SELLING ITEMS
    private VBox createBestSellingItems() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("stat-card");

        Label title = new Label("Best-Selling Items");
        title.getStyleClass().add("section-title");

        TableView<String[]> table = new TableView<>();

        addColumn(table, "Item Name", 0);
        addColumn(table, "Quantity Sold", 1);

        table.setItems(FXCollections.observableArrayList(
            new String[]{"Cappuccino", "0"},
            new String[]{"Latte", "0"},
            new String[]{"Mocha", "0"}
        ));

        table.setPrefHeight(200);

        card.getChildren().addAll(title, table);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // RECENT ORDERS
    private VBox createRecentOrders() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("stat-card");

        Label title = new Label("Recent Orders");
        title.getStyleClass().add("section-title");

        TableView<String[]> table = new TableView<>();

        addColumn(table, "Order ID", 0);
        addColumn(table, "Amount", 1);
        addColumn(table, "Status", 2);

        table.setItems(FXCollections.observableArrayList(
            new String[][]{
                {"No data", "-", "-"}
            }
            ));

        table.setPrefHeight(200);

        card.getChildren().addAll(title, table);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void addColumn(
        TableView<String[]> table,
        String title,
        int index
    ) {

        TableColumn<String[], String> column =
            new TableColumn<>(title);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(130);
        table.getColumns().add(column);
    }

    private void showMessage(String pageName) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Navigation");
        alert.setHeaderText(pageName);
        alert.setContentText(
            "We will implement this page in the next steps."
        );
        alert.showAndWait();
    }
    private static class Employee {
    int id;
    String name;
    String username;
    String role;
    String status;

    Employee(int id, String name, String username, String role, String status) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
        this.status = status;
    }
}
private static class Shift {
    String employeeName;
    String role;
    String date;
    String startTime;
    String endTime;
    String status;
    String hours;

    Shift(String employeeName, String role, String date,
          String startTime, String endTime, String status, String hours) {

        this.employeeName = employeeName;
        this.role = role;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.hours = hours;
    }
}
    public static void main(String[] args) {
        launch(args);
    }
}
