package com.grahambartley.heistcraft.client.pocket;

import com.grahambartley.heistcraft.client.body.HeldUse;
import com.grahambartley.heistcraft.client.hold.HoldFill;
import com.grahambartley.heistcraft.network.PocketHoldPayload;
import com.grahambartley.heistcraft.network.PocketProgressPayload;
import com.grahambartley.heistcraft.vault.pocket.PocketReach;
import com.grahambartley.shared.hud.client.api.FillRing;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;

public final class PocketHold {

  private static final PocketPress PRESS = new PocketPress();
  private static final HoldFill FILL = new HoldFill();

  private PocketHold() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(PocketHold::tick);
    HudRenderCallback.EVENT.register(PocketHold::render);
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          PRESS.release();
          FILL.clear();
        });
  }

  public static void receive(final PocketProgressPayload payload) {
    if (!PRESS.holds(payload.press())) {
      return;
    }
    if (payload.over()) {
      PRESS.over();
      FILL.clear();
    } else {
      FILL.start(payload.needed());
    }
  }

  public static boolean takesUse(final MinecraftClient client) {
    if (client.player == null || HeldUse.holdsGun(client.player)) {
      return false;
    }
    reachFor(client, client.player);
    return PRESS.takesUse();
  }

  private static void tick(final MinecraftClient client) {
    if (client.player == null || client.isPaused()) {
      return;
    }
    if (HeldUse.now(client, client.player)) {
      reachFor(client, client.player);
    } else if (PRESS.release()) {
      send();
      FILL.clear();
    }
    FILL.tick();
  }

  private static void reachFor(final MinecraftClient client, final PlayerEntity player) {
    final boolean inReach =
        client.targetedEntity != null
            && !player.isUsingItem()
            && PocketReach.mayStart(player, client.targetedEntity);
    if (PRESS.begin(inReach ? client.targetedEntity.getId() : PocketHoldPayload.NOBODY)) {
      send();
    }
  }

  private static void send() {
    ClientPlayNetworking.send(new PocketHoldPayload(PRESS.number(), PRESS.target()));
  }

  private static void render(final DrawContext context, final RenderTickCounter counter) {
    if (FILL.showing() && !MinecraftClient.getInstance().options.hudHidden) {
      FillRing.CROSSHAIR.drawRoundCrosshair(context, FILL.progress(counter.getTickDelta(false)));
    }
  }
}
