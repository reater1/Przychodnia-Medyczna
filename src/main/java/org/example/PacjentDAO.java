package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacjentDAO {

    private Connection connection;

    public PacjentDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public boolean czyPeselIstnieje(String pesel) {
        String sql = "SELECT COUNT(*) FROM pacjent WHERE pesel = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pesel);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Błąd sprawdzania PESEL: " + e.getMessage());
        }
        return false;
    }

    public boolean dodajPacjenta(Pacjent pacjent) {
        // Sprawdź czy pacjent z takim PESEL już istnieje
        if (czyPeselIstnieje(pacjent.getPesel())) {
            return false;
        }
        
        String sql = "INSERT INTO pacjent (imie, nazwisko, pesel, data_urodzenia, adres, telefon) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pacjent.getImie());
            stmt.setString(2, pacjent.getNazwisko());
            stmt.setString(3, pacjent.getPesel());
            stmt.setString(4, pacjent.getDataUrodzenia());
            stmt.setString(5, pacjent.getAdres());
            stmt.setString(6, pacjent.getTelefon());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania pacjenta: " + e.getMessage());
            return false;
        }
    }

    public List<Pacjent> getPacjenci() {
        List<Pacjent> pacjenci = new ArrayList<>();
        String sql = "SELECT * FROM pacjent";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("id_pacjenta");
                String imie = resultSet.getString("imie");
                String nazwisko = resultSet.getString("nazwisko");
                String pesel = resultSet.getString("pesel");
                String dataUrodzenia = resultSet.getString("data_urodzenia");
                String adres = resultSet.getString("adres");
                String telefon = resultSet.getString("telefon");

                Pacjent pacjent = new Pacjent(id, imie, nazwisko, pesel, dataUrodzenia, adres, telefon);
                pacjenci.add(pacjent);
            }
        } catch (SQLException e) {
            System.out.println("Błąd wykonania zapytania: " + e.getMessage());
        }

        return pacjenci;
    }

    public Pacjent getPacjentById(int id) {
        String sql = "SELECT * FROM pacjent WHERE id_pacjenta = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Pacjent(
                        rs.getInt("id_pacjenta"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("pesel"),
                        rs.getString("data_urodzenia"),
                        rs.getString("adres"),
                        rs.getString("telefon")
                );
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy pobieraniu pacjenta: " + e.getMessage());
        }

        return null;
    }

    public boolean czyPeselIstniejeUInnego(String pesel, int idPacjenta) {
        String sql = "SELECT COUNT(*) FROM pacjent WHERE pesel = ? AND id_pacjenta != ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pesel);
            stmt.setInt(2, idPacjenta);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Błąd sprawdzania PESEL: " + e.getMessage());
        }
        return false;
    }

    public boolean edytujPacjenta(Pacjent pacjent) {
        // Sprawdź czy inny pacjent ma już taki PESEL
        if (czyPeselIstniejeUInnego(pacjent.getPesel(), pacjent.getId())) {
            return false;
        }
        
        String sql = "UPDATE pacjent SET imie = ?, nazwisko = ?, pesel = ?, data_urodzenia = ?, adres = ?, telefon = ? WHERE id_pacjenta = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pacjent.getImie());
            stmt.setString(2, pacjent.getNazwisko());
            stmt.setString(3, pacjent.getPesel());
            stmt.setString(4, pacjent.getDataUrodzenia());
            stmt.setString(5, pacjent.getAdres());
            stmt.setString(6, pacjent.getTelefon());
            stmt.setInt(7, pacjent.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Błąd aktualizacji pacjenta: " + e.getMessage());
            return false;
        }
    }

    public boolean usunPacjenta(int id) {
        String sql = "DELETE FROM pacjent WHERE id_pacjenta = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Błąd usuwania pacjenta: " + e.getMessage());
            return false;
        }
    }
    public PacjentDAO(Connection connection) {
        this.connection = connection;
    }

    public Pacjent findById(int id) {
        return getPacjentById(id);
    }

    public List<Pacjent> getAll() {
        return getPacjenci();
    }

    public boolean insert(Pacjent pacjent) {
        return dodajPacjenta(pacjent);
    }

    // Metoda używana w testach
    public boolean savePacjent(Pacjent pacjent) {
        return dodajPacjenta(pacjent);
    }
}
