package com.example.bulwarkmech;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BulwarkMod.MODID)
public class BulwarkMod {
    public static final String MODID = "bulwarkmech";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<BulwarkEntity>> BULWARK = ENTITIES.register("bulwark",
            () -> EntityType.Builder.of(BulwarkEntity::new, MobCategory.MISC)
                    .sized(2.4F, 4.5F)
                    .clientTrackingRange(10)
                    .build(MODID + ":bulwark"));

    public static final RegistryObject<Item> BEACON = ITEMS.register("bulwark_beacon",
            () -> new BeaconItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ROTARY = ITEMS.register("rotary_gun",
            () -> new WeaponItem(BulwarkEntity.ROTARY));
    public static final RegistryObject<Item> CANNON = ITEMS.register("siege_cannon",
            () -> new WeaponItem(BulwarkEntity.CANNON));

    public BulwarkMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Network.register();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::creativeTab);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(BULWARK.get(), BulwarkEntity.createAttributes().build());
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BEACON);
            event.accept(ROTARY);
            event.accept(CANNON);
        }
    }
}
