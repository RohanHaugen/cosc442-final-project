package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.persist.HighScoreTable;
import edu.towson.cosc442.halls7800.persist.LifetimeStats;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.util.List;
import java.util.Set;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class TitleScreenTest {

    @Test
    void wrapsStoryTextBetweenWordsAndKeepsLongWordsWhole() {
        assertEquals(List.of("one two", "three"), TitleScreen.wrap("one two three", 7));
        assertEquals(List.of("supercalifragilistic"), TitleScreen.wrap("supercalifragilistic", 4));
        assertTrue(TitleScreen.wrap("  ", 8).isEmpty());
    }

    @Test
    void menuSelectionInvokesActionsAndOpensInformationPanels() {
        RecordingActions actions = new RecordingActions();
        HighScoreTable scores = new HighScoreTable();
        scores.add(new HighScoreTable.Entry(900, "Ada", 4, GamePhase.VICTORY,
                Difficulty.GRADUATE, 80, 7L, "today"));
        TitleScreen screen = new TitleScreen(actions, " Ada ", Difficulty.UNDERGRADUATE, false,
                scores, Set.of(Achievement.HELLO_WORLD), LifetimeStats.parse("runs=2\nwins=1\n"),
                0, "Saved");
        screen.root().resize(1024, 768);
        screen.root().layout();
        screen.draw();

        screen.keyPressed(KeyCode.RIGHT);
        screen.keyTyped("x");
        screen.keyTyped("!");
        screen.keyPressed(KeyCode.BACK_SPACE);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals("Ada", actions.newGameName);
        assertEquals(Difficulty.GRADUATE, actions.newGameDifficulty);

        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals("Ada", actions.tutorialName);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals(0, actions.continues);

        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.ESCAPE);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.SPACE);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals(1, actions.quits);
    }

    @Test
    void continueIsAvailableWhenASaveExists() {
        RecordingActions actions = new RecordingActions();
        TitleScreen screen = new TitleScreen(actions, "Ada", Difficulty.FRESHMAN, true,
                new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);

        screen.keyPressed(KeyCode.ENTER);

        assertEquals(1, actions.continues);
    }

    private static final class RecordingActions implements TitleScreen.Actions {
        private String newGameName;
        private Difficulty newGameDifficulty;
        private String tutorialName;
        private int continues;
        private int quits;

        @Override
        public void newGame(String name, Difficulty difficulty) {
            newGameName = name;
            newGameDifficulty = difficulty;
        }

        @Override
        public void tutorial(String name) {
            tutorialName = name;
        }

        @Override
        public void continueGame() {
            continues++;
        }

        @Override
        public void quit() {
            quits++;
        }
    }
}
