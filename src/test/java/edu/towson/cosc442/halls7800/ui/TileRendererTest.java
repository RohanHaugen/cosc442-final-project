package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import edu.towson.cosc442.halls7800.entity.Companion;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.ItemCategory;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import edu.towson.cosc442.halls7800.world.Zone;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import org.junit.jupiter.api.Test;

class TileRendererTest {

    @Test
    void drawsEveryTerrainAndEntityRepresentation() {
        Canvas canvas = new Canvas(180, 180);
        GraphicsContext graphics = canvas.getGraphicsContext2D();

        assertDoesNotThrow(() -> {
            for (Zone zone : Zone.values()) {
                TileRenderer.usePalette(zone);
                for (Terrain terrain : Terrain.values()) {
                    TileRenderer.drawTerrain(graphics, terrain, 0, 0, 20, TileRenderer.hash(2, 3), true);
                }
            }
            TileRenderer.clear(graphics, 180, 180);
            TileRenderer.drawPlayer(graphics, 0, 0, 20);
            Monster awake = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), false);
            awake.takeDamage(1);
            TileRenderer.drawMonster(graphics, awake, 20, 0, 20);
            TileRenderer.drawMonster(graphics, new Monster(MonsterType.SPAGHETTI_HYDRA,
                    new Position(2, 2), true), 40, 0, 20);
            for (Npc.Role role : Npc.Role.values()) {
                TileRenderer.drawNpc(graphics, new Npc(role, new Position(0, 0)), 60, 0, 20);
            }
            Companion companion = new Companion(new Position(0, 0));
            companion.takeDamage(1);
            TileRenderer.drawCompanion(graphics, companion, 80, 0, 20);
            TileRenderer.drawFire(graphics, 100, 0, 20, 3);
            for (Trap.Type type : Trap.Type.values()) {
                TileRenderer.drawTrap(graphics, new Trap(type, false), 120, 0, 20);
            }
            for (ItemCategory category : ItemCategory.values()) {
                TileRenderer.drawItem(graphics, category, 0, 20, 20);
            }
            TileRenderer.shade(graphics, 0, 40, 20, 0.4, false);
            TileRenderer.shade(graphics, 20, 40, 20, 1, true);
            TileRenderer.shade(graphics, 40, 40, 20, 1, false);
        });
        assertEquals(TileRenderer.hash(2, 3), TileRenderer.hash(2, 3));
    }

    @Test
    void drawsCompleteSymbolsLegendAtNarrowAndWideWidths() {
        Canvas canvas = new Canvas(1, 1);
        GraphicsContext graphics = canvas.getGraphicsContext2D();

        assertDoesNotThrow(() -> {
            SymbolLegend.draw(graphics, 700, 500);
            SymbolLegend.draw(graphics, 1100, 700);
        });
    }
}
