package com.grahambartley.heistcraft.client.glass;

import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.shared.hud.client.api.FillRing;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class GlassCutView {

  private static final GlassCuts CUTS = new GlassCuts();

  private GlassCutView() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(GlassCutView::tick);
    HudRenderCallback.EVENT.register(GlassCutView::renderRing);
    WorldRenderEvents.AFTER_ENTITIES.register(GlassCutView::renderLines);
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> CUTS.clear());
  }

  public static void receive(final GlassCutPayload payload) {
    CUTS.receive(payload);
  }

  private static void tick(final MinecraftClient client) {
    if (client.player != null && !client.isPaused()) {
      CUTS.tick();
    }
  }

  private static void renderRing(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (client.player == null || client.options.hudHidden) {
      return;
    }
    CUTS.by(client.player.getId())
        .ifPresent(
            cut ->
                FillRing.CROSSHAIR.drawRoundCrosshair(
                    context, cut.progress(counter.getTickDelta(false))));
  }

  private static void renderLines(final WorldRenderContext context) {
    if (context.matrixStack() == null || context.consumers() == null) {
      return;
    }
    final float tickDelta = context.tickCounter().getTickDelta(false);
    for (final GlassCuts.Showing cut : CUTS.all()) {
      if (context.world().getEntityById(cut.cut().cutter()) != null) {
        CutLineDrawing.draw(
            context.world(),
            cut.cut(),
            cut.progress(tickDelta),
            context.camera().getPos(),
            context.matrixStack(),
            context.consumers());
      }
    }
  }
}
