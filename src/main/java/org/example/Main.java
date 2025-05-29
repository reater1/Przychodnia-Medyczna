package org.example;

import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.Connection;

public class Main extends Application {

    // Możemy trzymać połączenie jako pole statyczne, żeby było dostępne globalnie
    public static Connection conn;

    @Override
    public void start(Stage primaryStage) {
        // Uruchamiamy widok logowania
        LoginView.show(primaryStage);
    }

    public static void main(String[] args) {
        try {
            // Inicjalizacja połączenia z bazą danych
            conn = DatabaseConnection.connect();

            if (conn != null) {
                System.out.println("Połączenie z bazą danych działa!");
                DatabaseInitializer.initializeDatabase(conn);
            } else {
                System.out.println("Błąd połączenia z bazą danych!");
            }
        } catch (Exception e) {
            System.out.println("Wystąpił błąd podczas inicjalizacji bazy danych: " + e.getMessage());
            e.printStackTrace();
        }

        // Start JavaFX
        launch(args);
    }
}
