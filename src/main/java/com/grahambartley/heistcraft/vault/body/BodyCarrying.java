package com.grahambartley.heistcraft.vault.body;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.network.PutBodyDownPayload;
import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipPlay;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.guns.api.GunItem;
import com.grahambartley.shared.guns.api.GunKeyNames;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTask;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class BodyCarrying {

  public static final Clip CARRY =
      new Clip(Identifier.of(HeistCraft.MOD_ID, "carry_body"), "carry_body");

  private static final Identifier BURDEN = Identifier.of(HeistCraft.MOD_ID, "carrying_body");
  private static final double WALKING_SPEED = 1.0;
  private static final double CARRYING_SPEED = 0.6;
  private static final int BLEND_TICKS = 4;
  private static final Map<UUID, CountingOrderEntity> CARRIED = new HashMap<>();

  private BodyCarrying() {}

  public static void register() {
    UseEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            hand == Hand.MAIN_HAND ? use(player, entity) : ActionResult.PASS);
    AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> withFullArms(player));
    AttackBlockCallback.EVENT.register(
        (player, world, hand, pos, direction) -> withFullArms(player));
    ServerPlayNetworking.registerGlobalReceiver(
        PutBodyDownPayload.ID, (payload, context) -> putDown(context.player()));
    ServerTickEvents.END_SERVER_TICK.register(
        server -> List.copyOf(CARRIED.values()).forEach(BodyCarrying::carryOn));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> CARRIED.clear());
  }

  public static boolean isCarrying(final LivingEntity entity) {
    return entity instanceof PlayerEntity && SpeedModifiers.has(entity, BURDEN);
  }

  public static boolean canPickUp(final PlayerEntity player, final Entity entity) {
    return entity instanceof CountingOrderEntity guard
        && guard.isLying()
        && !guard.isCarried()
        && !player.isSpectator()
        && !player.hasVehicle()
        && !isCarrying(player);
  }

  private static ActionResult use(final PlayerEntity player, final Entity entity) {
    if (!canPickUp(player, entity)) {
      return ActionResult.PASS;
    }
    if (!player.isSneaking()) {
      if (player instanceof ServerPlayerEntity reader) {
        teachPickUpOnceHandsAreBack(reader);
      }
      return ActionResult.PASS;
    }
    if (player instanceof ServerPlayerEntity carrier) {
      pickUp(carrier, (CountingOrderEntity) entity);
    }
    return ActionResult.SUCCESS;
  }

  private static void teachPickUpOnceHandsAreBack(final ServerPlayerEntity player) {
    final MinecraftServer server = player.getServer();
    server.send(new ServerTask(server.getTicks(), () -> teachPickUp(player)));
  }

  public static void teachPickUp(final ServerPlayerEntity player) {
    player.sendMessage(
        hint(
            "heistcraft.body.pick_up",
            player.getMainHandStack().getItem() instanceof GunItem
                ? GunKeyNames.INTERACT
                : GunKeyNames.USE),
        true);
  }

  private static void carryOn(final CountingOrderEntity guard) {
    guard.body().carryOn();
    guard.body().carrier().ifPresent(BodyCarrying::burden);
  }

  public static void pickUp(final ServerPlayerEntity player, final CountingOrderEntity guard) {
    take(player, guard);
    player.playSoundToPlayer(
        SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), player.getSoundCategory(), 0.8f, 0.7f);
  }

  static void take(final ServerPlayerEntity player, final CountingOrderEntity guard) {
    player.clearActiveItem();
    GunShooting.stopReloading(player);
    player.setSprinting(false);
    burden(player);
    guard.body().pickUp(player);
    CARRIED.put(player.getUuid(), guard);
    PlayerClips.start(
        player, ClipPlay.held(CARRY, ClipChannel.POSE).blending(BLEND_TICKS, BLEND_TICKS));
    player.sendMessage(hint("heistcraft.body.put_down", GunKeyNames.USE), true);
  }

  public static void putDown(final ServerPlayerEntity player) {
    carriedBy(player)
        .ifPresent(
            guard -> {
              final BodyPlacement.Spot spot = BodyPlacement.of(player, guard);
              guard.body().putDown(spot.at(), spot.yaw());
              guard.playSound(SoundEvents.ENTITY_PLAYER_SMALL_FALL, 0.5f, 0.8f);
            });
  }

  public static Optional<CountingOrderEntity> carriedBy(final ServerPlayerEntity player) {
    return Optional.ofNullable(CARRIED.get(player.getUuid()));
  }

  public static void letGo(final ServerPlayerEntity player) {
    CARRIED.remove(player.getUuid());
    SpeedModifiers.clear(player, BURDEN);
    PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().equals(CARRY))
        .ifPresent(play -> PlayerClips.stop(player, ClipChannel.POSE));
  }

  private static void burden(final ServerPlayerEntity player) {
    SpeedModifiers.scale(
        player, BURDEN, GhostPassives.bodyCarrySpeed(player, CARRYING_SPEED) - WALKING_SPEED);
  }

  private static ActionResult withFullArms(final PlayerEntity player) {
    return isCarrying(player) ? ActionResult.FAIL : ActionResult.PASS;
  }

  private static Text hint(final String key, final String button) {
    return Text.translatable(key, Text.keybind(button));
  }
}
