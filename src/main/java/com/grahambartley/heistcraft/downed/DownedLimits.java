package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.thrown.RecoverablePropEntity;
import com.grahambartley.shared.gore.api.GoreEvents;
import com.grahambartley.shared.guns.api.GunEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;

public final class DownedLimits {

  public static final Identifier BEFORE_ALL = Identifier.of(HeistCraft.MOD_ID, "downed");

  private DownedLimits() {}

  static void register() {
    GoreEvents.CRAWLS.register(Downed::isDown);
    GunEvents.MAY_HANDLE.register((holder, gun, handling) -> !Downed.isDown(holder));
    first(AttackBlockCallback.EVENT, (player, world, hand, pos, side) -> refused(player));
    first(AttackEntityCallback.EVENT, (player, world, hand, entity, hit) -> refused(player));
    first(UseBlockCallback.EVENT, (player, world, hand, hit) -> refused(player));
    first(UseEntityCallback.EVENT, (player, world, hand, entity, hit) -> refused(player));
    first(
        UseItemCallback.EVENT,
        (player, world, hand) ->
            new TypedActionResult<>(refused(player), player.getStackInHand(hand)));
  }

  public static <T> void first(final Event<T> event, final T listener) {
    event.addPhaseOrdering(BEFORE_ALL, Event.DEFAULT_PHASE);
    event.register(BEFORE_ALL, listener);
  }

  public static boolean refuses(
      final PlayerEntity player, final PlayerActionC2SPacket.Action action) {
    return Downed.isDown(player) && !allows(action);
  }

  static boolean allows(final PlayerActionC2SPacket.Action action) {
    return switch (action) {
      case RELEASE_USE_ITEM, ABORT_DESTROY_BLOCK -> true;
      default -> false;
    };
  }

  public static boolean leavesLying(final PlayerEntity player, final Entity touched) {
    return Downed.isDown(player)
        && (touched instanceof ItemEntity
            || touched instanceof ExperienceOrbEntity
            || touched instanceof PersistentProjectileEntity
            || touched instanceof RecoverablePropEntity);
  }

  private static ActionResult refused(final PlayerEntity player) {
    return Downed.isDown(player) ? ActionResult.FAIL : ActionResult.PASS;
  }
}
