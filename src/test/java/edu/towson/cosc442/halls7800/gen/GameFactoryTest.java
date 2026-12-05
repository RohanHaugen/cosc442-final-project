package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import org.junit.jupiter.api.Test;

class GameFactoryTest {

    @Test
    void createsDefaultNamedStandardRunsAtTheRequestedDifficulty() {
        var standard = GameFactory.newGame(7L);
        assertEquals(GameFactory.DEFAULT_PLAYER_NAME, standard.player().name());
        assertFalse(standard.isTutorial());

        var chosen = GameFactory.newGame(8L, "Ada", Difficulty.FRESHMAN);
        assertEquals("Ada", chosen.player().name());
        assertEquals(Difficulty.FRESHMAN, chosen.difficulty());
        assertFalse(chosen.isTutorial());
    }

    @Test
    void createsTheFixedOrientationTutorial() {
        var tutorial = GameFactory.newTutorial("Rae");
        assertEquals("Rae", tutorial.player().name());
        assertEquals(0, tutorial.deepestDepth());
        assertTrue(tutorial.isTutorial());
        assertEquals(Difficulty.FRESHMAN, tutorial.difficulty());
    }
}
