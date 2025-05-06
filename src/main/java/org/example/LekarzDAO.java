package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LekarzDAO {
    private Connection connection;

    public LekarzDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public LekarzDAO(Connection connection) {
        this.connection = connection;
    }

    public Lekarz findById(int id) {
        String sql = "SELECT l.id_lekarza, u.imie, u.nazwisko, l.specjalizacja " +
                "FROM lekarz l JOIN uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika " +
                "WHERE l.id_lekarza = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Lekarz(
                        rs.getInt("id_lekarza"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("specjalizacja")
                );
            }
        } catch (SQLException e) {
            System.out.println("Błąd findById: " + e.getMessage());
        }
        return null;
    }

    public List<Lekarz> getAll() {
        List<Lekarz> lekarze = new ArrayList<>();
        String sql = "SELECT l.id_lekarza, u.imie, u.nazwisko, l.specjalizacja " +
                "FROM lekarz l JOIN uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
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
            System.out.println("Błąd getAll: " + e.getMessage());
        }
        return lekarze;
    }

    public boolean insert(Lekarz lekarz) {
        String sql = "INSERT INTO lekarz (id_uzytkownika, specjalizacja) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, lekarz.getIdUzytkownika());
            stmt.setString(2, lekarz.getSpecjalizacja());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd insert: " + e.getMessage());
            return false;
        }
    }

    public int getLekarzIdByEmail(String email) {
        String query = "SELECT l.id_lekarza FROM lekarz l " +
                "JOIN uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika WHERE u.email = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id_lekarza");
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania id lekarza po emailu: " + e.getMessage());
        }

        return -1;
    }

    // ALIASY dla GUI (wymagane przez AdminDashboardView, DashboardView itd.)
    public List<Lekarz> getAllLekarze() {
        return getAll();
    }

    public boolean dodajLekarza(Lekarz lekarz) {
        return insert(lekarz);
    }

    public boolean dodajLekarza(int idUzytkownika, String specjalizacja) {
        Lekarz lekarz = new Lekarz(idUzytkownika, specjalizacja);
        return insert(lekarz);
    }

    public Lekarz getLekarzById(int idLekarza) {
        String sql = "SELECT l.id_lekarza, u.imie, u.nazwisko, l.specjalizacja " +
                "FROM lekarz l JOIN uzytkownik u ON l.id_uzytkownika = u.id_uzytkownika " +
                "WHERE l.id_lekarza = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Lekarz(
                        rs.getInt("id_lekarza"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("specjalizacja")
                );
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania lekarza: " + e.getMessage());
        }

        return null;
    }
}
