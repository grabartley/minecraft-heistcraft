package com.grahambartley.heistcraft.knock;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.SoundReach;
import com.grahambartley.heistcraft.hatch.HatchBlock;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public final class DoorKnocking {

  public static final int TICKS_BETWEEN_KNOCKS = 4;
  public static final float LOWEST_PITCH = 0.9f;
  public static final float PITCH_SPREAD = 0.2f;

  private static final TickCooldowns<UUID> KNOCKERS = new TickCooldowns<>();

  private DoorKnocking() {}

  public static void register() {
    AttackBlockCallback.EVENT.register(DoorKnocking::onAttack);
  }

  static ActionResult onAttack(
      final PlayerEntity player,
      final World world,
      final Hand hand,
      final BlockPos pos,
      final Direction direction) {
    if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity knocker) {
      knockIfAllowed(server, knocker, pos);
    }
    return ActionResult.PASS;
  }

  public static boolean knockIfAllowed(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    if (!canTouch(world, player, pos)) {
      return false;
    }
    final BlockState state = world.getBlockState(pos);
    final KnockConfig knocks = ServerConfigHolder.current().knocking().knocks();
    if (!KnockDecision.knocks(
            state.getBlock() instanceof DoorBlock || state.getBlock() instanceof HatchBlock,
            player.getMainHandStack().isEmpty(),
            player.isCreative(),
            player.isSpectator(),
            knocks.enabled())
        || !KNOCKERS.tryStart(player.getUuid(), world.getTime(), TICKS_BETWEEN_KNOCKS)) {
      return false;
    }
    final KnockVoice voice = KnockVoice.at(world, pos, state);
    SoundPlayer.shared()
        .atBlock(
            world,
            pos,
            SoundCue.block(
                    voice.sound(),
                    SoundReach.gainOf(knocks.volume()),
                    voice.pitchOf(LOWEST_PITCH + world.getRandom().nextFloat() * PITCH_SPREAD))
                .reaching(knocks.radius()));
    world.emitGameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
    ModCriteria.MILESTONE.trigger(player, DoorMilestone.KNOCKED);
    return true;
  }

  private static boolean canTouch(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    return player.canInteractWithBlockAt(pos, 1.0)
        && !player.isBlockBreakingRestricted(world, pos, player.interactionManager.getGameMode());
  }
}
