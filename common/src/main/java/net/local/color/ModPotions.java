package net.local.color;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {
    public static final Holder<Potion> GLOWING_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Colorfly.id("glowing_potion"),
            new Potion("glowing_potion", new MobEffectInstance(MobEffects.GLOWING, 1200, 2, false, false, true)));

    private ModPotions() {}


    public static void initialize() {}
}
