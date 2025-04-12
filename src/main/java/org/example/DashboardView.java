package org.example;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class DashboardView {

    public static void show(Stage primaryStage, String username) {
        Label welcomeLabel = new Label("Witaj, " + username + "! 👋");

        StackPane root = new StackPane(welcomeLabel);
        Scene scene = new Scene(root, 400, 200);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Dashboard");
        primaryStage.show();
    }
}
