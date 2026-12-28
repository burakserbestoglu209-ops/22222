package com.ruhdas;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** A turn based fight between the player's spirit and a wild one. The server owns all of it. */
public final class Battle {
    private enum Phase { WAIT, MINE, THEIRS, CAPSULE, SWITCH, OVER }

    private static final Map<UUID, Battle> ALL = new HashMap<>();
    private static final Random RANDOM = new Random();

    private final ServerPlayer player;
    private final TrainerEntity trainer;
    private RuhEntity mine;
    private RuhEntity foe;
    private int index;
    private int foeNumber;
    private int tube;
    private int timer;
    private boolean won;
    private Phase phase = Phase.WAIT;
    private Move move;
    private Vec3 mineHome;
    private Vec3 foeHome;
    private String message = "";
    private String detail = "";

    private Battle(ServerPlayer player, RuhEntity mine, RuhEntity foe, TrainerEntity trainer) {
        this.player = player;
        this.mine = mine;
        this.foe = foe;
        this.trainer = trainer;
    }

    public static boolean in(ServerPlayer player) {
        return ALL.containsKey(player.getUUID());
    }

    public static boolean canCatch(ServerPlayer player, RuhEntity spirit) {
        return !in(player) && spirit.isWild() && spirit.isAlive() && !spirit.isBattling() && spirit.ruhLevel() > 0;
    }

    public static void tryStart(ServerPlayer player, RuhEntity wild) {
        if (!canCatch(player, wild)) {
            return;
        }
        RuhEntity mine = fighter(player);
        if (mine != null) {
            new Battle(player, mine, wild, null).begin("Vahşi " + wild.species().title + " ile savaş başladı!");
        }
    }

    public static void challenge(ServerPlayer player, TrainerEntity trainer) {
        if (in(player) || !trainer.isReady()) {
            return;
        }
        trainer.prepare(Party.averageLevel(player));
        RuhEntity mine = fighter(player);
        if (mine == null) {
            return;
        }
        RuhEntity foe = spawnFoe(player, trainer, 0);
        if (foe != null) {
            trainer.setNoAi(true);
            new Battle(player, mine, foe, trainer).begin(trainer.getName().getString() + " meydan okuyor!");
        }
    }

    private static RuhEntity fighter(ServerPlayer player) {
        if (Party.list(player).isEmpty()) {
            Party.sync(player);
            return null;
        }
        RuhEntity mine = Party.active(player);
        if (mine == null) {
            int healthy = Party.firstHealthy(player);
            if (healthy < 0) {
                player.displayClientMessage(Component.literal("Savaşabilecek sağlıklı ruh arkadaşın yok."), true);
                return null;
            }
            mine = Party.summon(player, healthy);
        }
        return mine != null && mine.isAlive() && mine.getHealth() > 0.0F ? mine : null;
    }

    private static Vec3 flat(Vec3 v) {
        return new Vec3(v.x, 0.0D, v.z).normalize();
    }

    private static RuhEntity spawnFoe(ServerPlayer player, TrainerEntity trainer, int number) {
        CompoundTag member = trainer.team().getCompound(number);
        RuhEntity foe = Species.byId(member.getString("s")).type().create(player.serverLevel());
        if (foe == null) {
            return null;
        }
        Vec3 at = trainer.position().add(flat(player.position().subtract(trainer.position())).scale(2.0D));
        foe.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        foe.setTrainerOwned();
        foe.setup(member.getInt("lv"), -1.0F);
        player.serverLevel().addFreshEntity(foe);
        player.serverLevel().sendParticles(ParticleTypes.POOF, at.x, at.y + 0.5D, at.z, 20, 0.3D, 0.3D, 0.3D, 0.02D);
        return foe;
    }

    private void begin(String text) {
        index = Party.activeIndex(player);
        ALL.put(player.getUUID(), this);
        arrange();
        message = text;
        detail = "Ne yapacaksın?";
        Party.sync(player);
        send();
    }

    private void arrange() {
        Vec3 direction = flat(player.position().subtract(foe.position()));
        Vec3 spot = foe.position().add(direction.scale(2.6D + (mine.getBbWidth() + foe.getBbWidth()) / 2.0D));
        if (player.level().noCollision(mine, mine.getBoundingBox().move(spot.subtract(mine.position())))) {
            mine.teleportTo(spot.x, spot.y, spot.z);
        }
        mine.setBattling(true);
        foe.setBattling(true);
        face(mine, foe);
        face(foe, mine);
        mineHome = mine.position();
        foeHome = foe.position();
    }

    private static void face(RuhEntity from, RuhEntity to) {
        float yaw = (float) (Mth.atan2(to.getZ() - from.getZ(), to.getX() - from.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        from.setYRot(yaw);
        from.setYHeadRot(yaw);
        from.setYBodyRot(yaw);
    }

    /** choice: 2 move, 3 throw tube, 4 run, 5 switch */
    public static void action(ServerPlayer player, int choice, int argument) {
        Battle battle = ALL.get(player.getUUID());
        if (battle == null) {
            return;
        }
        if (choice == 4) {
            battle.end();
        } else if (choice == 5 && (battle.phase == Phase.WAIT || battle.phase == Phase.SWITCH)) {
            battle.switchTo(argument);
        } else if (battle.phase != Phase.WAIT) {
            return;
        } else if (choice == 2 && argument >= 0 && argument < 4) {
            battle.startMove(Phase.MINE, battle.mine, battle.mine.species().moves[argument]);
        } else if (choice == 3 && argument >= 0 && argument < 3) {
            battle.throwTube(argument);
        }
    }

    private void switchTo(int choice) {
        ListTag list = Party.list(player);
        boolean forced = phase == Phase.SWITCH;
        if (choice < 0 || choice >= list.size() || list.getCompound(choice).getFloat("hp") <= 0.0F
                || (!forced && choice == index)) {
            return;
        }
        saveHealth();
        Party.recall(player);
        RuhEntity next = Party.summon(player, choice);
        if (next == null) {
            end();
            return;
        }
        mine = next;
        index = choice;
        arrange();
        Party.sync(player);
        String entered = mine.species().title + " sahaya çıktı!";
        if (forced) {
            phase = Phase.WAIT;
            message = entered;
            detail = "Ne yapacaksın?";
            send();
        } else {
            startMove(Phase.THEIRS, foe, pickFoeMove());
            detail = entered;
            send();
        }
    }

    private void startMove(Phase next, RuhEntity user, Move chosen) {
        phase = next;
        timer = 0;
        move = chosen;
        message = user.species().title + ", " + chosen.name() + " kullandı!";
        detail = "";
        sound(user, soundOf(chosen.element()), 1.0F);
        send();
    }

    private void throwTube(int tier) {
        Item item = RuhdasMod.TUBES.get(tier).get();
        if (trainer != null) {
            detail = "Eğitmenin ruhu yakalanamaz!";
        } else if (Party.list(player).size() >= Party.MAX) {
            detail = "Ekibin dolu!";
        } else if (!player.getAbilities().instabuild && !TupItem.take(player, item, 1)) {
            detail = "Bu tüpten kalmadı!";
        } else {
            phase = Phase.CAPSULE;
            timer = 0;
            tube = tier;
            message = "Ruh tüpü fırlatıldı!";
            detail = "";
            ServerLevel level = player.serverLevel();
            KapsulEntity capsule = new KapsulEntity(level, player);
            capsule.setItem(new ItemStack(item));
            Vec3 aim = foe.position().add(0.0D, 0.5D, 0.0D).subtract(capsule.position());
            capsule.shoot(aim.x, aim.y + aim.horizontalDistance() * 0.08D, aim.z, 0.9F, 0.0F);
            level.addFreshEntity(capsule);
        }
        send();
    }

    /** A tube thrown by hand at a wild spirit, outside of a battle. */
    public static void throwAt(ServerPlayer player, RuhEntity wild, int tier) {
        ServerLevel level = player.serverLevel();
        if (RANDOM.nextDouble() < TupItem.chance(tier, wild)) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, wild.getX(), wild.getY() + 0.5D, wild.getZ(), 30, 0.3D, 0.4D, 0.3D, 0.2D);
            level.playSound(null, wild.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.2F);
            Party.add(player, wild.species(), wild.ruhLevel(), wild.getHealth());
            player.displayClientMessage(Component.literal(wild.species().title + " artık senin ruh arkadaşın!"), true);
            wild.discard();
        } else {
            level.sendParticles(ParticleTypes.POOF, wild.getX(), wild.getY() + 0.5D, wild.getZ(), 15, 0.3D, 0.3D, 0.3D, 0.02D);
            player.displayClientMessage(Component.literal("Tüpten kaçtı! Önce savaşıp canını azalt."), true);
        }
    }

    public static void tickAll() {
        for (Battle battle : new ArrayList<>(ALL.values())) {
            battle.tick();
        }
    }

    private void tick() {
        timer++;
        if (phase == Phase.OVER) {
            if (timer >= 50) {
                end();
            }
            return;
        }
        if (!player.isAlive() || player.hasDisconnected() || foe.isRemoved() || foe.level() != player.level()
                || player.distanceTo(foe) > 40.0F || (phase != Phase.SWITCH && mine.isRemoved())) {
            end();
            return;
        }
        if (phase == Phase.MINE) {
            animate(mine, foe, mineHome, foeHome);
            if (timer >= 24) {
                resolve(mine, foe);
            }
        } else if (phase == Phase.THEIRS) {
            animate(foe, mine, foeHome, mineHome);
            if (timer >= 24) {
                resolve(foe, mine);
            }
        } else if (phase == Phase.CAPSULE) {
            tickCapsule();
        }
    }

    private void tickCapsule() {
        ServerLevel level = player.serverLevel();
        if (timer == 12) {
            foe.setInvisible(true);
            foe.setCustomNameVisible(false);
            sound(foe, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F);
        }
        if (timer > 12 && timer % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, foe.getX(), foe.getY() + 0.4D, foe.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.02D);
        }
        if (timer < 40) {
            return;
        }
        if (RANDOM.nextDouble() < TupItem.chance(tube, foe)) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, foe.getX(), foe.getY() + 0.5D, foe.getZ(), 30, 0.3D, 0.4D, 0.3D, 0.2D);
            sound(mine, SoundEvents.PLAYER_LEVELUP, 1.2F);
            Party.add(player, foe.species(), foe.ruhLevel(), foe.getHealth());
            message = foe.species().title + " artık senin ruh arkadaşın!";
            detail = "Ekibine katıldı.";
            foe.discard();
            finish();
        } else {
            foe.setInvisible(false);
            foe.setCustomNameVisible(true);
            startMove(Phase.THEIRS, foe, pickFoeMove());
            detail = "Tüpten kaçtı!";
            send();
        }
    }

    private Move pickFoeMove() {
        Move[] moves = foe.species().moves;
        Move chosen = moves[RANDOM.nextInt(moves.length)];
        if (chosen.kind() == Move.Kind.HEAL && foe.getHealth() > foe.getMaxHealth() * 0.6F) {
            chosen = moves[0];
        }
        return chosen;
    }

    private void resolve(RuhEntity user, RuhEntity target) {
        mine.teleportTo(mineHome.x, mineHome.y, mineHome.z);
        foe.teleportTo(foeHome.x, foeHome.y, foeHome.z);
        ServerLevel level = player.serverLevel();
        String result;
        if (move.kind() == Move.Kind.HEAL) {
            user.heal(user.getMaxHealth() * 0.35F);
            result = user.species().title + " can tazeledi!";
        } else if (RANDOM.nextInt(100) >= move.accuracy()) {
            result = "Iskaladı!";
        } else {
            Species attacker = user.species();
            Species defender = target.species();
            double attack = attacker.attack + user.ruhLevel();
            double defense = defender.defense + target.ruhLevel();
            double damage = (2.0D * user.ruhLevel() / 5.0D + 2.0D) * move.power() * attack / defense / 18.0D + 2.0D;
            if (move.element() == attacker.primary || move.element() == attacker.secondary) {
                damage *= 1.25D;
            }
            double effect = move.element().against(defender.primary) * move.element().against(defender.secondary);
            damage *= effect * (0.85D + RANDOM.nextDouble() * 0.15D);
            int dealt = (int) Math.max(1.0D, Math.round(damage));
            target.setHealth(Math.max(0.0F, target.getHealth() - dealt));
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + 0.6D, target.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.1D);
            result = dealt + " hasar" + (effect > 1.0D ? " · Süper etkili!" : effect < 1.0D ? " · Pek etkili değil..." : "");
            if (move.kind() == Move.Kind.DRAIN) {
                user.heal(dealt * 0.5F);
                result += " · Can emdi!";
            }
        }
        saveHealth();
        detail = result;
        if (foe.getHealth() <= 0.0F) {
            foeDown();
        } else if (mine.getHealth() <= 0.0F) {
            mineDown();
        } else if (phase == Phase.MINE) {
            startMove(Phase.THEIRS, foe, pickFoeMove());
            detail = result;
            send();
        } else {
            phase = Phase.WAIT;
            Party.sync(player);
            send();
        }
    }

    private void foeDown() {
        message = foe.species().title + " bayıldı!";
        int gained = foe.ruhLevel() * 8 + 10;
        detail = Party.gainXp(player, index, trainer == null ? gained : gained * 3 / 2);
        if (trainer != null && foeNumber + 1 < trainer.team().size()) {
            foe.discard();
            RuhEntity next = spawnFoe(player, trainer, ++foeNumber);
            if (next != null) {
                foe = next;
                arrange();
                phase = Phase.WAIT;
                message = trainer.getName().getString() + ": " + foe.species().title + ", sıra sende!";
                Party.sync(player);
                send();
                return;
            }
        }
        if (trainer != null) {
            won = true;
            int emeralds = 2 + trainer.team().size();
            Party.give(player, Items.EMERALD, emeralds);
            Party.give(player, RuhdasMod.TUBES.get(1).get(), 2);
            message = "Eğitmeni yendin!";
            detail += " · " + emeralds + " zümrüt, 2 Sağlam Tüp";
        }
        finish();
    }

    private void mineDown() {
        message = mine.species().title + " bayıldı!";
        if (Party.firstHealthy(player) >= 0) {
            phase = Phase.SWITCH;
            detail = "Savaşa devam edecek ruh arkadaşını seç.";
            Party.sync(player);
            send();
        } else {
            detail = "Savaşacak ruh arkadaşın kalmadı.";
            finish();
        }
    }

    private void saveHealth() {
        if (index >= 0 && index < Party.list(player).size()) {
            Party.list(player).getCompound(index).putFloat("hp", mine.getHealth());
        }
    }

    private void finish() {
        phase = Phase.OVER;
        timer = 0;
        Party.sync(player);
        send();
    }

    private void end() {
        ALL.remove(player.getUUID());
        if (!mine.isRemoved() && mine.getHealth() > 0.0F) {
            mine.setBattling(false);
        }
        if (trainer != null) {
            foe.discard();
            trainer.setNoAi(false);
            if (won) {
                trainer.rest();
            }
        } else if (!foe.isRemoved() && foe.getHealth() > 0.0F) {
            foe.setBattling(false);
            foe.setInvisible(false);
            foe.setCustomNameVisible(true);
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("t", "end");
        Net.toClient(player, tag);
        Party.sync(player);
    }

    public static void stop(ServerPlayer player) {
        Battle battle = ALL.get(player.getUUID());
        if (battle != null) {
            battle.end();
        }
    }

    public static void clear() {
        ALL.clear();
    }

    private void send() {
        CompoundTag tag = new CompoundTag();
        tag.putString("t", "battle");
        side(tag, "m", mine);
        side(tag, "w", foe);
        if (index >= 0 && index < Party.list(player).size()) {
            CompoundTag member = Party.list(player).getCompound(index);
            tag.putInt("xp", member.getInt("xp"));
            tag.putInt("need", Party.xpNeeded(member.getInt("lv")));
        }
        tag.putInt("index", index);
        tag.putString("msg", message);
        tag.putString("detail", detail);
        tag.putBoolean("wait", phase == Phase.WAIT);
        tag.putBoolean("forced", phase == Phase.SWITCH);
        tag.putBoolean("trainer", trainer != null);
        int[] count = new int[3];
        int[] chance = new int[3];
        for (int i = 0; i < 3; i++) {
            count[i] = TupItem.count(player, RuhdasMod.TUBES.get(i).get());
            chance[i] = (int) Math.round(TupItem.chance(i, foe) * 100.0D);
        }
        tag.putIntArray("count", count);
        tag.putIntArray("chance", chance);
        Net.toClient(player, tag);
    }

    private static void side(CompoundTag tag, String key, RuhEntity spirit) {
        CompoundTag side = new CompoundTag();
        side.putString("s", spirit.species().id);
        side.putInt("lv", spirit.ruhLevel());
        side.putFloat("hp", spirit.getHealth());
        side.putFloat("max", spirit.getMaxHealth());
        tag.put(key, side);
    }

    // ---------------------------------------------------------------- effects

    private void sound(RuhEntity at, SoundEvent event, float pitch) {
        player.serverLevel().playSound(null, at.blockPosition(), event, SoundSource.NEUTRAL, 0.8F, pitch);
    }

    private static SoundEvent soundOf(Element element) {
        switch (element) {
            case ATES: return SoundEvents.BLAZE_SHOOT;
            case SU: return SoundEvents.GENERIC_SPLASH;
            case BUZ: return SoundEvents.GLASS_BREAK;
            case ELEKTRIK: return SoundEvents.LIGHTNING_BOLT_IMPACT;
            case TOPRAK: return SoundEvents.GENERIC_EXPLODE;
            case DOGA: return SoundEvents.GRASS_BREAK;
            case HAVA: return SoundEvents.PHANTOM_FLAP;
            case GOLGE: return SoundEvents.ILLUSIONER_CAST_SPELL;
            case ISIK: return SoundEvents.AMETHYST_BLOCK_CHIME;
            default: return SoundEvents.PLAYER_ATTACK_SWEEP;
        }
    }

    private static ParticleOptions particleOf(Element element) {
        switch (element) {
            case ATES: return ParticleTypes.FLAME;
            case SU: return ParticleTypes.SPLASH;
            case BUZ: return ParticleTypes.SNOWFLAKE;
            case ELEKTRIK: return ParticleTypes.ELECTRIC_SPARK;
            case TOPRAK: return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
            case DOGA: return ParticleTypes.HAPPY_VILLAGER;
            case HAVA: return ParticleTypes.CLOUD;
            case GOLGE: return ParticleTypes.WITCH;
            case ISIK: return ParticleTypes.END_ROD;
            default: return ParticleTypes.CRIT;
        }
    }

    private void puff(ParticleOptions particle, Vec3 at, int count, double spread) {
        player.serverLevel().sendParticles(particle, at.x, at.y, at.z, count, spread, spread, spread, 0.01D);
    }

    private void animate(RuhEntity user, RuhEntity target, Vec3 userHome, Vec3 targetHome) {
        int t = timer;
        Vec3 from = userHome.add(0.0D, user.getBbHeight() * 0.7D, 0.0D);
        Vec3 to = targetHome.add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        ParticleOptions particle = particleOf(move.element());
        int c = move.element().color;
        ParticleOptions dust = new DustParticleOptions(
                new Vector3f((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F), 1.3F);
        switch (move.kind()) {
            case MELEE: {
                double reach = Math.max(0.0D, Math.sin(Math.PI * Math.min(t, 20) / 20.0D)) * 0.75D;
                Vec3 p = userHome.lerp(targetHome, reach);
                user.teleportTo(p.x, p.y, p.z);
                if (t == 10) {
                    puff(ParticleTypes.CRIT, to, 25, 0.3D);
                    puff(dust, to, 20, 0.35D);
                }
                break;
            }
            case PROJECTILE: {
                if (t <= 16) {
                    Vec3 p = from.lerp(to, t / 16.0D).add(0.0D, Math.sin(Math.PI * t / 16.0D) * 0.7D, 0.0D);
                    puff(particle, p, 8, 0.1D);
                    puff(dust, p, 8, 0.12D);
                }
                if (t == 16) {
                    puff(particle, to, 40, 0.4D);
                }
                break;
            }
            case BREATH: {
                if (t <= 18) {
                    for (int i = 0; i < 12; i++) {
                        double f = RANDOM.nextDouble() * Math.min(1.0D, t / 8.0D);
                        puff(i % 2 == 0 ? particle : dust, from.lerp(to, f), 1, 0.05D + 0.25D * f);
                    }
                }
                break;
            }
            case BOLT: {
                if (t % 5 == 0 && t <= 20) {
                    for (double y = 4.0D; y >= 0.0D; y -= 0.25D) {
                        Vec3 p = to.add((RANDOM.nextDouble() - 0.5D) * 0.4D, y, (RANDOM.nextDouble() - 0.5D) * 0.4D);
                        puff(particle, p, 1, 0.02D);
                        puff(dust, p, 1, 0.02D);
                    }
                }
                break;
            }
            case BURST: {
                if (t <= 18 && t % 2 == 0) {
                    double radius = 0.3D + t * 0.07D;
                    for (int i = 0; i < 18; i++) {
                        double angle = i * Math.PI / 9.0D + t * 0.2D;
                        Vec3 p = targetHome.add(Math.cos(angle) * radius, 0.15D + t * 0.05D, Math.sin(angle) * radius);
                        puff(i % 2 == 0 ? particle : dust, p, 1, 0.03D);
                    }
                }
                break;
            }
            case DRAIN: {
                if (t <= 10) {
                    puff(dust, from.lerp(to, t / 10.0D), 8, 0.12D);
                } else {
                    puff(particle, to.lerp(from, Math.min(1.0D, (t - 10) / 12.0D)), 6, 0.15D);
                    puff(dust, to.lerp(from, Math.min(1.0D, (t - 10) / 12.0D)), 6, 0.15D);
                }
                break;
            }
            default: {
                if (t % 2 == 0) {
                    double angle = t * 0.6D;
                    Vec3 p = userHome.add(Math.cos(angle) * 0.6D, t * 0.06D, Math.sin(angle) * 0.6D);
                    puff(dust, p, 3, 0.05D);
                    puff(ParticleTypes.HAPPY_VILLAGER, p, 2, 0.1D);
                }
            }
        }
    }
}
