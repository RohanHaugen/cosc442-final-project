package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayToolTest {

    @TempDir
    Path tempDir;

    @Test
    void printsReplaySummaryMapAndLimitedMessages() throws Exception {
        GameSession game = GameFactory.newGame(2025L, "Ada", Difficulty.FRESHMAN);
        game.submit(new WaitCommand());
        Path recordFile = tempDir.resolve("run.txt");
        Files.writeString(recordFile, RunRecord.of(game).toText());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        int exitCode;
        try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            exitCode = ReplayTool.run(new String[] {recordFile.toString(), "--steps=1", "--map", "--log=2", ""},
                    out);
        }

        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, exitCode);
        assertTrue(output.contains("Adventurer: Ada"));
        assertTrue(output.contains("Actions replayed: 1 of 1"));
        assertTrue(output.contains("Last messages:"));
        assertTrue(output.contains("Floor:"));
    }

    @Test
    void reportsMissingAndMalformedRecordsWithoutThrowing() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            assertEquals(1, ReplayTool.run(new String[] {tempDir.resolve("missing.txt").toString()}, out));
        }
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }
}
