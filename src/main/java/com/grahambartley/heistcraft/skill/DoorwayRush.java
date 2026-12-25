package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.heistcraft.vault.VaultEvents;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class DoorwayRush {

  private static final Identifier RUSHING = Identifier.of(HeistCraft.MOD_ID, "doorway_rush");
  private static final AttachmentType<Long> UNTIL = AttachmentRegistry.create(RUSHING);

  private DoorwayRush() {}

  static void register() {
    LockUseEvents.FORCED.register((world, pos, intruder) -> start(intruder));
    VaultEvents.WALL_BLOWN_OPEN.register((world, pos, intruder) -> start(intruder));
    ServerTickEvents.END_SERVER_TICK.register(
        server -> server.getPlayerManager().getPlayerList().forEach(DoorwayRush::show));
  }

  public static boolean isOn(final PlayerEntity player) {
    return SpeedModifiers.has(player, RUSHING);
  }

  private static void start(final PlayerEntity intruder) {
    final int ticks = LoudPassives.doorwayTicks(intruder);
    if (ticks > 0 && intruder instanceof ServerPlayerEntity player) {
      player.setAttached(UNTIL, player.getWorld().getTime() + ticks);
      show(player);
    }
  }

  private static void show(final ServerPlayerEntity player) {
    final boolean rushing = hasTimeLeft(player) && SkillGround.onAJob(player);
    if (rushing) {
      SpeedModifiers.mark(player, RUSHING);
    } else if (isOn(player)) {
      SpeedModifiers.clear(player, RUSHING);
    }
  }

  private static boolean hasTimeLeft(final ServerPlayerEntity player) {
    final Long until = player.getAttached(UNTIL);
    if (until != null && until <= player.getWorld().getTime()) {
      player.removeAttached(UNTIL);
      return false;
    }
    return until != null;
  }
}
