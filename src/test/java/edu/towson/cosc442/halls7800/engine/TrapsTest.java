package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.TrapPlacer;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapsTest {

    @Test
    void trapdoorsAreNotGeneratedOnBossFloors() {
        for (int depth : new int[] {3, 6, 9}) {
            assertEquals(0, TrapPlacer.tableFor(depth).weightOf(Trap.Type.TRAPDOOR));
        }
    }

    @Test
    void triggerRevealsAndAppliesSnareAlarmPoisonAndFlameEffects() {
        GameSession game = game(51L);
        Trap snare = new Trap(Trap.Type.SNARE, true);
        Traps.trigger(game, snare);
        assertFalse(snare.isHidden());
        assertTrue(game.player().effects().has(EffectType.STUNNED));

        Trap poison = new Trap(Trap.Type.POISON_NEEDLE, true);
        Traps.trigger(game, poison);
        assertTrue(game.player().effects().has(EffectType.POISONED));

        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(4, 4), true);
        game.addMonster(monster);
        Traps.trigger(game, new Trap(Trap.Type.ALARM, true));
        assertEquals(Monster.State.HUNTING, monster.state());
        assertEquals(game.player().position(), monster.lastKnownPlayerPosition());

        Position grass = game.player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        Traps.trigger(game, new Trap(Trap.Type.FLAME_VENT, true));
        assertTrue(game.player().effects().has(EffectType.BURNING));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
    }

    @Test
    void teleporterAndTrapdoorMoveThePlayerBetweenValidLocationsAndFloors() {
        GameSession teleporterGame = game(63L);
        Position original = teleporterGame.player().position();
        Traps.trigger(teleporterGame, new Trap(Trap.Type.TELEPORTER, true));
        assertTrue(teleporterGame.player().position().distanceTo(original) > 6);

        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", openLayout())
                .add("First floor", openLayout())
                .add("Second floor", openLayout());
        GameSession fallingGame = new GameSession(64L, source, "Tester");
        Traps.trigger(fallingGame, new Trap(Trap.Type.TRAPDOOR, true));
        assertEquals(1, fallingGame.depth());
        assertTrue(fallingGame.player().hp() < fallingGame.player().maxHp());
    }

    @Test
    void searchingCanRevealAdjacentSecretsAndPassiveSearchIsSafe() {
        GameSession foundGame = null;
        Position secretDoor = null;
        Trap hiddenTrap = null;
        for (long seed = 0; seed < 100 && foundGame == null; seed++) {
            GameSession candidate = game(seed);
            Position east = candidate.player().position()
                    .step(edu.towson.cosc442.halls7800.world.Direction.EAST);
            candidate.floor().setTerrain(east, Terrain.SECRET_DOOR);
            Trap trap = new Trap(Trap.Type.SPIKE, true);
            candidate.contents().addTrap(east, trap);
            if (Traps.search(candidate) == 2) {
                foundGame = candidate;
                secretDoor = east;
                hiddenTrap = trap;
            }
        }
        assertTrue(foundGame != null);
        assertEquals(Terrain.DOOR_CLOSED, foundGame.floor().terrainAt(secretDoor));
        assertFalse(hiddenTrap.isHidden());

        boolean noticed = false;
        for (long seed = 0; seed < 100 && !noticed; seed++) {
            GameSession candidate = game(seed);
            Trap passiveTrap = new Trap(Trap.Type.SNARE, true);
            Position adjacent = candidate.player().position()
                    .step(edu.towson.cosc442.halls7800.world.Direction.WEST);
            candidate.contents().addTrap(adjacent, passiveTrap);
            Traps.passiveSearch(candidate);
            noticed = !passiveTrap.isHidden();
        }
        assertTrue(noticed);
    }

    private static GameSession game(long seed) {
        FixedFloorSource source = new FixedFloorSource().add("Test floor", openLayout());
        return new GameSession(seed, source, "Tester");
    }

    private static String[] openLayout() {
        return new String[] {
            "#################",
            "#...............#",
            "#...............#",
            "#...............#",
            "#...............#",
            "#.......@.......#",
            "#...............#",
            "#...............#",
            "#...............#",
            "#...............#",
            "#################"
        };
    }
}
