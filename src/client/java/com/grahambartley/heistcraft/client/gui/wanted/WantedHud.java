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

  public static int heightOnRight() {
    final MinecraftClient client = MinecraftClient.getInstance();
    return shows(client) ? BellRow.heightOnRight(level, onRight(client), offHandShown(client)) : 0;
  }

  private static boolean shows(final MinecraftClient client) {
    return level > 0
        && client.player != null
        && !client.player.isSpectator()
        && !client.options.hudHidden;
  }

  private static boolean onRight(final MinecraftClient client) {
    return client.player.getMainArm() == Arm.LEFT;
  }

  private static boolean offHandShown(final MinecraftClient client) {
    return !client.player.getOffHandStack().isEmpty();
  }

  private static void render(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (!shows(client)) {
      return;
    }
    final BellRow row =
        BellRow.of(
            context.getScaledWindowWidth(),
            context.getScaledWindowHeight(),
            level,
            onRight(client),
            offHandShown(client));
    for (int bell = 0; bell < level; bell++) {
      context.drawGuiTexture(BELL, row.leftOf(bell), row.top(), BellRow.SIZE, BellRow.SIZE);
    }
  }
}
