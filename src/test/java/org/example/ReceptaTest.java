package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ReceptaTest {

    @Test
    public void testConstructorAndGetters() {
        Recepta recepta = new Recepta(1, 10, "Paracetamol", "2 razy dziennie", "100%", "Brak uwag");

        assertEquals(1, recepta.getId());
        assertEquals(10, recepta.getIdWizyty());
        assertEquals("Paracetamol", recepta.getLeki());
        assertEquals("2 razy dziennie", recepta.getDawkowanie());
        assertEquals("100%", recepta.getOdplatnosc());
        assertEquals("Brak uwag", recepta.getUwagi());
    }

    @Test
    public void testSetters() {
        Recepta recepta = new Recepta(2, 20, "Ibuprofen", "3 razy dziennie", "50%", "Uwagi");

        recepta.setLeki("Aspiryna");
        recepta.setDawkowanie("Raz dziennie");
        recepta.setOdplatnosc("0%");
        recepta.setUwagi("Nowe uwagi");

        assertEquals("Aspiryna", recepta.getLeki());
        assertEquals("Raz dziennie", recepta.getDawkowanie());
        assertEquals("0%", recepta.getOdplatnosc());
        assertEquals("Nowe uwagi", recepta.getUwagi());
    }
}
