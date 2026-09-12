package com.grahambartley.moredoors.item;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.FrameDetection;
import com.grahambartley.moredoors.frame.FrameDetector;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.TallBlockItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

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
    final MultiBlockConfig limits = ServerConfigHolder.current().multiBlock();
    final FrameDetection detection =
        FrameDetector.detect(
            new WorldOpeningSpace(world),
            context.getBlockPos(),
            context.getHorizontalPlayerFacing().getOpposite(),
            limits);

    if (detection instanceof FrameDetection.Refused refused) {
      tell(context.getPlayer(), refused);
      return ActionResult.FAIL;
    }

    final boolean splitting =
        limits.splitWideDoorsIntoDoubleDoors() && !isSneaking(context.getPlayer());
    return DoorStructurePlacer.place(
            world, getDoorBlock(), ((FrameDetection.Detected) detection).opening(), splitting)
        .map(structure -> consume(context))
        .orElse(ActionResult.FAIL);
  }

  private ActionResult consume(final ItemPlacementContext context) {
    final PlayerEntity player = context.getPlayer();
    if (player == null || !player.isCreative()) {
      context.getStack().decrement(1);
    }
    return ActionResult.CONSUME;
  }

  private static boolean isSneaking(final PlayerEntity player) {
    return player != null && player.isSneaking();
  }

  private static void tell(final PlayerEntity player, final FrameDetection.Refused refused) {
    if (player != null) {
      player.sendMessage(Text.translatable(refused.reason().translationKey()), true);
    }
  }
}
