package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class WizytaTest {

    private Wizyta wizyta;
    private final int TEST_ID = 1;
    private final int TEST_ID_PACJENTA = 10;
    private final int TEST_ID_LEKARZA = 20;
    private final LocalDateTime TEST_DATA = LocalDateTime.of(2025, 6, 15, 14, 30);
    private final String TEST_PACJENT_IMIE_NAZWISKO = "Jan Kowalski";
    private final String TEST_NOTATKI = "Notatki testowe";

    @BeforeEach
    void setUp() {
        // Inicjalizacja obiektu Wizyta przed każdym testem
        wizyta = new Wizyta(TEST_ID, TEST_ID_PACJENTA, TEST_ID_LEKARZA, TEST_DATA);
    }

    @Test
    void testKonstruktor() {
        // Test sprawdzający czy konstruktor poprawnie inicjalizuje pola
        assertEquals(TEST_ID, wizyta.getId());
        assertEquals(TEST_ID_PACJENTA, wizyta.getIdPacjenta());
        assertEquals(TEST_ID_LEKARZA, wizyta.getIdLekarza());
        assertEquals(TEST_DATA, wizyta.getDataWizyty());
        assertNull(wizyta.getPacjentImieNazwisko());
        assertNull(wizyta.getNotatki());
    }

    @Test
    void testKonstruktorDomyslny() {
        // Test sprawdzający działanie domyślnego konstruktora
        Wizyta wizytaDomyslna = new Wizyta();
        assertEquals(0, wizytaDomyslna.getId());
        assertEquals(0, wizytaDomyslna.getIdPacjenta());
        assertEquals(0, wizytaDomyslna.getIdLekarza());
        assertNull(wizytaDomyslna.getDataWizyty());
        assertNull(wizytaDomyslna.getPacjentImieNazwisko());
        assertNull(wizytaDomyslna.getNotatki());
    }

    @Test
    void testSetId() {
        // Test sprawdzający działanie setera dla id
        int noweId = 5;
        wizyta.setId(noweId);
        assertEquals(noweId, wizyta.getId());
    }

    @Test
    void testSetIdPacjenta() {
        // Test sprawdzający działanie setera dla idPacjenta
        int noweIdPacjenta = 15;
        wizyta.setIdPacjenta(noweIdPacjenta);
        assertEquals(noweIdPacjenta, wizyta.getIdPacjenta());
    }

    @Test
    void testSetIdLekarza() {
        // Test sprawdzający działanie setera dla idLekarza
        int noweIdLekarza = 25;
        wizyta.setIdLekarza(noweIdLekarza);
        assertEquals(noweIdLekarza, wizyta.getIdLekarza());
    }

    @Test
    void testSetDataWizyty() {
        // Test sprawdzający działanie setera dla dataWizyty
        LocalDateTime nowaData = LocalDateTime.of(2025, 7, 20, 10, 45);
        wizyta.setDataWizyty(nowaData);
        assertEquals(nowaData, wizyta.getDataWizyty());
    }

    @Test
    void testSetPacjentImieNazwisko() {
        // Test sprawdzający działanie setera dla pacjentImieNazwisko
        wizyta.setPacjentImieNazwisko(TEST_PACJENT_IMIE_NAZWISKO);
        assertEquals(TEST_PACJENT_IMIE_NAZWISKO, wizyta.getPacjentImieNazwisko());
    }

    @Test
    void testSetNotatki() {
        // Test sprawdzający działanie setera dla notatki
        wizyta.setNotatki(TEST_NOTATKI);
        assertEquals(TEST_NOTATKI, wizyta.getNotatki());
    }

    @Test
    void testGetIdWizyty() {
        // Test sprawdzający czy getIdWizyty zwraca wartość id
        assertEquals(TEST_ID, wizyta.getIdWizyty());
        // Sprawdzamy też czy zmiana id wpływa na wartość zwracaną przez getIdWizyty
        int noweId = 7;
        wizyta.setId(noweId);
        assertEquals(noweId, wizyta.getIdWizyty());
    }
}
