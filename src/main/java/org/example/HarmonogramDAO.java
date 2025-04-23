package org.example;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HarmonogramDAO {
    private Connection connection;

    public HarmonogramDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public boolean dodajHarmonogram(int idLekarza, LocalDate data, LocalTime godzinaStart, LocalTime godzinaKoniec) {
        String sql = "INSERT INTO Harmonogram (id_lekarza, data, godzina_start, godzina_koniec) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            stmt.setDate(2, Date.valueOf(data));
            stmt.setTime(3, Time.valueOf(godzinaStart));
            stmt.setTime(4, Time.valueOf(godzinaKoniec));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd przy dodawaniu harmonogramu: " + e.getMessage());
            return false;
        }
    }

    public boolean usunHarmonogram(int idLekarza, LocalDate data) {
        String sql = "DELETE FROM Harmonogram WHERE id_lekarza = ? AND data = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            stmt.setDate(2, Date.valueOf(data));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd przy usuwaniu harmonogramu: " + e.getMessage());
            return false;
        }
    }

    public List<Harmonogram> getHarmonogramLekarza(int idLekarza) {
        List<Harmonogram> harmonogram = new ArrayList<>();
        String sql = "SELECT * FROM Harmonogram WHERE id_lekarza = ? ORDER BY data";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Harmonogram h = new Harmonogram(
                        rs.getInt("id_harmonogramu"),
                        rs.getInt("id_lekarza"),
                        rs.getDate("data").toLocalDate(),
                        rs.getTime("godzina_start").toLocalTime(),
                        rs.getTime("godzina_koniec").toLocalTime()
                );
                harmonogram.add(h);
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy pobieraniu harmonogramu: " + e.getMessage());
        }

        return harmonogram;
    }

    public boolean czyLekarzPracuje(int idLekarza, LocalDate data) {
        String sql = "SELECT COUNT(*) FROM Harmonogram WHERE id_lekarza = ? AND data = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            stmt.setDate(2, Date.valueOf(data));

            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("Błąd przy sprawdzaniu harmonogramu: " + e.getMessage());
            return false;
        }
    }

    public LocalTime[] getGodzinyPracy(int idLekarza, LocalDate data) {
        String sql = "SELECT godzina_start, godzina_koniec FROM Harmonogram WHERE id_lekarza = ? AND data = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idLekarza);
            stmt.setDate(2, Date.valueOf(data));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new LocalTime[] {
                        rs.getTime("godzina_start").toLocalTime(),
                        rs.getTime("godzina_koniec").toLocalTime()
                };
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy pobieraniu godzin pracy: " + e.getMessage());
        }

        return null;
    }
}