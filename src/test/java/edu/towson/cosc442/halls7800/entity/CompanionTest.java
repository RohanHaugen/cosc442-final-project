package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CompanionTest {

    @Test
    void levelsUpImprovingStatsAndRegeneratesAtItsNormalInterval() {
        Companion doc = new Companion(new Position(2, 3));
        assertEquals(1, doc.level());
        assertEquals(20, doc.maxHp());
        assertEquals(6, doc.accuracy());
        assertEquals(2, doc.meleeAttack().minDamage());
        assertEquals(5, doc.meleeAttack().maxDamage());
        assertEquals("Doc", doc.subject());
        assertEquals("Doc", doc.object());

        doc.syncLevel(4);
        assertEquals(4, doc.level());
        assertEquals(29, doc.maxHp());
        assertEquals(8, doc.accuracy());
        assertEquals(3, doc.meleeAttack().minDamage());
        assertEquals(6, doc.meleeAttack().maxDamage());
        doc.syncLevel(2);
        assertEquals(4, doc.level());

        doc.takeDamage(3);
        for (int i = 0; i < Companion.REGEN_INTERVAL - 1; i++) {
            doc.regenerate();
            assertEquals(26, doc.hp());
        }
        doc.regenerate();
        assertEquals(27, doc.hp());
        doc.recordKill();
        assertEquals(1, doc.kills());
    }
}
