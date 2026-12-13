package com.makanak.cafe;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        loadCustomFonts();

        MainView mainView = new MainView();
        Scene scene = new Scene(mainView.build(), 1100, 700);

        URL cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Makanak Café Management System");
        stage.setScene(scene);
        stage.show();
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