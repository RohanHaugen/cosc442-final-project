package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class ThrowablePotionTest {

    @Test
    void potionThrowUsesOneTurnRemovesOneFromStackAndPoisonsTarget() {
        GameSession game = game();
        Potion stack = new Potion(Potion.Kind.POISON, 3);
        game.player().inventory().add(stack);
        Monster target = addTarget(game, 2, 0);
        target.setState(Monster.State.SLEEPING);

        int potionSlot = slotOf(game, Potion.Kind.POISON);
        CommandResult result = new ThrowCommand(potionSlot).execute(game);

        assertTrue(result.performed());
        assertEquals(2, game.player().inventory().get(potionSlot).quantity());
        assertTrue(target.effects().has(EffectType.POISONED));
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(2, target.effects().magnitude(EffectType.POISONED));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.itemsAt(target.position()).isEmpty());
    }

    @Test
    void confusionBlindnessAndLiquidFireApplyTheirStatusEffects() {
        assertEffect(Potion.Kind.CONFUSION, EffectType.CONFUSED, 8, 0);
        assertEffect(Potion.Kind.BLINDNESS, EffectType.BLINDED, 10, 0);
        assertEffect(Potion.Kind.LIQUID_FIRE, EffectType.BURNING, 4, 2);
    }

    @Test
    void beneficialAndOtherPotionsAreWastedWithoutIdentifying() {
        GameSession healingGame = game();
        healingGame.player().inventory().add(new Potion(Potion.Kind.HASTE, 1));
        addTarget(healingGame, 2, 0);

        CommandResult healing = new ThrowCommand(slotOf(healingGame, Potion.Kind.HASTE)).execute(healingGame);

        assertTrue(healing.performed());
        assertTrue(healing.message().contains("wasted"));
        assertFalse(healingGame.identification().isKnown(Potion.Kind.HASTE));
    }

    @Test
    void poisonAndFireImmunitiesAndWetFireResistThePotion() {
        GameSession poisonGame = game();
        poisonGame.player().inventory().add(new Potion(Potion.Kind.POISON, 1));
        Monster immuneRat = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                game().player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST)
                        .step(edu.towson.cosc442.halls7800.world.Direction.EAST), true);
        poisonGame.addMonster(immuneRat);
        poisonGame.refreshVisibility();

        new ThrowCommand(slotOf(poisonGame, Potion.Kind.POISON)).execute(poisonGame);

        assertFalse(immuneRat.effects().has(EffectType.POISONED));
        assertFalse(poisonGame.identification().isKnown(Potion.Kind.POISON));

        GameSession fireGame = game();
        fireGame.player().inventory().add(new Potion(Potion.Kind.LIQUID_FIRE, 1));
        Monster wetTarget = addTarget(fireGame, 2, 0);
        wetTarget.applyEffect(EffectType.WET, 5, 0);

        new ThrowCommand(slotOf(fireGame, Potion.Kind.LIQUID_FIRE)).execute(fireGame);

        assertFalse(wetTarget.effects().has(EffectType.BURNING));
        assertFalse(fireGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));

        GameSession immuneFireGame = game();
        immuneFireGame.player().inventory().add(new Potion(Potion.Kind.LIQUID_FIRE, 1));
        Monster fireImmune = new Monster(MonsterType.FIREWALL_ELEMENTAL,
                immuneFireGame.player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST)
                        .step(edu.towson.cosc442.halls7800.world.Direction.EAST), true);
        immuneFireGame.addMonster(fireImmune);
        immuneFireGame.refreshVisibility();

        new ThrowCommand(slotOf(immuneFireGame, Potion.Kind.LIQUID_FIRE)).execute(immuneFireGame);

        assertFalse(fireImmune.effects().has(EffectType.BURNING));
        assertFalse(immuneFireGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void repeatedEffectsStackAndAlertEvenWhenThereIsNoEffect() {
        GameSession game = game();
        game.player().inventory().add(new Potion(Potion.Kind.POISON, 2));
        Monster target = addTarget(game, 2, 0);
        target.applyEffect(EffectType.POISONED, 4, 2);

        new ThrowCommand(slotOf(game, Potion.Kind.POISON)).execute(game);

        assertEquals(4, target.effects().magnitude(EffectType.POISONED));
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(Monster.State.HUNTING, target.state());

        game.player().inventory().add(new Potion(Potion.Kind.HEALING, 1));
        game.identification().learn(Potion.Kind.POISON);
        target.setState(Monster.State.SLEEPING);
        new ThrowCommand(game.player().inventory().indexOf(
                game.player().inventory().ofType(Potion.class).stream()
                        .filter(p -> p.kind() == Potion.Kind.HEALING).findFirst().orElseThrow())).execute(game);
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void liquidFireFallsShortAndIgnitesTallGrassAtTheStoppingTile() {
        GameSession game = game();
        Position player = game.player().position();
        Position grass = player;
        Position chasm = player.step(edu.towson.cosc442.halls7800.world.Direction.EAST);
        Position targetPosition = chasm.step(edu.towson.cosc442.halls7800.world.Direction.EAST);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        game.floor().setTerrain(chasm, Terrain.CHASM);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
        game.refreshVisibility();
        game.player().inventory().add(new Potion(Potion.Kind.LIQUID_FIRE, 1));

        CommandResult result = new ThrowCommand(slotOf(game, Potion.Kind.LIQUID_FIRE)).execute(game);

        assertTrue(result.performed());
        assertTrue(result.message().contains("falls short"));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertTrue(game.itemsAt(grass).isEmpty());
    }

    @Test
    void rejectedThrowsAndDartsStillUseExistingRules() {
        GameSession game = game();
        assertFalse(new ThrowCommand(99).execute(game).performed());

        Potion poison = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(poison);
        int slot = slotOf(game, Potion.Kind.POISON);
        assertFalse(new ThrowCommand(slot).execute(game).performed());
        assertEquals(1, game.player().inventory().get(slot).quantity());
    }

    private static void assertEffect(Potion.Kind kind, EffectType effect, int duration, int magnitude) {
        GameSession game = game();
        game.player().inventory().add(new Potion(kind, 1));
        Monster target = addTarget(game, 2, 0);

        new ThrowCommand(slotOf(game, kind)).execute(game);

        assertTrue(target.effects().has(effect));
        assertEquals(duration, target.effects().remaining(effect));
        assertEquals(magnitude, target.effects().magnitude(effect));
        assertEquals(Monster.State.HUNTING, target.state());
        assertTrue(game.identification().isKnown(kind));
    }

    private static int slotOf(GameSession game, Potion.Kind kind) {
        for (Potion potion : game.player().inventory().ofType(Potion.class)) {
            if (potion.kind() == kind) {
                return game.player().inventory().indexOf(potion);
            }
        }
        throw new AssertionError("No potion of " + kind + " in inventory");
    }

    private static Monster addTarget(GameSession game, int east, int north) {
        Position targetPosition = game.player().position()
                .offset(east, north);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
        game.refreshVisibility();
        return target;
    }

    private static GameSession game() {
        FixedFloorSource source = new FixedFloorSource().add("Room",
                "#############",
                "#...........#",
                "#...........#",
                "#....@......#",
                "#...........#",
                "#...........#",
                "#############");
        return new GameSession(73L, source, "Tester");
    }
}
