package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void throwCommandWorks() {
        GameSession game = new GameSession(23L, new FixedFloorSource().add("Room",
                "#############", "#...........#", "#...........#", "#.....@.....#", "#...........#", "#############"),
                "Tester");
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);

        Position targetPosition = game.player().position().step(Direction.EAST).step(Direction.EAST);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
        game.refreshVisibility();

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(1, game.player().inventory().get(slot).quantity());
        assertEquals(1, game.itemsAt(targetPosition).size());
        assertTrue(game.itemsAt(targetPosition).get(0) instanceof ThrownWeapon thrown
                && thrown.kind() == ThrownWeapon.Kind.DART);
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
    }

    @Test
    void rejectsInvalidSlotsAndNoTargetThenThrowsAtNearestVisibleMonster() {
        GameSession game = new GameSession(17L, new FixedFloorSource().add("Room",
                "#############", "#...........#", "#...........#", "#.....@.....#", "#...........#", "#############"),
                "Tester");
        ThrowCommand invalid = new ThrowCommand(99);
        assertEquals("T:99", invalid.encode());
        assertFalse(invalid.execute(game).performed());

        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().indexOf(darts);
        assertFalse(new ThrowCommand(0).execute(game).performed());
        Position targetPosition = game.player().position().step(Direction.EAST).step(Direction.EAST);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
        game.refreshVisibility();
        assertEquals(target, ThrowCommand.nearestTarget(game));

        assertTrue(new ThrowCommand(slot).execute(game).performed());
        assertEquals(1, game.player().inventory().get(slot).quantity());
        assertEquals(1, game.itemsAt(targetPosition).size());
        assertTrue(game.itemsAt(targetPosition).get(0) instanceof ThrownWeapon);
    }

    @Test
    void rejectsItemsThatAreNotMissilesAndIgnoresTargetsOutsideRange() {
        GameSession game = new GameSession(19L, new FixedFloorSource().add("Room",
                "######################", "#....................#", "#....................#", "#......@.............#", "#....................#", "######################"),
                "Tester");
        game.player().inventory().add(new ThrownWeapon(ThrownWeapon.Kind.DART, 1));
        game.player().inventory().add(new edu.towson.cosc442.halls7800.item.Food(
                edu.towson.cosc442.halls7800.item.Food.Kind.ENERGY_BAR, 1));
        assertFalse(new ThrowCommand(1).execute(game).performed());

        Position far = game.player().position().offset(ThrownWeapon.RANGE + 1, 0);
        game.addMonster(new Monster(MonsterType.GIANT_RAT, far, true));
        game.refreshVisibility();
        assertEquals(null, ThrowCommand.nearestTarget(game));
    }
}
