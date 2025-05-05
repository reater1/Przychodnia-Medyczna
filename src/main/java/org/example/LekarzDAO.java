package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LekarzDAO {
    private Connection connection;

    public LekarzDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public List<Lekarz> getAllLekarze() {
        List<Lekarz> lekarze = new ArrayList<>();
        String query = "SELECT l.id_lekarza, u.imie, u.nazwisko, l.specjalizacja " +
                "FROM Lekarz l JOIN Uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Lekarz lekarz = new Lekarz(
                        rs.getInt("id_lekarza"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("specjalizacja")
                );
                lekarze.add(lekarz);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lekarze;
    }
    public int getLekarzIdByEmail(String email) {
        String query = "SELECT l.id_lekarza FROM Lekarz l JOIN Uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika WHERE u.email = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id_lekarza");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // lub rzuć wyjątek jeśli nie znajdzie lekarza
    }
    public boolean dodajLekarza(int idUzytkownika, String specjalizacja) {
        String sql = "INSERT INTO Lekarz (id_uzytkownika, specjalizacja) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idUzytkownika);
            stmt.setString(2, specjalizacja);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania lekarza: " + e.getMessage());
            return false;
        }
    }
}