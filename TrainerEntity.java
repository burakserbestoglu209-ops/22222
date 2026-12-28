package com.ruhdas;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A wandering spirit trainer who battles and trades. */
public class TrainerEntity extends PathfinderMob {
    private static final String[] NAMES = {"Deniz", "Ela", "Kaan", "Mira", "Aras", "Asya", "Rüzgâr", "Defne"};
    private final ListTag team = new ListTag();
    private String offer = "";
    private long readyAt;

    public TrainerEntity(EntityType<? extends TrainerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.5D));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    public boolean isReady() {
        return level().getGameTime() >= readyAt;
    }

    /** Called after losing: five minutes of rest and a new team next time. */
    public void rest() {
        readyAt = level().getGameTime() + 6000L;
        team.clear();
    }

    public ListTag team() {
        return team;
    }

    public Species offer() {
        return Species.byId(offer);
    }

    public void newOffer() {
        offer = randomSpecies(12).id;
    }

    public void prepare(int playerLevel) {
        if (offer.isEmpty()) {
            newOffer();
            setCustomName(Component.literal("Eğitmen " + NAMES[random.nextInt(NAMES.length)]));
            setCustomNameVisible(true);
            setPersistenceRequired();
        }
        if (team.isEmpty()) {
            int size = 2 + random.nextInt(2);
            for (int i = 0; i < size; i++) {
                int level = Math.max(3, playerLevel - 3 + random.nextInt(4));
                CompoundTag member = new CompoundTag();
                member.putString("s", randomSpecies(level).id);
                member.putInt("lv", level);
                team.add(member);
            }
        }
    }

    private Species randomSpecies(int level) {
        Species[] all = Species.values();
        while (true) {
            Species s = all[random.nextInt(all.length)];
            if (!(s.stage == 3 && level < 36) && !(s.stage == 2 && level < 16)) {
                return s;
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer) {
            Npc.open(serverPlayer, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("team", team.copy());
        tag.putString("offer", offer);
        tag.putLong("ready", readyAt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        team.clear();
        ListTag saved = tag.getList("team", Tag.TAG_COMPOUND);
        for (int i = 0; i < saved.size(); i++) {
            team.add(saved.getCompound(i).copy());
        }
        offer = tag.getString("offer");
        readyAt = tag.getLong("ready");
        setNoAi(false);
    }
}
