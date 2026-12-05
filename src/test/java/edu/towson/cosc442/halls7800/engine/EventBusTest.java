package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {

    @Test
    void managesSubscriptionsAndDeliversToASnapshotOfListeners() {
        EventBus bus = new EventBus();
        GameEvent event = new GameEvent(GameEvent.Type.TURN_ENDED, null, new Position(1, 2), 3);
        List<GameEvent> received = new ArrayList<>();
        GameEventListener[] first = new GameEventListener[1];
        GameEventListener addedDuringPublish = received::add;
        first[0] = delivered -> {
            received.add(delivered);
            bus.unsubscribe(first[0]);
            bus.subscribe(addedDuringPublish);
        };

        assertThrows(NullPointerException.class, () -> bus.subscribe(null));
        assertEquals(0, bus.listenerCount());
        bus.subscribe(first[0]);
        assertEquals(1, bus.listenerCount());
        bus.publish(event);
        assertEquals(List.of(event), received);
        assertEquals(1, bus.listenerCount());
        assertFalse(bus.unsubscribe(first[0]));
        bus.publish(event);
        assertEquals(List.of(event, event), received);
        assertTrue(bus.unsubscribe(addedDuringPublish));
        assertEquals(0, bus.listenerCount());
        assertFalse(bus.unsubscribe(addedDuringPublish));
    }
}
