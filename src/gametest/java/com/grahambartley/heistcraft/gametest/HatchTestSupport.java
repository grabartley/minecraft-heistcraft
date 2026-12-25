package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.VaultSwing;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.hatch.HatchBlock;
import com.grahambartley.heistcraft.hatch.HatchBlockEntity;
import com.grahambartley.heistcraft.hatch.HatchItem;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.hatch.VaultHatchBlock;
import com.grahambartley.heistcraft.structure.AnimatedLeafToggle;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class HatchTestSupport {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final int FLOOR_Y = 2;
  public static final int PAD_SIZE = 9;
  public static final int FIRST_CELL = 2;
  public static final BlockPos CENTRE = new BlockPos(4, FLOOR_Y, 4);

  private HatchTestSupport() {}

  public static RegisteredHatch hatch(final String name) {
    return ModHatches.hatches().stream()
        .filter(hatch -> hatch.name().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException(name + " is not registered"));
  }

  public static void floorWithHole(final TestContext context, final int sizeX, final int sizeZ) {
    for (int x = 0; x < PAD_SIZE; x++) {
      for (int z = 0; z < PAD_SIZE; z++) {
        final boolean hole =
            x >= FIRST_CELL && x < FIRST_CELL + sizeX && z >= FIRST_CELL && z < FIRST_CELL + sizeZ;
        context.setBlockState(new BlockPos(x, FLOOR_Y, z), hole ? Blocks.AIR : Blocks.STONE);
      }
    }
  }

  public static BlockPos firstCell() {
    return new BlockPos(FIRST_CELL, FLOOR_Y, FIRST_CELL);
  }

  public static ActionResult place(
      final TestContext context,
      final PlayerEntity player,
      final ItemStack stack,
      final BlockPos relative,
      final Direction facing) {
    player.setYaw(facing.asRotation());
    player.setStackInHand(Hand.MAIN_HAND, stack);
    final BlockPos absolute = context.getAbsolutePos(relative);
    return ((HatchItem) stack.getItem())
        .place(
            new ItemPlacementContext(
                context.getWorld(),
                player,
                Hand.MAIN_HAND,
                stack,
                new BlockHitResult(Vec3d.ofCenter(absolute), Direction.UP, absolute, false)));
  }

  public static DoorStructure structureAt(final TestContext context, final BlockPos relative) {
    return DoorStructures.at(context.getWorld(), context.getAbsolutePos(relative))
        .orElseThrow(() -> new IllegalStateException("no hatch at " + relative));
  }

  public static boolean isMoving(final TestContext context, final DoorStructure hatch) {
    return context.getWorld().getBlockState(hatch.origin()).get(HatchBlock.MOVING);
  }

  public static boolean isOpen(final TestContext context, final DoorStructure hatch) {
    return context.getWorld().getBlockState(hatch.origin()).get(HatchBlock.OPEN);
  }

  public static boolean isHeadedOpen(final TestContext context, final DoorStructure hatch) {
    return context.getWorld().getBlockEntity(hatch.origin()) instanceof HatchBlockEntity entity
        && entity.motion().open();
  }

  public static void completeOnceResting(
      final TestContext context, final DoorStructure hatch, final boolean open) {
    context.runAtEveryTick(
        () -> {
          if (!isMoving(context, hatch) && isOpen(context, hatch) == open) {
            assertRestingAs(context, hatch, open);
            context.complete();
          }
        });
  }

  public static void assertRestingAs(
      final TestContext context, final DoorStructure hatch, final boolean open) {
    context.assertFalse(isMoving(context, hatch), "The hatch should have settled");
    context.assertTrue(isOpen(context, hatch) == open, "The hatch should rest as " + open);
    context.assertTrue(
        !(context.getWorld().getBlockState(hatch.origin()).getBlock() instanceof HatchBlock)
            || cellsMatch(context, hatch, open),
        "Every hatch cell should sit where the hatch says it does");
  }

  private static boolean cellsMatch(
      final TestContext context, final DoorStructure hatch, final boolean open) {
    for (final BlockPos pos : hatch.reservedPositions()) {
      final boolean expected = hatch.positionsWhen(open).contains(pos);
      final boolean found = context.getWorld().getBlockState(pos).getBlock() instanceof HatchBlock;
      if (expected != found) {
        return false;
      }
    }
    return true;
  }

  public static int droppedItems(final TestContext context, final ItemStack kind) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class,
            Box.enclosing(
                context.getAbsolutePos(new BlockPos(-2, -2, -2)),
                context.getAbsolutePos(new BlockPos(PAD_SIZE + 2, 12, PAD_SIZE + 2))),
            item -> item.getStack().isOf(kind.getItem()))
        .stream()
        .mapToInt(item -> item.getStack().getCount())
        .sum();
  }

  public static int settleTicks(final HatchBlock hatch) {
    return hatch instanceof VaultHatchBlock
        ? VaultSwing.ticksFor(BuiltInLockConfig.VAULT_DOOR_SECONDS.defaultValue())
            + AnimatedLeafToggle.STEP_TICKS
            + 2
        : DoorTestSupport.settledAfterLongestSwing(hatch);
  }
}
