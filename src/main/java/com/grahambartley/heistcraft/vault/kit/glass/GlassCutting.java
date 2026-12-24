package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.hold.HeldAim;
import com.grahambartley.heistcraft.hold.TargetHolds;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.Hush;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import java.util.Optional;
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

  private static final int EARSHOT = 8;
  private static final int TICKS_BETWEEN_SCORES = 10;
  private static final SoundCue SCORE =
      SoundCue.block(KitSoundEvents.GLASS_SCORE, 0.5f, 1.0f)
          .in(SoundCategory.PLAYERS)
          .reaching(EARSHOT);
  private static final SoundCue POP =
      SoundCue.block(KitSoundEvents.GLASS_POP, 0.7f, 1.0f)
          .in(SoundCategory.PLAYERS)
          .reaching(EARSHOT);
  private static final TargetHolds<GlassCut> HOLDS = new TargetHolds<>();

  private GlassCutting() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> HOLDS.clear());
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> HOLDS.stop(handler.getPlayer().getUuid()));
    ServerTickEvents.END_SERVER_TICK.register(server -> endAbandoned());
    EntityTrackingEvents.START_TRACKING.register(
        (entity, watcher) ->
            HOLDS
                .by(entity.getUuid())
                .ifPresent(hold -> ServerPlayNetworking.send(watcher, payload(hold))));
  }

  static boolean start(final ServerPlayerEntity player, final Hand hand, final BlockHitResult hit) {
    final ServerWorld world = player.getServerWorld();
    final BlockPos pos = hit.getBlockPos();
    final BlockState state = world.getBlockState(pos);
    final int needed = GlassCutRules.ticksFor(state);
    if (needed <= GlassCutRules.NOT_CUTTABLE || !mayCut(player, world, pos)) {
      return false;
    }
    if (HOLDS
        .by(player.getUuid())
        .map(TargetHolds.Hold::target)
        .filter(current -> !current.abandoned() && current.pos().equals(pos))
        .isPresent()) {
      return true;
    }
    player.stopUsingItem();
    HOLDS.stop(player.getUuid());
    HOLDS.start(player.getUuid(), GlassCut.of(player, hand, hit, state.getBlock()), needed);
    player.setCurrentHand(hand);
    PlayerClips.start(player, GlassCutClips.cutting(hand));
    HOLDS.by(player.getUuid()).ifPresent(hold -> tellWatchers(player, payload(hold)));
    SoundPlayer.shared().atBlock(world, pos, SCORE);
    return true;
  }

  static void step(final ServerPlayerEntity player) {
    final Optional<TargetHolds.Hold<GlassCut>> held =
        HOLDS.by(player.getUuid()).filter(hold -> stillOn(player, hold.target()));
    if (held.isEmpty()) {
      player.stopUsingItem();
      return;
    }
    final TargetHolds.Hold<GlassCut> hold = HOLDS.advance(held.get());
    final GlassCut cut = hold.target();
    if (hold.done()) {
      finish(player, cut);
    } else if (hold.ticks() % TICKS_BETWEEN_SCORES == 0) {
      SoundPlayer.shared().atBlock(player.getServerWorld(), cut.pos(), SCORE);
    }
  }

  static void stop(final ServerPlayerEntity player) {
    HOLDS
        .stop(player.getUuid())
        .ifPresent(
            hold -> {
              endClip(player);
              quieten(player, hold.target());
            });
  }

  private static void finish(final ServerPlayerEntity player, final GlassCut cut) {
    final ServerWorld world = player.getServerWorld();
    if (!mayCut(player, world, cut.pos()) || !takeOut(world, player, cut.pos())) {
      player.stopUsingItem();
      return;
    }
    HOLDS.stop(player.getUuid());
    quieten(player, cut);
    PlayerClips.start(player, GlassCutClips.lifting(cut.hand()));
    SoundPlayer.shared().atBlock(world, cut.pos(), POP);
    player.stopUsingItem();
    player.getStackInHand(cut.hand()).damage(1, player, LivingEntity.getSlotForHand(cut.hand()));
  }

  private static boolean takeOut(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    final BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, state, blockEntity)) {
      PlayerBlockBreakEvents.CANCELED
          .invoker()
          .onBlockBreakCanceled(world, player, pos, state, blockEntity);
      return false;
    }
    if (state.getBlock() instanceof CuttableGlass glass) {
      return glass.cutGlassOpen(world, pos, state, player);
    }
    final ItemStack glass = state.getBlock().getPickStack(world, pos, state);
    if (!world.removeBlock(pos, false)) {
      return false;
    }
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
    final BlockState state = player.getServerWorld().getBlockState(cut.pos());
    return state.isOf(cut.block()) && GlassCutRules.cuts(state) && HeldAim.isOn(player, cut.pos());
  }

  private static void endClip(final ServerPlayerEntity player) {
    PlayerClips.playing(player, ClipChannel.ACTION)
        .filter(play -> play.clip().equals(GlassCutClips.CUT))
        .ifPresent(play -> PlayerClips.stop(player, ClipChannel.ACTION));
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
    for (final TargetHolds.Hold<GlassCut> hold : HOLDS.all()) {
      if (hold.target().abandoned()) {
        stop(hold.target().cutter());
      }
    }
  }

  private static GlassCutPayload payload(final TargetHolds.Hold<GlassCut> hold) {
    return hold.target().payload(hold.needed(), hold.ticks());
  }
}
