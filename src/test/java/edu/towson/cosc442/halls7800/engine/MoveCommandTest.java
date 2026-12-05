package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Companion;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class MoveCommandTest {

    @Test
    void movesAcrossSpecialTerrainAndRejectsBlockedMovement() {
        GameSession game = game(401L);
        assertThrows(NullPointerException.class, () -> new MoveCommand(null));
        assertEquals("M:EAST", new MoveCommand(Direction.EAST).encode());

        assertTrue(new MoveCommand(Direction.EAST).execute(game).performed());
        Position water = game.player().position().step(Direction.EAST);
        game.floor().setTerrain(water, Terrain.WATER);
        CommandResult waterResult = new MoveCommand(Direction.EAST).execute(game);
        assertTrue(waterResult.performed());
        assertEquals(GameRules.NORMAL_ACTION_COST + GameRules.WATER_EXTRA_COST, waterResult.timeCost());

        Position stairsDown = game.player().position().step(Direction.EAST);
        game.floor().setTerrain(stairsDown, Terrain.STAIRS_DOWN);
        assertEquals("A staircase leads down from here.",
                new MoveCommand(Direction.EAST).execute(game).message());
        Position stairsUp = game.player().position().step(Direction.EAST);
        game.floor().setTerrain(stairsUp, Terrain.STAIRS_UP);
        assertEquals("A staircase leads up from here.",
                new MoveCommand(Direction.EAST).execute(game).message());
        Position altar = game.player().position().step(Direction.EAST);
        game.floor().setTerrain(altar, Terrain.ALTAR);
        assertEquals("You stand before an old stone altar.",
                new MoveCommand(Direction.EAST).execute(game).message());

        game.floor().setTerrain(game.player().position().step(Direction.EAST), Terrain.WALL);
        assertFalse(new MoveCommand(Direction.EAST).execute(game).performed());
        assertFalse(new MoveCommand(Direction.NORTH_EAST).execute(game).performed());
    }

    @Test
    void opensDoorsAndUsesOnlyMatchingOrMasterVaultKeys() {
        GameSession game = game(402L);
        Position east = game.player().position().step(Direction.EAST);
        game.floor().setTerrain(east, Terrain.DOOR_CLOSED);
        assertTrue(new MoveCommand(Direction.EAST).execute(game).performed());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(east));

        game.floor().setTerrain(east, Terrain.DOOR_LOCKED);
        assertFalse(new MoveCommand(Direction.EAST).execute(game).performed());
        KeyItem wrongKey = new KeyItem(1);
        game.player().inventory().add(wrongKey);
        assertFalse(new MoveCommand(Direction.EAST).execute(game).performed());

        KeyItem matchingKey = new KeyItem(0);
        game.player().inventory().add(matchingKey);
        assertTrue(new MoveCommand(Direction.EAST).execute(game).performed());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(east));
        assertFalse(game.player().inventory().contains(matchingKey));

        game.floor().setTerrain(east, Terrain.DOOR_LOCKED);
        KeyItem masterKey = new KeyItem(KeyItem.MASTER);
        game.player().inventory().add(masterKey);
        assertTrue(new MoveCommand(Direction.EAST).execute(game).performed());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(east));
        assertTrue(game.player().inventory().contains(masterKey));

        Position diagonal = game.player().position().step(Direction.NORTH_EAST);
        game.floor().setTerrain(diagonal, Terrain.DOOR_CLOSED);
        assertFalse(new MoveCommand(Direction.NORTH_EAST).execute(game).performed());
    }

    @Test
    void talksToNpcsSwapsWithDocAndAttacksMonsters() {
        GameSession talkGame = game(403L);
        Position east = talkGame.player().position().step(Direction.EAST);
        talkGame.contents().addNpc(new Npc(Npc.Role.SIGN, east, "A useful sign."));
        CommandResult talk = new MoveCommand(Direction.EAST).execute(talkGame);
        assertTrue(talk.performed());
        assertEquals("A useful sign.", talk.message());
        assertEquals(talkGame.player().position().step(Direction.EAST), east);

        GameSession companionGame = game(404L);
        assertTrue(companionGame.recruitCompanion());
        Companion doc = companionGame.companion();
        Position playerPosition = companionGame.player().position();
        Position swapTarget = playerPosition.step(Direction.EAST);
        doc.setPosition(swapTarget);
        CommandResult swap = new MoveCommand(Direction.EAST).execute(companionGame);
        assertTrue(swap.performed());
        assertEquals("You swap places with Doc.", swap.message());
        assertEquals(playerPosition, doc.position());
        assertEquals(swapTarget, companionGame.player().position());

        GameSession fightGame = game(405L);
        Position monsterPosition = fightGame.player().position().step(Direction.EAST);
        Monster monster = new Monster(MonsterType.GIANT_RAT, monsterPosition, true);
        fightGame.addMonster(monster);
        assertTrue(new MoveCommand(Direction.EAST).execute(fightGame).performed());

        GameSession blockedFight = game(406L);
        Position diagonal = blockedFight.player().position().step(Direction.NORTH_EAST);
        blockedFight.floor().setTerrain(blockedFight.player().position().step(Direction.NORTH), Terrain.WALL);
        blockedFight.addMonster(new Monster(MonsterType.GIANT_RAT, diagonal, true));
        assertFalse(new MoveCommand(Direction.NORTH_EAST).execute(blockedFight).performed());
    }

    @Test
    void confusionCanRedirectMovementWithoutMakingTheAttemptFree() {
        boolean stumbled = false;
        for (long seed = 0; seed < 100 && !stumbled; seed++) {
            GameSession game = game(seed);
            Position origin = game.player().position();
            game.player().applyEffect(EffectType.CONFUSED, 10, 0);
            CommandResult result = new MoveCommand(Direction.EAST).execute(game);
            if ("You stumble in confusion.".equals(result.message())) {
                assertTrue(result.performed());
                assertNotNull(game.player().position());
                assertFalse(origin.step(Direction.EAST).equals(game.player().position()));
                stumbled = true;
            }
        }
        assertTrue(stumbled);

        GameSession diagonal = game(407L);
        Position north = diagonal.player().position().step(Direction.NORTH);
        Position northeast = diagonal.player().position().step(Direction.NORTH_EAST);
        diagonal.floor().setTerrain(north, Terrain.WALL);
        diagonal.floor().setTerrain(northeast, Terrain.FLOOR);
        assertFalse(new MoveCommand(Direction.NORTH_EAST).execute(diagonal).performed());
    }

    private static GameSession game(long seed) {
        return new GameSession(seed, new FixedFloorSource().add("Room",
                "#############",
                "#...........#",
                "#...........#",
                "#....@......#",
                "#...........#",
                "#...........#",
                "#############"), "Tester");
    }
}
