package com.example.bulwarkmech;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public class Cockpit {
    private static final int FRAME = 0xFF23262C, TRIM = 0xFF52585F, YELLOW = 0xFFD49C22;
    private static final int CYAN = 0xFF69E1F0, RED = 0xFFE0503C;
    private static int boardedAt = -1;

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof BulwarkEntity mech)) {
            boardedAt = -1;
            return;
        }
        if (!mc.options.getCameraType().isFirstPerson() || mc.options.hideGui) return;
        if (boardedAt < 0 || boardedAt > mc.player.tickCount) boardedAt = mc.player.tickCount;
        float boot = mc.player.tickCount - boardedAt + partialTick;
        Font font = mc.font;

        // Canopy: roof beam, slanted side struts and the dashboard.
        g.fill(0, 0, w, h / 14, FRAME);
        g.fill(0, h / 14, w, h / 14 + 3, TRIM);
        for (int y = 0; y < h; y += 2) {
            int inset = w / 14 - (int) (w / 20F * y / h);
            g.fill(0, y, inset, y + 2, FRAME);
            g.fill(w - inset, y, w, y + 2, FRAME);
            g.fill(inset, y, inset + 3, y + 2, TRIM);
            g.fill(w - inset - 3, y, w - inset, y + 2, TRIM);
        }
        int dash = h - h / 6;
        g.fill(0, dash, w, h, FRAME);
        g.fill(0, dash, w, dash + 3, TRIM);
        for (int x = 0; x < w; x += 16) g.fill(x, dash + 4, x + 8, dash + 7, YELLOW);

        // Boot sequence: hatch opens, then the screens come online.
        if (boot < 30) {
            int cover = (int) (h / 2F * Mth.clamp(1 - (boot - 8) / 14F, 0, 1));
            g.fill(0, 0, w, cover, FRAME);
            g.fill(0, h - cover, w, h, FRAME);
            g.drawCenteredString(font, boot < 18 ? "SEALING HATCH" : "SYSTEMS ONLINE", w / 2, h / 2 - 4, CYAN);
            return;
        }

        int hull = Mth.ceil(100 * mech.getHealth() / mech.getMaxHealth());
        bar(g, font, w / 14 + 8, dash + 14, "HULL " + hull + "%", hull, hull < 30 ? RED : CYAN);
        bar(g, font, w - w / 14 - 108, dash + 14, mech.weapon() == BulwarkEntity.ROTARY ? "ROTARY HEAT"
                : mech.weapon() == BulwarkEntity.CANNON ? "CANNON HEAT" : "NO WEAPON", mech.heat(), mech.heat() > 70 ? RED : YELLOW);
        int rockets = 100 - mech.rocketWait();
        bar(g, font, w - w / 14 - 108, dash - 24, rockets >= 100 ? "ROCKETS READY" : "RELOADING", rockets, CYAN);

        int heading = Math.floorMod(Math.round(mc.player.getYRot()) + 180, 360);
        g.drawCenteredString(font, "HDG " + heading, w / 2, h / 14 + 8, CYAN);
        if (hull < 30 && mc.player.tickCount % 20 < 10) {
            g.drawCenteredString(font, "HULL CRITICAL", w / 2, h / 4, RED);
        }

        // Targeting brackets.
        int cx = w / 2, cy = h / 2;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int x = cx + sx * 16, y = cy + sy * 12;
                g.fill(Math.min(x, x - sx * 6), y, Math.max(x, x - sx * 6), y + 1, CYAN);
                g.fill(x, Math.min(y, y - sy * 5), x + 1, Math.max(y, y - sy * 5), CYAN);
            }
        }
    }

    private static void bar(GuiGraphics g, Font font, int x, int y, String label, int percent, int color) {
        g.drawString(font, label, x, y - 2, color);
        g.fill(x, y + 9, x + 100, y + 14, TRIM);
        g.fill(x, y + 9, x + Mth.clamp(percent, 0, 100), y + 14, color);
    }
}
