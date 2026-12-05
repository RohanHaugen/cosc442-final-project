package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameEvent;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class SynthTest {

    @Test
    void synthesizesEveryWaveAndEncodesLittleEndianPcm() {
        assertEquals(440.0, Synth.frequency(69));
        assertEquals(22050, Synth.samples(1));
        for (Synth.Wave wave : Synth.Wave.values()) {
            float[] samples = new float[128];
            Synth.tone(samples, 0, samples.length, 220, 880, wave, 0.8, 0.3);
            byte[] pcm = Synth.toPcm(samples, 2);
            assertEquals(samples.length * 2, pcm.length);
            assertTrue(java.util.Arrays.stream(toDoubles(samples)).anyMatch(value -> value != 0)
                    == (wave != Synth.Wave.REST));
        }
    }

    @Test
    void parsesAndRendersEveryTuneAndSound() {
        List<Tune.Note> notes = Tune.parse("C#5:2 R:1 | G4:3");
        assertEquals(3, notes.size());
        assertEquals(73, notes.get(0).midi());
        assertEquals(-1, notes.get(1).midi());
        assertEquals(6, Tune.lengthOf("C5:2 R:1 | G4:3"));
        assertEquals(69, Tune.midiOf("A4"));
        assertFalse(Tune.TITLE.render(0.5).length == 0);
        for (Tune tune : Tune.values()) {
            assertTrue(tune.render(0.5).length > 0);
        }
        for (Sound sound : Sound.values()) {
            assertTrue(sound.render(0.5).length > 0);
        }
        assertTrue(Tune.TITLE.loops());
        assertFalse(Tune.VICTORY.loops());
    }

    @Test
    void selectsMusicForRunStateAndMapsEventsToSounds() {
        GameSession game = game();
        assertEquals(Tune.ATRIUM, Tune.forSession(game));
        game.changeFloor(1);
        assertEquals(Tune.UNDERCROFT, Tune.forSession(game));
        game.endGame(GamePhase.VICTORY, "won");
        assertEquals(Tune.VICTORY, Tune.forSession(game));
        game = game();
        game.endGame(GamePhase.DEAD, "lost");
        assertEquals(Tune.DEFEAT, Tune.forSession(game));

        assertEquals(Sound.HIT, AudioPlayer.soundFor(event(GameEvent.Type.ATTACK_HIT, null)));
        assertEquals(Sound.MISS, AudioPlayer.soundFor(event(GameEvent.Type.ATTACK_MISSED, null)));
        assertEquals(Sound.HURT, AudioPlayer.soundFor(event(GameEvent.Type.PLAYER_HURT, null)));
        assertEquals(Sound.MONSTER_DIES, AudioPlayer.soundFor(event(GameEvent.Type.CREATURE_DIED, null)));
        assertEquals(Sound.BOSS_DIES, AudioPlayer.soundFor(event(GameEvent.Type.BOSS_DEFEATED, null)));
        assertEquals(Sound.BOSS_ROAR, AudioPlayer.soundFor(event(GameEvent.Type.BOSS_AWAKENED, null)));
        assertEquals(Sound.PICKUP, AudioPlayer.soundFor(event(GameEvent.Type.ITEM_PICKED_UP, null)));
        assertEquals(Sound.GOLD, AudioPlayer.soundFor(event(GameEvent.Type.GOLD_PICKED_UP, null)));
        assertEquals(Sound.POTION, AudioPlayer.soundFor(event(GameEvent.Type.POTION_DRUNK, null)));
        assertEquals(Sound.SCROLL, AudioPlayer.soundFor(event(GameEvent.Type.SCROLL_READ, null)));
        assertEquals(Sound.FOOD, AudioPlayer.soundFor(event(GameEvent.Type.FOOD_EATEN, null)));
        assertEquals(Sound.EQUIP, AudioPlayer.soundFor(event(GameEvent.Type.ITEM_EQUIPPED, null)));
        assertEquals(Sound.ZAP, AudioPlayer.soundFor(event(GameEvent.Type.WAND_ZAPPED, null)));
        assertEquals(Sound.TRAP, AudioPlayer.soundFor(event(GameEvent.Type.TRAP_TRIGGERED, null)));
        assertEquals(Sound.LEVEL_UP, AudioPlayer.soundFor(event(GameEvent.Type.LEVEL_UP, null)));
        assertEquals(Sound.ACHIEVEMENT, AudioPlayer.soundFor(event(GameEvent.Type.ACHIEVEMENT, null)));
        assertEquals(Sound.DOOR, AudioPlayer.soundFor(event(GameEvent.Type.DOOR_CHANGED, null)));
        assertEquals(Sound.STAIRS, AudioPlayer.soundFor(event(GameEvent.Type.FLOOR_CHANGED, null)));
        assertEquals(Sound.TALK, AudioPlayer.soundFor(event(GameEvent.Type.TALKED, "Archivist")));
        assertEquals(Sound.TURTLES, AudioPlayer.soundFor(event(GameEvent.Type.TALKED, "Zombie Kid")));
        assertNull(AudioPlayer.soundFor(event(GameEvent.Type.MESSAGE, null)));
        assertNotNull(event(GameEvent.Type.MESSAGE, null));
        assertNotEquals(Tune.TITLE, Tune.DEFEAT);
    }

    private static double[] toDoubles(float[] values) {
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i];
        }
        return result;
    }

    private static GameEvent event(GameEvent.Type type, String message) {
        return new GameEvent(type, message, new Position(0, 0), 0);
    }

    private static GameSession game() {
        return new GameSession(7L, new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####")
                .add("Undercroft", "#####", "#@..#", "#####"), "Ada");
    }
}
