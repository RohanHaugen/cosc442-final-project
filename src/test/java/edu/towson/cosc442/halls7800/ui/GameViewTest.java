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
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameViewTest {

    private static final long FX_STARTUP_TIMEOUT_SECONDS = 10;
    private static final long FX_TASK_TIMEOUT_SECONDS = 20;

    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        CompletableFuture<Void> started = new CompletableFuture<>();
        Thread startupThread = new Thread(() -> {
            try {
                Platform.startup(() -> started.complete(null));
            } catch (RuntimeException | LinkageError e) {
                started.completeExceptionally(e);
            }
        }, "javafx-test-startup");
        startupThread.setDaemon(true);
        startupThread.start();

        try {
            started.get(FX_STARTUP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            startupThread.interrupt();
            throw new AssertionError("JavaFX startup timed out; a display server may be unavailable.", e);
        } catch (ExecutionException e) {
            throw new AssertionError("JavaFX failed to initialize.", e.getCause());
        }
        Platform.setImplicitExit(false);
    }

    @AfterAll
    static void stopJavaFx() {
        Platform.exit();
    }

    @Test
    void rendersSessionAndHandlesHelpJournalLookAndPendingActions() throws Exception {
        GameView view = runOnJavaFxThread(() -> {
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
            try {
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
                GameView createdView = new GameView(session, listener, audio);
                createdView.resize(1000, 700);
                new Scene(createdView, 1000, 700);
                createdView.applyCss();
                createdView.layout();
                createdView.refresh();
                createdView.keyPressed(KeyCode.F1);
                createdView.keyPressed(KeyCode.TAB);
                createdView.keyPressed(KeyCode.ESCAPE);
                createdView.keyPressed(KeyCode.J);
                createdView.keyPressed(KeyCode.ESCAPE);
                createdView.keyPressed(KeyCode.L);
                createdView.keyPressed(KeyCode.RIGHT);
                createdView.keyPressed(KeyCode.L);
                createdView.keyPressed(KeyCode.U);
                createdView.keyPressed(KeyCode.ESCAPE);
                createdView.keyTyped("?");
                createdView.keyPressed(KeyCode.TAB);
                createdView.keyPressed(KeyCode.ESCAPE);
                return createdView;
            } finally {
                if (audio.isMusicOn() != musicWasOn) {
                    audio.toggleMusic();
                }
                if (audio.isSoundOn() != soundWasOn) {
                    audio.toggleSoundEffects();
                }
                audio.close();
            }
        });
        assertSame(view, view.root());
    }

    @Test
    void applicationActionsSaveContinueFinishTutorialAndRestoreUserSettings(@TempDir Path tempDir) throws Exception {
        boolean saved = runOnJavaFxThread(() -> {
            String oldHome = System.getProperty("halls7800.home");
            Preferences prefs = Preferences.userRoot().node("edu/towson/cosc442/halls7800");
            boolean oldMusic = prefs.getBoolean("music", true);
            boolean oldSound = prefs.getBoolean("sfx", true);
            HallsApp app = null;
            try {
                System.setProperty("halls7800.home", tempDir.toString());
                prefs.putBoolean("music", false);
                prefs.putBoolean("sfx", false);
                app = new HallsApp();
                app.newGame("Ada", Difficulty.UNDERGRADUATE);
                app.quitToTitle(GameFactory.newGame(44L, "Ada"));
                boolean saveCreated = Files.isRegularFile(tempDir.resolve("current-run.txt"));
                app.continueGame();

                GameSession tutorial = GameFactory.newTutorial("Ada");
                tutorial.floor().setTerrain(tutorial.player().position(), Terrain.STAIRS_DOWN);
                tutorial.submit(StairsCommand.descend());
                app.runFinished(tutorial);
                app.tutorial("Rae");
                app.quitToTitle(GameFactory.newTutorial("Rae"));
                return saveCreated;
            } finally {
                if (app != null) {
                    app.stop();
                }
                if (oldHome == null) {
                    System.clearProperty("halls7800.home");
                } else {
                    System.setProperty("halls7800.home", oldHome);
                }
                prefs.putBoolean("music", oldMusic);
                prefs.putBoolean("sfx", oldSound);
            }
        });
        assertTrue(saved);
    }

    private static <T> T runOnJavaFxThread(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        try {
            return task.get(FX_TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            task.cancel(false);
            throw new AssertionError("Timed out waiting for the JavaFX application thread.", e);
        }
    }
}
