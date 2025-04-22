package org.example;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class WizytaDAO {
    private Connection connection;

    public WizytaDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public boolean dodajWizyte(Wizyta wizyta) {
        String query = "INSERT INTO Wizyta (id_pacjenta, id_lekarza, data_wizyty) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, wizyta.getIdPacjenta());
            pstmt.setInt(2, wizyta.getIdLekarza());
            pstmt.setTimestamp(3, Timestamp.valueOf(wizyta.getDataWizyty()));

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Wizyta> getWizytyLekarza(int idLekarza, LocalDateTime startDate, LocalDateTime endDate) {
        List<Wizyta> wizyty = new ArrayList<>();
        String query = "SELECT * FROM Wizyta WHERE id_lekarza = ? AND data_wizyty BETWEEN ? AND ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, idLekarza);
            pstmt.setTimestamp(2, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(3, Timestamp.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return wizyty;
    }

    public List<Wizyta> getWizytyPacjenta(int idPacjenta) {
        List<Wizyta> wizyty = new ArrayList<>();
        String sql = "SELECT * FROM Wizyta WHERE id_pacjenta = ? ORDER BY data_wizyty DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPacjenta);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy pobieraniu wizyt: " + e.getMessage());
        }

        return wizyty;
    }

    public boolean usunWizyte(int idWizyty) {
        String sql = "DELETE FROM Wizyta WHERE id_wizyty = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWizyty);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd przy usuwaniu wizyty: " + e.getMessage());
            return false;
        }
    }

    public LocalDateTime znajdzNajblizszyWolnyTermin(int idLekarza, LocalDateTime odKiedy) {
        // Standardowe godziny pracy (8:00-16:00)
        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime endTime = LocalTime.of(16, 0);

        // Jeśli podana data jest w przeszłości, zaczynamy od teraz
        if (odKiedy.isBefore(LocalDateTime.now())) {
            odKiedy = LocalDateTime.now();
        }

        // Sprawdź czy obecna godzina jest w godzinach pracy
        if (odKiedy.toLocalTime().isBefore(startTime)) {
            odKiedy = odKiedy.toLocalDate().atTime(startTime);
        } else if (odKiedy.toLocalTime().isAfter(endTime)) {
            odKiedy = odKiedy.toLocalDate().plusDays(1).atTime(startTime);
        }

        // Zaokrąglij do najbliższej pełnej pół godziny
        int minute = odKiedy.getMinute();
        if (minute < 30 && minute > 0) {
            odKiedy = odKiedy.withMinute(30).withSecond(0).withNano(0);
        } else if (minute > 30) {
            odKiedy = odKiedy.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        }

        LocalDateTime sprawdzanaData = odKiedy;

        // Sprawdź najbliższe 30 dni
        for (int i = 0; i < 30; i++) {
            // Pobierz wszystkie wizyty lekarza w danym dniu
            LocalDateTime startDate = sprawdzanaData.toLocalDate().atStartOfDay();
            LocalDateTime endDate = sprawdzanaData.toLocalDate().atTime(23, 59, 59);

            List<Wizyta> wizyty = getWizytyLekarza(idLekarza, startDate, endDate);

            // Generuj możliwe terminy w danym dniu
            for (LocalTime time = sprawdzanaData.toLocalTime();
                 time.isBefore(endTime);
                 time = time.plusMinutes(30)) {

                LocalDateTime potencjalnyTermin = sprawdzanaData.toLocalDate().atTime(time);

                // Pomijaj terminy w przeszłości
                if (potencjalnyTermin.isBefore(LocalDateTime.now())) {
                    continue;
                }

                // Sprawdź czy termin jest wolny
                boolean zajety = wizyty.stream()
                        .anyMatch(w -> w.getDataWizyty().equals(potencjalnyTermin));

                if (!zajety) {
                    return potencjalnyTermin;
                }
            }

            // Przejdź do następnego dnia
            sprawdzanaData = sprawdzanaData.toLocalDate().plusDays(1).atTime(startTime);
        }

        return null; // Nie znaleziono wolnego terminu w ciągu 30 dni
    }

    // Metoda pomocnicza do sprawdzania czy termin jest zajęty
    private boolean czyTerminZajety(int idLekarza, LocalDateTime data) {
        String query = "SELECT COUNT(*) FROM Wizyta WHERE id_lekarza = ? AND data_wizyty = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, idLekarza);
            pstmt.setTimestamp(2, Timestamp.valueOf(data));

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return true; // Zakładamy że termin jest zajęty jeśli wystąpił błąd
        }
    }
}