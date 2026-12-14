package com.makanak.cafe;

import com.makanak.person3.Employee;
import com.makanak.person3.LoginView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;

public class App extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        loadCustomFonts();
        showLoginScreen();

        primaryStage.setTitle("Makanak Café Management System");
        primaryStage.show();
    }

    private void showLoginScreen() {

        LoginView loginView = new LoginView(
                employee -> showMainScreen(employee)
        );

        Scene scene = new Scene(loginView, 950, 600);

        applyStylesheet(scene);

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
    }

    private void showMainScreen(Employee employee) {

        MainView mainView = new MainView(
                employee,
                this::showLoginScreen
        );

        Parent root = mainView.build();

        Scene scene = new Scene(root, 1100, 700);

        applyStylesheet(scene);

        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
    }

    private void applyStylesheet(Scene scene) {

        URL cssUrl = getClass().getResource("/style.css");

        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private void loadCustomFonts() {

        String[] fontPaths = {
                "/fonts/Poppins-Regular.ttf",
                "/fonts/Poppins-Medium.ttf",
                "/fonts/Poppins-SemiBold.ttf",
                "/fonts/Poppins-Bold.ttf"
        };

        for (String path : fontPaths) {

            try (InputStream is = getClass().getResourceAsStream(path)) {

                if (is != null) {
                    Font.loadFont(is, 14);
                }

            } catch (Exception ignored) {
                // Fallback to system/CSS fonts if a variant isn't present
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}