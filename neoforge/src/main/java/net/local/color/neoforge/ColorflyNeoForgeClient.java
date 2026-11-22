package net.local.color.neoforge;

import net.local.color.Colorfly;
import net.local.color.ModEntities;
import net.local.color.client.ColorflyRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = Colorfly.MOD_ID, dist = Dist.CLIENT)
public class ColorflyNeoForgeClient {
    public ColorflyNeoForgeClient(IEventBus bus) {
        bus.addListener(ColorflyNeoForgeClient::renderers);
    }

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GREENFLY, ctx -> new ColorflyRenderer<>(ctx, "greenfly"));
        event.registerEntityRenderer(ModEntities.BLUEFLY, ctx -> new ColorflyRenderer<>(ctx, "bluefly"));
    }
}
