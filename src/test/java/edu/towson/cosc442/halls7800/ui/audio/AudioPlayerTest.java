package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameEvent;
import org.junit.jupiter.api.Test;

class AudioPlayerTest {

    @Test
    void mapsGameEventsToSoundEffects() {
        assertEquals(Sound.HIT, sound(GameEvent.Type.ATTACK_HIT));
        assertEquals(Sound.MISS, sound(GameEvent.Type.ATTACK_MISSED));
        assertEquals(Sound.HURT, sound(GameEvent.Type.PLAYER_HURT));
        assertEquals(Sound.MONSTER_DIES, sound(GameEvent.Type.CREATURE_DIED));
        assertEquals(Sound.BOSS_DIES, sound(GameEvent.Type.BOSS_DEFEATED));
        assertEquals(Sound.BOSS_ROAR, sound(GameEvent.Type.BOSS_AWAKENED));
        assertEquals(Sound.PICKUP, sound(GameEvent.Type.ITEM_PICKED_UP));
        assertEquals(Sound.GOLD, sound(GameEvent.Type.GOLD_PICKED_UP));
        assertEquals(Sound.POTION, sound(GameEvent.Type.POTION_DRUNK));
        assertEquals(Sound.SCROLL, sound(GameEvent.Type.SCROLL_READ));
        assertEquals(Sound.FOOD, sound(GameEvent.Type.FOOD_EATEN));
        assertEquals(Sound.EQUIP, sound(GameEvent.Type.ITEM_EQUIPPED));
        assertEquals(Sound.ZAP, sound(GameEvent.Type.WAND_ZAPPED));
        assertEquals(Sound.TRAP, sound(GameEvent.Type.TRAP_TRIGGERED));
        assertEquals(Sound.LEVEL_UP, sound(GameEvent.Type.LEVEL_UP));
        assertEquals(Sound.ACHIEVEMENT, sound(GameEvent.Type.ACHIEVEMENT));
        assertEquals(Sound.DOOR, sound(GameEvent.Type.DOOR_CHANGED));
        assertEquals(Sound.STAIRS, sound(GameEvent.Type.FLOOR_CHANGED));
        assertEquals(Sound.TALK, AudioPlayer.soundFor(new GameEvent(GameEvent.Type.TALKED, "Archivist", null, 0)));
        assertEquals(Sound.TURTLES, AudioPlayer.soundFor(new GameEvent(GameEvent.Type.TALKED, "Zombie Kid", null, 0)));
        assertNull(sound(GameEvent.Type.MESSAGE));
        assertNull(sound(GameEvent.Type.TURN_ENDED));
    }

    @Test
    void togglesSavedSettingsAndHandlesSilentMusicAndNullEffects() {
        AudioPlayer player = new AudioPlayer();
        boolean originalMusic = player.isMusicOn();
        boolean originalSound = player.isSoundOn();
        try {
            if (player.isMusicOn()) {
                player.toggleMusic();
            }
            if (player.isSoundOn()) {
                player.toggleSoundEffects();
            }
            assertFalse(player.isMusicOn());
            assertFalse(player.isSoundOn());
            player.playMusic(Tune.TITLE);
            player.playMusic(Tune.TITLE);
            player.playMusic(Tune.TUTORIAL);
            player.playMusic(null);
            player.play(null);
            player.onEvent(new GameEvent(GameEvent.Type.MESSAGE, null, null, 0));
            player.toggleSoundEffects();
            assertTrue(player.isSoundOn());
            player.toggleSoundEffects();
            assertFalse(player.isSoundOn());
        } finally {
            if (player.isMusicOn() != originalMusic) {
                player.toggleMusic();
            }
            if (player.isSoundOn() != originalSound) {
                player.toggleSoundEffects();
            }
            player.close();
        }
    }

    private static Sound sound(GameEvent.Type type) {
        return AudioPlayer.soundFor(new GameEvent(type, null, null, 0));
    }
}
