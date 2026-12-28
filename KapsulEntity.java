package com.ruhdas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A flying tube. It only tries to catch when a player threw it by hand. */
public class KapsulEntity extends ThrowableItemProjectile {
    private boolean capturing;

    public KapsulEntity(EntityType<? extends KapsulEntity> type, Level level) {
        super(type, level);
    }

    public KapsulEntity(Level level, LivingEntity thrower) {
        super(RuhdasMod.KAPSUL.get(), thrower, level);
    }

    public void capture() {
        capturing = true;
    }

    @Override
    protected Item getDefaultItem() {
        return RuhdasMod.TUBES.get(0).get();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > (capturing ? 100 : 14)) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (level().isClientSide) {
            return;
        }
        if (!capturing) {
            if (tickCount > 2) {
                discard();
            }
            return;
        }
        if (getOwner() instanceof ServerPlayer player) {
            int tier = getItem().getItem() instanceof TupItem tube ? tube.tier : 0;
            if (hit instanceof EntityHitResult entity && entity.getEntity() instanceof RuhEntity spirit
                    && Battle.canCatch(player, spirit) && Party.list(player).size() < Party.MAX
                    && !Party.list(player).isEmpty()) {
                Battle.throwAt(player, spirit, tier);
            } else if (!player.getAbilities().instabuild) {
                spawnAtLocation(getItem().copy());
            }
        }
        discard();
    }
}
