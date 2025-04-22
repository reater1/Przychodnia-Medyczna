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
}