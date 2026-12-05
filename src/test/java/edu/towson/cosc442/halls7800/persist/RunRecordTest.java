package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RunRecordTest {

    @Test
    void roundTripsActionsAndNormalizesPlayerNameNewlines() {
        List<String> actions = new ArrayList<>(List.of("M:NORTH", "U:2"));
        RunRecord record = new RunRecord(123L, Difficulty.UNDERGRADUATE, "Ada\nLovelace", actions);
        actions.add("extra");

        RunRecord parsed = RunRecord.parse(record.toText().replace("\n", "\r\n"));
        assertEquals(123L, parsed.seed());
        assertEquals(Difficulty.UNDERGRADUATE, parsed.difficulty());
        assertEquals("Ada Lovelace", parsed.playerName());
        assertEquals(List.of("M:NORTH", "U:2"), parsed.actions());
        assertThrows(UnsupportedOperationException.class, () -> parsed.actions().add("extra"));
    }

    @Test
    void rejectsWrongHeadersVersionsAndMalformedFields() {
        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("bad"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 2\nseed=1\ndifficulty=FRESHMAN\nname=Ada"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 1\nseed=bad\ndifficulty=FRESHMAN\nname=Ada"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 1\nseed=1\ndifficulty=NOPE\nname=Ada"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 1\nwrong=1\ndifficulty=FRESHMAN\nname=Ada"));
        assertThrows(NullPointerException.class,
                () -> new RunRecord(1, null, "Ada", List.of()));
        assertThrows(NullPointerException.class,
                () -> new RunRecord(1, Difficulty.FRESHMAN, null, List.of()));
        assertThrows(NullPointerException.class,
                () -> new RunRecord(1, Difficulty.FRESHMAN, "Ada", null));
    }
}
