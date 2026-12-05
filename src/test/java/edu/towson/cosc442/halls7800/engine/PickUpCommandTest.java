package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void picksUpItemsAndGoldButRejectsEmptyOrFullPack() {
        GameSession game = new GameSession(4L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        Position here = game.player().position();
        PickUpCommand command = new PickUpCommand();

        assertEquals("G", command.encode());
        assertFalse(command.execute(game).performed());

        Food food = new Food(Food.Kind.MYSTERY_MEAT, 1);
        game.contents().addItem(here, food);
        assertEquals(1, game.itemsAt(here).size());
        assertTrue(command.execute(game).performed(), "pack size=" + game.player().inventory().size());
        assertTrue(game.player().inventory().contains(food));
        assertTrue(game.itemsAt(here).isEmpty());

        game.contents().addItem(here, new Gold(7));
        assertTrue(command.execute(game).performed());
        assertEquals(7, game.player().gold());
        assertEquals(7, game.stats().goldCollected());

        while (!game.player().inventory().isFull()) {
            game.player().inventory().add(new KeyItem(100 + game.player().inventory().size()));
        }
        game.contents().addItem(here, new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        assertFalse(command.execute(game).performed());
        assertEquals(1, game.itemsAt(here).size());
    }
}
