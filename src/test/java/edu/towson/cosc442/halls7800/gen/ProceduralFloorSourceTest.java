package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class ProceduralFloorSourceTest {

    @Test
    void buildsHubGeneratedLevelsAndSanctumWithDepthSpecificPopulation() {
        ProceduralFloorSource source = new ProceduralFloorSource(9876L, Difficulty.GRADUATE);
        assertEquals(9876L, source.runSeed());
        assertEquals(10, source.deepestDepth());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(-1));
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(11));

        Floor atrium = source.createFloor(0);
        FloorContents residents = source.populate(atrium);
        assertEquals("The Atrium of 7800", atrium.name());
        assertEquals(8, residents.npcs().size());
        assertTrue(residents.monsters().isEmpty());

        Floor undercroft = source.createFloor(1);
        FloorContents ordinary = source.populate(undercroft);
        assertFalse(ordinary.monsters().isEmpty());
        assertTrue(ordinary.itemStackCount() > 0);
        assertFalse(ordinary.traps().isEmpty());

        Floor bossFloor = source.createFloor(3);
        FloorContents bossContents = source.populate(bossFloor);
        assertTrue(bossContents.monsters().stream()
                .anyMatch(monster -> monster.type() == MonsterType.SPAGHETTI_HYDRA));

        Floor wardenFloor = source.createFloor(4);
        FloorContents wardenContents = source.populate(wardenFloor);
        assertTrue(wardenContents.npcs().stream().anyMatch(npc -> npc.role() == Npc.Role.WARDEN));

        Floor sanctum = source.createFloor(10);
        FloorContents guardian = source.populate(sanctum);
        assertEquals(1, guardian.monsters().size());
        assertEquals(MonsterType.HOLLOW_REGISTRAR, guardian.monsters().get(0).type());
        assertTrue(guardian.monsters().get(0).maxHp() > MonsterType.HOLLOW_REGISTRAR.maxHp());
        assertEquals(guardian.monsters().get(0).maxHp(), guardian.monsters().get(0).hp());
        assertTrue(atrium.entrance() != null);
    }

    @Test
    void defaultConstructorUsesUndergraduateDifficulty() {
        ProceduralFloorSource source = new ProceduralFloorSource(22L);
        Floor floor = source.createFloor(1);
        FloorContents contents = source.populate(floor);
        assertEquals(10, source.deepestDepth());
        assertFalse(contents.monsters().isEmpty());
        assertTrue(contents.monsters().stream()
                .allMatch(monster -> monster.maxHp() == monster.type().maxHp()));
    }
}
