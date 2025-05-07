package org.example;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class WizytaDAO {
    private Connection connection;


    public WizytaDAO() {
        this.connection = DatabaseConnection.connect();
    }
    public WizytaDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean dodajWizyte(Wizyta wizyta) {
        String query = "INSERT INTO Wizyta (id_pacjenta, id_lekarza, data_wizyty, notatki) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, wizyta.getIdPacjenta());
            pstmt.setInt(2, wizyta.getIdLekarza());
            pstmt.setTimestamp(3, Timestamp.valueOf(wizyta.getDataWizyty()));
            pstmt.setString(4, wizyta.getNotatki());  // <--- dodane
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
                wizyta.setNotatki(rs.getString("notatki"));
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
        HarmonogramDAO harmonogramDAO = new HarmonogramDAO();

        // Jeśli podana data jest w przeszłości, zaczynamy od teraz
        if (odKiedy.isBefore(LocalDateTime.now())) {
            odKiedy = LocalDateTime.now();
        }

        // Sprawdźmy najbliższe 30 dni
        for (int i = 0; i < 30; i++) {
            LocalDate sprawdzanaData = odKiedy.toLocalDate().plusDays(i);

            // Sprawdź czy lekarz pracuje w tym dniu
            if (!harmonogramDAO.czyLekarzPracuje(idLekarza, sprawdzanaData)) {
                continue;
            }

            // Pobierz godziny pracy lekarza w tym dniu
            LocalTime[] godzinyPracy = harmonogramDAO.getGodzinyPracy(idLekarza, sprawdzanaData);
            if (godzinyPracy == null) {
                continue;
            }

            LocalTime startTime = godzinyPracy[0];
            LocalTime endTime = godzinyPracy[1];

            // Jeśli to pierwszy dzień, zaczynamy od aktualnej godziny lub godziny rozpoczęcia pracy
            LocalTime startTimeForDay = (sprawdzanaData.equals(odKiedy.toLocalDate()))
                    ? odKiedy.toLocalTime().isAfter(startTime) ? odKiedy.toLocalTime() : startTime
                    : startTime;

            // Zaokrąglij do najbliższej pełnej pół godziny
            int minute = startTimeForDay.getMinute();
            if (minute < 30 && minute > 0) {
                startTimeForDay = startTimeForDay.withMinute(30).withSecond(0).withNano(0);
            } else if (minute > 30) {
                startTimeForDay = startTimeForDay.plusHours(1).withMinute(0).withSecond(0).withNano(0);
            }

            // Pobierz wszystkie wizyty lekarza w danym dniu
            LocalDateTime startDate = sprawdzanaData.atStartOfDay();
            LocalDateTime endDate = sprawdzanaData.atTime(23, 59, 59);
            List<Wizyta> wizyty = getWizytyLekarza(idLekarza, startDate, endDate);

            // Sprawdź każdą możliwą godzinę wizyty
            for (LocalTime time = startTimeForDay;
                 time.isBefore(endTime);
                 time = time.plusMinutes(30)) {

                LocalDateTime potencjalnyTermin = sprawdzanaData.atTime(time);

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
        }

        return null; // Nie znaleziono wolnego terminu w ciągu 30 dni
    }

    public class WynikWyszukiwania {
        private Lekarz lekarz;
        private LocalDateTime termin;

        public WynikWyszukiwania(Lekarz lekarz, LocalDateTime termin) {
            this.lekarz = lekarz;
            this.termin = termin;
        }

        public Lekarz getLekarz() {
            return lekarz;
        }

        public LocalDateTime getTermin() {
            return termin;
        }
    }

    public WynikWyszukiwania znajdzNajblizszyWolnyTerminDlaSpecjalizacji(String specjalizacja, LocalDateTime odKiedy) {
        LekarzDAO lekarzDAO = new LekarzDAO();
        List<Lekarz> lekarzeSpecjalisci = lekarzDAO.getAllLekarze().stream()
                .filter(lekarz -> lekarz.getSpecjalizacja().equalsIgnoreCase(specjalizacja))
                .collect(Collectors.toList());

        if (lekarzeSpecjalisci.isEmpty()) {
            return null; // Brak lekarzy o podanej specjalizacji
        }

        // Mapa przechowująca lekarza i jego najbliższy wolny termin
        Map<Lekarz, LocalDateTime> dostepneTerminy = new HashMap<>();

        // Sprawdź dostępne terminy dla każdego lekarza o danej specjalizacji
        for (Lekarz lekarz : lekarzeSpecjalisci) {
            LocalDateTime najblizszy = znajdzNajblizszyWolnyTermin(lekarz.getId(), odKiedy);
            if (najblizszy != null) {
                dostepneTerminy.put(lekarz, najblizszy);
            }
        }

        if (dostepneTerminy.isEmpty()) {
            return null; // Żaden lekarz nie ma dostępnych terminów
        }

        // Znajdź lekarza z najwcześniejszym wolnym terminem
        Map.Entry<Lekarz, LocalDateTime> najszybszyTermin = dostepneTerminy.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElse(null);

        if (najszybszyTermin == null) {
            return null;
        }

        return new WynikWyszukiwania(najszybszyTermin.getKey(), najszybszyTermin.getValue());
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
            return true; // Zakładamy że termin jest zajęty
        }
    }
    public List<Wizyta> getNadchodzaceWizytyDlaLekarza(int idLekarza) {
        List<Wizyta> wizyty = new ArrayList<>();
        String query = "SELECT w.*, p.imie, p.nazwisko FROM Wizyta w " +
                "JOIN Pacjent p ON w.id_pacjenta = p.id_pacjenta " +
                "WHERE w.id_lekarza = ? AND w.data_wizyty >= NOW() " +
                "ORDER BY w.data_wizyty ASC";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, idLekarza);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyta.setPacjentImieNazwisko(rs.getString("imie") + " " + rs.getString("nazwisko"));
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return wizyty;
    }
    public List<Wizyta> getWizytyDlaLekarza(int idLekarza) {
        List<Wizyta> wizyty = new ArrayList<>();
        String query = "SELECT w.*, p.imie, p.nazwisko FROM Wizyta w " +
                "JOIN Pacjent p ON w.id_pacjenta = p.id_pacjenta " +
                "WHERE w.id_lekarza = ? " +
                "ORDER BY w.data_wizyty DESC"; // Sortowanie od najnowszych

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, idLekarza);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyta.setPacjentImieNazwisko(rs.getString("imie") + " " + rs.getString("nazwisko"));
                wizyta.setNotatki(rs.getString("notatki"));
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return wizyty;
    }

    public List<Wizyta> getWizytyDlaLekarzaWgDaty(int idLekarza, LocalDate date) {
        List<Wizyta> wizyty = new ArrayList<>();
        String query = "SELECT w.*, p.imie, p.nazwisko FROM Wizyta w " +
                "JOIN Pacjent p ON w.id_pacjenta = p.id_pacjenta " +
                "WHERE w.id_lekarza = ? AND DATE(w.data_wizyty) = ? " +
                "ORDER BY w.data_wizyty DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, idLekarza);
            pstmt.setDate(2, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyta.setPacjentImieNazwisko(rs.getString("imie") + " " + rs.getString("nazwisko"));
                wizyta.setNotatki(rs.getString("notatki"));
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return wizyty;
    }
    public boolean zaktualizujNotatke(int idWizyty, String notatka) {
        String sql = "UPDATE Wizyta SET notatki = ? WHERE id_wizyty = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, notatka);
            stmt.setInt(2, idWizyty);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean insert(Wizyta wizyta) {
        return dodajWizyte(wizyta);
    }
    public List<Wizyta> getAll() {
        List<Wizyta> wizyty = new ArrayList<>();
        String sql = "SELECT * FROM Wizyta";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyta.setNotatki(rs.getString("notatki"));
                wizyty.add(wizyta);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return wizyty;
    }
    public Wizyta findById(int id) {
        String sql = "SELECT * FROM Wizyta WHERE id_wizyty = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Wizyta wizyta = new Wizyta(
                        rs.getInt("id_wizyty"),
                        rs.getInt("id_pacjenta"),
                        rs.getInt("id_lekarza"),
                        rs.getTimestamp("data_wizyty").toLocalDateTime()
                );
                wizyta.setNotatki(rs.getString("notatki"));
                return wizyta;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


}