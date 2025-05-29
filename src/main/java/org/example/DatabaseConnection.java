package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.SQLException;
    import java.sql.Statement;

public class DatabaseConnection {

    private static final String BASE_URL = "jdbc:mysql://127.0.0.1:3306/";
    private static final String DB_NAME = "przychodnia";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Metoda do nawiązywania połączenia z bazą danych
    public static Connection connect() {
        try {
            // Najpierw próbujemy połączyć się z konkretną bazą danych
            return DriverManager.getConnection(BASE_URL + DB_NAME, USER, PASSWORD);
        } catch (SQLException e) {
            // Jeśli nie udało się połączyć, próbujemy utworzyć bazę danych
            try {
                // Łączymy się z serwerem MySQL bez wskazywania bazy danych
                Connection connection = DriverManager.getConnection(BASE_URL, USER, PASSWORD);

                // Tworzymy bazę danych
                Statement statement = connection.createStatement();
                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                statement.close();

                // Zamykamy połączenie i łączymy się ponownie, tym razem z utworzoną bazą
                connection.close();
                return DriverManager.getConnection(BASE_URL + DB_NAME, USER, PASSWORD);
            } catch (SQLException ex) {
                System.out.println("Nie można utworzyć bazy danych: " + ex.getMessage());
                ex.printStackTrace();
                return null;
            }
        }
    }
}
