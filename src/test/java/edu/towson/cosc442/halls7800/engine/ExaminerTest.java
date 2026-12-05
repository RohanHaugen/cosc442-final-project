package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    @Test
    void describesVisibleContentsAndEveryKindOfResident() {
        GameSession game = game();
        Position playerPosition = game.player().position();
        game.player().applyEffect(EffectType.HASTED, 3, 0);
        assertTrue(game.recruitCompanion());

        MonsterType[] notableTypes = {
            MonsterType.SPAGHETTI_HYDRA,
            MonsterType.PHISHING_PHANTOM,
            MonsterType.RACE_CONDITION_WISP,
            MonsterType.STACK_OVERFLOW_CONSTRUCT,
            MonsterType.FIREWALL_ELEMENTAL,
            MonsterType.MEMORY_LEAK_OOZE,
            MonsterType.SESSION_HIJACKER
        };
        List<Monster> monsters = new ArrayList<>();
        for (int i = 0; i < notableTypes.length; i++) {
            Monster monster = new Monster(notableTypes[i], new Position(3 + i, 4), false);
            monster.applyEffect(EffectType.WEAKENED, 3, 0);
            game.addMonster(monster);
            monsters.add(monster);
        }
        monsters.get(2).frighten(2);
        for (Monster monster : monsters) {
            String description = Examiner.describe(game, monster.position());
            assertTrue(description.contains(monster.name()));
            assertTrue(description.contains(monster.type().description()));
        }
        assertTrue(Examiner.describe(game, monsters.get(0).position()).contains("guardian of the Halls"));
        assertTrue(Examiner.describe(game, monsters.get(1).position()).contains("attacks from range"));
        assertTrue(Examiner.describe(game, monsters.get(2).position()).contains("fleeing"));
        assertTrue(Examiner.describe(game, monsters.get(3).position()).contains("slow"));
        assertTrue(Examiner.describe(game, monsters.get(4).position()).contains("immune to fire"));
        assertTrue(Examiner.describe(game, monsters.get(5).position()).contains("splits when wounded"));
        assertTrue(Examiner.describe(game, monsters.get(6).position()).contains("steals gold"));

        String[] npcDescriptions = {
            "Archivist Dehlinger", "Tinkerer Conover", "Loremaster Chakraborty", "Scribe Irani",
            "Locksmith Taylor", "Warden Deng", "statue of a tiger", "notice board",
            "signpost", "zombie makeup"
        };
        Position npcPosition = new Position(2, 2);
        for (Npc.Role role : Npc.Role.values()) {
            Npc npc = new Npc(role, npcPosition);
            game.contents().addNpc(npc);
            String description = Examiner.describe(game, npcPosition);
            assertTrue(description.contains(npcDescriptions[role.ordinal()]), description);
            npcPosition = npcPosition.offset(1, 0);
        }

        Position details = playerPosition;
        game.placeItem(details, new Potion(Potion.Kind.POISON, 1));
        game.contents().addFire(details, 2);
        game.contents().addTrap(details, new Trap(Trap.Type.SNARE, false));
        String description = Examiner.describe(game, details);
        assertTrue(description.contains("That's you, Tester"));
        assertTrue(Examiner.describe(game, game.companion().position())
                .contains("Doc, your black-and-gold tiger cub"));
        assertTrue(description.contains("Flames are burning here"));
        assertTrue(description.contains("snare"));
        assertTrue(description.contains("On the floor:"));
        assertTrue(description.contains("Terrain: floor"));
    }

    @Test
    void distinguishesUnseenRememberedAndCurrentlyVisibleTiles() {
        GameSession game = game();
        Position remembered = new Position(2, 3);
        game.floor().updateVisibility(List.of(remembered));
        game.floor().setTerrain(remembered, Terrain.WATER);
        game.floor().updateVisibility(List.of(game.player().position()));

        assertTrue(Examiner.describe(game, new Position(-1, -1)).contains("haven't seen"));
        assertTrue(Examiner.describe(game, new Position(14, 9)).contains("haven't seen"));
        assertTrue(Examiner.describe(game, remembered).contains("remember"));
        assertTrue(Examiner.describe(game, remembered).contains("shallow water"));
        assertTrue(Examiner.describe(game, game.player().position()).contains("That's you, Tester"));

        Trap hidden = new Trap(Trap.Type.SPIKE, true);
        game.contents().addTrap(remembered, hidden);
        assertFalse(Examiner.describe(game, remembered).contains("spike trap"));
    }

    private static GameSession game() {
        FixedFloorSource source = new FixedFloorSource().add("Test floor",
                "###############",
                "#.............#",
                "#.............#",
                "#....@........#",
                "#.............#",
                "#.............#",
                "#.............#",
                "#.............#",
                "#.............#",
                "###############");
        return new GameSession(31L, source, "Tester");
    }
}
