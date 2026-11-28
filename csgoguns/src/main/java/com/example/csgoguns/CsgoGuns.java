package com.example.csgoguns;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(CsgoGuns.MODID)
public class CsgoGuns {
    public static final String MODID = "csgoguns";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    private static Item.Properties props(String name, int stack) {
        return new Item.Properties().stacksTo(stack)
                .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, name)));
    }

    // name, damage, cooldown(ticks), spread, range, automatic, pitch
    private static RegistryObject<Item> gun(String n, float dmg, int cd, float spread, double range, boolean auto, float pitch) {
        return ITEMS.register(n, () -> new GunItem(props(n, 1), dmg, cd, spread, range, auto, pitch));
    }

    public static final RegistryObject<Item> BULLET = ITEMS.register("bullet", () -> new Item(props("bullet", 64)));

    public static final RegistryObject<Item> AWP          = gun("awp",          40f, 40, 0.0f,  200, false, 0.5f);
    public static final RegistryObject<Item> SCAR20       = gun("scar20",       10f, 8,  0.02f, 120, true,  0.9f);
    public static final RegistryObject<Item> AK47         = gun("ak47",         7f,  3,  0.05f, 80,  true,  1.0f);
    public static final RegistryObject<Item> M4A1         = gun("m4a1",         6f,  2,  0.03f, 90,  true,  1.2f);
    public static final RegistryObject<Item> DESERT_EAGLE = gun("desert_eagle", 14f, 14, 0.02f, 70,  false, 0.7f);
    public static final RegistryObject<Item> USP_S        = gun("usp_s",        5f,  5,  0.015f,60,  false, 1.5f);

    public CsgoGuns(FMLJavaModLoadingContext ctx) {
        ITEMS.register(ctx.getModBusGroup());
    }
}
