package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void ignitesGrassAppliesBurningAndExpiresWithoutSpreadingToFloor() {
        GameSession game = new GameSession(25L,
                new FixedFloorSource().add("Room", "#######", "#.....#", "#..@..#", "#.....#", "#######"),
                "Tester");
        Position playerPosition = game.player().position();
        Position grass = playerPosition.step(Direction.EAST);

        assertFalse(Hazards.ignite(game, playerPosition));
        game.floor().setTerrain(playerPosition, Terrain.TALL_GRASS);
        assertTrue(Hazards.ignite(game, playerPosition));
        assertFalse(Hazards.ignite(game, playerPosition));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(playerPosition));
        Hazards.enter(game, game.player(), playerPosition);
        assertTrue(game.player().effects().has(EffectType.BURNING));
        Hazards.tick(game);
        assertTrue(game.contents().fireAt(playerPosition) > 0);

        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        game.contents().addFire(grass, 1);
        Hazards.tick(game);
        assertEquals(0, game.contents().fireAt(grass));
        assertEquals(Terrain.FLOOR, game.floor().terrainAt(grass));
    }
}
