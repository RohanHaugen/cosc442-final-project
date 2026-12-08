package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void healthNameEasterEggAddsOneBaseHealth() {
        Player health = new Player("health", new Position(0, 0));
        Player healthMixedCase = new Player("Health", new Position(0, 0));
        Player other = new Player("Ada", new Position(0, 0));

        assertEquals(Player.STARTING_HP + 1, health.maxHp());
        assertEquals(Player.STARTING_HP + 1, health.hp());
        assertEquals(Player.STARTING_HP + 1, healthMixedCase.maxHp());
        assertEquals(Player.STARTING_HP, other.maxHp());
    }

    @Test
    void managesEquipmentRatingsAndGold() {
        Player player = new Player("Ada", new Position(2, 3));
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        Armor armor = new Armor(Armor.Kind.PLATE_ARMOR, 0, true);

        assertEquals(30, player.hp());
        assertEquals(6, player.accuracy());
        assertEquals(3, player.evasion());
        assertEquals(1, player.meleeAttack().minDamage());
        assertThrows(IllegalArgumentException.class, () -> player.setWeapon(weapon));
        assertThrows(IllegalArgumentException.class, () -> player.setWornArmor(armor));
        player.inventory().add(weapon);
        player.inventory().add(armor);
        player.setWeapon(weapon);
        player.setWornArmor(armor);
        assertTrue(player.isEquipped(weapon));
        assertTrue(player.isEquipped(armor));
        assertEquals(7, player.armor());
        assertEquals(0, player.evasion());
        assertEquals(4, player.meleeAttack().maxDamage());
        player.setWeapon(null);
        player.setWornArmor(null);
        assertFalse(player.isEquipped(weapon));
        assertEquals(0, player.armor());

        assertFalse(player.spendGold(1));
        assertFalse(player.spendGold(-1));
        player.addGold(10);
        assertFalse(player.spendGold(11));
        assertTrue(player.spendGold(10));
        assertEquals(0, player.gold());
        assertThrows(IllegalArgumentException.class, () -> player.addGold(-1));
    }

    @Test
    void hungerStarvationEatingAndNaturalRegenerationRespectTheirBoundaries() {
        Player player = new Player("Ada", new Position(0, 0));
        for (int i = 0; i < Player.STARTING_SATIETY; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.STARVING, player.hunger());
        assertEquals("You are starving to death!", repeatUntilStarvationDamage(player));
        assertEquals(29, player.hp());
        player.eat(1);
        assertEquals(Player.Hunger.WEAK, player.hunger());
        player.eat(5_000);
        assertEquals(Player.MAX_SATIETY, player.satiety());

        Player recovering = new Player("Lin", new Position(0, 0));
        recovering.takeDamage(2);
        for (int i = 0; i < Player.REGEN_INTERVAL - 1; i++) {
            assertEquals(0, recovering.naturalRegeneration());
        }
        assertEquals(1, recovering.naturalRegeneration());
        recovering.takeDamage(2);
        Player quick = withPerk(Perk.QUICK_RECOVERY);
        quick.takeDamage(2);
        assertEquals(0, quick.naturalRegeneration());
        assertEquals(0, quick.naturalRegeneration());
        assertEquals(1, quick.naturalRegeneration());
    }

    @Test
    void experienceLevelUpsAndPerkChoicesAreAppliedOnceAndValidated() {
        Player player = new Player("Ada", new Position(0, 0));
        assertThrows(IllegalArgumentException.class, () -> player.addExperience(-1));
        assertThrows(IllegalArgumentException.class, () -> player.gainExperience(-1, new SplitMixRng(1)));
        assertTrue(player.gainExperience(7, new SplitMixRng(1)).isEmpty());
        assertEquals(1, player.level());

        var messages = player.gainExperience(13, new SplitMixRng(5));
        assertEquals(3, player.level());
        assertEquals(20, player.experience());
        assertEquals(40, player.maxHp());
        assertTrue(messages.stream().anyMatch(text -> text.contains("level 3")));
        assertEquals(3, player.perkChoices().size());
        Perk unoffered = java.util.Arrays.stream(Perk.values())
                .filter(perk -> !player.perkChoices().contains(perk)).findFirst().orElseThrow();
        assertFalse(player.choosePerk(unoffered, new SplitMixRng(7)));
        Perk chosen = player.perkChoices().get(0);
        assertTrue(player.choosePerk(chosen, new SplitMixRng(8)));
        assertTrue(player.hasPerk(chosen));
        assertTrue(player.perkChoices().isEmpty());
        assertFalse(player.choosePerk(chosen, new SplitMixRng(9)));
        assertThrows(UnsupportedOperationException.class, () -> player.perks().clear());
    }

    @Test
    void eachPerkChangesItsIntendedPlayerCapability() {
        Player toughness = withPerk(Perk.TOUGHNESS);
        assertEquals(50, toughness.maxHp());

        Player precision = withPerk(Perk.PRECISION);
        assertEquals(10, precision.accuracy());
        assertEquals(10, precision.meleeAttack().critPercent());

        Player footwork = withPerk(Perk.FOOTWORK);
        assertEquals(6, footwork.evasion());

        Player ironStomach = withPerk(Perk.IRON_STOMACH);
        int satiety = ironStomach.satiety();
        ironStomach.tickHunger();
        ironStomach.tickHunger();
        ironStomach.tickHunger();
        assertEquals(satiety - 1, ironStomach.satiety());

        assertEquals(2, withPerk(Perk.SHARPSHOOTER).thrownDamageBonus());
        assertEquals(0, withPerk(Perk.SCAVENGER).thrownDamageBonus());

        Player berserker = withPerk(Perk.BERSERKER);
        assertEquals(4, berserker.meleeAttack().maxDamage());
        berserker.takeDamage(31);
        assertEquals(6, berserker.meleeAttack().maxDamage());
    }

    @Test
    void stunMakesThePlayerHelplessAndSlowsOrSpeedsAttacks() {
        Player player = new Player("Ada", new Position(0, 0));
        int normalCost = player.attackCost();
        player.applyEffect(EffectType.STUNNED, 2, 0);
        assertTrue(player.isHelpless());
        assertEquals(0, player.evasion());
        player.effects().remove(EffectType.STUNNED);
        player.applyEffect(EffectType.HASTED, 2, 0);
        assertTrue(player.attackCost() < normalCost);
        player.applyEffect(EffectType.SLOWED, 2, 0);
        assertTrue(player.attackCost() > normalCost);
    }

    private static String repeatUntilStarvationDamage(Player player) {
        String message = null;
        for (int i = 0; i < Player.STARVE_INTERVAL; i++) {
            String next = player.tickHunger();
            if (next != null) {
                message = next;
            }
        }
        return message;
    }

    private static Player withPerk(Perk perk) {
        for (long seed = 0; seed < 100; seed++) {
            Player player = new Player("Ada", new Position(0, 0));
            player.gainExperience(20, new SplitMixRng(seed));
            if (player.perkChoices().contains(perk)) {
                assertTrue(player.choosePerk(perk, new SplitMixRng(seed + 100)));
                return player;
            }
        }
        throw new AssertionError("Could not find a deterministic offer for " + perk);
    }
}
