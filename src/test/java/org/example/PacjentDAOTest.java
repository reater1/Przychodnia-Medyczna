package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.*;
import java.util.List;
import org.example.Pacjent;
import org.example.PacjentDAO;

class PacjentDAOTest {
    private Connection connection;
    private PacjentDAO pacjentDAO;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:mysql://localhost/przychodnia", "root", "");
        connection.setAutoCommit(false);
        pacjentDAO = new PacjentDAO(connection);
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
        Pacjent pacjent = pacjentDAO.findById(1);
        assertNotNull(pacjent);
        assertEquals(1, pacjent.getIdPacjenta());
        assertEquals("Piotr", pacjent.getImie());
        assertEquals("Wiśniewski", pacjent.getNazwisko());
        assertEquals("92010112345", pacjent.getPesel());
        assertEquals("1992-01-01", pacjent.getDataUrodzenia().toString());
        assertEquals("Warszawa, ul. Nowa 10", pacjent.getAdres());
        assertEquals("123456789", pacjent.getTelefon());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Pacjent pacjent = pacjentDAO.findById(-1);
        assertNull(pacjent);
    }

    @Test
    void testGetAll() throws SQLException {
        List<Pacjent> pacjenci = pacjentDAO.getAll();
        assertFalse(pacjenci.isEmpty());
        // Check that a known patient (pesel 92010112345) is present
        boolean found = pacjenci.stream().anyMatch(p -> p.getPesel().equals("92010112345"));
        assertTrue(found);
    }

    @Test
    void testInsert() throws SQLException {
        Pacjent newPacjent = new Pacjent("Jan", "Kowalski", "12345678901", Date.valueOf("2000-01-01"), "Testowo 1", "111222333");
        boolean result = pacjentDAO.insert(newPacjent);
        assertTrue(result);
        // Verify the new patient was inserted by searching for the unique PESEL
        List<Pacjent> pacjenci = pacjentDAO.getAll();
        Pacjent inserted = pacjenci.stream()
                .filter(p -> p.getPesel().equals("12345678901"))
                .findFirst()
                .orElse(null);
        assertNotNull(inserted);
        assertEquals("Jan", inserted.getImie());
        assertEquals("Kowalski", inserted.getNazwisko());
        assertEquals("12345678901", inserted.getPesel());
        assertEquals("2000-01-01", inserted.getDataUrodzenia().toString());
        assertEquals("Testowo 1", inserted.getAdres());
        assertEquals("111222333", inserted.getTelefon());
        assertTrue(inserted.getIdPacjenta() > 0);
    }
}
