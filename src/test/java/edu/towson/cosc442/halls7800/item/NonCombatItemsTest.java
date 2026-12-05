package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class NonCombatItemsTest {

    @Test
    void goldStacksAndSplitsAsCurrency() {
        Gold gold = new Gold(5);
        Gold other = new Gold(3);
        Identification id = new Identification(new SplitMixRng(1));

        assertEquals(ItemCategory.GOLD, gold.category());
        assertEquals("gold coin", gold.name(id));
        assertEquals("gold coins", gold.pluralName(id));
        assertEquals("5 gold coins", gold.describe(id));
        assertEquals(1, gold.value());
        assertTrue(gold.isStackable());
        assertTrue(gold.canStackWith(other));
        assertFalse(gold.canStackWith(new KeyItem(1)));
        assertEquals(5, gold.quantity());
        Item split = gold.split(2);
        assertEquals(2, split.quantity());
        assertEquals(3, gold.quantity());
        assertEquals("Goldx2", split.toString());
    }

    @Test
    void keysRecognizeTheirDepthAndMasterKeyBehavior() {
        KeyItem key = new KeyItem(4);
        KeyItem master = new KeyItem(KeyItem.MASTER);
        Identification id = new Identification(new SplitMixRng(2));

        assertEquals(ItemCategory.KEY, key.category());
        assertEquals(4, key.depth());
        assertFalse(key.isMaster());
        assertTrue(key.opens(4));
        assertFalse(key.opens(3));
        assertEquals("vault key (depth 4)", key.name(id));
        assertEquals("vault keys (depth 4)", key.pluralName(id));
        assertEquals(0, key.value());
        assertEquals(KeyItem.MASTER, master.depth());
        assertTrue(master.isMaster());
        assertTrue(master.opens(0));
        assertTrue(master.opens(99));
        assertEquals("master key", master.name(id));
        assertEquals("master keys", master.pluralName(id));
        assertFalse(key.isStackable());
        assertFalse(key.canStackWith(new KeyItem(4)));
        assertEquals(1, key.quantity());
    }

    @Test
    void questItemsStackPagesButKeepTheDiplomaUnique() {
        Identification id = new Identification(new SplitMixRng(3));
        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        QuestItem anotherPage = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1);
        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);

        assertEquals(ItemCategory.QUEST, pages.category());
        assertEquals("torn requirements page", pages.name(id));
        assertEquals("torn requirements pages", pages.pluralName(id));
        assertEquals("3 torn requirements pages", pages.describe(id));
        assertTrue(pages.isStackable());
        assertTrue(pages.canStackWith(anotherPage));
        assertFalse(pages.canStackWith(diploma));
        QuestItem splitPage = (QuestItem) pages.split(1);
        assertSame(pages.kind(), splitPage.kind());
        assertEquals(2, pages.quantity());

        assertEquals("Diploma of Ascendance", diploma.name(id));
        assertEquals("Diplomas of Ascendance", diploma.pluralName(id));
        assertEquals("the Diploma of Ascendance", diploma.describe(id));
        assertEquals(0, diploma.value());
        assertFalse(diploma.isStackable());
        assertFalse(diploma.canStackWith(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));
    }
}
