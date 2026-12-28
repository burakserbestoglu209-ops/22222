package com.ruhdas.client;

import com.ruhdas.Move;
import com.ruhdas.Net;
import com.ruhdas.RuhEntity;
import com.ruhdas.Species;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Fight / throw tube / switch / run, with a page for each choice. */
public class BattleScreen extends Screen {
    private static final int PANEL_W = 316;
    private static final int PANEL_H = 100;
    private static final String[] TUBE_NAMES = {"Basit", "Sağlam", "Usta"};

    private enum Page { MAIN, MOVES, TUBES, SWITCH }

    private Page page = Page.MAIN;
    private int offset;
    private RuhEntity mine;
    private RuhEntity foe;
    private String mineId = "";
    private String foeId = "";

    public BattleScreen() {
        super(Component.literal("Savaş"));
    }

    private int panelX() {
        return (width - PANEL_W) / 2;
    }

    private int panelY() {
        return height - PANEL_H - 4;
    }

    public void refresh() {
        CompoundTag battle = ClientState.battle;
        if (battle == null) {
            return;
        }
        if (!battle.getBoolean("wait") || page == Page.SWITCH) {
            page = Page.MAIN;
        }
        rebuildWidgets();
    }

    private void open(Page next) {
        page = next;
        offset = 0;
        rebuildWidgets();
    }

    private void button(String text, int color, int x, int y, int w, boolean active, Runnable action) {
        Button button = Button.builder(Component.literal(text).withStyle(style -> style.withColor(color)),
                b -> action.run()).bounds(x, y, w, 20).build();
        button.active = active;
        addRenderableWidget(button);
    }

    private static Species species(CompoundTag side) {
        return Species.byId(side.getString("s"));
    }

    @Override
    protected void init() {
        CompoundTag battle = ClientState.battle;
        if (battle == null) {
            return;
        }
        Species own = species(battle.getCompound("m"));
        Species other = species(battle.getCompound("w"));
        if (!own.id.equals(mineId)) {
            mineId = own.id;
            mine = own.type().create(Minecraft.getInstance().level);
        }
        if (!other.id.equals(foeId)) {
            foeId = other.id;
            foe = other.type().create(Minecraft.getInstance().level);
        }
        boolean wait = battle.getBoolean("wait");
        int x = panelX();
        int y = panelY();
        if (battle.getBoolean("forced")) {
            switchPage(battle, x, y, true);
            return;
        }
        if (page == Page.MAIN) {
            button("⚔ Savaş", 0xFFD45A, x + 8, y + 52, 72, wait, () -> open(Page.MOVES));
            button("◉ Tüp At", 0x9BE8FF, x + 84, y + 52, 72, wait && !battle.getBoolean("trainer"), () -> open(Page.TUBES));
            button("⇄ Değiştir", 0x7CF29A, x + 160, y + 52, 72, wait, () -> open(Page.SWITCH));
            button("Kaç", 0xFFFFFF, x + 236, y + 52, 72, true, () -> Net.toServer(4, 0));
        } else if (page == Page.MOVES) {
            for (int i = 0; i < own.moves.length; i++) {
                int index = i;
                Move move = own.moves[i];
                String label = move.name() + (move.power() > 0 ? "  " + move.power() : "  +can");
                button(label, move.element().color, x + 6 + (i % 2) * 134, y + 36 + (i / 2) * 24, 132, wait, () -> {
                    page = Page.MAIN;
                    Net.toServer(2, index);
                });
            }
            button("Geri", 0xFFFFFF, x + 276, y + 48, 34, true, () -> open(Page.MAIN));
        } else if (page == Page.TUBES) {
            int[] count = battle.getIntArray("count");
            int[] chance = battle.getIntArray("chance");
            for (int i = 0; i < 3 && i < count.length; i++) {
                int tier = i;
                button(TUBE_NAMES[i] + " x" + count[i] + "  %" + chance[i], 0xFFFFFF, x + 8 + i * 101, y + 40, 98,
                        wait && (count[i] > 0 || minecraft.player.getAbilities().instabuild), () -> {
                            page = Page.MAIN;
                            Net.toServer(3, tier);
                        });
            }
            button("Geri", 0xFFFFFF, x + 130, y + 70, 56, true, () -> open(Page.MAIN));
        } else {
            switchPage(battle, x, y, false);
        }
    }

    private void switchPage(CompoundTag battle, int x, int y, boolean forced) {
        List<Integer> ready = new ArrayList<>();
        for (int i = 0; i < ClientState.PARTY.size(); i++) {
            if (ClientState.PARTY.get(i).health() > 0.0F && (forced || i != battle.getInt("index"))) {
                ready.add(i);
            }
        }
        if (offset >= ready.size()) {
            offset = 0;
        }
        for (int n = offset; n < Math.min(offset + 6, ready.size()); n++) {
            int index = ready.get(n);
            ClientState.Member member = ClientState.PARTY.get(index);
            int slot = n - offset;
            button(member.species().title + " Sv." + member.level(), member.species().primary.color,
                    x + 6 + (slot % 2) * 134, y + 30 + (slot / 2) * 22, 132, true, () -> Net.toServer(5, index));
        }
        if (ready.size() > 6) {
            button("▶", 0xFFFFFF, x + 276, y + 30, 34, true, () -> {
                offset += 6;
                rebuildWidgets();
            });
        }
        if (forced) {
            button("Kaç", 0xFFFFFF, x + 276, y + 74, 34, true, () -> Net.toServer(4, 0));
        } else {
            button("Geri", 0xFFFFFF, x + 276, y + 74, 34, true, () -> open(Page.MAIN));
        }
    }

    private void card(GuiGraphics g, CompoundTag side, int x, int y, boolean own) {
        Species s = species(side);
        float health = side.getFloat("hp");
        float max = side.getFloat("max");
        Gfx.panel(g, x, y, 154, 58, 0xFF000000 | s.primary.color);
        Gfx.portrait(g, s, x + 4, y + 4, 24);
        g.drawString(font, s.title, x + 32, y + 5, 0xFFFFFFFF);
        g.drawString(font, "Seviye " + side.getInt("lv"), x + 32, y + 16, 0xFFFFD45A);
        Gfx.healthBar(g, x + 6, y + 32, 94, health, max);
        g.drawString(font, (int) Math.ceil(health) + "/" + (int) max, x + 104, y + 30, 0xFFFFFFFF);
        if (own) {
            CompoundTag battle = ClientState.battle;
            Gfx.xpBar(g, x + 6, y + 40, 94, battle.getInt("xp"), battle.getInt("need"));
            g.drawString(font, "XP", x + 104, y + 38, 0xFF4CC9F0);
        }
        Gfx.elements(g, font, s, x + 6, y + 47);
    }

    @Override
    public void tick() {
        if (mine != null) {
            mine.tickCount++;
        }
        if (foe != null) {
            foe.tickCount++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        CompoundTag battle = ClientState.battle;
        if (battle == null) {
            return;
        }
        int x = panelX();
        int y = panelY();
        card(g, battle.getCompound("m"), x, 4, true);
        card(g, battle.getCompound("w"), x + PANEL_W - 154, 4, false);
        int room = Math.max(30, Math.min(64, y - 70));
        if (mine != null && foe != null) {
            Gfx.model(g, mine, x + 44, y - 4, Gfx.scaleFor(species(battle.getCompound("m")), room), -60.0F);
            Gfx.model(g, foe, x + PANEL_W - 44, y - 4, Gfx.scaleFor(species(battle.getCompound("w")), room), 60.0F);
        }
        Gfx.panel(g, x, y, PANEL_W, PANEL_H, 0xFFFFD45A);
        g.drawCenteredString(font, battle.getString("msg"), width / 2, y + 6, 0xFFFFFFFF);
        g.drawCenteredString(font, battle.getString("detail"), width / 2, y + 17, 0xFFFFD45A);
        super.render(g, mouseX, mouseY, partialTick);
    }

    /** Only the player closes the screen this way (Esc), which counts as running away. */
    @Override
    public void onClose() {
        Net.toServer(4, 0);
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
