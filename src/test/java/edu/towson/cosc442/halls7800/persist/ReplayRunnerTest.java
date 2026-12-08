package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    private static final long SNARE_SEED = 87L;
    private static final String[] SNARE_FLOOR = {
        "#########",
        "#.......#",
        "#...@...#",
        "#.......#",
        "#########"
    };

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void savedRecordIncludesTurnsConsumedWhileStunned() {
        GameSession original = newSessionWithSnare();
        original.submit(new MoveCommand(Direction.EAST));
        assertTrue(original.player().effects().has(EffectType.STUNNED));
        original.submit(new WaitCommand());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = newSessionWithSnare();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(List.of("M:EAST", "W"), saved.actions());
        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().effects().remaining(EffectType.STUNNED),
                restored.player().effects().remaining(EffectType.STUNNED));
        assertEquals(original.render(), restored.render());
    }

    private static GameSession newSessionWithSnare() {
        FixedFloorSource floors = new FixedFloorSource().add("Snare test floor", SNARE_FLOOR);
        GameSession session = new GameSession(SNARE_SEED, floors, "Ada");
        session.contents().addTrap(session.player().position().step(Direction.EAST),
                new Trap(Trap.Type.SNARE, true));
        return session;
    }
}
