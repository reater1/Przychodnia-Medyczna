package org.example;

import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HarmonogramDAOTest {

    private HarmonogramDAO harmonogramDAO;

    @BeforeEach
    void setUp() {
        harmonogramDAO = new HarmonogramDAO();
    }

    @Test
    void testDodajHarmonogram() {
        LocalDate data = LocalDate.now().plusDays(1);
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(16, 0);

        boolean dodano = harmonogramDAO.dodajHarmonogram(1, data, start, end);
        assertTrue(dodano);

        List<Harmonogram> lista = harmonogramDAO.getHarmonogramLekarza(1);
        boolean znaleziono = lista.stream()
                .anyMatch(h -> h.getData().equals(data)
                        && h.getGodzinaStart().equals(start)
                        && h.getGodzinaKoniec().equals(end));
        assertTrue(znaleziono);
    }

    @Test
    void testUsunHarmonogram() {
        LocalDate data = LocalDate.now().plusDays(2);
        harmonogramDAO.dodajHarmonogram(2, data, LocalTime.of(9, 0), LocalTime.of(15, 0));

        boolean usunieto = harmonogramDAO.usunHarmonogram(2, data);
        assertTrue(usunieto);

        List<Harmonogram> lista = harmonogramDAO.getHarmonogramLekarza(2);
        boolean istnieje = lista.stream().anyMatch(h -> h.getData().equals(data));
        assertFalse(istnieje);
    }

    @Test
    void testGetHarmonogramLekarza() {
        LocalDate data = LocalDate.now().plusDays(3);
        harmonogramDAO.dodajHarmonogram(3, data, LocalTime.of(10, 0), LocalTime.of(18, 0));

        List<Harmonogram> lista = harmonogramDAO.getHarmonogramLekarza(3);
        assertNotNull(lista);
        assertFalse(lista.isEmpty());
    }

    @Test
    void testCzyLekarzPracuje() {
        LocalDate data = LocalDate.now().plusDays(4);
        harmonogramDAO.dodajHarmonogram(4, data, LocalTime.of(7, 0), LocalTime.of(13, 0));

        assertTrue(harmonogramDAO.czyLekarzPracuje(4, data));
        assertFalse(harmonogramDAO.czyLekarzPracuje(4, data.plusDays(1)));
    }

    @Test
    void testGetGodzinyPracy() {
        LocalDate data = LocalDate.now().plusDays(5);
        LocalTime start = LocalTime.of(11, 0);
        LocalTime end = LocalTime.of(17, 0);

        harmonogramDAO.dodajHarmonogram(5, data, start, end);

        LocalTime[] godziny = harmonogramDAO.getGodzinyPracy(5, data);
        assertNotNull(godziny);
        assertEquals(start, godziny[0]);
        assertEquals(end, godziny[1]);
    }

    @Test
    void testGetGodzinyPracyBrak() {
        LocalTime[] godziny = harmonogramDAO.getGodzinyPracy(9999, LocalDate.of(2100, 1, 1));
        assertNull(godziny);
    }

    @Test
    void testBrakHarmonogramuLekarza() {
        List<Harmonogram> lista = harmonogramDAO.getHarmonogramLekarza(8888);
        assertNotNull(lista);
        assertTrue(lista.isEmpty());
    }
}
