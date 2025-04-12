package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    public static void show(Stage primaryStage) {
        Label emailLabel = new Label("E-mail:");
        TextField emailField = new TextField();

        Label passLabel = new Label("Hasło:");
        PasswordField passwordField = new PasswordField();

        Button loginButton = new Button("Zaloguj");

        Label messageLabel = new Label();

        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pass = passwordField.getText();

            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                messageLabel.setText("Niepoprawny adres e-mail.");
                return;
            }

            if (pass.length() < 6) {
                messageLabel.setText("Hasło musi mieć co najmniej 6 znaków.");
                return;
            }

            UzytkownikDAO dao = new UzytkownikDAO();
            boolean poprawne = dao.czyPoprawneLogowanie(email, pass);
            if (poprawne) {
                messageLabel.setText("Zalogowano pomyślnie!");
                DashboardView.show(primaryStage, email);
            } else {
                messageLabel.setText("Nieprawidłowy e-mail lub hasło.");
            }

        });



        VBox layout = new VBox(10, emailLabel, emailField, passLabel, passwordField, loginButton, messageLabel);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 350, 250);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Logowanie");
        primaryStage.show();
    }
}
