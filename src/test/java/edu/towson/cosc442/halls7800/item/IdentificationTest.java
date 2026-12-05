package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class IdentificationTest {

    @Test
    void assignsRunSpecificAppearancesAndLearnsKindsOnlyOnce() {
        Identification first = new Identification(new SplitMixRng(1));
        assertEquals(Potion.Kind.values().length,
                Arrays.stream(Potion.Kind.values()).map(first::colorOf).distinct().count());
        assertEquals(Scroll.Kind.values().length,
                Arrays.stream(Scroll.Kind.values()).map(first::labelOf).distinct().count());
        assertFalse(first.isKnown(Potion.Kind.HASTE));
        assertTrue(first.learn(Potion.Kind.HASTE));
        assertFalse(first.learn(Potion.Kind.HASTE));
        assertTrue(first.isKnown(Potion.Kind.HASTE));
        assertTrue(first.learn(Scroll.Kind.DEBUGGING));
        assertFalse(first.learn(Scroll.Kind.DEBUGGING));
        assertTrue(first.isKnown(Scroll.Kind.DEBUGGING));
    }

    @Test
    void identifiesItemsByTheirCategoryAndReturnsIndependentKnownSets() {
        Identification id = new Identification(new SplitMixRng(3));
        Potion potion = new Potion(Potion.Kind.VITALITY, 1);
        Scroll scroll = new Scroll(Scroll.Kind.CONTEXT_SWITCHING, 1);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 2, false);
        QuestItem quest = new QuestItem(QuestItem.Kind.DIPLOMA, 1);

        assertFalse(id.isIdentified(potion));
        assertFalse(id.isIdentified(scroll));
        assertFalse(id.isIdentified(weapon));
        assertTrue(id.isIdentified(quest));
        id.identify(potion);
        id.identify(scroll);
        id.identify(weapon);
        assertTrue(id.isIdentified(potion));
        assertTrue(id.isIdentified(scroll));
        assertTrue(id.isIdentified(weapon));
        assertEquals(1, id.knownPotions().size());
        assertEquals(1, id.knownScrolls().size());
        id.knownPotions().clear();
        id.knownScrolls().clear();
        assertTrue(id.isKnown(Potion.Kind.VITALITY));
        assertTrue(id.isKnown(Scroll.Kind.CONTEXT_SWITCHING));
        assertTrue(id.isIdentified(new Gold(5)));
    }
}
