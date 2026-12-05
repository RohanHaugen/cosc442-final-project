package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class UseItemCommandCoverageTest {

    @Test
    void drinksEveryPotionKindAndIdentifiesEachOne() {
        long seed = 100;
        for (Potion.Kind kind : Potion.Kind.values()) {
            GameSession game = game(seed++);
            Potion potion = new Potion(kind, 1);
            game.player().inventory().add(potion);
            if (kind == Potion.Kind.CLEANSING) {
                game.player().applyEffect(EffectType.POISONED, 5, 1);
            }
            int slot = game.player().inventory().ofType(Potion.class).stream()
                    .filter(existing -> existing.kind() == kind)
                    .mapToInt(game.player().inventory()::indexOf).findFirst().orElseThrow();

            assertTrue(new UseItemCommand(slot).execute(game).performed(), kind.name());
            assertTrue(game.identification().isKnown(kind), kind.name());
            assertEquals(1, game.stats().potionsDrunk());
        }
    }

    @Test
    void togglesWeaponsAndArmorAndHonorsCurses() {
        GameSession game = game(111L);
        Weapon sword = new Weapon(Weapon.Kind.SHORT_SWORD, 1, false);
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, false);
        game.player().inventory().add(sword);
        game.player().inventory().add(armor);
        int swordSlot = game.player().inventory().indexOf(sword);
        int armorSlot = game.player().inventory().indexOf(armor);

        assertTrue(new UseItemCommand(swordSlot).execute(game).performed());
        assertEquals(sword, game.player().weapon());
        assertTrue(sword.isKnown());
        assertTrue(new UseItemCommand(swordSlot).execute(game).performed());
        assertEquals(null, game.player().weapon());
        assertTrue(new UseItemCommand(armorSlot).execute(game).performed());
        assertEquals(armor, game.player().wornArmor());
        assertTrue(new UseItemCommand(armorSlot).execute(game).performed());
        assertEquals(null, game.player().wornArmor());

        Weapon cursed = new Weapon(Weapon.Kind.MACE, -1, true);
        Weapon alternate = new Weapon(Weapon.Kind.SPEAR, 0, true);
        game.player().inventory().add(cursed);
        game.player().inventory().add(alternate);
        game.player().setWeapon(cursed);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(alternate)).execute(game).performed());

        Armor cursedArmor = new Armor(Armor.Kind.CHAIN_MAIL, -1, true);
        game.player().inventory().add(cursedArmor);
        game.player().setWornArmor(cursedArmor);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(armor)).execute(game).performed());
    }

    @Test
    void readsEveryScrollKindAndRejectsReadingWhileBlind() {
        long seed = 200;
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            GameSession game = game(seed++);
            if (kind == Scroll.Kind.CODE_REVIEW) {
                Monster monster = new Monster(MonsterType.GIANT_RAT,
                        game.player().position().step(Direction.EAST), true);
                game.addMonster(monster);
                game.refreshVisibility();
            }
            if (kind == Scroll.Kind.REFACTORING) {
                Weapon cursed = new Weapon(Weapon.Kind.MACE, -1, true);
                game.player().inventory().add(cursed);
                game.player().setWeapon(cursed);
            }
            if (kind == Scroll.Kind.DEBUGGING) {
                game.player().inventory().add(new Weapon(Weapon.Kind.MACE, -1, true));
            }
            Scroll scroll = new Scroll(kind, 1);
            game.player().inventory().add(scroll);
            int slot = game.player().inventory().indexOf(scroll);
            assertTrue(new UseItemCommand(slot).execute(game).performed(), kind.name());
            assertTrue(game.identification().isKnown(kind), kind.name());
            assertEquals(1, game.stats().scrollsRead());
        }

        GameSession blind = game(220L);
        blind.player().applyEffect(EffectType.BLINDED, 4, 0);
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        blind.player().inventory().add(scroll);
        assertFalse(new UseItemCommand(blind.player().inventory().indexOf(scroll)).execute(blind).performed());
        assertTrue(blind.player().inventory().contains(scroll));
    }

    @Test
    void eatsFoodHandlesKeysQuestItemsWandsAndTheDiploma() {
        GameSession game = game(301L);
        Food food = new Food(Food.Kind.MYSTERY_MEAT, 1);
        game.player().inventory().add(food);
        assertTrue(new UseItemCommand(game.player().inventory().indexOf(food)).execute(game).performed());

        KeyItem key = new KeyItem(1);
        game.player().inventory().add(key);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(key)).execute(game).performed());
        QuestItem page = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1);
        game.player().inventory().add(page);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(page)).execute(game).performed());
        Wand wand = new Wand(Wand.Kind.INTERRUPTS, 2);
        game.player().inventory().add(wand);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(wand)).execute(game).performed());
        assertFalse(new UseItemCommand(99).execute(game).performed());

        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        game.player().inventory().add(diploma);
        assertFalse(new UseItemCommand(game.player().inventory().indexOf(diploma)).execute(game).performed());

        GameSession away = new GameSession(302L,
                new FixedFloorSource().add("Atrium", ROOM).add("First floor", ROOM), "Tester");
        away.changeFloor(1);
        QuestItem carriedDiploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        away.player().inventory().add(carriedDiploma);
        assertTrue(new UseItemCommand(away.player().inventory().indexOf(carriedDiploma)).execute(away).performed());
        assertEquals(0, away.depth());
    }

    private static final String[] ROOM = {
        "###############",
        "#.............#",
        "#.............#",
        "#......@......#",
        "#.............#",
        "#.............#",
        "###############"
    };

    private static GameSession game(long seed) {
        return new GameSession(seed, new FixedFloorSource().add("Room", ROOM), "Tester");
    }
}
