package com.ruhdas;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** The capture tube: tier 0 is weak, 1 medium, 2 strong. */
public class TupItem extends Item {
    private static final double[] POWER = {0.6D, 1.0D, 1.6D};
    private static final String[] INFO = {"Yakalama gücü: zayıf", "Yakalama gücü: orta", "Yakalama gücü: güçlü"};
    public final int tier;

    public TupItem(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public static double chance(int tier, RuhEntity target) {
        double missing = 1.0D - target.getHealth() / target.getMaxHealth();
        int stage = target.species().stage;
        double rarity = stage == 3 ? 0.4D : stage == 2 ? 0.7D : 1.0D;
        return Math.max(0.03D, Math.min(0.95D, (0.18D + 0.55D * missing) * POWER[tier] * rarity));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 0.8F);
        if (!level.isClientSide) {
            KapsulEntity tube = new KapsulEntity(level, player);
            tube.setItem(new ItemStack(this));
            tube.capture();
            tube.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.2F, 0.5F);
            level.addFreshEntity(tube);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(INFO[tier]).withStyle(ChatFormatting.GOLD));
    }

    public static int count(Player player, Item item) {
        Inventory inventory = player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean take(Player player, Item item, int amount) {
        if (count(player, item) < amount) {
            return false;
        }
        Inventory inventory = player.getInventory();
        int left = amount;
        for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
                int part = Math.min(left, stack.getCount());
                stack.shrink(part);
                left -= part;
            }
        }
        return true;
    }
}
