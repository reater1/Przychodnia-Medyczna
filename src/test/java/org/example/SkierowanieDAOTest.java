package org.example;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkierowanieDAOTest {

    private static Connection connection;
    private SkierowanieDAO skierowanieDAO;

    @BeforeAll
    static void setUpDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/przychodnia", "root", "");
        connection.setAutoCommit(false); // rollback after each test
    }

    @BeforeEach
    void setUp() {
        skierowanieDAO = new SkierowanieDAO();
    }

    @AfterEach
    void rollback() throws SQLException {
        if (connection != null) connection.rollback();
    }

    @AfterAll
    static void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    @Test
    void testDodajSkierowanie() {
        boolean wynik = skierowanieDAO.dodajSkierowanie(1, "Nadciśnienie", "Skierowanie na EKG");
        assertTrue(wynik, "Nie udało się dodać skierowania");
    }

    @Test
    void testGetSkierowaniaDlaWizyty() {
        skierowanieDAO.dodajSkierowanie(1, "Alergia", "Skierowanie na testy alergiczne");
        List<Skierowanie> lista = skierowanieDAO.getSkierowaniaDlaWizyty(1);
        assertNotNull(lista);
        assertTrue(lista.stream().anyMatch(s -> "Alergia".equals(s.getRozpoznanie())));
    }

    @Test
    void testGetSkierowaniaDlaNieistniejacejWizyty() {
        List<Skierowanie> lista = skierowanieDAO.getSkierowaniaDlaWizyty(-1);
        assertNotNull(lista);
        assertTrue(lista.isEmpty(), "Dla nieistniejącej wizyty lista powinna być pusta");
    }
}