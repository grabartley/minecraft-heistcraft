package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.advancement.DoorMilestone;
import com.grahambartley.moredoors.advancement.ModCriteria;
import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import com.grahambartley.moredoors.item.BaseDoorItem;
import com.grahambartley.moredoors.item.PlacedStructure;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class HatchItem extends BlockItem {

  public static final int BIG_HATCH_SIZE = 3;

  private final HatchBlock hatch;

  public HatchItem(final HatchBlock hatch, final Settings settings) {
    super(hatch, settings);
    this.hatch = hatch;
  }

  @Override
  public ActionResult place(final ItemPlacementContext context) {
    if (!(context.getWorld() instanceof ServerWorld world)) {
      return ActionResult.SUCCESS;
    }
    if (!context.canPlace()) {
      return ActionResult.FAIL;
    }
    final HatchConfig limits = ServerConfigHolder.current().hatches();
    final HatchDetection detection =
        HatchDetector.detect(new WorldOpeningSpace(world), context.getBlockPos(), limits);
    if (detection instanceof HatchDetection.Refused refused) {
      return refuse(context, refused.reason());
    }
    final PlayerEntity player = context.getPlayer();
    final boolean splitting = limits.splitWideHatches() && (player == null || !player.isSneaking());
    final DoorStructure planned =
        HatchLayout.structureFor(
            ((HatchDetection.Detected) detection).opening(),
            context.getHorizontalPlayerFacing(),
            splitting);
    return DoorStructurePlacer.place(world, hatch, planned)
        .map(structure -> settle(world, context, structure))
        .orElseGet(
            () ->
                DoorStructurePlacer.refusalFor(world, planned)
                    .map(reason -> refuse(context, reason))
                    .orElse(ActionResult.FAIL));
  }

  private ActionResult settle(
      final ServerWorld world, final ItemPlacementContext context, final DoorStructure structure) {
    if (structure.width() >= BIG_HATCH_SIZE && structure.height() >= BIG_HATCH_SIZE) {
      ModCriteria.MILESTONE.trigger(context.getPlayer(), DoorMilestone.BIG_HATCH_PLACED);
    }
    PlacedStructure.settle(world, context, hatch, structure);
    return ActionResult.SUCCESS;
  }

  private static ActionResult refuse(
      final ItemPlacementContext context, final RefusalReason reason) {
    RefusalFeedback.give(context.getPlayer(), reason);
    return ActionResult.FAIL;
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    super.appendTooltip(stack, context, lines, type);
    BaseDoorItem.appendBuiltInLock(stack, lines);
  }
}
