package com.ruhdas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayList;
import java.util.List;

/** Keeps wild spirits around players, chosen by biome; later evolution stages are rare. */
public final class Spawner {
    private static final int MAX_WILD = 9;

    public static void tick(ServerPlayer player, boolean trainers) {
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD || player.isSpectator()) {
            return;
        }
        int wild = level.getEntitiesOfClass(RuhEntity.class, player.getBoundingBox().inflate(72.0D),
                RuhEntity::isWild).size();
        for (int i = wild; i < Math.min(MAX_WILD, wild + 2); i++) {
            spirit(level, player);
        }
        if (trainers && level.random.nextFloat() < 0.35F && level.getEntitiesOfClass(TrainerEntity.class,
                player.getBoundingBox().inflate(128.0D)).isEmpty()) {
            trainer(level, player);
        }
    }

    private static BlockPos around(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double distance = 20.0D + level.random.nextInt(28);
        BlockPos at = BlockPos.containing(player.getX() + Math.cos(angle) * distance, player.getY(),
                player.getZ() + Math.sin(angle) * distance);
        return level.hasChunkAt(at) ? level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at) : null;
    }

    private static void spirit(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        for (int attempt = 0; attempt < 6; attempt++) {
            BlockPos pos = around(level, player);
            if (pos == null) {
                continue;
            }
            FluidState below = level.getFluidState(pos.below());
            if (below.is(FluidTags.LAVA)) {
                continue;
            }
            boolean water = below.is(FluidTags.WATER);
            String biome = level.getBiome(pos).unwrapKey().map(key -> key.location().getPath()).orElse("");
            List<Species> choices = new ArrayList<>();
            int total = 0;
            for (Species s : Species.values()) {
                if (s.livesIn(biome) && (!water || s.water)) {
                    choices.add(s);
                    total += s.weight;
                }
            }
            if (total == 0) {
                continue;
            }
            int roll = random.nextInt(total);
            for (Species s : choices) {
                roll -= s.weight;
                if (roll < 0) {
                    RuhEntity spirit = s.type().create(level);
                    if (spirit != null) {
                        spirit.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                        if (level.noCollision(spirit)) {
                            spirit.setup(s.randomLevel(random), -1.0F);
                            level.addFreshEntity(spirit);
                            return;
                        }
                    }
                    break;
                }
            }
        }
    }

    private static void trainer(ServerLevel level, ServerPlayer player) {
        BlockPos pos = around(level, player);
        if (pos == null || !level.getFluidState(pos.below()).isEmpty()) {
            return;
        }
        TrainerEntity trainer = RuhdasMod.TRAINER.get().create(level);
        if (trainer != null) {
            trainer.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
            if (level.noCollision(trainer)) {
                level.addFreshEntity(trainer);
            }
        }
    }
}
