package com.ruhdas.client;

import com.ruhdas.Element;
import com.ruhdas.RuhEntity;
import com.ruhdas.RuhdasMod;
import com.ruhdas.Species;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;

/** Shared drawing helpers. */
final class Gfx {
    static void panel(GuiGraphics g, int x, int y, int w, int h, int border) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xF01C1930);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x30FFFFFF);
    }

    static void healthBar(GuiGraphics g, int x, int y, int w, float health, float max) {
        float ratio = max <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, health / max));
        int color = ratio > 0.5F ? 0xFF58D468 : ratio > 0.2F ? 0xFFF2C437 : 0xFFE8483C;
        g.fill(x - 1, y - 1, x + w + 1, y + 5, 0xFF000000);
        g.fill(x, y, x + w, y + 4, 0xFF3A3650);
        g.fill(x, y, x + Math.round(w * ratio), y + 4, color);
    }

    static void xpBar(GuiGraphics g, int x, int y, int w, int xp, int need) {
        float ratio = need <= 0 ? 0.0F : Math.min(1.0F, (float) xp / need);
        g.fill(x - 1, y - 1, x + w + 1, y + 3, 0xFF000000);
        g.fill(x, y, x + w, y + 2, 0xFF2A2740);
        g.fill(x, y, x + Math.round(w * ratio), y + 2, 0xFF4CC9F0);
    }

    /** GUI size for a model so that big spirits still fit. */
    static int scaleFor(Species s, int room) {
        return Math.max(10, Math.min(36, (int) (room / Math.max(1.0F, Math.max(s.height, s.width)))));
    }

    static void portrait(GuiGraphics g, Species s, int x, int y, int size) {
        g.blit(new ResourceLocation(RuhdasMod.ID, "textures/gui/portrait_" + s.id + ".png"),
                x, y, size, size, 0.0F, 0.0F, 32, 32, 32, 32);
    }

    static void element(GuiGraphics g, Element e, int x, int y, int size) {
        g.blit(new ResourceLocation(RuhdasMod.ID, "textures/gui/el_" + e.key() + ".png"),
                x, y, size, size, 0.0F, 0.0F, 16, 16, 16, 16);
    }

    /** Icons followed by element names, on one line. */
    static void elements(GuiGraphics g, Font font, Species s, int x, int y) {
        element(g, s.primary, x, y, 9);
        g.drawString(font, s.primary.label, x + 11, y + 1, s.primary.color);
        if (s.secondary != null) {
            int next = x + 16 + font.width(s.primary.label);
            element(g, s.secondary, next, y, 9);
            g.drawString(font, s.secondary.label, next + 11, y + 1, s.secondary.color);
        }
    }

    static void model(GuiGraphics g, RuhEntity spirit, int x, int y, int scale, float turn) {
        if (spirit != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, y, scale, turn, 0.0F, spirit);
        }
    }
}
