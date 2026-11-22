package net.local.color.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.local.color.ModEntities;
import net.local.color.client.ColorflyRenderer;

public class ColorflyFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.GREENFLY, ctx -> new ColorflyRenderer<>(ctx, "greenfly"));
        EntityRendererRegistry.register(ModEntities.BLUEFLY, ctx -> new ColorflyRenderer<>(ctx, "bluefly"));
    }
}
