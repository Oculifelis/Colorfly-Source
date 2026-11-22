package net.local.color;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public final class ModPotions {
    public static final Holder<Potion> GLOWING_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Colorfly.id("glowing_potion"),
            new Potion("glowing_potion", new MobEffectInstance(MobEffects.GLOWING, 1200, 2, false, false, true)));

    private ModPotions() {}

    /** Awkward potion plus either bottle brews the glowing potion. Called from each loader's brewing hook. */
    public static void addMixes(PotionBrewing.Builder builder) {
        builder.addMix(Potions.AWKWARD, ModItems.GREENFLY_BOTTLE, GLOWING_POTION);
        builder.addMix(Potions.AWKWARD, ModItems.BLUEFLY_BOTTLE, GLOWING_POTION);
    }

    public static void initialize() {}
}
