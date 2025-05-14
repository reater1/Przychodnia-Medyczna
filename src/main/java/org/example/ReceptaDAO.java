package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReceptaDAO {
    private Connection connection;

    public ReceptaDAO() {
        this.connection = DatabaseConnection.connect();
    }

    public boolean dodajRecepte(int idWizyty, String leki, String dawkowanie, String uwagi) {
        String sql = "INSERT INTO Recepta (id_wizyty, leki, dawkowanie, uwagi) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWizyty);
            stmt.setString(2, leki);
            stmt.setString(3, dawkowanie);
            stmt.setString(4, uwagi);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Błąd dodawania recepty: " + e.getMessage());
            return false;
        }
    }

    public List<Recepta> getReceptyDlaWizyty(int idWizyty) {
        List<Recepta> recepty = new ArrayList<>();
        String sql = "SELECT * FROM Recepta WHERE id_wizyty = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWizyty);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recepty.add(new Recepta(
                        rs.getInt("id_recepty"),
                        rs.getInt("id_wizyty"),
                        rs.getString("leki"),
                        rs.getString("dawkowanie"),
                        rs.getString("uwagi")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Błąd pobierania recept: " + e.getMessage());
        }

        return recepty;
    }
}