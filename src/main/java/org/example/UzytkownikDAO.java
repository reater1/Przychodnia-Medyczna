package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UzytkownikDAO {

    private Connection connection;

    public UzytkownikDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public UzytkownikDAO(Connection connection) {
        this.connection = connection;
    }

    public List<Uzytkownik> getAllUzytkownicy() {
        List<Uzytkownik> uzytkownicy = new ArrayList<>();
        String sql = "SELECT * FROM Uzytkownik";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Uzytkownik u = new Uzytkownik(
                        rs.getInt("id_uzytkownika"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("email"),
                        rs.getString("haslo"),
                        rs.getString("rola")
                );
                uzytkownicy.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania użytkowników: " + e.getMessage());
        }

        return uzytkownicy;
    }

    public List<Uzytkownik> getAll() {
        return getAllUzytkownicy();
    }

    public boolean insert(Uzytkownik uzytkownik) {
        return dodajUzytkownika(uzytkownik);
    }

    // --- Wersja przyjmująca obiekt
    public boolean dodajUzytkownika(Uzytkownik u) {
        String sql = "INSERT INTO Uzytkownik (imie, nazwisko, email, haslo, rola) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, u.getImie());
            stmt.setString(2, u.getNazwisko());
            stmt.setString(3, u.getEmail());
            stmt.setString(4, u.getHaslo());
            stmt.setString(5, u.getRola());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania użytkownika (obiekt): " + e.getMessage());
            return false;
        }
    }

    // --- Wersja przyjmująca 5 parametrów (GUI z niej korzysta!)
    public boolean dodajUzytkownika(String imie, String nazwisko, String email, String haslo, String rola) {
        // Walidacja - imię i nazwisko mogą zawierać tylko litery
        if (!imie.matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+") || 
            !nazwisko.matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
            return false;
        }
        
        String sql = "INSERT INTO Uzytkownik (imie, nazwisko, email, haslo, rola) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, imie);
            stmt.setString(2, nazwisko);
            stmt.setString(3, email);
            stmt.setString(4, haslo);
            stmt.setString(5, rola);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania użytkownika (parametry): " + e.getMessage());
            return false;
        }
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

    public boolean czyPoprawneLogowanie(String email, String haslo) {
        String sql = "SELECT * FROM uzytkownik WHERE email = ? AND haslo = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, haslo);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Błąd logowania: " + e.getMessage());
            return false;
        }
    }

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

    // Nowa metoda do aktualizacji danych użytkownika
    public boolean aktualizujUzytkownika(Uzytkownik uzytkownik) {
        // Walidacja - imię i nazwisko mogą zawierać tylko litery
        if (!uzytkownik.getImie().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+") || 
            !uzytkownik.getNazwisko().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
            return false;
        }
        
        // Sprawdzamy, czy hasło ma być aktualizowane
        if (uzytkownik.getHaslo() != null && !uzytkownik.getHaslo().isEmpty()) {
            // Aktualizacja z hasłem
            String sql = "UPDATE Uzytkownik SET imie = ?, nazwisko = ?, email = ?, haslo = ? WHERE id_uzytkownika = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, uzytkownik.getImie());
                stmt.setString(2, uzytkownik.getNazwisko());
                stmt.setString(3, uzytkownik.getEmail());
                stmt.setString(4, uzytkownik.getHaslo());
                stmt.setInt(5, uzytkownik.getId());

                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                System.out.println("Błąd aktualizacji użytkownika z hasłem: " + e.getMessage());
                return false;
            }
        } else {
            // Aktualizacja bez hasła
            String sql = "UPDATE Uzytkownik SET imie = ?, nazwisko = ?, email = ? WHERE id_uzytkownika = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, uzytkownik.getImie());
                stmt.setString(2, uzytkownik.getNazwisko());
                stmt.setString(3, uzytkownik.getEmail());
                stmt.setInt(4, uzytkownik.getId());

                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                System.out.println("Błąd aktualizacji użytkownika bez hasła: " + e.getMessage());
                return false;
            }
        }
    }
}