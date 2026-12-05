package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.MonsterTrait;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GenerationPlacersTest {

    @Test
    void placesLootMonstersAndTrapsWithinEligibleRoomConstraints() {
        Floor floor = floorWithRooms(2);
        FloorContents contents = new FloorContents();

        assertEquals(4, LootPlacer.itemCount(2));
        new LootPlacer().place(floor, contents, new SplitMixRng(44));
        List<Object> items = contents.piles().values().stream().flatMap(List::stream).map(item -> (Object) item).toList();
        assertTrue(items.stream().anyMatch(Gold.class::isInstance));
        assertTrue(items.stream().anyMatch(KeyItem.class::isInstance));
        assertTrue(items.stream().anyMatch(item -> item instanceof QuestItem quest
                && quest.kind() == QuestItem.Kind.REQUIREMENTS_PAGE));

        assertEquals(5, MonsterPopulator.groupCount(2));
        assertFalse(MonsterPopulator.tableFor(2).isEmpty());
        List<Monster> monsters = new MonsterPopulator().populate(floor, new SplitMixRng(55), -100);
        assertFalse(monsters.isEmpty());
        Set<Position> positions = new HashSet<>();
        for (Monster monster : monsters) {
            assertTrue(positions.add(monster.position()));
            assertTrue(monster.position().distanceTo(floor.entrance()) > MonsterPopulator.SAFE_RADIUS);
        }

        assertEquals(2, TrapPlacer.trapCount(2));
        assertFalse(TrapPlacer.tableFor(2).isEmpty());
        new TrapPlacer().place(floor, contents, new SplitMixRng(66));
        assertFalse(contents.traps().isEmpty());
        for (Position position : contents.traps().keySet()) {
            assertTrue(position.distanceTo(floor.entrance()) > TrapPlacer.SAFE_RADIUS);
            assertTrue(floor.terrainAt(position) == Terrain.FLOOR);
            assertTrue(contents.trapAt(position).isHidden());
        }
    }

    @Test
    void handlesFloorsWithoutCandidateRoomsAndPlacesSpecialResidents() {
        Floor empty = new Floor(5, 5, 0, "Empty");
        assertTrue(new MonsterPopulator().populate(empty, new SplitMixRng(1)).isEmpty());
        new LootPlacer().place(empty, new FloorContents(), new SplitMixRng(2));
        new TrapPlacer().place(empty, new FloorContents(), new SplitMixRng(3));

        FloorContents atrium = new FloorContents();
        ResidentPlacer.placeAtriumResidents(atrium);
        assertEquals(8, atrium.npcs().size());
        assertEquals(MonsterType.SPAGHETTI_HYDRA, ResidentPlacer.bossFor(3));
        assertEquals(MonsterType.DEADLOCK_COLOSSUS, ResidentPlacer.bossFor(6));
        assertEquals(MonsterType.ZERO_DAY_WYRM, ResidentPlacer.bossFor(9));
        assertEquals(null, ResidentPlacer.bossFor(2));

        Floor special = floorWithRooms(3);
        FloorContents contents = new FloorContents();
        ResidentPlacer.placeZoneBoss(special, contents);
        ResidentPlacer.placeWarden(special, contents);
        assertTrue(contents.monsters().stream().anyMatch(monster -> monster.type() == MonsterType.SPAGHETTI_HYDRA));
        assertTrue(contents.npcs().stream().anyMatch(npc -> npc.role() == Npc.Role.WARDEN));

        Floor sanctum = new Floor(15, 15, 10, "Sanctum");
        sanctum.setTerrain(new Position(7, 7), Terrain.FLOOR);
        FloorContents residents = new FloorContents();
        ResidentPlacer.placeRegistrar(sanctum, residents);
        assertEquals(MonsterType.HOLLOW_REGISTRAR, residents.monsters().get(0).type());
        assertEquals(new Position(7, 7), residents.monsters().get(0).position());

        Floor fallback = new Floor(5, 5, 10, "Fallback");
        fallback.setTerrain(new Position(1, 1), Terrain.FLOOR);
        FloorContents fallbackContents = new FloorContents();
        ResidentPlacer.placeRegistrar(fallback, fallbackContents);
        assertEquals(new Position(1, 1), fallbackContents.monsters().get(0).position());
        assertNotNull(fallbackContents.monsters().get(0));
        assertTrue(MonsterType.SPAGHETTI_HYDRA.has(MonsterTrait.BOSS));
    }

    private static Floor floorWithRooms(int depth) {
        Floor floor = new Floor(22, 16, depth, "Fixture");
        Room entrance = room(floor, 0, 2, 2, 3, 3, Room.Role.ENTRANCE);
        Room exit = room(floor, 1, 10, 2, 3, 3, Room.Role.EXIT);
        room(floor, 2, 2, 8, 3, 3, Room.Role.VAULT);
        room(floor, 3, 10, 8, 3, 3, Room.Role.HIDDEN);
        room(floor, 4, 16, 8, 4, 4, Room.Role.ORDINARY);
        floor.setEntrance(entrance.center());
        floor.setExit(exit.center());
        floor.setTerrain(floor.entrance(), Terrain.STAIRS_UP);
        floor.setTerrain(floor.exit(), Terrain.STAIRS_DOWN);
        return floor;
    }

    private static Room room(Floor floor, int id, int x, int y, int width, int height, Room.Role role) {
        Room room = new Room(id, x, y, width, height);
        room.setRole(role);
        floor.fillRect(x, y, x + width - 1, y + height - 1, Terrain.FLOOR);
        floor.addRoom(room);
        return room;
    }
}
