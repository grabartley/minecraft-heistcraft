package com.grahambartley.heistcraft.client.render.explosive;

import com.grahambartley.heistcraft.client.render.thrown.ThrownPropRenderer;
import com.grahambartley.heistcraft.explosive.Explosives;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class ExplosiveRenderers {

  private ExplosiveRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(Explosives.grenadeEntity(), ThrownPropRenderer::new);
    EntityRendererRegistry.register(Explosives.stickyBombEntity(), ThrownPropRenderer::new);
  }
}
