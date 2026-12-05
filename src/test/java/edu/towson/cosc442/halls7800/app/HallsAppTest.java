package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HallsAppTest {

    @Test
    void parsesNumericAndNamedSeedsAndChoosesRandomSeedWithinRange() {
        assertEquals(42L, HallsApp.parseSeed("42"));
        assertEquals(-8L, HallsApp.parseSeed(" -8 "));
        assertEquals("hello".hashCode(), HallsApp.parseSeed("Hello"));

        long random = HallsApp.parseSeed("random");
        assertTrue(random >= 1L && random < 1_000_000_000L);
        long blank = HallsApp.parseSeed(" ");
        assertTrue(blank >= 1L && blank < 1_000_000_000L);
    }
}
