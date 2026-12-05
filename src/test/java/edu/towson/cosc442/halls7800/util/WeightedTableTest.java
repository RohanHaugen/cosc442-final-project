package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class WeightedTableTest {

    @Test
    void selectsByWeightAndCopiesTablesWhenExcludingAnItem() {
        WeightedTable<String> table = new WeightedTable<>();
        table.add("ignored", 0).add("first", 2).add("second", 3);

        assertEquals(5, table.totalWeight());
        assertEquals(2, table.weightOf("first"));
        assertEquals(0, table.weightOf("missing"));
        assertEquals("first", table.pick(new ScriptedRng(0)));
        assertEquals("first", table.pick(new ScriptedRng(1)));
        assertEquals("second", table.pick(new ScriptedRng(2)));
        assertEquals(List.of("first", "second"), table.items());
        WeightedTable<String> withoutFirst = table.without("first");
        assertEquals(3, withoutFirst.totalWeight());
        assertEquals("second", withoutFirst.pick(new ScriptedRng(0)));
        assertEquals(5, table.totalWeight());
        assertThrows(UnsupportedOperationException.class, () -> table.items().clear());
    }

    @Test
    void validatesWeightsAndEmptyTables() {
        WeightedTable<String> empty = new WeightedTable<>();
        assertTrue(empty.isEmpty());
        assertThrows(IllegalStateException.class, () -> empty.pick(new ScriptedRng()));
        assertThrows(IllegalArgumentException.class, () -> empty.add("bad", -1));
        empty.add("still empty", 0);
        assertTrue(empty.isEmpty());
    }
}
