package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LekarzDashboardView {

    public static void show(Stage primaryStage, String email) {
        Label greetingLabel = new Label("Witaj lekarzu!");
        Label emailLabel = new Label("Zalogowany jako: " + email);

        VBox layout = new VBox(20, greetingLabel, emailLabel);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Panel Lekarza");
        primaryStage.show();
    }
}
