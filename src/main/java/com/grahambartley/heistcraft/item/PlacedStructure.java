package com.grahambartley.heistcraft.item;

import com.grahambartley.heistcraft.lock.BuiltInLocks;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;

public final class PlacedStructure {

  private PlacedStructure() {}

  public static void settle(
      final ServerWorld world,
      final ItemPlacementContext context,
      final Block block,
      final DoorStructure structure) {
    final BlockPos origin = structure.origin();
    final PlayerEntity player = context.getPlayer();
    BuiltInLocks.onPlaced(world, origin, block, context.getStack(), player);
    final BlockState placed = world.getBlockState(origin);
    if (player instanceof ServerPlayerEntity serverPlayer) {
      Criteria.PLACED_BLOCK.trigger(serverPlayer, origin, context.getStack());
    }
    final BlockSoundGroup sounds = placed.getSoundGroup();
    SoundPlayer.shared()
        .atBlockFor(
            world,
            player,
            origin,
            SoundCue.block(
                sounds.getPlaceSound(),
                (sounds.getVolume() + 1.0f) / 2.0f,
                sounds.getPitch() * 0.8f));
    world.emitGameEvent(GameEvent.BLOCK_PLACE, origin, GameEvent.Emitter.of(player, placed));
    if (player == null || !player.isCreative()) {
      context.getStack().decrement(1);
    }
  }
}
