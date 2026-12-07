package net.local.color;

import net.local.color.entity.BlueflyEntity;
import net.local.color.entity.GreenflyEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<GreenflyEntity> GREENFLY = register("greenfly",
            EntityType.Builder.<GreenflyEntity>of(GreenflyEntity::new, MobCategory.AMBIENT)
                    .sized(0.0475F, 0.0375F).eyeHeight(0.0375F * 0.5F).fireImmune().canSpawnFarFromPlayer());
    public static final EntityType<BlueflyEntity> BLUEFLY = register("bluefly",
            EntityType.Builder.<BlueflyEntity>of(BlueflyEntity::new, MobCategory.AMBIENT)
                    .sized(0.0625F, 0.0625F).eyeHeight(0.0625F * 0.5F).fireImmune().canSpawnFarFromPlayer());

    private ModEntities() {}

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, Colorfly.id(name), builder.build(name));
    }

    public static void initialize() {}
}
