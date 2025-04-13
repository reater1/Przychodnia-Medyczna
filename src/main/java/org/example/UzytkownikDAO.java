package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UzytkownikDAO {

    private Connection connection;

    public UzytkownikDAO() {
        this.connection = DatabaseConnection.connect();
    }

    // Metoda do pobierania wszystkich użytkowników (np. do testów/admina)
    public void getUzytkownicy() {
        try {
            String sql = "SELECT * FROM uzytkownik";
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String imie = resultSet.getString("imie");
                String nazwisko = resultSet.getString("nazwisko");
                System.out.println(imie + " " + nazwisko);
            }
        } catch (SQLException e) {
            System.out.println("Błąd wykonania zapytania: " + e.getMessage());
        }
    }

    // Sprawdzenie poprawności logowania
    public boolean czyPoprawneLogowanie(String email, String haslo) {
        String sql = "SELECT * FROM uzytkownik WHERE email = ? AND haslo = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, haslo);
            ResultSet rs = stmt.executeQuery();

            return rs.next(); // jeśli znaleziono użytkownika
        } catch (SQLException e) {
            System.out.println("Błąd logowania: " + e.getMessage());
            return false;
        }
    }

    // Pobranie roli użytkownika na podstawie e-maila
    public String pobierzRole(String email) {
        String sql = "SELECT rola FROM uzytkownik WHERE email = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("rola");
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy pobieraniu roli: " + e.getMessage());
        }

        return null;
    }
}
