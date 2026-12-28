package com.ruhdas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RuhdasMod.ID)
public class ServerEvents {
    private static int ticks;

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !Party.list(player).isEmpty()) {
            Party.giveKit(player);
        }
        sync(event);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event);
    }

    private static void sync(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Party.sync(player);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Battle.stop(player);
            Party.recall(player);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Battle.tickAll();
        ticks++;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (ticks % 100 == 0) {
                Spawner.tick(player, ticks % 1200 == 0);
            }
            if (Battle.in(player)) {
                continue;
            }
            if (ticks % 20 == 0) {
                Party.evolve(player);
            }
            if (ticks % 200 == 0) {
                Party.rest(player);
            }
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        Battle.clear();
        Party.clear();
        Npc.clear();
    }
}
