package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameEvent;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterBehaviorTest {

    @Test
    void sleepingBossWakesAsSoonAsItSeesThePlayer() {
        GameSession game = game();
        Monster boss = new Monster(MonsterType.SPAGHETTI_HYDRA,
                game.player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST), true);
        game.addMonster(boss);
        boolean[] awakened = {false};
        game.events().subscribe(event -> awakened[0] |= event.type() == GameEvent.Type.BOSS_AWAKENED);

        MonsterAi.takeTurn(boss, game);

        assertEquals(Monster.State.HUNTING, boss.state());
        assertEquals(game.player().position(), boss.lastKnownPlayerPosition());
        assertTrue(awakened[0]);
    }

    @Test
    void huntingMonstersApproachAndFleeingMonstersRetreat() {
        GameSession game = game();
        Monster hunter = new Monster(MonsterType.GIANT_RAT, new Position(8, 3), false);
        hunter.setState(Monster.State.HUNTING);
        hunter.setLastKnownPlayerPosition(game.player().position());
        game.addMonster(hunter);
        int distance = hunter.position().distanceTo(game.player().position());

        assertEquals(hunter.actionCost(), MonsterAi.takeTurn(hunter, game));
        assertTrue(hunter.position().distanceTo(game.player().position()) < distance);
        assertTrue(MonsterAi.canSee(hunter, game.player(), game.floor()));

        Monster fleeing = new Monster(MonsterType.SYNTAX_ERROR_SPRITE, new Position(7, 5), false);
        fleeing.takeDamage(6);
        fleeing.setState(Monster.State.HUNTING);
        fleeing.setLastKnownPlayerPosition(game.player().position());
        game.addMonster(fleeing);
        int beforeFlee = fleeing.position().distanceTo(game.player().position());
        MonsterAi.takeTurn(fleeing, game);
        assertEquals(Monster.State.FLEEING, fleeing.state());
        assertTrue(fleeing.position().distanceTo(game.player().position()) > beforeFlee);
    }

    @Test
    void stationaryAndStunnedMonstersSpendTheirTurnWithoutMoving() {
        GameSession game = game();
        Monster dummy = new Monster(MonsterType.TRAINING_DUMMY, new Position(7, 3), false);
        Position original = dummy.position();
        game.addMonster(dummy);
        MonsterAi.takeTurn(dummy, game);
        assertEquals(original, dummy.position());

        Monster stunned = new Monster(MonsterType.GIANT_RAT, new Position(7, 5), false);
        stunned.alert();
        stunned.applyEffect(EffectType.STUNNED, 3, 0);
        game.addMonster(stunned);
        original = stunned.position();
        MonsterAi.takeTurn(stunned, game);
        assertEquals(original, stunned.position());
    }

    @Test
    void bossPhasesSummonMinionsAndApplyTheirSignatureEffects() {
        GameSession game = game();
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(6, 3), false);
        game.addMonster(hydra);
        hydra.takeDamage(15);
        BossAi.checkPhases(hydra, game);
        assertEquals(1, hydra.bossPhase());
        assertEquals(2, game.monsters().stream()
                .filter(monster -> monster.type() == MonsterType.NULL_POINTER_IMP).count());

        Monster colossus = new Monster(MonsterType.DEADLOCK_COLOSSUS, new Position(10, 7), false);
        game.addMonster(colossus);
        colossus.takeDamage(35);
        BossAi.checkPhases(colossus, game);
        assertTrue(colossus.effects().has(EffectType.HASTED));

        Monster wyrm = new Monster(MonsterType.ZERO_DAY_WYRM, new Position(10, 3), false);
        game.addMonster(wyrm);
        wyrm.takeDamage(60);
        BossAi.checkPhases(wyrm, game);
        assertTrue(wyrm.effects().has(EffectType.SHIELDED));

        Monster registrar = new Monster(MonsterType.HOLLOW_REGISTRAR, new Position(6, 7), false);
        game.addMonster(registrar);
        registrar.takeDamage(140);
        BossAi.checkPhases(registrar, game);
        assertEquals(3, registrar.bossPhase());
        assertTrue(registrar.effects().has(EffectType.HASTED));
        assertTrue(BossAi.thresholds(MonsterType.HOLLOW_REGISTRAR).length == 3);
        assertEquals(0, BossAi.thresholds(MonsterType.GIANT_RAT).length);
    }

    @Test
    void splittingAndThievingTraitsReactOnlyToValidHits() {
        GameSession game = game();
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, new Position(6, 3), false);
        game.addMonster(ooze);
        MonsterAbilities.afterHit(game, ooze, AttackResult.miss());
        assertEquals(1, game.monsters().size());
        ooze.takeDamage(4);
        MonsterAbilities.afterHit(game, ooze, new AttackResult(true, false, 4, 0, false, false, null));
        assertEquals(2, game.monsters().size());
        assertEquals(1, ooze.generation());

        Monster thief = new Monster(MonsterType.SESSION_HIJACKER, new Position(6, 6), false);
        game.addMonster(thief);
        game.player().addGold(20);
        MonsterAbilities.afterHittingPlayer(game, thief, AttackResult.miss());
        assertEquals(0, thief.stolenGold());
        MonsterAbilities.afterHittingPlayer(game, thief,
                new AttackResult(true, false, 1, 0, false, false, null));
        assertEquals(15, thief.stolenGold());
        assertEquals(5, game.player().gold());
        assertEquals(MonsterAbilities.THIEF_FLEE_TURNS, thief.fearTurns());
        MonsterAbilities.afterHittingPlayer(game, thief,
                new AttackResult(true, false, 1, 0, false, false, null));
        assertEquals(5, game.player().gold());
    }

    @Test
    void companionFollowsThePlayerAndRetreatsWhenKnockedOut() {
        GameSession game = game();
        assertTrue(game.recruitCompanion());
        Companion doc = game.companion();
        assertNotNull(doc);
        game.moveCreature(game.player(), new Position(10, 7));
        int distance = doc.position().distanceTo(game.player().position());
        CompanionAi.takeTurn(doc, game);
        assertTrue(doc.position().distanceTo(game.player().position()) < distance);

        doc.takeDamage(doc.hp());
        CompanionAi.takeTurn(doc, game);
        assertNull(game.companion());
        assertTrue(game.isCompanionResting());
        assertFalse(game.recruitCompanion());
    }

    private static GameSession game() {
        FixedFloorSource source = new FixedFloorSource().add("Test floor",
                "#############",
                "#...........#",
                "#...........#",
                "#....@......#",
                "#...........#",
                "#...........#",
                "#...........#",
                "#...........#",
                "#############");
        return new GameSession(17L, source, "Tester");
    }
}
