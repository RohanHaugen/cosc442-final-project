package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.util.ScriptedRng;
import org.junit.jupiter.api.Test;

class ItemGeneratorTest {

    private final ItemGenerator generator = new ItemGenerator();

    @Test
    void categoryWeightsAndDepthGatedWandsAreCorrect() {
        assertEquals(0, generator.categoryTable(0).weightOf(ItemCategory.WAND));
        assertEquals(5, generator.categoryTable(2).weightOf(ItemCategory.WAND));
        assertEquals(10, generator.categoryTable(0).weightOf(ItemCategory.WEAPON));
        assertEquals(13, generator.categoryTable(9).weightOf(ItemCategory.WEAPON));
    }

    @Test
    void constructsEachItemFamilyAndUsesDepthAppropriateEquipment() {
        assertInstanceOf(Potion.class, generator.randomPotion(new ScriptedRng(0)));
        assertInstanceOf(Scroll.class, generator.randomScroll(new ScriptedRng(0)));
        assertInstanceOf(Food.class, generator.randomFood(new ScriptedRng(0)));
        Weapon weapon = generator.randomWeapon(0, new ScriptedRng(0, 10));
        assertEquals(Weapon.Kind.DAGGER, weapon.kind());
        assertFalse(weapon.isKnown());
        Armor armor = generator.randomArmor(0, new ScriptedRng(0, 10));
        assertEquals(Armor.Kind.LEATHER, armor.kind());
        ThrownWeapon thrown = generator.randomThrown(1, new ScriptedRng(0, 0));
        assertEquals(3, thrown.quantity());
        Wand wand = generator.randomWand(new ScriptedRng(0, 0));
        assertEquals(Wand.Kind.FIREBOLT, wand.kind());
        assertInstanceOf(ThrownWeapon.class, generator.randomItem(1, new ScriptedRng(99, 0, 0)));
    }

    @Test
    void rollsCursesAndEveryPositiveUpgradeBand() {
        assertEquals(-1, generator.rollUpgrade(12, new ScriptedRng(0, 0)));
        assertEquals(3, generator.rollUpgrade(12, new ScriptedRng(10)));
        assertEquals(4, generator.rollUpgrade(12, new ScriptedRng(70)));
        assertEquals(5, generator.rollUpgrade(12, new ScriptedRng(90)));
        assertEquals(6, generator.rollUpgrade(12, new ScriptedRng(98)));
    }

    @Test
    void monsterDropsCanBeEquipmentGoldOrNothing() {
        assertNotNull(generator.monsterDrop(1, new ScriptedRng(0, 0, 0)));
        Gold gold = assertInstanceOf(Gold.class, generator.monsterDrop(2, new ScriptedRng(22, 0, 0)));
        assertEquals(7, gold.quantity());
        assertNull(generator.monsterDrop(2, new ScriptedRng(22, 20)));
        assertEquals(14, generator.gold(1, new ScriptedRng(0)).quantity());
        assertEquals(5, generator.startingKit().size());
        assertInstanceOf(Weapon.class, generator.startingKit().get(0));
        assertInstanceOf(Armor.class, generator.startingKit().get(1));
    }
}
