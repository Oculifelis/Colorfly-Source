package net.local.color;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Colorfly {
    public static final String MOD_ID = "color";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private Colorfly() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Touches every registry holder class so its static fields register, in a safe order. */
    public static void initialize() {
        ModBlocks.initialize();
        ModEntities.initialize();
        ModItems.initialize();
        ModPotions.initialize();
        ModCreativeTab.initialize();
    }
}
