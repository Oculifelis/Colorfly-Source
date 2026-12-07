package net.local.color;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public final class ModCreativeTab {
    public static final CreativeModeTab COLORFLY = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Colorfly.id("colorfly"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.color.colorfly"))
                    .icon(() -> new ItemStack(ModItems.GREENFLY_BOTTLE))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.GREENFLY_BOTTLE);
                        out.accept(ModItems.BLUEFLY_BOTTLE);
                        out.accept(ModItems.GREENFLY_LANTERN);
                        out.accept(ModItems.BLUEFLY_LANTERN);
                        out.accept(ModItems.GREENFLY_SPAWN_EGG);
                        out.accept(ModItems.BLUEFLY_SPAWN_EGG);
                    }).build());

    /** The original also listed its items in vanilla tabs, each pair right after one vanilla item. */
    public static final ItemLike INGREDIENTS_AFTER = Items.GLASS_BOTTLE;
    public static final ItemLike FUNCTIONAL_AFTER = Items.SOUL_LANTERN;
    public static final ItemLike SPAWN_EGGS_AFTER = Items.FROG_SPAWN_EGG;

    /** Vanilla tab keys (the vanilla constants are private). */
    public static final ResourceKey<CreativeModeTab> INGREDIENTS = vanilla("ingredients");
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = vanilla("functional_blocks");
    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS = vanilla("spawn_eggs");

    private ModCreativeTab() {}

    private static ResourceKey<CreativeModeTab> vanilla(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace(name));
    }

    public static ItemLike[] ingredients() { return new ItemLike[]{ModItems.GREENFLY_BOTTLE, ModItems.BLUEFLY_BOTTLE}; }
    public static ItemLike[] functional() { return new ItemLike[]{ModItems.GREENFLY_LANTERN, ModItems.BLUEFLY_LANTERN}; }
    public static ItemLike[] spawnEggs() { return new ItemLike[]{ModItems.GREENFLY_SPAWN_EGG, ModItems.BLUEFLY_SPAWN_EGG}; }

    public static void initialize() {}
}
