package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkierowanieDAO {
    private Connection connection;

    public SkierowanieDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public boolean dodajSkierowanie(int idWizyty, String rozpoznanie, String opis) {
        String sql = "INSERT INTO Skierowanie (id_wizyty, rozpoznanie, opis) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWizyty);
            stmt.setString(2, rozpoznanie);
            stmt.setString(3, opis);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania skierowania: " + e.getMessage());
            return false;
        }
    }

    public List<Skierowanie> getSkierowaniaDlaWizyty(int idWizyty) {
        List<Skierowanie> skierowania = new ArrayList<>();
        String sql = "SELECT * FROM Skierowanie WHERE id_wizyty = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWizyty);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                skierowania.add(new Skierowanie(
                        rs.getInt("id_skierowania"),
                        rs.getInt("id_wizyty"),
                        rs.getString("rozpoznanie"),
                        rs.getString("opis")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania skierowań: " + e.getMessage());
        }

        return skierowania;
    }
}