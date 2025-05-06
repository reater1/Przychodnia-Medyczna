package org.example;

import org.junit.jupiter.api.*;
import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LekarzDAOTest {
    private Connection connection;
    private LekarzDAO lekarzDAO;
    private UzytkownikDAO uzytkownikDAO;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:mysql://localhost/przychodnia", "root", "");
        connection.setAutoCommit(false);
        lekarzDAO = new LekarzDAO(connection);
        uzytkownikDAO = new UzytkownikDAO(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            connection.rollback();
            connection.close();
        }
    }

    @Test
    void testFindByIdExisting() throws SQLException {
        Lekarz lekarz = lekarzDAO.findById(2);
        assertNotNull(lekarz);
        assertEquals(2, lekarz.getIdLekarza());
        assertEquals("Anna", lekarz.getImie());
        assertEquals("Nowak", lekarz.getNazwisko());
        assertEquals("Dermatolog", lekarz.getSpecjalizacja());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Lekarz lekarz = lekarzDAO.findById(-1);
        assertNull(lekarz);
    }

    @Test
    void testGetAll() throws SQLException {
        List<Lekarz> lekarze = lekarzDAO.getAll();
        assertFalse(lekarze.isEmpty());
        boolean found = lekarze.stream()
                .anyMatch(l -> l.getSpecjalizacja().equalsIgnoreCase("Dermatolog"));
        assertTrue(found);
    }

    @Test
    void testInsert() throws SQLException {
        // Dodaj nowego użytkownika
        Uzytkownik newUser = new Uzytkownik("Adam", "NowyLekarz", "adam.nowy@test.com", "doc123", "Lekarz");
        assertTrue(uzytkownikDAO.insert(newUser));

        // Pobierz dodanego użytkownika
        Uzytkownik user = uzytkownikDAO.getAll().stream()
                .filter(u -> u.getEmail().equals("adam.nowy@test.com"))
                .findFirst()
                .orElse(null);
        assertNotNull(user);

        // Dodaj lekarza na podstawie użytkownika
        Lekarz newLekarz = new Lekarz(user.getId(), "Kardiolog");
        boolean result = lekarzDAO.insert(newLekarz);
        assertTrue(result);

        // Sprawdź, czy lekarz się dodał
        List<Lekarz> lekarze = lekarzDAO.getAll();
        Lekarz inserted = lekarze.stream()
                .filter(l -> l.getImie().equals("Adam") && l.getNazwisko().equals("NowyLekarz"))
                .findFirst()
                .orElse(null);

        assertNotNull(inserted, "Lekarz nie został znaleziony po dodaniu");
        assertEquals("Kardiolog", inserted.getSpecjalizacja());
    }
}
