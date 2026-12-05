package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.quest.Quest;
import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    @Test
    void scoreCombinesDepthExperienceGoldQuestsAndDifficulty() {
        GameSession game = game(Difficulty.GRADUATE);
        game.changeFloor(1);
        game.player().addExperience(40);
        game.stats().addGoldCollected(60);
        Quest quest = game.quests().get(Quest.Id.CARTOGRAPHY);
        quest.start();
        quest.setProgress(quest.id().goal());
        quest.complete();

        assertEquals(1_180, ScoreCalculator.score(game));
    }

    @Test
    void victoryAddsCompletionAndSpeedBonusesButTutorialsAlwaysScoreZero() {
        GameSession winner = game(Difficulty.FRESHMAN);
        winner.endGame(GamePhase.VICTORY, "won");
        assertEquals(8_000, ScoreCalculator.score(winner));

        FixedFloorSource tutorialSource = new FixedFloorSource() {
                    @Override
                    public boolean isTutorial() {
                        return true;
                    }
                }.add("Tutorial", "#####", "#@..#", "#####");
        GameSession tutorial = new GameSession(3L, tutorialSource, "Ada");
        tutorial.player().addExperience(100);
        tutorial.endGame(GamePhase.VICTORY, "finished");
        assertEquals(0, ScoreCalculator.score(tutorial));
    }

    private static GameSession game(Difficulty difficulty) {
        return new GameSession(2L, new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####")
                .add("First floor", "#####", "#@..#", "#####"), "Ada", difficulty);
    }
}
