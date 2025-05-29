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
                System.out.println("Inicjalizacja i aktualizacja struktury bazy danych...");
                DatabaseInitializer.initializeDatabase(conn);
                System.out.println("Struktura bazy danych zaktualizowana pomyślnie!");
                System.out.println("Odpłatność dla tabletek na nadciśnienie została ustawiona na 30%.");
                System.out.println("Odpłatność dla maści przeciwzapalnej została zaktualizowana na 50%.");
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
