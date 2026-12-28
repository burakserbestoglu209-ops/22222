package com.ruhdas;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server side of talking to a trainer: battle, shop and spirit swap. */
public final class Npc {
    /** tier, amount, emerald price */
    private static final int[][] DEALS = {{0, 4, 1}, {1, 2, 3}, {2, 1, 8}};
    private static final int HEAL_PRICE = 2;
    private static final Map<UUID, Integer> TALKING = new HashMap<>();

    public static void open(ServerPlayer player, TrainerEntity trainer) {
        if (Battle.in(player)) {
            return;
        }
        if (Party.list(player).isEmpty()) {
            Party.sync(player);
            return;
        }
        trainer.prepare(Party.averageLevel(player));
        TALKING.put(player.getUUID(), trainer.getId());
        send(player, trainer);
    }

    /** choice: 6 challenge, 7 buy, 8 swap */
    public static void action(ServerPlayer player, int choice, int argument) {
        Integer id = TALKING.get(player.getUUID());
        if (id == null || Battle.in(player)) {
            return;
        }
        Entity entity = player.serverLevel().getEntity(id);
        if (!(entity instanceof TrainerEntity trainer) || trainer.distanceTo(player) > 10.0F) {
            return;
        }
        if (choice == 6) {
            Battle.challenge(player, trainer);
            return;
        }
        if (choice == 7) {
            buy(player, argument);
        } else if (choice == 8) {
            swap(player, trainer, argument);
        }
        send(player, trainer);
    }

    private static void buy(ServerPlayer player, int item) {
        if (item >= 0 && item < DEALS.length) {
            int[] deal = DEALS[item];
            if (TupItem.take(player, Items.EMERALD, deal[2])) {
                Party.give(player, RuhdasMod.TUBES.get(deal[0]).get(), deal[1]);
                say(player, "Alışveriş tamam!");
            } else {
                say(player, "Yeterli zümrütün yok.");
            }
        } else if (item == DEALS.length) {
            if (TupItem.take(player, Items.EMERALD, HEAL_PRICE)) {
                Party.healAll(player);
                say(player, "Ekibin iyileşti!");
            } else {
                say(player, "Yeterli zümrütün yok.");
            }
        }
    }

    private static void swap(ServerPlayer player, TrainerEntity trainer, int index) {
        ListTag list = Party.list(player);
        if (index < 0 || index >= list.size()) {
            return;
        }
        if (Party.activeIndex(player) == index) {
            Party.recall(player);
        }
        CompoundTag given = list.getCompound(index);
        Species received = trainer.offer();
        int level = given.getInt("lv");
        CompoundTag member = new CompoundTag();
        member.putString("s", received.id);
        member.putInt("lv", level);
        member.putInt("xp", 0);
        member.putFloat("hp", received.maxHp(level));
        list.set(index, member);
        trainer.newOffer();
        say(player, "Takas tamam: " + received.title + " artık senin!");
        Party.sync(player);
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    private static void send(ServerPlayer player, TrainerEntity trainer) {
        CompoundTag tag = new CompoundTag();
        tag.putString("t", "npc");
        tag.putString("name", trainer.getName().getString());
        tag.putString("offer", trainer.offer().id);
        tag.putBoolean("ready", trainer.isReady());
        tag.putInt("team", trainer.team().size());
        tag.putInt("emeralds", TupItem.count(player, Items.EMERALD));
        Net.toClient(player, tag);
    }

    public static void clear() {
        TALKING.clear();
    }
}
