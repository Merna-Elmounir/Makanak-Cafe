package com.makanak.person3;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginPreview extends Application {

    @Override
    public void start(Stage stage) {

        LoginView loginView = new LoginView();

        Scene scene = new Scene(loginView, 950, 600);

        stage.setTitle("Makanak Café - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}