package org.example;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class WizytaIntegrationTest {

    @Test
    void testIntegracjaZPacjentem() {
        // Przygotowanie danych testowych
        Pacjent pacjent = new Pacjent();
        pacjent.setId(100);
        pacjent.setImie("Jan");
        pacjent.setNazwisko("Testowy");

        // Tworzenie wizyty powiązanej z pacjentem
        Wizyta wizyta = new Wizyta();
        wizyta.setId(200);
        wizyta.setIdPacjenta(pacjent.getId());
        wizyta.setPacjentImieNazwisko(pacjent.getImie() + " " + pacjent.getNazwisko());

        // Sprawdzanie poprawności powiązania
        assertEquals(pacjent.getId(), wizyta.getIdPacjenta());
        assertEquals("Jan Testowy", wizyta.getPacjentImieNazwisko());
    }

    @Test
    void testKonstruktorZDanymi() {
        // Przygotowanie danych testowych
        int id = 1;
        int idPacjenta = 2;
        int idLekarza = 3;
        LocalDateTime dataWizyty = LocalDateTime.of(2025, 6, 10, 15, 30);

        // Tworzenie obiektu za pomocą konstruktora
        Wizyta wizyta = new Wizyta(id, idPacjenta, idLekarza, dataWizyty);

        // Sprawdzanie poprawności inicjalizacji
        assertEquals(id, wizyta.getId());
        assertEquals(idPacjenta, wizyta.getIdPacjenta());
        assertEquals(idLekarza, wizyta.getIdLekarza());
        assertEquals(dataWizyty, wizyta.getDataWizyty());
    }

    @Test
    void testZgodnoscIdWizytyZId() {
        // Przygotowanie danych testowych
        Wizyta wizyta = new Wizyta();
        wizyta.setId(500);

        // Sprawdzanie czy getIdWizyty zwraca wartość id
        assertEquals(wizyta.getId(), wizyta.getIdWizyty());

        // Zmiana id i ponowne sprawdzenie
        wizyta.setId(600);
        assertEquals(600, wizyta.getId());
        assertEquals(600, wizyta.getIdWizyty());
    }

    @Test
    void testManipulacjaDatamiWizyt() {
        // Przygotowanie danych testowych
        LocalDateTime teraz = LocalDateTime.now();
        LocalDateTime jutro = teraz.plusDays(1);
        LocalDateTime wczoraj = teraz.minusDays(1);

        // Tworzenie wizyt z różnymi datami
        Wizyta wizytaTeraz = new Wizyta(1, 1, 1, teraz);
        Wizyta wizytaJutro = new Wizyta(2, 1, 1, jutro);
        Wizyta wizytaWczoraj = new Wizyta(3, 1, 1, wczoraj);

        // Sprawdzanie poprawności dat
        assertEquals(teraz, wizytaTeraz.getDataWizyty());
        assertEquals(jutro, wizytaJutro.getDataWizyty());
        assertEquals(wczoraj, wizytaWczoraj.getDataWizyty());

        // Sprawdzanie relacji między datami
        assertTrue(wizytaWczoraj.getDataWizyty().isBefore(wizytaTeraz.getDataWizyty()));
        assertTrue(wizytaJutro.getDataWizyty().isAfter(wizytaTeraz.getDataWizyty()));
    }
}
