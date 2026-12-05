package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DropCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(13L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"),
                "Tester");
    }

    @Test
    void encodesDropAndRejectsAnEmptyPackSlot() {
        DropCommand command = new DropCommand(99);

        assertEquals("R:99", command.encode());
        CommandResult result = command.execute(game);

        assertFalse(result.performed());
        assertEquals("You don't have that item.", result.message());
        assertEquals(0, game.turn());
    }

    @Test
    void dropsTheEntireStackAtThePlayersCurrentPosition() {
        Potion stack = new Potion(Potion.Kind.HASTE, 3);
        assertTrue(game.player().inventory().add(stack));
        int slot = game.player().inventory().indexOf(stack);
        Position here = game.player().position();

        CommandResult result = new DropCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(game.player().actionCost(), result.timeCost());
        assertFalse(game.player().inventory().items().contains(stack));
        assertSame(stack, game.itemsAt(here).get(0));
        assertEquals(3, game.itemsAt(here).get(0).quantity());
        assertTrue(result.message().startsWith("You drop "));
    }

    @Test
    void unequipsAndDropsTheWeaponAndArmor() {
        Weapon weapon = game.player().weapon();
        int weaponSlot = game.player().inventory().indexOf(weapon);
        CommandResult weaponDrop = new DropCommand(weaponSlot).execute(game);
        assertTrue(weaponDrop.performed());
        assertNull(game.player().weapon());
        assertTrue(game.itemsAt(game.player().position()).contains(weapon));

        Armor armor = game.player().wornArmor();
        int armorSlot = game.player().inventory().indexOf(armor);
        CommandResult armorDrop = new DropCommand(armorSlot).execute(game);
        assertTrue(armorDrop.performed());
        assertNull(game.player().wornArmor());
        assertTrue(game.itemsAt(game.player().position()).contains(armor));
    }

    @Test
    void refusesToDropCursedEquippedGear() {
        Weapon weapon = game.player().weapon();
        weapon.addUpgrade(-1);
        int slot = game.player().inventory().indexOf(weapon);

        CommandResult result = new DropCommand(slot).execute(game);

        assertFalse(result.performed());
        assertTrue(result.message().contains("cursed"));
        assertTrue(result.message().contains("won't come off"));
        assertSame(weapon, game.player().weapon());
        assertTrue(game.player().inventory().items().contains(weapon));
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }
}
