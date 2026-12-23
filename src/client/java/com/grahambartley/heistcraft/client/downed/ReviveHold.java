package com.grahambartley.heistcraft.client.downed;

import com.grahambartley.heistcraft.client.body.InteractHeld;
import com.grahambartley.heistcraft.client.body.UsePress;
import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.DownedLimits;
import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.shared.guns.api.GunItem;
import com.grahambartley.shared.guns.api.GunKeyNames;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

public final class ReviveHold {

  private static final HoldReports REPORTS = new HoldReports();
  private static final UsePress USE = new UsePress();

  private ReviveHold() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(ReviveHold::tick);
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> REPORTS.reset());
    DownedLimits.first(
        UseEntityCallback.EVENT,
        (player, world, hand, entity, hit) ->
            world.isClient && canRevive(player, entity) ? ActionResult.SUCCESS : ActionResult.PASS);
  }

  public static Optional<PlayerEntity> aimedAt(final MinecraftClient client) {
    return client.player != null && canRevive(client.player, client.targetedEntity)
        ? Optional.of((PlayerEntity) client.targetedEntity)
        : Optional.empty();
  }

  public static boolean takesUse(final MinecraftClient client) {
    if (client.player == null || holdsGun(client.player)) {
      return false;
    }
    USE.observe(false, client.options.useKey.isPressed());
    if (aimedAt(client).isPresent()) {
      USE.spend();
      return false;
    }
    return USE.spent();
  }

  public static String key(final PlayerEntity player) {
    return holdsGun(player) ? GunKeyNames.INTERACT : GunKeyNames.USE;
  }

  private static boolean canRevive(final PlayerEntity player, final Entity entity) {
    return entity instanceof PlayerEntity target
        && Downed.isDown(target)
        && !Downed.isDown(player)
        && !player.isSpectator()
        && !BodyCarrying.isCarrying(player)
        && CrewClient.isMate(target.getUuid());
  }

  private static void tick(final MinecraftClient client) {
    final ClientPlayerEntity player = client.player;
    if (player == null) {
      return;
    }
    USE.observe(false, client.options.useKey.isPressed());
    final int target =
        held(client, player)
            ? aimedAt(client).map(Entity::getId).orElse(ReviveHoldPayload.NOBODY)
            : ReviveHoldPayload.NOBODY;
    if (REPORTS.due(target) && ClientPlayNetworking.canSend(ReviveHoldPayload.ID)) {
      ClientPlayNetworking.send(new ReviveHoldPayload(target));
    }
  }

  private static boolean held(final MinecraftClient client, final ClientPlayerEntity player) {
    final boolean using =
        client.currentScreen == null && client.options.useKey.isPressed() && !holdsGun(player);
    return using || InteractHeld.now(client);
  }

  private static boolean holdsGun(final PlayerEntity player) {
    return player.getMainHandStack().getItem() instanceof GunItem;
  }
}
