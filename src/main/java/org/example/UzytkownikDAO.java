package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
    public boolean dodajUzytkownika(String imie, String nazwisko, String email, String haslo, String rola) {
        String sql = "INSERT INTO Uzytkownik (imie, nazwisko, email, haslo, rola) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, imie);
            stmt.setString(2, nazwisko);
            stmt.setString(3, email);
            stmt.setString(4, haslo);
            stmt.setString(5, rola);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania użytkownika: " + e.getMessage());
            return false;
        }
    }

    public int pobierzIdUzytkownika(String email) {
        String sql = "SELECT id_uzytkownika FROM Uzytkownik WHERE email = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id_uzytkownika");
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania ID użytkownika: " + e.getMessage());
        }

        return -1;
    }
    public List<Uzytkownik> getAllUzytkownicy() {
        List<Uzytkownik> uzytkownicy = new ArrayList<>();
        String sql = "SELECT * FROM Uzytkownik";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Uzytkownik uzytkownik = new Uzytkownik(
                        rs.getInt("id_uzytkownika"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("email"),
                        rs.getString("haslo"),
                        rs.getString("rola")
                );
                uzytkownicy.add(uzytkownik);
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania użytkowników: " + e.getMessage());
        }

        return uzytkownicy;
    }

    public boolean usunUzytkownika(int id) {
        String sql = "DELETE FROM Uzytkownik WHERE id_uzytkownika = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd usuwania użytkownika: " + e.getMessage());
            return false;
        }
    }
    public UzytkownikDAO(Connection connection) {
        this.connection = connection;
    }

}
