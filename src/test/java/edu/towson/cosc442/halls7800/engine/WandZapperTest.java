package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class WandZapperTest {

    @Test
    void rejectsEmptyTargetsConsumesChargesAndAppliesControlEffects() {
        GameSession game = game();
        Wand wand = new Wand(Wand.Kind.THROTTLING, 1);
        CommandResult noTarget = WandZapper.zap(game, wand);
        assertFalse(noTarget.performed());
        assertEquals(1, wand.charges());

        Monster target = new Monster(MonsterType.TRAINING_DUMMY, new Position(8, 3), false);
        game.addMonster(target);
        CommandResult used = WandZapper.zap(game, wand);
        assertTrue(used.performed());
        assertEquals(0, wand.charges());
        assertTrue(target.effects().has(EffectType.SLOWED));
        CommandResult empty = WandZapper.zap(game, wand);
        assertTrue(empty.performed());
        assertTrue(empty.message().contains("no charges"));
    }

    @Test
    void fireboltsIgniteGrassAlongThePathAndAttackTheNearestTarget() {
        GameSession game = game();
        Position grass = new Position(8, 3);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        Monster target = new Monster(MonsterType.TRAINING_DUMMY, grass, false);
        game.addMonster(target);
        Wand firebolt = new Wand(Wand.Kind.FIREBOLT, 2);

        CommandResult result = WandZapper.zap(game, firebolt);

        assertTrue(result.performed());
        assertEquals(1, firebolt.charges());
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
    }

    private static GameSession game() {
        FixedFloorSource source = new FixedFloorSource().add("Test floor",
                "#############",
                "#...........#",
                "#...........#",
                "#....@......#",
                "#...........#",
                "#...........#",
                "#############");
        return new GameSession(41L, source, "Tester");
    }
}
