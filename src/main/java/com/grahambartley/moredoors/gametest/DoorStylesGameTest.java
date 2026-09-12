package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public final class DoorStylesGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "door-styles";
  private static final int TICK_LIMIT = 20;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);

  @CustomTestProvider
  public Collection<TestFunction> everyStylePlacesAndRespondsToAHand() {
    final List<TestFunction> functions = new ArrayList<>();
    for (final RegisteredDoor door : ModDoors.doors()) {
      functions.add(
          new TestFunction(
              BATCH,
              BATCH + "." + door.name(),
              TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              context -> placeAndInteract(context, door)));
    }
    return functions;
  }

  private static void placeAndInteract(final TestContext context, final RegisteredDoor door) {
    DoorTestSupport.placeDoor(context, door.block(), LOWER_HALF);

    context.assertTrue(
        context.getBlockState(LOWER_HALF).isOf(door.block()),
        door.name() + " should place its lower half");
    context.assertTrue(
        context.getBlockState(LOWER_HALF.up()).get(DoorBlock.HALF) == DoubleBlockHalf.UPPER,
        door.name() + " should place its upper half");

    final boolean openableByHand = door.block().getBlockSetType().canOpenByHand();
    final ActionResult result =
        door.block()
            .getInteractionPipeline()
            .resolve(
                new DoorInteractionContext(
                    context.getWorld(),
                    context.getAbsolutePos(LOWER_HALF),
                    context.getBlockState(LOWER_HALF),
                    DoorTestSupport.survivalPlayer(context),
                    DoorTestSupport.hitOn(context, LOWER_HALF)));

    if (openableByHand) {
      context.assertTrue(
          result == ActionResult.SUCCESS, door.name() + " should claim a hand interaction");
      context.assertTrue(
          DoorTestSupport.isOpen(context, LOWER_HALF),
          door.name() + " should open when a player uses it");
      context.assertTrue(
          DoorTestSupport.isOpen(context, LOWER_HALF.up()),
          door.name() + " should carry its upper half open");
    } else {
      context.assertTrue(
          result == ActionResult.PASS,
          door.name() + " is hand proof and should pass the interaction on");
      context.assertTrue(
          !DoorTestSupport.isOpen(context, LOWER_HALF),
          door.name() + " should be left to its redstone");
    }
    context.complete();
  }
}
