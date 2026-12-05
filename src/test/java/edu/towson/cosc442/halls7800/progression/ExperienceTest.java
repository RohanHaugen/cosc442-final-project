package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExperienceTest {

    @Test
    void levelsChangeAtTheirExactExperienceThresholds() {
        assertEquals(1, Experience.levelFor(0));
        assertEquals(1, Experience.levelFor(7));
        assertEquals(2, Experience.levelFor(8));
        assertEquals(3, Experience.levelFor(20));
        assertEquals(15, Experience.levelFor(Integer.MAX_VALUE));
    }

    @Test
    void thresholdsAndLevelMilestonesAreValidated() {
        assertEquals(8, Experience.thresholdFor(2));
        assertEquals(976, Experience.thresholdFor(Experience.MAX_LEVEL));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(0));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(16));
        assertTrue(Experience.grantsPerk(3));
        assertFalse(Experience.grantsPerk(4));
        assertTrue(Experience.grantsEvasion(2));
        assertFalse(Experience.grantsEvasion(3));
    }
}
