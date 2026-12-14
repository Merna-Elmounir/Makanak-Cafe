package com.makanak.person3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

public class LoginView extends BorderPane {

    private TextField usernameField;
    private PasswordField passwordField;
    private TextField visiblePasswordField;
    private Label messageLabel;

    private LoginController loginController = new LoginController();
    private AuthenticationService authenticationService = new AuthenticationService();

    private Consumer<Employee> onLoginSuccess;

    public LoginView() {
        this(employee -> {});
    }

    public LoginView(Consumer<Employee> onLoginSuccess) {

        this.onLoginSuccess = onLoginSuccess;

        HBox mainLayout = new HBox();
        mainLayout.setPrefSize(950, 600);

        // Left Side
        VBox branding = new VBox(20);
        branding.setAlignment(Pos.CENTER);
        branding.setPrefWidth(380);
        branding.setStyle("-fx-background-color: #38251F;");

        Label logo = new Label("MAKANAK");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 34));
        logo.setStyle("-fx-text-fill: #F5EFE5;");

        Label subtitle = new Label("CAFE MANAGEMENT SYSTEM");
        subtitle.setStyle("-fx-text-fill: #B98250; -fx-font-size: 13px;");

        Label welcome = new Label("Welcome Back!");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        welcome.setStyle("-fx-text-fill: #FFFCF7;");

        Label description = new Label(
                "Manage your café operations\nwith ease and efficiency."
        );
        description.setStyle(
                "-fx-text-fill: #E7D9C6;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-alignment: center;"
        );
        description.setAlignment(Pos.CENTER);

        branding.getChildren().addAll(
                logo, subtitle, new Region(), welcome, description
        );

        // Right Side
        VBox loginSection = new VBox(18);
        loginSection.setAlignment(Pos.CENTER);
        loginSection.setPadding(new Insets(50));
        loginSection.setPrefWidth(570);
        loginSection.setStyle("-fx-background-color: #F5EFE5;");

        Label title = new Label("Sign In");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #38251F;");

        Label instruction = new Label("Enter your account details to continue");
        instruction.setStyle("-fx-text-fill: #777777; -fx-font-size: 13px;");

        // Username
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-text-fill: #38251F; -fx-font-weight: bold;");

        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(42);
        usernameField.setMaxWidth(350);

        // Password
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-text-fill: #38251F; -fx-font-weight: bold;");

        passwordField = new PasswordField();
        visiblePasswordField = new TextField();

        passwordField.setPromptText("Enter your password");
        visiblePasswordField.setPromptText("Enter your password");

        passwordField.textProperty().bindBidirectional(
                visiblePasswordField.textProperty()
        );

        passwordField.setPrefHeight(42);
        visiblePasswordField.setPrefHeight(42);

        passwordField.setMaxWidth(350);
        visiblePasswordField.setMaxWidth(350);

        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        Button showPasswordButton = new Button("Show");
        showPasswordButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #B98250;" +
                        "-fx-cursor: hand;"
        );

        showPasswordButton.setOnAction(e -> {

            boolean show = !visiblePasswordField.isVisible();

            visiblePasswordField.setVisible(show);
            visiblePasswordField.setManaged(show);

            passwordField.setVisible(!show);
            passwordField.setManaged(!show);

            showPasswordButton.setText(show ? "Hide" : "Show");
        });

        StackPane passwordStack = new StackPane(
                passwordField, visiblePasswordField
        );

        HBox passwordBox = new HBox(8, passwordStack, showPasswordButton);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);

        // Login Button
        Button loginButton = new Button("LOGIN");
        loginButton.setPrefHeight(45);
        loginButton.setMaxWidth(350);
        loginButton.setStyle(
                "-fx-background-color: #38251F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );

        // Message
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        messageLabel.setStyle("-fx-text-fill: #B65345;");

        loginButton.setOnAction(e -> validateLogin());

        passwordField.setOnAction(e -> validateLogin());
        visiblePasswordField.setOnAction(e -> validateLogin());

        loginSection.getChildren().addAll(
                title,
                instruction,
                new Region(),
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordBox,
                loginButton,
                messageLabel
        );

        mainLayout.getChildren().addAll(branding, loginSection);

        setCenter(mainLayout);
    }

    // Login Validation and Authentication
    private void validateLogin() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        String errorMessage = loginController.validateLogin(username, password);

        if (errorMessage != null) {
            messageLabel.setStyle("-fx-text-fill: #B65345;");
            messageLabel.setText(errorMessage);
            return;
        }

        Employee employee = authenticationService.authenticate(username, password);

        if (employee == null) {
            messageLabel.setStyle("-fx-text-fill: #B65345;");
            messageLabel.setText(
                    "Invalid username or password, or account is inactive."
            );
            return;
        }

        String dashboard = loginController.completeLogin(
                employee.getEmployeeId(),
                employee.getUsername(),
                employee.getRole()
        );

        if (dashboard == null) {
            messageLabel.setStyle("-fx-text-fill: #B65345;");
            messageLabel.setText("Invalid employee role.");
            return;
        }

        messageLabel.setStyle("-fx-text-fill: #2E7D32;");
        messageLabel.setText("Login successful!");

        onLoginSuccess.accept(employee);
    }
}