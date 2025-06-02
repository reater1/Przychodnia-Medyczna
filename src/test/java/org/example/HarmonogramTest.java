package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

public class HarmonogramTest {

    @Test
    public void testConstructorAndGetters() {
        LocalDate data = LocalDate.of(2025, 6, 2);
        LocalTime start = LocalTime.of(9, 0);
        LocalTime koniec = LocalTime.of(17, 0);

        Harmonogram harmonogram = new Harmonogram(1, 100, data, start, koniec);

        assertEquals(1, harmonogram.getIdHarmonogramu());
        assertEquals(100, harmonogram.getIdLekarza());
        assertEquals(data, harmonogram.getData());
        assertEquals(start, harmonogram.getGodzinaStart());
        assertEquals(koniec, harmonogram.getGodzinaKoniec());
    }
}
