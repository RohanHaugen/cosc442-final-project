package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void decodesTimedCommandsAndSeparatesMenuTokens() {
        assertEquals(new MoveCommand(Direction.NORTH), CommandCodec.decode(" M:NORTH "));
        assertTrue(CommandCodec.decode("W") instanceof WaitCommand);
        assertTrue(CommandCodec.decode("F") instanceof SearchCommand);
        assertTrue(CommandCodec.decode("G") instanceof PickUpCommand);
        assertEquals("S:D", CommandCodec.decode("S:D").encode());
        assertEquals("S:U", CommandCodec.decode("S:U").encode());
        assertEquals("X:*", CommandCodec.decode("X:*").encode());
        assertEquals("X:WEST", CommandCodec.decode("X:WEST").encode());
        assertEquals("R:2", CommandCodec.decode("R:2").encode());
        assertEquals("U:3", CommandCodec.decode("U:3").encode());
        assertEquals("T:1", CommandCodec.decode("T:1").encode());
        assertNull(CommandCodec.decode("BUY:1"));
        assertNull(CommandCodec.decode("SELL:2"));
        assertNull(CommandCodec.decode("PERK:PRECISION"));
        assertNull(CommandCodec.decode("SHOP:CLOSE"));
    }

    @Test
    void rejectsMalformedTokensAndAppliesTimedCommandsToSession() {
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("unknown"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("M:"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("R:not-a-number"));

        GameSession game = new GameSession(3L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        CommandCodec.apply(game, "W");
        assertEquals(1, game.turn());
        assertEquals("W", game.recording().get(0));
    }
}
