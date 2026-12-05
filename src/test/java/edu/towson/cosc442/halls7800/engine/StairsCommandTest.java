package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    private static final String[] ROOM = {"#######", "#.....#", "#..@..#", "#.....#", "#######"};

    @Test
    void transitionsBetweenFloorsAndRejectsMissingOrTerminalStairs() {
        GameSession game = new GameSession(9L, new FixedFloorSource().add("Atrium", ROOM).add("Floor", ROOM),
                "Tester");
        Position here = game.player().position();
        StairsCommand descend = StairsCommand.descend();
        StairsCommand ascend = StairsCommand.ascend();

        assertTrue(descend.isDown());
        assertFalse(ascend.isDown());
        assertEquals("S:D", descend.encode());
        assertEquals("S:U", ascend.encode());
        assertFalse(descend.execute(game).performed());
        game.floor().setTerrain(here, Terrain.STAIRS_DOWN);
        assertTrue(descend.execute(game).performed());
        assertEquals(1, game.depth());
        game.floor().setTerrain(game.player().position(), Terrain.STAIRS_UP);
        assertTrue(ascend.execute(game).performed());
        assertEquals(0, game.depth());

        game.floor().setTerrain(game.player().position(), Terrain.FLOOR);
        assertFalse(descend.execute(game).performed());

        GameSession terminal = new GameSession(10L,
                new FixedFloorSource().add("Atrium", ROOM).add("Floor", ROOM), "Tester");
        terminal.floor().setTerrain(terminal.player().position(), Terrain.STAIRS_DOWN);
        StairsCommand.descend().execute(terminal);
        terminal.floor().setTerrain(terminal.player().position(), Terrain.STAIRS_DOWN);
        assertFalse(StairsCommand.descend().execute(terminal).performed());
    }

    @Test
    void completingTutorialOnItsDownStairsWins() {
        GameSession tutorial = GameFactory.newTutorial("Tester");
        tutorial.floor().setTerrain(tutorial.player().position(), Terrain.STAIRS_DOWN);
        assertTrue(StairsCommand.descend().execute(tutorial).performed());
        assertEquals(GamePhase.VICTORY, tutorial.phase());
    }
}
