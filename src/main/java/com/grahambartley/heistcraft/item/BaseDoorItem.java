package com.grahambartley.heistcraft.item;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.option.OptionLabels;
import com.grahambartley.heistcraft.frame.FrameDetection;
import com.grahambartley.heistcraft.frame.FrameDetector;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.frame.RefusalFeedback;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.frame.WorldOpeningSpace;
import com.grahambartley.heistcraft.lock.LockComponents;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockLabel;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TallBlockItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class BaseDoorItem extends TallBlockItem {

  public static final String BUILT_IN_KEY = "heistcraft.door.tooltip.built_in";

  public BaseDoorItem(final BaseDoorBlock block, final Settings settings) {
    super(block, settings);
  }

  public BaseDoorBlock getDoorBlock() {
    return (BaseDoorBlock) getBlock();
  }

  @Override
  public void onCraftByPlayer(final ItemStack stack, final World world, final PlayerEntity player) {
    super.onCraftByPlayer(stack, world, player);
    ModCriteria.MILESTONE.trigger(player, DoorMilestone.DOOR_CRAFTED);
  }

  @Override
  public ActionResult place(final ItemPlacementContext context) {
    if (!(context.getWorld() instanceof ServerWorld world)) {
      return ActionResult.SUCCESS;
    }
    if (!context.canPlace()) {
      return ActionResult.FAIL;
    }
    final HeistCraftConfig config = ServerConfigHolder.current();
    final Optional<RefusalReason> unwelcome = getDoorBlock().refusalUnder(config);
    if (unwelcome.isPresent()) {
      RefusalFeedback.give(context.getPlayer(), unwelcome.get());
      return ActionResult.FAIL;
    }
    final MultiBlockConfig limits = config.multiBlock();
    final FrameDetection detection =
        FrameDetector.detect(
            new WorldOpeningSpace(world),
            context.getBlockPos(),
            context.getHorizontalPlayerFacing(),
            limits);

    if (detection instanceof FrameDetection.Refused refused) {
      RefusalFeedback.give(context.getPlayer(), refused.reason());
      return ActionResult.FAIL;
    }

    final boolean splitting =
        limits.splitWideDoorsIntoDoubleDoors() && !isSneaking(context.getPlayer());
    final Opening opening = ((FrameDetection.Detected) detection).opening();
    final DoorStructure planned =
        getDoorBlock().planStructure(world, opening, splitting, context.getBlockPos());
    return DoorStructurePlacer.place(world, getDoorBlock(), planned)
        .map(structure -> settle(world, context, structure))
        .orElseGet(() -> refuse(world, context, planned));
  }

  private ActionResult settle(
      final ServerWorld world, final ItemPlacementContext context, final DoorStructure structure) {
    getDoorBlock().applyItem(world, structure, context.getStack());
    PlacedStructure.settle(world, context, getDoorBlock(), structure);
    if (context.getPlayer() instanceof ServerPlayerEntity serverPlayer) {
      ModCriteria.DOOR_PLACED.trigger(serverPlayer, structure);
    }
    return ActionResult.SUCCESS;
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    super.appendTooltip(stack, context, lines, type);
    appendBuiltInLock(stack, lines);
  }

  public static void appendBuiltInLock(final ItemStack stack, final List<Text> lines) {
    LockIdentity.of(stack)
        .ifPresent(
            id ->
                lines.add(
                    Text.translatable(
                            BUILT_IN_KEY,
                            OptionLabels.choice(
                                stack
                                    .getOrDefault(LockComponents.builtInMetal(), LockMetal.IRON)
                                    .metal()),
                            LockLabel.shortIdOf(id))
                        .formatted(Formatting.GRAY)));
  }

  private ActionResult refuse(
      final ServerWorld world, final ItemPlacementContext context, final DoorStructure planned) {
    DoorStructurePlacer.refusalFor(world, planned)
        .ifPresent(reason -> RefusalFeedback.give(context.getPlayer(), reason));
    return ActionResult.FAIL;
  }

  private static boolean isSneaking(final PlayerEntity player) {
    return player != null && player.isSneaking();
  }
}
