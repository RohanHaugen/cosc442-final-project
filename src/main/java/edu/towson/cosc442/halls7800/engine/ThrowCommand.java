package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile from a pack slot at the nearest visible monster within range. The missile
 * lands under the target (or where its flight stopped) and can be picked up again.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon || item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        if (item instanceof Potion potion) {
            return throwPotion(session, potion);
        }
        ThrownWeapon missiles = (ThrownWeapon) item;
        ThrownWeapon one = (ThrownWeapon) player.inventory().removeOne(missiles);
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, one.profile(player.accuracy()), true);
            session.placeItem(target.position(), one);
        } else {
            session.placeItem(landing, one);
            session.message("The " + one.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    private static CommandResult throwPotion(GameSession session, Potion potion) {
        Player player = session.player();
        Potion one = (Potion) player.inventory().removeOne(potion);
        Monster target = nearestTarget(session);
        if (target == null) {
            throw new IllegalStateException("Potion throw lost its target");
        }
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);

        if (one.kind() == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, landing);
        }

        if (!landing.equals(target.position())) {
            return CommandResult.acted(player.actionCost(), "The potion falls short and shatters.");
        }

        target.alert();
        target.setLastKnownPlayerPosition(player.position());
        Potion.Kind kind = one.kind();
        String effectMessage;
        boolean affected = false;
        switch (kind) {
            case POISON -> {
                EffectManager.Outcome outcome = target.applyEffect(EffectType.POISONED, 6, 2);
                affected = isApplied(outcome);
                effectMessage = affected ? target.subject() + " " + target.verb("are") + " poisoned."
                        : target.subject() + " " + target.verb("resist") + " the poison.";
            }
            case CONFUSION -> {
                EffectManager.Outcome outcome = target.applyEffect(EffectType.CONFUSED, 8, 0);
                affected = isApplied(outcome);
                effectMessage = affected ? target.subject() + " " + target.verb("are") + " confused."
                        : target.subject() + " " + target.verb("resist") + " the confusion.";
            }
            case BLINDNESS -> {
                EffectManager.Outcome outcome = target.applyEffect(EffectType.BLINDED, 10, 0);
                affected = isApplied(outcome);
                effectMessage = affected ? target.subject() + " " + target.verb("are") + " blinded."
                        : target.subject() + " " + target.verb("resist") + " the blindness.";
            }
            case LIQUID_FIRE -> {
                EffectManager.Outcome outcome = target.applyEffect(EffectType.BURNING, 4, 2);
                affected = isApplied(outcome);
                effectMessage = affected ? target.subject() + " " + target.verb("are") + " on fire."
                        : target.subject() + " " + target.verb("resist") + " the fire.";
            }
            default -> effectMessage = "The potion was wasted.";
        }

        if (affected && !kind.isBeneficial()) {
            session.identification().learn(kind);
        }
        return CommandResult.acted(player.actionCost(),
                "The potion shatters on " + target.object() + ". " + effectMessage);
    }

    private static boolean isApplied(EffectManager.Outcome outcome) {
        return outcome == EffectManager.Outcome.APPLIED || outcome == EffectManager.Outcome.STACKED;
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
