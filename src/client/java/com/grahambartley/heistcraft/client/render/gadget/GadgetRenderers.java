package com.grahambartley.heistcraft.client.render.gadget;

import com.grahambartley.heistcraft.gadget.Gadgets;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public final class GadgetRenderers {

  private static final float DART = 0.5f;

  private GadgetRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(
        Gadgets.jammerDart(), context -> new PointedPropRenderer<>(context, DART));
    EntityRendererRegistry.register(Gadgets.flare(), FlareRenderer::new);
    EntityRendererRegistry.register(Gadgets.net(), NetRenderer::new);
    EntityRendererRegistry.register(Gadgets.harpoon(), HarpoonRenderer::new);
    EntityRendererRegistry.register(Gadgets.ziplineRide(), EmptyEntityRenderer::new);
  }
}
