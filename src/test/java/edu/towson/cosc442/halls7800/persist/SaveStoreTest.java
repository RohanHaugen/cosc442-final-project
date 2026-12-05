package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsEveryRecordTypeAndDeletesOnlyTheCurrentRun() throws Exception {
        SaveStore store = new SaveStore(tempDir.resolve("nested"));
        RunRecord run = new RunRecord(42L, Difficulty.GRADUATE, "Ada", List.of("WAIT"));
        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
        store.saveRun(run);
        assertTrue(store.hasSavedRun());
        assertEquals(run, store.loadRun().orElseThrow());

        store.saveLastRun(run);
        assertEquals(run, store.loadLastRun().orElseThrow());
        assertEquals(0, store.loadScores().entries().size());
        HighScoreTable scores = new HighScoreTable();
        scores.add(new HighScoreTable.Entry(900, "Ada", 5, GamePhase.VICTORY,
                Difficulty.GRADUATE, 80, 42L, "today"));
        store.saveScores(scores);
        assertEquals(scores.toText(), store.loadScores().toText());

        LifetimeStats stats = LifetimeStats.parse("runs=2\nwins=1\ntotalTurns=24\n");
        store.saveLifetimeStats(stats);
        assertEquals(stats.toText(), store.loadLifetimeStats().toText());
        assertTrue(store.loadAchievements().isEmpty());
        assertEquals(Set.of(Achievement.HELLO_WORLD, Achievement.TUITION_PAID),
                store.recordAchievements(Set.of(Achievement.HELLO_WORLD, Achievement.TUITION_PAID)));
        assertTrue(store.recordAchievements(Set.of(Achievement.HELLO_WORLD)).isEmpty());
        assertEquals(Set.of(Achievement.HELLO_WORLD, Achievement.TUITION_PAID), store.loadAchievements());

        store.deleteRun();
        store.deleteRun();
        assertFalse(store.hasSavedRun());
        assertTrue(store.loadLastRun().isPresent());
    }

    @Test
    void ignoresUnknownAchievementsAndReportsInvalidSavedRuns() throws Exception {
        SaveStore store = new SaveStore(tempDir);
        Files.writeString(tempDir.resolve(SaveStore.ACHIEVEMENTS), "HELLO_WORLD\nFUTURE_ACHIEVEMENT\n\n");
        assertEquals(Set.of(Achievement.HELLO_WORLD), store.loadAchievements());
        Files.writeString(tempDir.resolve(SaveStore.CURRENT_RUN), "not a record");
        assertThrows(IllegalArgumentException.class, store::loadRun);

        Path occupied = tempDir.resolve("not-a-directory");
        Files.writeString(occupied, "file");
        assertThrows(UncheckedIOException.class,
                () -> new SaveStore(occupied).saveRun(new RunRecord(1, Difficulty.FRESHMAN, "Ada", List.of())));
    }

    @Test
    void standardStoreHonorsAndThenRestoresTheHomeOverride() {
        String old = System.getProperty("halls7800.home");
        try {
            System.setProperty("halls7800.home", tempDir.toString());
            assertEquals(tempDir, SaveStore.standard().directory());
            System.setProperty("halls7800.home", " ");
            assertEquals(Path.of(System.getProperty("user.home"), ".halls7800"),
                    SaveStore.standard().directory());
        } finally {
            if (old == null) {
                System.clearProperty("halls7800.home");
            } else {
                System.setProperty("halls7800.home", old);
            }
        }
    }
}
