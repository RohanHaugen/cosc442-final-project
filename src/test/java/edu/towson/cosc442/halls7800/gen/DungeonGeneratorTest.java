package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class DungeonGeneratorTest {

    @Test
    void sameSeedProducesSameFloor() {
        DungeonGenerator generator = new DungeonGenerator();
        Floor first = generator.generate(3, 12345L, true);
        Floor second = new DungeonGenerator().generate(3, 12345L, true);

        assertEquals(AsciiRenderer.render(first, null, false), AsciiRenderer.render(second, null, false));
        assertTrue(first.count(edu.towson.cosc442.halls7800.world.Terrain.STAIRS_DOWN) > 0);
        assertTrue(first.count(edu.towson.cosc442.halls7800.world.Terrain.STAIRS_UP) > 0);
        assertEquals(1, generator.lastAttempts());
        assertFalse(generator.lastUsedFallback());
    }

    @Test
    void rejectsHandDrawnDepthsAndCanGenerateWithoutAnExit() {
        DungeonGenerator generator = new DungeonGenerator();
        assertThrows(IllegalArgumentException.class, () -> generator.generate(0, 1L, false));
        Floor floor = generator.generate(3, 123L, false);
        assertEquals(0, floor.count(edu.towson.cosc442.halls7800.world.Terrain.STAIRS_DOWN));
        assertEquals(1, floor.count(edu.towson.cosc442.halls7800.world.Terrain.STAIRS_UP));
    }
}
