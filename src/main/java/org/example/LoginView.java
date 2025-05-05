package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LoginView {

    public static void show(Stage primaryStage) {
        Label clinicLabel = new Label("PRZYCHODNIA");
        clinicLabel.setFont(new Font("Arial Black", 28));
        clinicLabel.setTextFill(Color.WHITE);

        VBox leftPane = new VBox(clinicLabel);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPrefWidth(300);
        leftPane.setStyle("-fx-background-color: #2980b9;");
        leftPane.setPadding(new Insets(20));

        Label titleLabel = new Label("Zaloguj się");
        titleLabel.setFont(new Font("Arial", 22));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label emailLabel = new Label("E-mail:");
        TextField emailField = new TextField();
        emailField.setPromptText("Wpisz e-mail");

        Label passLabel = new Label("Hasło:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Wpisz hasło");

        Button loginButton = new Button("Zaloguj");
        loginButton.setPrefWidth(200);
        loginButton.setFont(new Font(14));
        loginButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        loginButton.setEffect(new DropShadow());
        passwordField.setOnAction(e -> loginButton.fire());
        emailField.setOnAction(e -> loginButton.fire());

        Label messageLabel = new Label();
        messageLabel.setTextFill(Color.RED);

        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pass = passwordField.getText();

            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                messageLabel.setText("Niepoprawny adres e-mail.");
                return;
            }

            if (pass.length() < 2) {
                messageLabel.setText("Hasło musi mieć co najmniej 2 znaki.");
                return;
            }

            UzytkownikDAO dao = new UzytkownikDAO();
            boolean poprawne = dao.czyPoprawneLogowanie(email, pass);
            if (poprawne) {
                String rola = dao.pobierzRole(email);
                messageLabel.setText("Zalogowano pomyślnie!");

                switch (rola) {
                    case "Lekarz":
                        LekarzDAO lekarzDAO = new LekarzDAO();
                        int idLekarza = lekarzDAO.getLekarzIdByEmail(email);
                        new LekarzDashboardView().show(primaryStage, email, idLekarza);
                        break;
                    case "Administrator":
                        AdminDashboardView.show(primaryStage, email);
                        break;
                    case "Recepcjonista":
                        DashboardView.show(primaryStage, email);
                        break;
                    default:
                        messageLabel.setText("Nieznana rola użytkownika.");
                        break;
                }
            } else {
                messageLabel.setText("Nieprawidłowy e-mail lub hasło.");
            }
        });

        VBox loginForm = new VBox(10, titleLabel, emailLabel, emailField, passLabel, passwordField, loginButton, messageLabel);
        loginForm.setAlignment(Pos.CENTER_LEFT);
        loginForm.setPadding(new Insets(30));
        loginForm.setMaxWidth(400);
        loginForm.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");

        StackPane loginContainer = new StackPane(loginForm);
        loginContainer.setAlignment(Pos.CENTER);
        loginContainer.setPadding(new Insets(20));

        HBox root = new HBox(leftPane, loginContainer);
        Scene scene = new Scene(root, 625, 400);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Przychodnia");
        primaryStage.setResizable(false);
        primaryStage.setFullScreen(false);
        primaryStage.setFullScreenExitHint("");
        primaryStage.setMaximized(false);
        primaryStage.show();
    }
}
