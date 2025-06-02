package org.example;

import org.junit.jupiter.api.*;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class UzytkownikDAOTest {

    private static Connection connection;
    private UzytkownikDAO uzytkownikDAO;

    @BeforeAll
    public static void init() throws SQLException {
        // Połączenie z Twoją lokalną bazą danych MySQL/MariaDB
        connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/przychodnia", "root", ""  // <- dodaj hasło, jeśli masz
        );
    }

    @BeforeEach
    public void setUp() {
        // Inicjalizacja DAO z istniejącym połączeniem
        uzytkownikDAO = new UzytkownikDAO(connection);
    }

    @Test
    public void testLogowaniePoprawne_Admin() {
        assertTrue(
                uzytkownikDAO.czyPoprawneLogowanie("admin@admin.pl", "admin1"),
                "Logowanie administratora powinno się powieść"
        );
    }

    @Test
    public void testLogowaniePoprawne_Lekarz() {
        assertTrue(
                uzytkownikDAO.czyPoprawneLogowanie("jan.kowalski@przychodnia.pl", "haslo123"),
                "Logowanie lekarza powinno się powieść"
        );
    }

    @Test
    public void testLogowanieNiepoprawne_ZleHaslo() {
        assertFalse(
                uzytkownikDAO.czyPoprawneLogowanie("jan.kowalski@przychodnia.pl", "zlehaslo"),
                "Logowanie z błędnym hasłem powinno się nie powieść"
        );
    }

    @Test
    public void testLogowanieNieistniejacyUzytkownik() {
        assertFalse(
                uzytkownikDAO.czyPoprawneLogowanie("nieistnieje@przychodnia.pl", "tajne"),
                "Logowanie nieistniejącego użytkownika powinno się nie powieść"
        );
    }

    @AfterAll
    public static void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }
}