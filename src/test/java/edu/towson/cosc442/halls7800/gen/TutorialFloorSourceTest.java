package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class TutorialFloorSourceTest {

    @Test
    void buildsAndPopulatesTheSingleTutorialFloor() {
        TutorialFloorSource source = new TutorialFloorSource();
        var floor = source.createFloor(0);
        var contents = source.populate(floor);

        assertEquals(0, source.deepestDepth());
        assertTrue(source.isTutorial());
        assertTrue(source.welcomeMessage().contains("Orientation"));
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(1));
        assertEquals(9, contents.npcs().size());
        assertTrue(contents.npcs().stream().allMatch(npc -> npc.role() == Npc.Role.SIGN));
        assertEquals(1, contents.monsters().size());
        assertEquals(MonsterType.TRAINING_DUMMY, contents.monsters().get(0).type());
        assertNotNull(contents.trapAt(new Position(37, 4)));
        assertTrue(contents.itemsAt(new Position(14, 4)).get(0) instanceof Potion);
        assertTrue(contents.itemsAt(new Position(16, 3)).get(0) instanceof ThrownWeapon);
        assertTrue(contents.itemsAt(new Position(17, 5)).get(0) instanceof Weapon);
        assertTrue(contents.itemsAt(new Position(18, 4)).get(0) instanceof Gold);
        assertTrue(contents.itemsAt(new Position(48, 4)).get(0) instanceof Scroll);
        assertTrue(contents.itemsAt(new Position(15, 6)).get(0) instanceof Food);
        assertEquals(6, contents.itemStackCount());
    }
}
