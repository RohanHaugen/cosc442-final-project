package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatTest {

    @Test
    void reportsKillsAndPlayerDamageAndRejectsUnsupportedRangedAttacks() {
        GameSession game = new GameSession(23L,
                new FixedFloorSource().add("Room", "#######", "#.....#", "#..@..#", "#.....#", "#######"),
                "Tester");
        Monster target = new Monster(MonsterType.GIANT_RAT,
                game.player().position().step(Direction.EAST), true);
        target.takeDamage(target.hp() - 1);
        game.addMonster(target);
        AttackResult kill = Combat.attackWith(game, game.player(), target,
                AttackProfile.basic(100, 10, 10, 0, "strike"), false);
        assertTrue(kill.hit());
        assertTrue(kill.killed());
        assertFalse(game.monsters().contains(target));
        assertEquals(1, game.player().kills());
        assertTrue(game.stats().damageDealt() >= 1);

        Monster attacker = new Monster(MonsterType.GIANT_RAT,
                game.player().position().step(Direction.WEST), false);
        game.addMonster(attacker);
        int hp = game.player().hp();
        Combat.attackWith(game, attacker, game.player(),
                new AttackProfile(100, 3, 3, DamageType.FIRE, 0, EffectType.BURNING, 100, 3, 1, "bite"),
                false);
        assertEquals(hp - 3, game.player().hp());
        assertEquals(3, game.stats().damageTaken());
        assertThrows(IllegalArgumentException.class,
                () -> Combat.attack(game, game.player(), attacker, true));
    }

    @Test
    void attackConvenienceMethodUsesMeleeProfile() {
        GameSession game = new GameSession(24L,
                new FixedFloorSource().add("Room", "#######", "#.....#", "#..@..#", "#.....#", "#######"),
                "Tester");
        Monster target = new Monster(MonsterType.GIANT_RAT,
                game.player().position().step(Direction.EAST), true);
        game.addMonster(target);
        AttackResult result = Combat.attack(game, game.player(), target, false);
        assertTrue(result.hit());
        assertTrue(game.messages().size() > 1);
    }
}
