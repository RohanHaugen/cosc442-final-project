package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void enforcesCapacityAndRemovesStackQuantitiesSafely() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(IllegalArgumentException.class, () -> new Inventory(27));
        Inventory pack = new Inventory(2);
        Potion potions = new Potion(Potion.Kind.HEALING, 3);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        assertTrue(pack.canAdd(potions));
        assertTrue(pack.add(potions));
        assertTrue(pack.add(weapon));
        assertFalse(pack.canAdd(new Armor(Armor.Kind.LEATHER, 0, true)));
        assertFalse(pack.add(new Armor(Armor.Kind.LEATHER, 0, true)));
        assertTrue(pack.isFull());

        Item removed = pack.remove(potions, 2);
        assertEquals(2, removed.quantity());
        assertEquals(1, potions.quantity());
        assertEquals(0, pack.indexOf(potions));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(potions, 0));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(potions, 2));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(new Potion(Potion.Kind.HEALING, 1), 1));
        assertEquals(potions, pack.removeOne(potions));
        assertEquals(weapon, pack.remove(weapon, 1));
        assertFalse(pack.isFull());
        assertThrows(UnsupportedOperationException.class, () -> pack.items().clear());
    }

    @Test
    void supportsSlotLookupTypeFilteringAndRejectsGold() {
        Inventory pack = new Inventory();
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        pack.add(potion);
        pack.add(new Weapon(Weapon.Kind.DAGGER, 0, true));

        assertEquals(0, pack.indexOf(potion));
        assertEquals(potion, pack.get(0));
        assertNull(pack.get(-1));
        assertNull(pack.get(2));
        assertEquals(2, pack.ofType(Item.class).size());
        assertEquals(List.of(potion), pack.ofType(Potion.class));
        assertEquals('a', Inventory.letterFor(0));
        assertEquals('z', Inventory.letterFor(25));
        assertEquals(0, Inventory.indexFor('A'));
        assertEquals(25, Inventory.indexFor('z'));
        assertEquals(-1, Inventory.indexFor('1'));
        assertThrows(IllegalArgumentException.class, () -> pack.add(new Gold(1)));
        assertThrows(NullPointerException.class, () -> pack.add(null));
    }
}
