package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class MultiBlockTestSupport {

  public static final Direction FACING = Direction.NORTH;
  public static final String STYLE = "glass_door";

  private MultiBlockTestSupport() {}

  public static DoorStructure place(
      final TestContext context, final int width, final int height, final boolean splitting) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    return DoorStructurePlacer.place(
            context.getWorld(), DoorTestSupport.multiBlockDoorNamed(STYLE), opening, splitting)
        .orElseThrow(
            () -> new IllegalStateException("Placement failed for " + width + "x" + height));
  }

  public static ActionResult useItemAt(
      final TestContext context, final ItemStack stack, final BlockPos absolutePos) {
    return DoorTestSupport.placeDoorItem(context, stack, absolutePos, FACING);
  }

  public static ActionResult interactAt(final TestContext context, final BlockPos absolutePos) {
    return DoorTestSupport.interact(
        context,
        DoorTestSupport.multiBlockDoorNamed(STYLE).getInteractionPipeline(),
        absolutePos,
        FACING);
  }

  public static int countDropped(
      final TestContext context, final DoorStructure door, final BaseDoorBlock of) {
    return countDropped(context, door, of.asItem());
  }

  public static int countDropped(
      final TestContext context, final DoorStructure door, final Item of) {
    int found = 0;
    for (final ItemEntity item :
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                new Box(door.origin()).expand(6.0),
                entity -> entity.getStack().getItem() == of)) {
      found += item.getStack().getCount();
    }
    return found;
  }
}
