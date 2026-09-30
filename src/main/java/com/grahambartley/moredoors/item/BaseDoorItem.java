package com.grahambartley.moredoors.item;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.FrameDetection;
import com.grahambartley.moredoors.frame.FrameDetector;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.TallBlockItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;

public class BaseDoorItem extends TallBlockItem {

  public BaseDoorItem(final BaseDoorBlock block, final Settings settings) {
    super(block, settings);
  }

  public BaseDoorBlock getDoorBlock() {
    return (BaseDoorBlock) getBlock();
  }

  @Override
  public ActionResult place(final ItemPlacementContext context) {
    if (!(context.getWorld() instanceof ServerWorld world)) {
      return ActionResult.SUCCESS;
    }
    if (!context.canPlace()) {
      return ActionResult.FAIL;
    }
    final MultiBlockConfig limits = ServerConfigHolder.current().multiBlock();
    final FrameDetection detection =
        FrameDetector.detect(
            new WorldOpeningSpace(world),
            context.getBlockPos(),
            context.getHorizontalPlayerFacing(),
            limits);

    if (detection instanceof FrameDetection.Refused refused) {
      tell(context.getPlayer(), refused.reason());
      return ActionResult.FAIL;
    }

    final boolean splitting =
        limits.splitWideDoorsIntoDoubleDoors() && !isSneaking(context.getPlayer());
    final Opening opening = ((FrameDetection.Detected) detection).opening();
    return DoorStructurePlacer.place(world, getDoorBlock(), opening, splitting)
        .map(structure -> settle(world, context, structure))
        .orElseGet(() -> refuse(world, context, opening, splitting));
  }

  private ActionResult settle(
      final ServerWorld world, final ItemPlacementContext context, final DoorStructure structure) {
    final BlockPos origin = structure.origin();
    final BlockState placed = world.getBlockState(origin);
    final PlayerEntity player = context.getPlayer();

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
    return ActionResult.SUCCESS;
  }

  private ActionResult refuse(
      final ServerWorld world,
      final ItemPlacementContext context,
      final Opening opening,
      final boolean splitting) {
    DoorStructurePlacer.refusalFor(world, opening, splitting)
        .ifPresent(reason -> tell(context.getPlayer(), reason));
    return ActionResult.FAIL;
  }

  private static boolean isSneaking(final PlayerEntity player) {
    return player != null && player.isSneaking();
  }

  private static void tell(final PlayerEntity player, final RefusalReason reason) {
    if (player != null) {
      player.sendMessage(Text.translatable(reason.translationKey()), true);
    }
  }
}
