package org.example;

import org.junit.jupiter.api.*;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class UzytkownikDAOTest {

    private static Connection connection;
    private UzytkownikDAO uzytkownikDAO;

    @BeforeAll
    public static void init() throws SQLException {
        connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/przychodnia", "root", ""  // <- zmień hasło, jeśli masz
        );
    }

    @BeforeEach
    public void setUp() {
        uzytkownikDAO = new UzytkownikDAO(connection);
    }

    @Test
    public void testLogowaniePoprawne_Admin() {
        assertTrue(uzytkownikDAO.czyPoprawneLogowanie("andrzejwazny@email.pl", "admin1"));
    }

    @Test
    public void testLogowaniePoprawne_Lekarz() {
        assertTrue(uzytkownikDAO.czyPoprawneLogowanie("jan.kowalski@wp.pl", "lekarz111"));
    }

    @Test
    public void testLogowanieNiepoprawne_ZleHaslo() {
        assertFalse(uzytkownikDAO.czyPoprawneLogowanie("jan.kowalski@przychodnia.pl", "zlehaslo"));
    }

    @Test
    public void testLogowanieNieistniejacyUzytkownik() {
        assertFalse(uzytkownikDAO.czyPoprawneLogowanie("nieistnieje@przychodnia.pl", "tajne"));
    }

    @AfterAll
    public static void close() throws SQLException {
        if (connection != null) connection.close();
    }
}
