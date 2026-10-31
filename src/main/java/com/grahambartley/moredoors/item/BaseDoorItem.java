package com.grahambartley.moredoors.item;

import com.grahambartley.moredoors.advancement.DoorMilestone;
import com.grahambartley.moredoors.advancement.ModCriteria;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.option.OptionLabels;
import com.grahambartley.moredoors.frame.FrameDetection;
import com.grahambartley.moredoors.frame.FrameDetector;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import com.grahambartley.moredoors.lock.BuiltInLocks;
import com.grahambartley.moredoors.lock.LockComponents;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockLabel;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TallBlockItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class BaseDoorItem extends TallBlockItem {

  public static final String BUILT_IN_KEY = "more-doors.door.tooltip.built_in";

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
    final MoreDoorsConfig config = ServerConfigHolder.current();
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
    BuiltInLocks.onPlaced(
        world, structure.origin(), getDoorBlock(), context.getStack(), context.getPlayer());
    final BlockPos origin = structure.origin();
    final BlockState placed = world.getBlockState(origin);
    final PlayerEntity player = context.getPlayer();

    if (player instanceof ServerPlayerEntity serverPlayer) {
      Criteria.PLACED_BLOCK.trigger(serverPlayer, origin, context.getStack());
      ModCriteria.DOOR_PLACED.trigger(serverPlayer, structure);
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

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    super.appendTooltip(stack, context, lines, type);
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
