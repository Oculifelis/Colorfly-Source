package net.local.color.forge;

import net.local.color.Colorfly;
import net.local.color.ModEntities;
import net.local.color.client.ColorflyRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Colorfly.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ColorflyForgeClient {
    private ColorflyForgeClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GREENFLY, ctx -> new ColorflyRenderer<>(ctx, "greenfly"));
        event.registerEntityRenderer(ModEntities.BLUEFLY, ctx -> new ColorflyRenderer<>(ctx, "bluefly"));
    }
}
