package org.example;

import org.junit.jupiter.api.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ReceptaDAOTest {

    private ReceptaDAO dao;

    @BeforeAll
    void setup() {
        dao = new ReceptaDAO();
    }

    @BeforeEach
    void cleanUp() {
        // Usuwamy wszystko przed każdym testem
        try (var conn = DatabaseConnection.connect();
             var stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Recepta");
        } catch (Exception e) {
            System.out.println("Błąd czyszczenia tabeli: " + e.getMessage());
        }
    }

    @Test
    void testDodajRecepte() {
        boolean result = dao.dodajRecepte(1, "Ibuprofen", "2x dziennie", "100%", "Brak");
        assertTrue(result);
    }

    @Test
    void testGetReceptaById() {
        dao.dodajRecepte(2, "Paracetamol", "1x dziennie", "50%", "Uwaga");
        List<Recepta> lista = dao.getReceptyDlaWizyty(2);
        assertFalse(lista.isEmpty());

        Recepta r = lista.get(0);
        Recepta fetched = dao.getReceptaById(r.getId());
        assertNotNull(fetched);
        assertEquals("Paracetamol", fetched.getLeki());
    }

    @Test
    void testAktualizujRecepte() {
        dao.dodajRecepte(3, "Ketonal", "1x dziennie", "100%", "Brak");
        Recepta r = dao.getReceptyDlaWizyty(3).get(0);

        boolean updated = dao.aktualizujRecepte(r.getId(), "Ketonal Forte", "2x dziennie", "75%", "Nowa dawka");
        assertTrue(updated);

        Recepta updatedRecepta = dao.getReceptaById(r.getId());
        assertEquals("Ketonal Forte", updatedRecepta.getLeki());
    }

    @Test
    void testUsunRecepte() {
        dao.dodajRecepte(4, "No-Spa", "2x dziennie", "100%", "Po jedzeniu");
        Recepta r = dao.getReceptyDlaWizyty(4).get(0);

        boolean deleted = dao.usunRecepte(r.getId());
        assertTrue(deleted);

        Recepta wynik = dao.getReceptaById(r.getId());
        assertNull(wynik);
    }

    @Test
    void testPustaListaRecept() {
        List<Recepta> lista = dao.getReceptyDlaWizyty(9999);
        assertTrue(lista.isEmpty());
    }
}
