package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SkierowanieTest {

    @Test
    public void testSkierowanieConstructorAndGetters() {
        int expectedId = 1;
        int expectedIdWizyty = 100;
        String expectedRozpoznanie = "Grypa";
        String expectedOpis = "Skierowanie do specjalisty";

        Skierowanie skierowanie = new Skierowanie(expectedId, expectedIdWizyty, expectedRozpoznanie, expectedOpis);

        assertEquals(expectedId, skierowanie.getId());
        assertEquals(expectedIdWizyty, skierowanie.getIdWizyty());
        assertEquals(expectedRozpoznanie, skierowanie.getRozpoznanie());
        assertEquals(expectedOpis, skierowanie.getOpis());
    }
}