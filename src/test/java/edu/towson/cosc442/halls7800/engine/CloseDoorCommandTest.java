package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    @Test
    void closesExplicitOrOnlyAdjacentDoorAndRejectsAmbiguousOrBlockedCases() {
        GameSession game = game();
        Position here = game.player().position();
        Position east = here.step(Direction.EAST);
        Position west = here.step(Direction.WEST);

        assertEquals("X:EAST", new CloseDoorCommand(Direction.EAST).encode());
        assertFalse(new CloseDoorCommand(Direction.EAST).execute(game).performed());
        game.floor().setTerrain(east, Terrain.DOOR_OPEN);
        game.floor().setTerrain(west, Terrain.DOOR_OPEN);
        assertFalse(CloseDoorCommand.nearest().execute(game).performed());

        game.floor().setTerrain(west, Terrain.FLOOR);
        game.addMonster(new Monster(MonsterType.GIANT_RAT, east, false));
        assertFalse(new CloseDoorCommand(Direction.EAST).execute(game).performed());
        assertTrue(game.contents().removeMonster(game.monsterAt(east)));
        assertTrue(new CloseDoorCommand(Direction.EAST).execute(game).performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(east));

        game.floor().setTerrain(east, Terrain.DOOR_OPEN);
        assertTrue(CloseDoorCommand.nearest().execute(game).performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(east));
        assertFalse(CloseDoorCommand.nearest().execute(game).performed());
    }

    private static GameSession game() {
        return new GameSession(12L,
                new FixedFloorSource().add("Room", "#######", "#.....#", "#..@..#", "#.....#", "#######"),
                "Tester");
    }
}
