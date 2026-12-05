package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class LifetimeStatsTest {

    @Test
    void recordsWinsDeathsAndAggregatedRunStatistics() {
        GameSession winner = game(Difficulty.GRADUATE);
        winner.changeFloor(1);
        winner.stats().recordKill(MonsterType.GIANT_RAT);
        winner.stats().recordBoss();
        winner.stats().addGoldCollected(40);
        winner.stats().recordPotion();
        winner.stats().recordScroll();
        winner.submit(new WaitCommand());
        winner.endGame(GamePhase.VICTORY, "won");

        GameSession death = game(Difficulty.FRESHMAN);
        death.playerKilled("claimed by a trap");

        LifetimeStats totals = new LifetimeStats();
        totals.record(winner, 500);
        totals.record(death, 100);

        assertEquals(2, totals.runs());
        assertEquals(1, totals.wins());
        assertEquals(1, totals.deaths());
        assertEquals(1, totals.totalTurns());
        assertEquals(1, totals.totalKills());
        assertEquals(1, totals.bossesDefeated());
        assertEquals(40, totals.goldCollected());
        assertEquals(1, totals.deepestDepth());
        assertEquals(500, totals.bestScore());
        assertEquals(1, totals.potionsDrunk());
        assertEquals(1, totals.scrollsRead());
        assertEquals("claimed by a trap", totals.mostCommonCause());
        assertEquals(50, totals.winPercent());
        assertEquals(0, totals.averageTurns());
        assertEquals(1, totals.runsByDifficulty().get(Difficulty.GRADUATE));
        assertThrows(UnsupportedOperationException.class,
                () -> totals.causesOfDeath().put("new", 1));
        assertThrows(UnsupportedOperationException.class,
                () -> totals.runsByDifficulty().clear());
    }

    @Test
    void emptyAndMalformedInputProduceSafeTotals() {
        LifetimeStats empty = LifetimeStats.parse("");
        assertEquals(0, empty.winPercent());
        assertEquals(0, empty.averageTurns());
        assertNull(empty.mostCommonCause());

        LifetimeStats parsed = LifetimeStats.parse("""
                runs=3
                wins=1
                deaths=2
                totalTurns=101
                totalKills=8
                bossesDefeated=1
                goldCollected=999
                deepestDepth=6
                bestScore=700
                potionsDrunk=4
                scrollsRead=5
                cause:rat=2
                cause:fire=1
                difficulty:GRADUATE=1
                difficulty:UNKNOWN=9
                runs=bad
                unknown=12
                malformed
                """);

        assertEquals(3, parsed.runs());
        assertEquals(1, parsed.wins());
        assertEquals(2, parsed.deaths());
        assertEquals(101, parsed.totalTurns());
        assertEquals(8, parsed.totalKills());
        assertEquals(1, parsed.bossesDefeated());
        assertEquals(999, parsed.goldCollected());
        assertEquals(6, parsed.deepestDepth());
        assertEquals(700, parsed.bestScore());
        assertEquals(4, parsed.potionsDrunk());
        assertEquals(5, parsed.scrollsRead());
        assertEquals("rat", parsed.mostCommonCause());
        assertEquals(33, parsed.winPercent());
        assertEquals(33, parsed.averageTurns());
        assertEquals(1, parsed.runsByDifficulty().get(Difficulty.GRADUATE));
        assertFalse(parsed.runsByDifficulty().containsKey(Difficulty.FRESHMAN));
    }

    private static GameSession game(Difficulty difficulty) {
        return new GameSession(10L, new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####")
                .add("Below", "#####", "#@..#", "#####"), "Ada", difficulty);
    }
}
