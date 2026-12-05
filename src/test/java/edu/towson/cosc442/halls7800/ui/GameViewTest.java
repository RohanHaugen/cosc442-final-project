package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.app.HallsApp;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.ui.audio.AudioPlayer;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameViewTest {

    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        assertTrue(started.await(10, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    @AfterAll
    static void stopJavaFx() {
        Platform.exit();
    }

    @Test
    void rendersSessionAndHandlesHelpJournalLookAndPendingActions() throws Exception {
        FutureTask<GameView> task = new FutureTask<>(() -> {
            GameSession session = new GameSession(87L,
                    new FixedFloorSource().add("Room", "#################",
                            "#...............#", "#...............#", "#.......@.......#",
                            "#...............#", "#...............#", "#################"), "Tester");
            Position player = session.player().position();
            session.placeItem(player.step(Direction.EAST), new Gold(5));
            session.contents().addTrap(player.step(Direction.WEST), new Trap(Trap.Type.SPIKE, false));
            session.contents().addFire(player.step(Direction.SOUTH), 3);
            session.addMonster(new Monster(MonsterType.GIANT_RAT, player.step(Direction.NORTH), true));
            session.recruitCompanion();
            session.refreshVisibility();

            AudioPlayer audio = new AudioPlayer();
            boolean musicWasOn = audio.isMusicOn();
            boolean soundWasOn = audio.isSoundOn();
            if (musicWasOn) {
                audio.toggleMusic();
            }
            if (soundWasOn) {
                audio.toggleSoundEffects();
            }
            GameView.Listener listener = new GameView.Listener() {
                @Override
                public void quitToTitle(GameSession ignored) {
                }

                @Override
                public void runFinished(GameSession ignored) {
                }
            };
            GameView view = new GameView(session, listener, audio);
            view.resize(1000, 700);
            new Scene(view, 1000, 700);
            view.applyCss();
            view.layout();
            view.refresh();
            view.keyPressed(KeyCode.F1);
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.J);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyPressed(KeyCode.L);
            view.keyPressed(KeyCode.RIGHT);
            view.keyPressed(KeyCode.L);
            view.keyPressed(KeyCode.U);
            view.keyPressed(KeyCode.ESCAPE);
            view.keyTyped("?");
            view.keyPressed(KeyCode.TAB);
            view.keyPressed(KeyCode.ESCAPE);

            if (audio.isMusicOn() != musicWasOn) {
                audio.toggleMusic();
            }
            if (audio.isSoundOn() != soundWasOn) {
                audio.toggleSoundEffects();
            }
            audio.close();
            return view;
        });
        Platform.runLater(task);
        GameView view = task.get(20, TimeUnit.SECONDS);
        assertSame(view, view.root());
    }

    @Test
    void applicationActionsSaveContinueFinishTutorialAndRestoreUserSettings(@TempDir Path tempDir) throws Exception {
        FutureTask<Boolean> task = new FutureTask<>(() -> {
            String oldHome = System.getProperty("halls7800.home");
            Preferences prefs = Preferences.userRoot().node("edu/towson/cosc442/halls7800");
            boolean oldMusic = prefs.getBoolean("music", true);
            boolean oldSound = prefs.getBoolean("sfx", true);
            try {
                System.setProperty("halls7800.home", tempDir.toString());
                prefs.putBoolean("music", false);
                prefs.putBoolean("sfx", false);
                HallsApp app = new HallsApp();
                app.newGame("Ada", Difficulty.UNDERGRADUATE);
                app.quitToTitle(GameFactory.newGame(44L, "Ada"));
                boolean saved = Files.isRegularFile(tempDir.resolve("current-run.txt"));
                app.continueGame();

                GameSession tutorial = GameFactory.newTutorial("Ada");
                tutorial.floor().setTerrain(tutorial.player().position(), Terrain.STAIRS_DOWN);
                tutorial.submit(StairsCommand.descend());
                app.runFinished(tutorial);
                app.tutorial("Rae");
                app.quitToTitle(GameFactory.newTutorial("Rae"));
                app.stop();
                return saved;
            } finally {
                if (oldHome == null) {
                    System.clearProperty("halls7800.home");
                } else {
                    System.setProperty("halls7800.home", oldHome);
                }
                prefs.putBoolean("music", oldMusic);
                prefs.putBoolean("sfx", oldSound);
            }
        });
        Platform.runLater(task);
        assertTrue(task.get(20, TimeUnit.SECONDS));
    }
}
