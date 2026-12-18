package com.grahambartley.heistcraft.client.render.explosive;

import com.grahambartley.heistcraft.explosive.Explosives;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public final class ExplosiveRenderers {

  private ExplosiveRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(Explosives.grenadeEntity(), FlyingItemEntityRenderer::new);
    EntityRendererRegistry.register(Explosives.stickyBombEntity(), FlyingItemEntityRenderer::new);
  }
}
