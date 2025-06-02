package org.example;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class LekarzDashboardViewTest {

    private LekarzDashboardView dashboard;
    private Wizyta mockWizyta;
    private Pacjent mockPacjent;

    @BeforeEach
    void setUp() {
        dashboard = new LekarzDashboardView();

        // Dodaj pacjenta do bazy testowej
        mockPacjent = new Pacjent();
        mockPacjent.setId(99999);
        mockPacjent.setNazwisko("Testowy");
        PacjentDAO pacjentDAO = new PacjentDAO();
        pacjentDAO.savePacjent(mockPacjent); // Załóżmy, że ta metoda istnieje w DAO

        mockWizyta = new Wizyta();
        mockWizyta.setId(123);
        mockWizyta.setIdPacjenta(mockPacjent.getId());
        mockWizyta.setDataWizyty(LocalDateTime.now().minusDays(1));
    }

    @Test
    void testCzyMaRecepte_false() {
        boolean result = dashboard.czyMaRecepte(mockWizyta);
        assertFalse(result, "Nie powinno być recepty dla nowej wizyty");
    }

    @Test
    void testCzyMaRecepte_true() throws IOException {
        String safeName = "Testowy";
        LocalDate date = mockWizyta.getDataWizyty().toLocalDate();
        File folder = new File("src/receptyPDF");
        folder.mkdirs();
        File pdf = new File(folder, "Recepta_" + safeName + "_" + date + ".pdf");
        pdf.createNewFile();

        boolean result = dashboard.czyMaRecepte(mockWizyta);
        assertTrue(result, "Powinno wykryć istniejącą receptę");

        pdf.delete(); // posprzątaj
    }

    @Test
    void testCzyMaSkierowanie_false() {
        boolean result = dashboard.czyMaSkierowanie(mockWizyta);
        assertFalse(result);
    }

    @Test
    void testCzyMaSkierowanie_true() throws IOException {
        String safeName = "Testowy";
        LocalDate date = mockWizyta.getDataWizyty().toLocalDate();
        File folder = new File("src/skierowaniaPDF");
        folder.mkdirs();
        File pdf = new File(folder, "Skierowanie_" + safeName + "_" + date + ".pdf");
        pdf.createNewFile();

        boolean result = dashboard.czyMaSkierowanie(mockWizyta);
        assertTrue(result);

        pdf.delete();
    }

    @AfterEach
    void tearDown() {
        // Można tu dodać czyszczenie bazy testowej
    }
}
