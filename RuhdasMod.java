package com.ruhdas;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(RuhdasMod.ID)
public class RuhdasMod {
    public static final String ID = "ruhdas";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final List<RegistryObject<EntityType<RuhEntity>>> TYPES = new ArrayList<>();
    public static final List<RegistryObject<Item>> EGGS = new ArrayList<>();
    public static final List<RegistryObject<Item>> TUBES = new ArrayList<>();

    static {
        for (Species s : Species.values()) {
            RegistryObject<EntityType<RuhEntity>> type = ENTITIES.register(s.id,
                    () -> EntityType.Builder.<RuhEntity>of(RuhEntity::new, MobCategory.CREATURE)
                            .sized(s.width, s.height).fireImmune().clientTrackingRange(10).build(s.id));
            TYPES.add(type);
            EGGS.add(ITEMS.register(s.id + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(type, s.egg1, s.egg2, new Item.Properties())));
        }
        String[] tubes = {"tup_basit", "tup_saglam", "tup_usta"};
        for (int i = 0; i < tubes.length; i++) {
            int tier = i;
            TUBES.add(ITEMS.register(tubes[i], () -> new TupItem(tier, new Item.Properties().stacksTo(16))));
        }
    }

    public static final RegistryObject<EntityType<KapsulEntity>> KAPSUL = ENTITIES.register("kapsul",
            () -> EntityType.Builder.<KapsulEntity>of(KapsulEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2).build("kapsul"));

    public static final RegistryObject<EntityType<TrainerEntity>> TRAINER = ENTITIES.register("egitmen",
            () -> EntityType.Builder.<TrainerEntity>of(TrainerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build("egitmen"));

    public static final RegistryObject<Item> TRAINER_EGG = ITEMS.register("egitmen_spawn_egg",
            () -> new ForgeSpawnEggItem(TRAINER, 0xCE3438, 0x344E8C, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("ruhdas", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ruhdas"))
            .icon(() -> new ItemStack(TUBES.get(2).get()))
            .displayItems((params, output) -> {
                TUBES.forEach(tube -> output.accept(tube.get()));
                output.accept(TRAINER_EGG.get());
                EGGS.forEach(egg -> output.accept(egg.get()));
            })
            .build());

    public RuhdasMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        Net.register();
    }

    private void attributes(EntityAttributeCreationEvent event) {
        for (RegistryObject<EntityType<RuhEntity>> type : TYPES) {
            event.put(type.get(), RuhEntity.attributes().build());
        }
        event.put(TRAINER.get(), TrainerEntity.attributes().build());
    }
}
