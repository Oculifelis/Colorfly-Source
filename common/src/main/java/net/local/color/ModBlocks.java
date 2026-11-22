package net.local.color;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    public static final Block GREENFLY_LANTERN = register("greenfly_lantern");
    public static final Block BLUEFLY_LANTERN = register("bluefly_lantern");

    private ModBlocks() {}

    private static Block register(String name) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Colorfly.id(name));
        // Same shapes, hanging and waterlogged states as the original lantern block; strength 4, needs a tool, light 12.
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .setId(key)
                .mapColor(MapColor.METAL)
                .strength(4.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.LANTERN)
                .lightLevel(state -> 12)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY);
        return Registry.register(BuiltInRegistries.BLOCK, key, new LanternBlock(props));
    }

    public static void initialize() {}
}
