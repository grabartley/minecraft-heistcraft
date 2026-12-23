package com.grahambartley.heistcraft.client.render.stealth;

import com.grahambartley.heistcraft.client.render.thrown.ThrownPropRenderer;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class StealthRenderers {

  private StealthRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(StealthWeapons.throwingKnifeEntity(), ThrownPropRenderer::new);
  }
}
