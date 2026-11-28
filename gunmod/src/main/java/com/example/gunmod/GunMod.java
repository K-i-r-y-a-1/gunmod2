package com.example.gunmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

@Mod(GunMod.MODID)
public class GunMod {
    public static final String MODID = "gunmod";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> BULLET = ITEMS.register("bullet",
            () -> new Item(props("bullet").stacksTo(64)));

    //                                          урон  кд  разброс дальность авто   тон звука
    public static final RegistryObject<Item> AK47 = gun("ak47",
            new GunStats(7f, 2, 0.030f, 64, true, 0.8f));
    public static final RegistryObject<Item> M4A1 = gun("m4a1",
            new GunStats(6f, 2, 0.015f, 72, true, 1.0f));
    public static final RegistryObject<Item> AWP = gun("awp",
            new GunStats(20f, 30, 0.000f, 200, false, 0.4f));
    public static final RegistryObject<Item> SCAR20 = gun("scar20",
            new GunStats(12f, 6, 0.002f, 128, false, 0.6f));
    public static final RegistryObject<Item> DESERT_EAGLE = gun("desert_eagle",
            new GunStats(14f, 12, 0.010f, 80, false, 0.5f));
    public static final RegistryObject<Item> USP_S = gun("usp_s",
            new GunStats(6f, 5, 0.005f, 64, false, 1.3f));

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(MODID, name)));
    }

    private static RegistryObject<Item> gun(String name, GunStats stats) {
        Supplier<Item> s = () -> new GunItem(props(name).stacksTo(1), stats);
        return ITEMS.register(name, s);
    }

    public GunMod(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(GunMod::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(AK47.get());
            event.accept(M4A1.get());
            event.accept(AWP.get());
            event.accept(SCAR20.get());
            event.accept(DESERT_EAGLE.get());
            event.accept(USP_S.get());
            event.accept(BULLET.get());
        }
    }
}
