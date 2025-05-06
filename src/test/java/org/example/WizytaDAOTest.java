package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

class WizytaDAOTest {
    private Connection connection;
    private WizytaDAO wizytaDAO;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:mysql://localhost/przychodnia", "root", "");
        connection.setAutoCommit(false); // rollback po testach
        wizytaDAO = new WizytaDAO(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            connection.rollback(); // wycofaj zmiany
            connection.close();
        }
    }

    @Test
    void testFindByIdExisting() throws SQLException {
        Wizyta wizyta = wizytaDAO.findById(2); // upewnij się, że istnieje rekord o id=2
        assertNotNull(wizyta);
        assertEquals(2, wizyta.getId());
        assertEquals(2, wizyta.getIdPacjenta());
        assertEquals(2, wizyta.getIdLekarza());
        assertNotNull(wizyta.getDataWizyty());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Wizyta wizyta = wizytaDAO.findById(-1);
        assertNull(wizyta);
    }

    @Test
    void testGetAll() throws SQLException {
        List<Wizyta> wizyty = wizytaDAO.getAll();
        assertFalse(wizyty.isEmpty(), "Lista wizyt nie powinna być pusta.");
    }

    @Test
    void testInsert() throws SQLException {
        LocalDateTime data = LocalDateTime.of(2025, 1, 1, 10, 0);

        Wizyta newWizyta = new Wizyta(0, 2, 2, data); // tymczasowy ID = 0
        newWizyta.setNotatki("Testowa wizyta JUnit");

        boolean result = wizytaDAO.insert(newWizyta);
        assertTrue(result, "Wstawienie wizyty powinno zakończyć się sukcesem.");

        List<Wizyta> wizyty = wizytaDAO.getAll();
        Wizyta inserted = wizyty.stream()
                .filter(w -> "Testowa wizyta JUnit".equals(w.getNotatki()))
                .findFirst()
                .orElse(null);

        assertNotNull(inserted, "Nie znaleziono wstawionej wizyty.");
        assertEquals(2, inserted.getIdPacjenta());
        assertEquals(2, inserted.getIdLekarza());
        assertEquals("Testowa wizyta JUnit", inserted.getNotatki());
        assertEquals(data, inserted.getDataWizyty());
        assertTrue(inserted.getId() > 0);
    }
}
