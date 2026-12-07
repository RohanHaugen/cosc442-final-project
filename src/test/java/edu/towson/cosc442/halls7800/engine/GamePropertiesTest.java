package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.Example;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import net.jqwik.api.Tuple;

class GamePropertiesTest {

    @Provide
    Arbitrary<String> validCommandTokens() {
        Arbitrary<String> movement = Arbitraries.of(Direction.values()).map(direction -> "M:" + direction.name());
        Arbitrary<String> doorCommands = Arbitraries.of(Direction.values()).map(direction -> "X:" + direction.name());
        Arbitrary<String> slotCommands = Combinators.combine(
                Arbitraries.of("R", "U", "T"),
                Arbitraries.integers().between(-1, 25))
                .as((code, slot) -> code + ":" + slot);
        Arbitrary<String> otherCommands = Arbitraries.of("W", "F", "G", "S:D", "S:U", "X:*");
        return Arbitraries.frequencyOf(
                Tuple.of(5, movement),
                Tuple.of(2, doorCommands),
                Tuple.of(3, slotCommands),
                Tuple.of(2, otherCommands));
    }

    @Provide
    Arbitrary<List<String>> commandSequences() {
        return validCommandTokens().list().ofMaxSize(60);
    }

    @Provide
    Arbitrary<String> arbitraryTokens() {
        return Arbitraries.strings().ofMaxLength(300);
    }

    @Property
    void arbitraryCommandTokensDecodeOrAreRejectedAsMalformed(@ForAll("arbitraryTokens") String token) {
        Command decoded;
        try {
            decoded = CommandCodec.decode(token);
        } catch (IllegalArgumentException expected) {
            assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
            return;
        }

        Command decodedAgain = CommandCodec.decode(token);
        if (decoded == null) {
            assertNull(decodedAgain);
        } else {
            assertNotNull(decodedAgain);
            assertEquals(decoded.encode(), decodedAgain.encode());
        }
    }

    @Property
    void commandCodecIsDeterministic(@ForAll("validCommandTokens") String token) {
        Command first = CommandCodec.decode(token);
        Command second = CommandCodec.decode(token);

        assertNotNull(first);
        assertEquals(first.encode(), second.encode());
        assertEquals(token, first.encode());
    }

    @Property
    void gameStateStaysValid(@ForAll long seed, @ForAll("commandSequences") List<String> commands) {
        GameSession game = newGame(seed);
        for (String token : commands) {
            CommandCodec.apply(game, token);
            assertTrue(game.player().hp() >= 0);
            assertTrue(game.player().hp() <= game.player().maxHp());
            assertTrue(game.player().inventory().size() <= game.player().inventory().capacity());
            assertNotNull(game.floor());
        }
    }

    @Property(tries = 200)
    void gameIsReproducibleFromSeed(
            @ForAll long seed,
            @ForAll("commandSequences") List<String> commands) {
        assertEquals(play(seed, commands), play(seed, commands));
    }

    @Property
    void pickingUpThenDroppingAnItemRestoresInventorySize(@ForAll long seed) {
        GameSession game = newGame(seed);
        int sizeBefore = game.player().inventory().size();
        game.placeItem(game.player().position(), new KeyItem(1000));

        game.submit(new PickUpCommand());
        int itemSlot = game.player().inventory().indexOf(
                game.player().inventory().ofType(KeyItem.class).get(0));
        game.submit(new DropCommand(itemSlot));

        assertEquals(sizeBefore, game.player().inventory().size());
    }

    @Example
    void emptyTokenIsRejectedWithoutUnexpectedFailure() {
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(""));
    }

    private GameSession newGame(long seed) {
        FixedFloorSource floors = new FixedFloorSource()
                .add("Property Room", "#########", "#.......#", "#...@...#", "#.......#", "#########");
        return new GameSession(seed, floors, "Property Tester");
    }

    private String play(long seed, List<String> commands) {
        GameSession game = newGame(seed);
        commands.forEach(token -> CommandCodec.apply(game, token));
        List<String> inventory = game.player().inventory().items().stream()
                .map(item -> item.getClass().getName() + ":" + item.quantity())
                .toList();
        return game.render() + "|" + game.player() + "|" + game.player().gold() + "|"
                + inventory + "|" + game.depth() + "|" + game.turn() + "|" + game.phase()
                + "|" + game.recording();
    }
}
