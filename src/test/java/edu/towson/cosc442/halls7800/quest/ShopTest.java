package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void sellsAndBuysStacksAtTheDocumentedPrices() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(4));
        Player player = new Player("Ada", new Position(0, 0));
        Identification id = new Identification(new SplitMixRng(5));
        Item potion = shop.stock().get(0);
        int price = Shop.buyPrice(potion);
        player.addGold(price);

        assertTrue(shop.buy(0, player, id).contains("buy"));
        assertEquals(price, Shop.buyPrice(potion));
        assertEquals(0, player.gold());
        assertTrue(player.inventory().contains(potion));
        assertTrue(id.isIdentified((Potion) potion));
        assertTrue(shop.stock().size() < 12);

        int sellPrice = Shop.sellPrice(potion);
        String result = shop.sell(potion, player, id);
        assertTrue(result.contains("sell"));
        assertEquals(sellPrice, player.gold());
        assertFalse(player.inventory().contains(potion));
        assertTrue(shop.stock().contains(potion));
    }

    @Test
    void rejectsUnavailablePurchasesAndUnsuitableSales() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(6));
        Player player = new Player("Ada", new Position(0, 0));
        Identification id = new Identification(new SplitMixRng(7));
        Item item = shop.stock().get(0);

        assertTrue(shop.buy(-1, player, id).contains("Don't have"));
        assertTrue(shop.buy(0, player, id).contains("gold"));
        assertTrue(shop.sell(item, player, id).contains("don't seem"));

        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);
        assertTrue(shop.sell(weapon, player, id).contains("Take it off"));
        player.setWeapon(null);
        assertTrue(shop.sell(new KeyItem(KeyItem.MASTER), player, id).contains("don't seem"));
        KeyItem questItem = new KeyItem(KeyItem.MASTER);
        player.inventory().add(questItem);
        assertTrue(shop.sell(questItem, player, id).contains("couldn't put a price"));
    }

    @Test
    void failedPurchaseDoesNotChargeGoldOrRemoveStock() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(8));
        Player player = new Player("Lin", new Position(0, 0));
        Identification id = new Identification(new SplitMixRng(9));
        for (int i = 0; i < player.inventory().capacity(); i++) {
            player.inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true));
        }

        Item item = shop.stock().get(0);
        int initialGold = Shop.buyPrice(item);
        player.addGold(initialGold);

        assertTrue(shop.buy(0, player, id).contains("pack's full"));

        assertEquals(initialGold, player.gold());
        assertTrue(shop.stock().contains(item));
    }

    @Test
    void labelsItemsWithTheirKnownNamesAndEnforcesPackCapacity() {
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(Shop.label(potion).contains("potion of healing"));
        Weapon unknown = new Weapon(Weapon.Kind.DAGGER, 0, false);
        assertTrue(Shop.label(unknown).contains("dagger"));
        assertTrue(unknown.isKnown());

        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(8));
        Player full = new Player("Lin", new Position(0, 0));
        for (int i = 0; i < full.inventory().capacity(); i++) {
            full.inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true));
        }
        Item item = shop.stock().get(0);
        full.addGold(Shop.buyPrice(item));
        assertTrue(shop.buy(0, full, new Identification(new SplitMixRng(9))).contains("pack's full"));
    }
}
