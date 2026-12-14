package com.makanak.cafe;

import com.makanak.person3.Employee;
import com.makanak.cashier.CashierView;
import com.makanak.model.StaffContext;
import com.makanak.navigation.MenuView;
import com.makanak.navigation.MenuViewFactory;

import javafx.fxml.FXMLLoader;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainView {

    private static final double SIDEBAR_EXPANDED_WIDTH = 235;
    private static final double SIDEBAR_COLLAPSED_WIDTH = 72;

    private static final String[] ALL_ROUTES = {
            "Dashboard",
            "Employees",
            "Shifts",
            "Menu Management",
            "Offers",
            "Reports",
            "History",
            "Settings",
            "Cashier"
    };

    private final ThemeManager theme = new ThemeManager();
    private final BorderPane root = new BorderPane();

    private final Employee employee;
    private final Runnable onLogout;

    private VBox sidebar;
    private VBox navContainer;
    private HBox header;

    private TextField searchField;
    private Label searchHintLabel;

    private Label brandTitleLabel;
    private Label brandSubLabel;

    private Button toggleSidebarBtn;
    private Button themeToggleBtn;

    private Label userNameLabel;
    private Label userRoleLabel;

    private Button logoutBtn;

    private final List<Label> groupLabels = new ArrayList<>();
    private final List<Button> navButtons = new ArrayList<>();

    private boolean sidebarCollapsed = false;
    private String currentRoute = "Dashboard";


    // Constructor
    public MainView(Employee employee, Runnable onLogout) {
        this.employee = employee;
        this.onLogout = onLogout;
    }


    // =========================
    // BUILD MAIN VIEW
    // =========================

    public BorderPane build() {

        loadMainStylesheets();

        sidebar = buildSidebar();
        header = buildHeader();

        root.setLeft(sidebar);
        root.setTop(header);

        applyThemeStyles();

        navigateTo("Dashboard");

        return root;
    }


    // =========================
    // LOAD CSS
    // =========================

    private void loadMainStylesheets() {

        addStylesheet("/com/makanak/css/main.css");
        addStylesheet("/com/makanak/css/management.css");
    }


    private void addStylesheet(String path) {

        URL cssUrl = getClass().getResource(path);

        if (cssUrl == null) {
            throw new IllegalStateException(
                    "Stylesheet not found: " + path
            );
        }

        String stylesheet = cssUrl.toExternalForm();

        if (!root.getStylesheets().contains(stylesheet)) {
            root.getStylesheets().add(stylesheet);
        }
    }


    // =========================
    // HEADER
    // =========================

    private HBox buildHeader() {

        HBox bar = new HBox(14);

        bar.setPadding(new Insets(10, 22, 10, 22));
        bar.setAlignment(Pos.CENTER_LEFT);

        toggleSidebarBtn = new Button("☰");

        toggleSidebarBtn.setOnAction(e -> toggleSidebar());


        searchField = new TextField();

        searchField.setPromptText("Search anything...");
        searchField.setPrefWidth(260);

        searchField.setOnAction(
                e -> handleSearch(searchField.getText())
        );


        searchHintLabel = new Label("");

        searchHintLabel.setVisible(false);
        searchHintLabel.setManaged(false);


        VBox searchGroup = new VBox(3, searchField, searchHintLabel);

        searchGroup.setAlignment(Pos.CENTER_LEFT);


        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);


        themeToggleBtn = new Button("☀");

        themeToggleBtn.setOnAction(e -> {

            theme.toggleTheme();

            applyThemeStyles();

            navigateTo(currentRoute);
        });


        // Logged-in employee information
        VBox userInfo = new VBox(1);

        userInfo.setAlignment(Pos.CENTER_RIGHT);

        userNameLabel = new Label(employee.getFullName());

        userRoleLabel = new Label(
                employee.getRole().toUpperCase()
        );

        userInfo.getChildren().addAll(
                userNameLabel,
                userRoleLabel
        );


        bar.getChildren().addAll(
                toggleSidebarBtn,
                searchGroup,
                spacer,
                themeToggleBtn,
                userInfo
        );

        return bar;
    }


    // =========================
    // SEARCH
    // =========================

    private void handleSearch(String rawQuery) {

        String query = rawQuery == null
                ? ""
                : rawQuery.trim().toLowerCase();

        if (query.isEmpty()) {

            searchHintLabel.setVisible(false);
            searchHintLabel.setManaged(false);

            return;
        }


        for (String route : ALL_ROUTES) {

            if (route.toLowerCase().contains(query)) {

                searchHintLabel.setText(
                        "Matched section: " + route
                );

                searchHintLabel.setVisible(true);
                searchHintLabel.setManaged(true);

                navigateTo(route);

                return;
            }
        }


        searchHintLabel.setText(
                "No matching section for \"" + rawQuery.trim() + "\""
        );

        searchHintLabel.setVisible(true);
        searchHintLabel.setManaged(true);
    }


    // =========================
    // SIDEBAR
    // =========================

    private VBox buildSidebar() {

        VBox box = new VBox(8);

        box.setPadding(new Insets(16, 12, 16, 12));

        box.setPrefWidth(SIDEBAR_EXPANDED_WIDTH);
        box.setMinWidth(SIDEBAR_COLLAPSED_WIDTH);


        // Brand section
        HBox brandBox = new HBox(10);

        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(0, 6, 12, 6));


        Label logoBadge = new Label("M");

        logoBadge.setAlignment(Pos.CENTER);

        logoBadge.setMinSize(34, 34);
        logoBadge.setMaxSize(34, 34);

        logoBadge.setStyle(
                "-fx-background-color: " + ThemeManager.BRAND_PRIMARY + ";" +
                        "-fx-text-fill: #FFFFFF;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 17;"
        );


        VBox brandTexts = new VBox(1);

        brandTitleLabel = new Label("Makanak");

        brandSubLabel = new Label("CAFE MANAGEMENT");

        brandTexts.getChildren().addAll(
                brandTitleLabel,
                brandSubLabel
        );


        brandBox.getChildren().addAll(
                logoBadge,
                brandTexts
        );


        // Navigation
        navContainer = new VBox(4);

        groupLabels.clear();
        navButtons.clear();


        addGroup("MAIN MENU", new String[][]{
                {"Dashboard", "DB", "Dashboard"}
        });


        addGroup("MANAGEMENT", new String[][]{
                {"Employees", "EM", "Employees"},
                {"Shifts", "SH", "Shifts"},
                {"Menu Management", "MM", "Menu Management"},
                {"Offers", "OF", "Offers"}
        });


        addGroup("BUSINESS", new String[][]{
                {"Reports", "RP", "Reports"},
                {"History", "HS", "History"},
                {"Settings", "ST", "Settings"}
        });

        if (isCashier()) {
            addGroup("CASHIER", new String[][]{
                    {"Cashier", "CA", "Cashier"}
            });
        }


        ScrollPane scroll = new ScrollPane(navContainer);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scroll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: transparent;"
        );

        VBox.setVgrow(scroll, Priority.ALWAYS);


        Region bottomSpacer = new Region();

        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);


        // Logout
        logoutBtn = new Button("->  Logout");

        logoutBtn.setMaxWidth(Double.MAX_VALUE);

        logoutBtn.setAlignment(Pos.CENTER_LEFT);

        logoutBtn.setPadding(
                new Insets(10, 12, 10, 12)
        );

        logoutBtn.setOnAction(e -> onLogout.run());


        box.getChildren().addAll(
                brandBox,
                scroll,
                bottomSpacer,
                logoutBtn
        );

        return box;
    }


    private void addGroup(String groupTitle, String[][] items) {

        Label grp = new Label(groupTitle);

        grp.setUserData(groupTitle);

        grp.setPadding(
                new Insets(10, 10, 4, 10)
        );

        grp.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        groupLabels.add(grp);

        navContainer.getChildren().add(grp);


        for (String[] item : items) {

            Button btn = createNavButton(
                    item[0],
                    item[1],
                    item[2]
            );

            navButtons.add(btn);

            navContainer.getChildren().add(btn);
        }
    }


    private Button createNavButton(
            String routeKey,
            String code,
            String text
    ) {

        Button btn = new Button(
                code + "   " + text
        );

        btn.setUserData(
                new String[]{routeKey, code, text}
        );

        btn.setMaxWidth(Double.MAX_VALUE);

        btn.setAlignment(Pos.CENTER_LEFT);

        btn.setPadding(
                new Insets(9, 12, 9, 12)
        );

        btn.setOnAction(
                e -> navigateTo(routeKey)
        );

        return btn;
    }


    // =========================
    // SIDEBAR COLLAPSE
    // =========================

    private void toggleSidebar() {

        sidebarCollapsed = !sidebarCollapsed;

        sidebar.setPrefWidth(
                sidebarCollapsed
                        ? SIDEBAR_COLLAPSED_WIDTH
                        : SIDEBAR_EXPANDED_WIDTH
        );


        brandTitleLabel.setVisible(!sidebarCollapsed);
        brandTitleLabel.setManaged(!sidebarCollapsed);

        brandSubLabel.setVisible(!sidebarCollapsed);
        brandSubLabel.setManaged(!sidebarCollapsed);


        for (Label grp : groupLabels) {

            grp.setVisible(!sidebarCollapsed);
            grp.setManaged(!sidebarCollapsed);
        }


        for (Button btn : navButtons) {

            String[] meta = (String[]) btn.getUserData();

            if (sidebarCollapsed) {

                btn.setText(meta[1]);

                btn.setAlignment(Pos.CENTER);

            } else {

                btn.setText(
                        meta[1] + "   " + meta[2]
                );

                btn.setAlignment(Pos.CENTER_LEFT);
            }
        }


        logoutBtn.setText(
                sidebarCollapsed ? "->" : "->  Logout"
        );

        logoutBtn.setAlignment(
                sidebarCollapsed
                        ? Pos.CENTER
                        : Pos.CENTER_LEFT
        );
    }


    // =========================
    // NAVIGATION
    // =========================

    private void navigateTo(String routeKey) {

        currentRoute = routeKey;

        updateNavButtonsStyle();

        Node content;

        switch (routeKey) {

            case "Dashboard":

                content = new DashboardView(theme).buildView();

                break;


            case "Menu Management":

                content = openMenuManagement();

                break;


            case "Cashier":

                if (isCashier()) {
                    content = new CashierView(employee.getFullName()).buildView();
                } else {
                    content = buildErrorView(
                            "You do not have permission to access Cashier."
                    );
                }

                break;


            default:

                content = buildPlaceholderSection(routeKey);

                break;
        }

        root.setCenter(content);
    }


    // =========================
    // ROLE CHECKS
    // =========================

    private boolean isEmployer() {

        return employee.getRole() != null
                && employee.getRole().equalsIgnoreCase("Employer");
    }


    private boolean isStaff() {

        String role = employee.getRole();

        return role != null
                && (
                role.equalsIgnoreCase("Waiter")
                        || role.equalsIgnoreCase("Cashier")
        );
    }


    private boolean isCashier() {

        return employee.getRole() != null
                && employee.getRole().equalsIgnoreCase("Cashier");
    }


    // =========================
    // MENU MANAGEMENT
    // =========================

    private Node openMenuManagement() {

        // Employer can access product and category management
        if (isEmployer()) {

            return buildManagementOptions();
        }


        // Waiter and Cashier can access the menu display
        if (isStaff()) {

            try {

                StaffContext staff = new StaffContext(
                        employee.getFullName(),
                        employee.getRole()
                );

                MenuView menuView =
                        MenuViewFactory.loadEmbedded(staff);

                return menuView.getRoot();

            } catch (Exception exception) {

                exception.printStackTrace();

                return buildErrorView(
                        "Could not load the menu display."
                );
            }
        }


        return buildErrorView(
                "You do not have permission to access Menu Management."
        );
    }


    // =========================
    // EMPLOYER MANAGEMENT OPTIONS
    // =========================

    private Node buildManagementOptions() {

        VBox container = new VBox(20);

        container.setPadding(
                new Insets(28)
        );

        container.setStyle(
                "-fx-background-color: " + theme.appBackground() + ";"
        );


        Label title = new Label("Menu Management");

        title.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        Label subtitle = new Label(
                "Manage your cafe products and menu categories."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        VBox productCard = createManagementCard(
                "Product Management",
                "Add, edit, and manage available cafe products.",
                "Open Product Management",
                () -> loadManagementPage(
                        "/com/makanak/view/product-management.fxml"
                )
        );


        VBox categoryCard = createManagementCard(
                "Category Management",
                "Create and manage menu categories.",
                "Open Category Management",
                () -> loadManagementPage(
                        "/com/makanak/view/category-management.fxml"
                )
        );


        HBox cards = new HBox(20);

        cards.getChildren().addAll(
                productCard,
                categoryCard
        );

        HBox.setHgrow(productCard, Priority.ALWAYS);
        HBox.setHgrow(categoryCard, Priority.ALWAYS);


        container.getChildren().addAll(
                title,
                subtitle,
                cards
        );

        return container;
    }


    private VBox createManagementCard(
            String titleText,
            String descriptionText,
            String buttonText,
            Runnable action
    ) {

        VBox card = new VBox(14);

        card.setPadding(
                new Insets(22)
        );

        card.setPrefWidth(350);

        card.setMinHeight(190);

        card.setStyle(
                "-fx-background-color: " + theme.cardBackground() + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: " + theme.borderColor() + ";" +
                        "-fx-border-radius: 14;"
        );


        Label title = new Label(titleText);

        title.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        Label description = new Label(descriptionText);

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        Button openButton = new Button(buttonText);

        openButton.getStyleClass().add("primary-button");

        openButton.setOnAction(e -> action.run());


        card.getChildren().addAll(
                title,
                description,
                openButton
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }


    // =========================
    // LOAD MANAGEMENT FXML
    // =========================

    private void loadManagementPage(String fxmlPath) {

        if (!isEmployer()) {

            root.setCenter(
                    buildErrorView("Access denied.")
            );

            return;
        }


        try {

            URL fxmlUrl = getClass().getResource(fxmlPath);

            if (fxmlUrl == null) {

                throw new IllegalStateException(
                        "FXML file not found: " + fxmlPath
                );
            }


            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            Parent page = loader.load();

            root.setCenter(page);

        } catch (IOException | RuntimeException exception) {

            exception.printStackTrace();

            root.setCenter(
                    buildErrorView(
                            "Could not load the requested management page."
                    )
            );
        }
    }


    // =========================
    // ERROR VIEW
    // =========================

    private Node buildErrorView(String message) {

        VBox box = new VBox(12);

        box.setPadding(new Insets(30));

        box.setAlignment(Pos.CENTER);

        box.setStyle(
                "-fx-background-color: " + theme.appBackground() + ";"
        );


        Label title = new Label("Unable to Open Page");

        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        Label description = new Label(message);

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        box.getChildren().addAll(
                title,
                description
        );

        return box;
    }


    // =========================
    // PLACEHOLDER SECTIONS
    // =========================

    private Node buildPlaceholderSection(String sectionName) {

        VBox box = new VBox(18);

        box.setPadding(
                new Insets(24, 28, 24, 28)
        );

        box.setStyle(
                "-fx-background-color: " + theme.appBackground() + ";"
        );


        Label title = new Label(sectionName);

        title.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        Label subtitle = new Label(
                "This route is connected and ready for feature integration."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        VBox headerGroup = new VBox(4, title, subtitle);


        VBox card = new VBox(22);

        card.setPadding(new Insets(20));

        card.setMinHeight(175);

        card.setStyle(
                "-fx-background-color: " + theme.cardBackground() + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + theme.borderColor() + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;"
        );


        HBox cardTop = new HBox();

        cardTop.setAlignment(Pos.CENTER_LEFT);


        Label cardTitle = new Label(sectionName);

        cardTitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);


        Label badge = new Label("Pending Integration");

        badge.setPadding(
                new Insets(4, 10, 4, 10)
        );

        badge.setStyle(
                "-fx-background-color: " + theme.badgeBackground() + ";" +
                        "-fx-text-fill: " + theme.textMuted() + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-background-radius: 12;"
        );


        cardTop.getChildren().addAll(
                cardTitle,
                spacer,
                badge
        );


        String slug = sectionName.toLowerCase().replace(" ", "-");

        Label placeholderNote = new Label(
                "Placeholder view for " + slug +
                        ". Team member can replace this template when ready."
        );

        placeholderNote.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );

        placeholderNote.setMaxWidth(Double.MAX_VALUE);

        placeholderNote.setAlignment(Pos.CENTER);


        card.getChildren().addAll(
                cardTop,
                placeholderNote
        );

        box.getChildren().addAll(
                headerGroup,
                card
        );

        return box;
    }


    // =========================
    // NAVIGATION BUTTON STYLES
    // =========================

    private void updateNavButtonsStyle() {

        for (Button btn : navButtons) {

            String[] meta = (String[]) btn.getUserData();

            boolean active = meta[0].equals(currentRoute);

            btn.setStyle(
                    "-fx-background-color: " +
                            (active ? theme.activeNavBackground() : "transparent") + ";" +

                            "-fx-text-fill: " +
                            (active ? "#FFFFFF" : "#E5D8CE") + ";" +

                            "-fx-font-size: 13px;" +

                            "-fx-font-weight: " +
                            (active ? "bold" : "normal") + ";" +

                            "-fx-background-radius: 8;" +

                            "-fx-cursor: hand;"
            );
        }
    }


    // =========================
    // THEME
    // =========================

    private void applyThemeStyles() {

        root.setStyle(
                "-fx-background-color: " + theme.appBackground() + ";"
        );


        header.setStyle(
                "-fx-background-color: " + theme.headerBackground() + ";" +
                        "-fx-border-color: transparent transparent " +
                        theme.borderColor() + " transparent;" +
                        "-fx-border-width: 0 0 1 0;"
        );


        toggleSidebarBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-cursor: hand;"
        );


        searchField.setStyle(
                "-fx-background-color: " + theme.inputBackground() + ";" +
                        "-fx-text-fill: " + theme.textPrimary() + ";" +
                        "-fx-prompt-text-fill: " + theme.textMuted() + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 7 12;" +
                        "-fx-font-size: 12px;"
        );


        searchHintLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        themeToggleBtn.setText(
                theme.isDarkMode() ? "☀" : "☼"
        );

        themeToggleBtn.setStyle(
                "-fx-background-color: " + theme.inputBackground() + ";" +
                        "-fx-text-fill: " + theme.textPrimary() + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 6 10;" +
                        "-fx-cursor: hand;"
        );


        userNameLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textPrimary() + ";"
        );


        userRoleLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + theme.textMuted() + ";"
        );


        sidebar.setStyle(
                "-fx-background-color: " + theme.sidebarBackground() + ";"
        );


        brandTitleLabel.setStyle(
                "-fx-text-fill: #FFFFFF;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );


        brandSubLabel.setStyle(
                "-fx-text-fill: " + theme.sidebarGroupLabel() + ";" +
                        "-fx-font-size: 9px;" +
                        "-fx-font-weight: bold;"
        );


        for (Label grp : groupLabels) {

            grp.setStyle(
                    "-fx-font-size: 10px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + theme.sidebarGroupLabel() + ";"
            );
        }


        logoutBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E5D8CE;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );


        updateNavButtonsStyle();
    }
}