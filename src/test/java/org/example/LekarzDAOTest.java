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
    void testFindByIdExisting() {
        Lekarz lekarz = lekarzDAO.findById(2);
        assertNotNull(lekarz);
        assertEquals(2, lekarz.getIdLekarza());
        assertEquals("Anna", lekarz.getImie());
        assertEquals("Nowak", lekarz.getNazwisko());
        assertEquals("Dermatolog", lekarz.getSpecjalizacja());
    }

    @Test
    void testFindByIdNotFound() {
        Lekarz lekarz = lekarzDAO.findById(-1);
        assertNull(lekarz);
    }

    @Test
    void testGetAll() {
        List<Lekarz> lekarze = lekarzDAO.getAll();
        assertFalse(lekarze.isEmpty());
        boolean found = lekarze.stream()
                .anyMatch(l -> l.getSpecjalizacja().equalsIgnoreCase("Dermatolog"));
        assertTrue(found);
    }

    @Test
    void testInsert() {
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

    @Test
    void testGetLekarzIdByEmailExisting() {
        int id = lekarzDAO.getLekarzIdByEmail("anna@example.com");
        assertTrue(id > 0);
    }

    @Test
    void testGetLekarzIdByEmailNotFound() {
        int id = lekarzDAO.getLekarzIdByEmail("nieistnieje@test.com");
        assertEquals(-1, id);
    }

    @Test
    void testGetAllLekarzeAlias() {
        List<Lekarz> lekarze = lekarzDAO.getAllLekarze();
        List<Lekarz> lekarzeFromGetAll = lekarzDAO.getAll();
        assertEquals(lekarzeFromGetAll.size(), lekarze.size());
    }

    @Test
    void testDodajLekarzaAliasByObject() {
        Uzytkownik newUser = new Uzytkownik("Marek", "AliasTest", "marek.alias@test.com", "pass123", "Lekarz");
        assertTrue(uzytkownikDAO.insert(newUser));
        Uzytkownik user = uzytkownikDAO.getAll().stream()
                .filter(u -> u.getEmail().equals("marek.alias@test.com"))
                .findFirst()
                .orElse(null);
        assertNotNull(user);

        Lekarz lekarz = new Lekarz(user.getId(), "Neurolog");
        boolean result = lekarzDAO.dodajLekarza(lekarz);
        assertTrue(result);
    }

    @Test
    void testDodajLekarzaAliasByParams() {
        Uzytkownik newUser = new Uzytkownik("Ewa", "AliasParams", "ewa.alias@test.com", "pass456", "Lekarz");
        assertTrue(uzytkownikDAO.insert(newUser));
        Uzytkownik user = uzytkownikDAO.getAll().stream()
                .filter(u -> u.getEmail().equals("ewa.alias@test.com"))
                .findFirst()
                .orElse(null);
        assertNotNull(user);

        boolean result = lekarzDAO.dodajLekarza(user.getId(), "Pediatra");
        assertTrue(result);
    }

    @Test
    void testGetLekarzByIdExisting() {
        Lekarz lekarz = lekarzDAO.getLekarzById(2);
        assertNotNull(lekarz);
        assertEquals(2, lekarz.getIdLekarza());
        assertEquals("Anna", lekarz.getImie());
        assertEquals("Nowak", lekarz.getNazwisko());
        assertEquals("Dermatolog", lekarz.getSpecjalizacja());
    }

    @Test
    void testGetLekarzByIdNotFound() {
        Lekarz lekarz = lekarzDAO.getLekarzById(-5);
        assertNull(lekarz);
    }
}
