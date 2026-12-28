package com.ruhdas.client;

import com.ruhdas.Net;
import com.ruhdas.RuhEntity;
import com.ruhdas.Species;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Talking to a trainer: battle, shop or swap a spirit. */
public class TrainerScreen extends Screen {
    private static final int W = 270;
    private static final int H = 190;

    private enum Page { MENU, SHOP, SWAP }

    private CompoundTag data;
    private Page page = Page.MENU;
    private int offset;
    private RuhEntity offered;

    public TrainerScreen(CompoundTag data) {
        super(Component.literal("Ruh Eğitmeni"));
        this.data = data;
    }

    public void update(CompoundTag next) {
        data = next;
        offered = null;
        rebuildWidgets();
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private void button(String text, int x, int y, int w, boolean active, Runnable action) {
        Button button = Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build();
        button.active = active;
        addRenderableWidget(button);
    }

    private void open(Page next) {
        page = next;
        offset = 0;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        if (offered == null) {
            offered = Species.byId(data.getString("offer")).type().create(Minecraft.getInstance().level);
        }
        int x = left();
        int y = top();
        if (page == Page.MENU) {
            button(data.getBoolean("ready") ? "⚔ Savaş" : "Eğitmen dinleniyor", x + 45, y + 50, 180, data.getBoolean("ready"), () -> {
                Net.toServer(6, 0);
                minecraft.setScreen(null);
            });
            button("Alışveriş", x + 45, y + 76, 180, true, () -> open(Page.SHOP));
            button("⇄ Ruh takası", x + 45, y + 102, 180, true, () -> open(Page.SWAP));
            button("Kapat", x + 45, y + 140, 180, true, () -> minecraft.setScreen(null));
        } else if (page == Page.SHOP) {
            String[] deals = {"4 Basit Tüp  -  1 zümrüt", "2 Sağlam Tüp  -  3 zümrüt", "1 Usta Tüp  -  8 zümrüt", "Ekibi iyileştir  -  2 zümrüt"};
            for (int i = 0; i < deals.length; i++) {
                int item = i;
                button(deals[i], x + 35, y + 48 + i * 24, 200, true, () -> Net.toServer(7, item));
            }
            button("Geri", x + 95, y + 160, 80, true, () -> open(Page.MENU));
        } else {
            int size = ClientState.PARTY.size();
            if (offset >= size) {
                offset = 0;
            }
            for (int i = offset; i < Math.min(offset + 4, size); i++) {
                int index = i;
                ClientState.Member member = ClientState.PARTY.get(i);
                button("Ver: " + member.species().title + " Sv." + member.level(), x + 10, y + 54 + (i - offset) * 24, 150, true, () -> {
                    page = Page.MENU;
                    Net.toServer(8, index);
                });
            }
            button("▶", x + 10, y + 160, 40, size > 4, () -> {
                offset += 4;
                rebuildWidgets();
            });
            button("Geri", x + 80, y + 160, 80, true, () -> open(Page.MENU));
        }
    }

    @Override
    public void tick() {
        if (offered != null) {
            offered.tickCount++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = left();
        int y = top();
        Gfx.panel(g, x, y, W, H, 0xFFFFD45A);
        g.drawCenteredString(font, data.getString("name"), width / 2, y + 10, 0xFFFFD45A);
        g.drawCenteredString(font, "Zümrüt: " + data.getInt("emeralds") + "   ·   Ekibi: " + data.getInt("team") + " ruh",
                width / 2, y + 24, 0xFF7CF29A);
        if (page == Page.SWAP && offered != null) {
            Species s = Species.byId(data.getString("offer"));
            g.drawCenteredString(font, "Teklifim:", x + 214, y + 42, 0xFFFFFFFF);
            Gfx.model(g, offered, x + 214, y + 130, Gfx.scaleFor(s, 60), 30.0F);
            g.drawCenteredString(font, s.title, x + 214, y + 138, 0xFFFFFFFF);
            Gfx.element(g, s.primary, x + 204, y + 150, 10);
            if (s.secondary != null) {
                Gfx.element(g, s.secondary, x + 217, y + 150, 10);
            }
            g.drawCenteredString(font, "Aynı seviyede alırsın", x + 214, y + 166, 0xFFB9B4D0);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
