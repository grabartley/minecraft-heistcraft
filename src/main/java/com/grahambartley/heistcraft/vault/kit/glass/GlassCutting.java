package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.Hush;
import com.grahambartley.heistcraft.vault.kit.gear.HeldAim;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class GlassCutting {

  public static final int EARSHOT = 8;
  static final int TICKS_BETWEEN_SCORES = 10;
  private static final SoundCue SCORE =
      SoundCue.block(KitSoundEvents.GLASS_SCORE, 0.5f, 1.0f)
          .in(SoundCategory.PLAYERS)
          .reaching(EARSHOT);
  private static final SoundCue POP =
      SoundCue.block(KitSoundEvents.GLASS_POP, 0.7f, 1.0f)
          .in(SoundCategory.PLAYERS)
          .reaching(EARSHOT);
  private static final Map<UUID, GlassCut> CUTS = new ConcurrentHashMap<>();

  private GlassCutting() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> CUTS.clear());
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> CUTS.remove(handler.getPlayer().getUuid()));
    ServerTickEvents.END_SERVER_TICK.register(server -> endAbandoned());
    EntityTrackingEvents.START_TRACKING.register(
        (entity, watcher) ->
            Optional.ofNullable(CUTS.get(entity.getUuid()))
                .ifPresent(cut -> ServerPlayNetworking.send(watcher, cut.payload())));
  }

  static boolean start(final ServerPlayerEntity player, final Hand hand, final BlockHitResult hit) {
    final ServerWorld world = player.getServerWorld();
    final BlockPos pos = hit.getBlockPos();
    final BlockState state = world.getBlockState(pos);
    final int needed = GlassCutRules.ticksFor(state);
    if (needed <= GlassCutRules.NOT_CUTTABLE || !mayCut(player, world, pos)) {
      return false;
    }
    final GlassCut current = CUTS.get(player.getUuid());
    if (current != null && !current.abandoned() && current.pos().equals(pos)) {
      return true;
    }
    player.stopUsingItem();
    final GlassCut cut = GlassCut.of(player, hand, hit, state.getBlock(), needed);
    CUTS.put(player.getUuid(), cut);
    player.setCurrentHand(hand);
    PlayerClips.start(player, GlassCutClips.cutting(hand, needed));
    tellWatchers(player, cut.payload());
    SoundPlayer.shared().atBlock(world, pos, SCORE);
    return true;
  }

  static void step(final ServerPlayerEntity player) {
    final GlassCut before = CUTS.get(player.getUuid());
    if (before == null || !stillOn(player, before)) {
      player.stopUsingItem();
      return;
    }
    final GlassCut cut = before.advanced();
    CUTS.put(player.getUuid(), cut);
    if (cut.done()) {
      finish(player, cut);
    } else if (cut.ticks() % TICKS_BETWEEN_SCORES == 0) {
      SoundPlayer.shared().atBlock(player.getServerWorld(), cut.pos(), SCORE);
    }
  }

  static void stop(final ServerPlayerEntity player) {
    final GlassCut cut = CUTS.remove(player.getUuid());
    if (cut != null) {
      PlayerClips.stop(player, ClipChannel.ACTION);
      quieten(player, cut);
    }
  }

  private static void finish(final ServerPlayerEntity player, final GlassCut cut) {
    final ServerWorld world = player.getServerWorld();
    if (!mayCut(player, world, cut.pos()) || !takeOut(world, player, cut.pos())) {
      player.stopUsingItem();
      return;
    }
    CUTS.remove(player.getUuid());
    quieten(player, cut);
    PlayerClips.start(player, GlassCutClips.lifting(cut.hand()));
    SoundPlayer.shared().atBlock(world, cut.pos(), POP);
    player.stopUsingItem();
    player.getStackInHand(cut.hand()).damage(1, player, LivingEntity.getSlotForHand(cut.hand()));
  }

  private static boolean takeOut(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof CuttableGlass glass) {
      return glass.cutGlassOpen(world, pos, state, player);
    }
    final BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, state, blockEntity)) {
      PlayerBlockBreakEvents.CANCELED
          .invoker()
          .onBlockBreakCanceled(world, player, pos, state, blockEntity);
      return false;
    }
    final ItemStack glass = state.getBlock().getPickStack(world, pos, state);
    world.removeBlock(pos, false);
    PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, player, pos, state, blockEntity);
    Hush.quietly(player, () -> player.getInventory().offerOrDrop(glass));
    return true;
  }

  private static boolean mayCut(
      final ServerPlayerEntity player, final ServerWorld world, final BlockPos pos) {
    return world.canPlayerModifyAt(player, pos)
        && !player.isBlockBreakingRestricted(world, pos, player.interactionManager.getGameMode());
  }

  private static boolean stillOn(final ServerPlayerEntity player, final GlassCut cut) {
    return HeldAim.isOn(player, cut.pos())
        && player.getServerWorld().getBlockState(cut.pos()).isOf(cut.block());
  }

  private static void quieten(final ServerPlayerEntity player, final GlassCut cut) {
    tellWatchers(player, GlassCutPayload.ended(player.getId()));
    SoundPlayer.shared().stopAtBlock(player.getServerWorld(), cut.pos(), SCORE);
  }

  private static void tellWatchers(final ServerPlayerEntity player, final GlassCutPayload payload) {
    ServerPlayNetworking.send(player, payload);
    for (final ServerPlayerEntity watcher : PlayerLookup.tracking(player)) {
      if (watcher != player) {
        ServerPlayNetworking.send(watcher, payload);
      }
    }
  }

  private static void endAbandoned() {
    for (final GlassCut cut : List.copyOf(CUTS.values())) {
      if (cut.abandoned()) {
        stop(cut.cutter());
      }
    }
  }
}
