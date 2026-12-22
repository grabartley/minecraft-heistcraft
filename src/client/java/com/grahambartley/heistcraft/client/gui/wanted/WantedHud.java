package com.grahambartley.heistcraft.client.gui.wanted;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.network.WantedLevelPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

public final class WantedHud {

  private static final Identifier BELL = Identifier.of(HeistCraft.MOD_ID, "hud/wanted_bell");

  private static int level;

  private WantedHud() {}

  public static void register() {
    HudRenderCallback.EVENT.register(WantedHud::render);
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> level = 0);
  }

  public static void receive(final WantedLevelPayload payload) {
    level = payload.level();
  }

  private static void render(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (level == 0
        || client.player == null
        || client.player.isSpectator()
        || client.options.hudHidden) {
      return;
    }
    final BellRow row =
        BellRow.of(
            context.getScaledWindowWidth(),
            context.getScaledWindowHeight(),
            level,
            client.player.getMainArm() == Arm.LEFT,
            !client.player.getOffHandStack().isEmpty());
    for (int bell = 0; bell < level; bell++) {
      context.drawGuiTexture(BELL, row.leftOf(bell), row.top(), BellRow.SIZE, BellRow.SIZE);
    }
  }
}
