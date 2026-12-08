package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    @Test
    void archivistStartsTracksAndCompletesTheRequirementsQuest() {
        GameSession game = game();
        Npc archivist = npc(Npc.Role.ARCHIVIST);
        assertTrue(Conversations.talk(game, archivist).contains("three"));
        assertEquals(Quest.State.ACTIVE, game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        assertTrue(Conversations.talk(game, archivist).contains("0 of 3"));

        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));
        game.quests().update(game);
        assertEquals(3, game.quests().get(Quest.Id.LOST_REQUIREMENTS).progress());
        assertEquals(Quest.State.READY, game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        String reward = Conversations.talk(game, archivist);
        assertTrue(reward.contains("100 gold"));
        assertEquals(100, game.player().gold());
        assertEquals(0, QuestLog.countQuestItems(game.player().inventory(), QuestItem.Kind.REQUIREMENTS_PAGE));
        assertTrue(game.identification().isKnown(Scroll.Kind.REFACTORING));
        assertEquals(Quest.State.COMPLETED, game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        assertTrue(Conversations.talk(game, archivist).contains("Diploma"));

        Quest diploma = game.quests().get(Quest.Id.DIPLOMA);
        diploma.setProgress(diploma.id().goal());
        assertTrue(Conversations.talk(game, archivist).contains("commencement"));
    }

    @Test
    void loremasterAndLocksmithProgressAndRewardTheirQuests() {
        GameSession game = game();
        Npc loremaster = npc(Npc.Role.LOREMASTER);
        assertTrue(Conversations.talk(game, loremaster).contains("three floors"));
        assertTrue(Conversations.talk(game, loremaster).contains("surveyed 0 of 3"));
        Quest survey = game.quests().get(Quest.Id.CARTOGRAPHY);
        survey.setProgress(3);
        assertTrue(Conversations.talk(game, loremaster).contains("60 gold"));
        assertEquals(60, game.player().gold());
        assertTrue(game.identification().isKnown(Potion.Kind.VITALITY));

        Npc locksmith = npc(Npc.Role.LOCKSMITH);
        assertTrue(Conversations.talk(game, locksmith).contains("three vaults"));
        assertTrue(Conversations.talk(game, locksmith).contains("0 of 3"));
        Quest vaults = game.quests().get(Quest.Id.SECURE_VAULTS);
        vaults.setProgress(3);
        assertTrue(Conversations.talk(game, locksmith).contains("master key"));
        assertEquals(140, game.player().gold());
        assertTrue(game.player().inventory().ofType(edu.towson.cosc442.halls7800.item.KeyItem.class).stream()
                .anyMatch(edu.towson.cosc442.halls7800.item.KeyItem::isMaster));
        assertTrue(Conversations.talk(game, locksmith).contains("never trust a lock"));
    }

    @Test
    void scribeChargesForUnknownItemsUntilTheTranslationQuestIsComplete() {
        GameSession game = game();
        Npc scribe = npc(Npc.Role.SCRIBE);
        assertTrue(Conversations.talk(game, scribe).contains("30 gold"));
        Potion unknown = new Potion(Potion.Kind.VITALITY, 1);
        game.player().inventory().add(unknown);
        assertTrue(Conversations.talk(game, scribe).contains("You have 0"));
        game.player().addGold(30);
        assertTrue(Conversations.talk(game, scribe).contains("30 gold"));
        assertEquals(0, game.player().gold());
        assertTrue(game.identification().isKnown(Potion.Kind.VITALITY));
        assertTrue(Conversations.talk(game, scribe).contains("Everything you carry"));

        Quest translation = game.quests().get(Quest.Id.TRANSLATION);
        translation.setProgress(5);
        assertTrue(Conversations.talk(game, scribe).contains("Five scripts"));
        assertTrue(game.identification().isKnown(Scroll.Kind.INTROSPECTION));
        assertEquals(Quest.State.COMPLETED, translation.state());
    }

    @Test
    void wardenReleasesMutantsAndRewardsTheirDefeat() {
        GameSession game = largeFloorGame();
        Npc warden = new Npc(Npc.Role.WARDEN, new Position(8, 6));
        assertTrue(Conversations.talk(game, warden).contains("Here are"));
        assertTrue(game.quests().mutantsReleased());
        assertEquals(3, game.monsters().size());
        assertTrue(Conversations.talk(game, warden).contains("still survive"));
        for (int i = 0; i < 3; i++) {
            game.quests().onMonsterKilled(MonsterType.MUTANT);
        }
        game.quests().update(game);
        assertTrue(Conversations.talk(game, warden).contains("mutation score"));
        assertEquals(Quest.State.COMPLETED, game.quests().state(Quest.Id.MUTATION_TRIAL));
        assertTrue(Conversations.talk(game, warden).contains("suite is strong"));
    }

    @Test
    void statueBlessesOnceAndOtherFixtureRolesRespond() {
        GameSession game = game();
        Npc statue = npc(Npc.Role.TIGER_STATUE);
        game.player().takeDamage(5);
        String blessing = Conversations.talk(game, statue);
        assertTrue(blessing.contains("Go Tigers"));
        assertNotNull(game.companion());
        assertEquals(game.player().maxHp(), game.player().hp());
        assertTrue(game.player().effects().has(EffectType.SHIELDED));
        assertFalse(Conversations.talk(game, statue).contains("Go Tigers"));

        assertTrue(Conversations.talk(game, npc(Npc.Role.TINKERER)).contains("Curio & Circuit"));
        assertTrue(game.isShopOpen());
        assertTrue(Conversations.talk(game, npc(Npc.Role.NOTICE_BOARD)).contains("Adventurers"));
        assertEquals("Read this.", Conversations.talk(game,
                new Npc(Npc.Role.SIGN, new Position(1, 1), "Read this.")));
        assertTrue(Conversations.talk(game, npc(Npc.Role.ZOMBIE_KID)).contains("turtles"));
    }

    @Test
    void noticeBoardCyclesAcrossItsNotices() {
        GameSession game = game();
        String first = Conversations.talk(game, npc(Npc.Role.NOTICE_BOARD));
        game.submit(new edu.towson.cosc442.halls7800.engine.WaitCommand());
        String second = Conversations.talk(game, npc(Npc.Role.NOTICE_BOARD));
        assertTrue(first.contains("Adventurers"));
        assertTrue(second.contains("Walls are not always walls"));
        assertFalse(first.equals(second));
    }

    private static GameSession game() {
        return new GameSession(11L, new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####"), "Ada");
    }

    private static GameSession largeFloorGame() {
        String[] rows = new String[13];
        Arrays.fill(rows, "#...........#");
        rows[0] = "#############";
        rows[12] = "#############";
        rows[6] = "#.....@.....#";
        return new GameSession(12L, new FixedFloorSource().add("Clockwork", rows), "Ada");
    }

    private static Npc npc(Npc.Role role) {
        return new Npc(role, new Position(2, 1));
    }
}
