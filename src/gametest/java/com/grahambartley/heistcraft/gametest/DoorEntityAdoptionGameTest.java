package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SaloonHinge;
import com.grahambartley.heistcraft.block.SaloonSwing;
import com.grahambartley.heistcraft.block.entity.DyedDoorBlockEntity;
import com.grahambartley.heistcraft.block.entity.MovingDoorBlockEntity;
import com.grahambartley.heistcraft.block.entity.SaloonDoorBlockEntity;
import com.grahambartley.heistcraft.door.DoorEntityAdoption;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.dye.DoorPainting;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DoorEntityAdoptionGameTest implements FabricGameTest {

  private static final String BATCH = "door-entity-adoption";
  private static final String FRAME_TEMPLATE = "heistcraft:frame_pad";
  private static final String DOOR_TEMPLATE = "heistcraft:door_pad";
  private static final String STYLE = "windowed_door";
  private static final String DYED_STYLE = "stained_glass_door";
  private static final String SALOON_STYLE = "saloon_door";
  private static final Direction FACING = Direction.NORTH;
  private static final int SIZE = 2;
  private static final int TICK_LIMIT = 200;
  private static final BlockPos SALOON_LOWER_HALF = new BlockPos(2, 1, 2);
  private static final float SWUNG_DEGREES = 45.0f;
  private static final float CLOSE = 0.01f;

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorSavedWithoutItsEntityGetsOneThatKnowsItIsOpen(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final AnimatedLeafDoorBlock block =
        (AnimatedLeafDoorBlock) DoorTestSupport.multiBlockDoorNamed(STYLE);
    final Opening opening =
        new Opening(
            context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, SIZE, SIZE)),
            FACING,
            SIZE,
            SIZE);
    final DoorStructure structure =
        DoorStructurePlacer.place(
                world, block, block.planStructure(world, opening, false, opening.origin()))
            .orElseThrow();
    DoorStructureToggle.setOpen(world, structure, true, null);

    context.runAtTick(
        DoorTestSupport.settledAfterLongestSwing(block),
        () -> {
          world.removeBlockEntity(structure.origin());

          DoorEntityAdoption.adoptIn(world, world.getWorldChunk(structure.origin()));

          context.assertTrue(
              world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
                  && entity.structure().isPresent()
                  && entity.motion().progressAt(world.getTime()) == 1.0,
              "an adopted door should draw the door it is and rest open as it was saved");
          context.complete();
        });
  }

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDyedDoorFromAnOlderSaveKeepsItsColourWhenAdopted(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final ItemStack stack = new ItemStack(DoorTestSupport.doorNamed(DYED_STYLE));
    stack.set(DataComponentTypes.BASE_COLOR, DyeColor.CYAN);
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, SIZE, SIZE));
    DoorTestSupport.placeDoorItem(context, stack, origin, FACING);
    final DoorStructure structure = DoorStructures.at(world, origin).orElseThrow();
    final DyedDoorBlockEntity older =
        new DyedDoorBlockEntity(structure.origin(), world.getBlockState(structure.origin()));
    older.setDye(DoorDye.CYAN);
    world.removeBlockEntity(structure.origin());
    world.addBlockEntity(older);

    DoorEntityAdoption.adoptIn(world, world.getWorldChunk(structure.origin()));

    context.assertTrue(
        world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
            && entity.structure().isPresent(),
        "a dyed door from an older save should get an entity that draws it");
    context.assertTrue(
        DoorPainting.dyeAt(world, structure.origin()) == DoorDye.CYAN,
        "a dyed door from an older save should keep its colour");
    context.complete();
  }

  @GameTest(templateName = DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSaloonSavedWithoutItsEntityShowsTheSwingItWasSavedIn(final TestContext context) {
    final ServerWorld world = context.getWorld();
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed(SALOON_STYLE), SALOON_LOWER_HALF);
    final BlockPos lower = context.getAbsolutePos(SALOON_LOWER_HALF);
    final BlockState swung =
        context
            .getBlockState(SALOON_LOWER_HALF)
            .with(SaloonDoorBlock.SWING, SaloonSwing.FORWARD)
            .with(DoorBlock.OPEN, true);
    world.removeBlockEntity(lower);
    world.setBlockState(lower, swung, 0);
    world.addBlockEntity(new SaloonDoorBlockEntity(lower, swung));

    DoorEntityAdoption.adoptIn(world, world.getWorldChunk(lower));

    context.assertTrue(
        world.getBlockEntity(lower) instanceof SaloonDoorBlockEntity entity
            && Math.abs(
                    entity.degreesAt(world.getTime())
                        - SWUNG_DEGREES * SaloonHinge.forwardSign(swung.get(DoorBlock.HINGE)))
                < CLOSE,
        "an adopted saloon leaf should stand swung the way it was saved");
    context.complete();
  }
}
