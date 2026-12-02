package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.registry.DoorDefinition;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class DoorStylesGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "door-styles";
  private static final int TICK_LIMIT = 20;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final Set<String> HAND_PROOF =
      Set.of(
          "gold_door",
          "netherite_door",
          "barred_door",
          "wrought_iron_door",
          "portcullis_door",
          "automatic_door");

  @CustomTestProvider
  public Collection<TestFunction> everyStylePlacesAndRespondsToAHand() {
    final List<TestFunction> functions = new ArrayList<>();
    for (final DoorDefinition definition : ModDoors.DEFINITIONS) {
      final boolean slides = definition.kind() == DoorKind.SLIDING;
      final boolean framed =
          definition.kind().rises()
              || definition.kind().parts()
              || definition.kind() == DoorKind.VAULT
              || definition.kind() == DoorKind.DRAWBRIDGE;
      functions.add(
          new TestFunction(
              BATCH,
              BATCH + "." + definition.name(),
              slides || framed ? SlidingTestSupport.TEMPLATE : TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              slides || framed
                  ? context ->
                      placeIntoADoorwayAndInteract(
                          context,
                          definition.name(),
                          slides
                              ? SlidingTestSupport.buildPocketedWall(context, 1, 2)
                              : DoorTestSupport.buildWall(context, SlidingTestSupport.FACING, 1, 2))
                  : context -> placeAndInteract(context, definition.name())));
    }
    return functions;
  }

  private static void placeIntoADoorwayAndInteract(
      final TestContext context, final String style, final BlockPos doorway) {
    final DoorBlock door = DoorTestSupport.doorNamed(style);
    final BlockPos origin = context.getAbsolutePos(doorway);

    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(door), origin, SlidingTestSupport.FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, style + " should place into a doorway");

    final BlockState state = context.getWorld().getBlockState(origin);
    final ActionResult result =
        state.onUse(
            context.getWorld(),
            DoorTestSupport.survivalPlayer(context),
            new BlockHitResult(Vec3d.ofCenter(origin), SlidingTestSupport.FACING, origin, false));

    if (HAND_PROOF.contains(style)) {
      context.assertTrue(
          result == ActionResult.PASS, style + " is hand proof and should pass the interaction on");
      context.assertFalse(
          context.getWorld().getBlockState(origin).get(DoorBlock.OPEN),
          style + " should be left to its redstone");
    } else {
      context.assertTrue(
          result == ActionResult.SUCCESS, style + " should claim a hand interaction");
      context.assertTrue(
          context.getWorld().getBlockState(origin).get(DoorBlock.OPEN),
          style + " should open when a player uses it");
    }
    context.complete();
  }

  private static void placeAndInteract(final TestContext context, final String style) {
    final Optional<RegisteredDoor> registered =
        ModDoors.doors().stream().filter(door -> door.name().equals(style)).findFirst();
    context.assertTrue(registered.isPresent(), style + " is declared but was never registered");

    final RegisteredDoor door = registered.orElseThrow();
    DoorTestSupport.placeDoor(context, door.block(), LOWER_HALF);

    context.assertTrue(
        context.getBlockState(LOWER_HALF).isOf(door.block()),
        style + " should place its lower half");
    context.assertTrue(
        context.getBlockState(LOWER_HALF.up()).get(DoorBlock.HALF) == DoubleBlockHalf.UPPER,
        style + " should place its upper half");

    final ActionResult result =
        context
            .getBlockState(LOWER_HALF)
            .onUse(
                context.getWorld(),
                DoorTestSupport.survivalPlayer(context),
                DoorTestSupport.hitOn(context, LOWER_HALF));

    if (HAND_PROOF.contains(style)) {
      context.assertTrue(
          result == ActionResult.PASS, style + " is hand proof and should pass the interaction on");
      context.assertTrue(
          !DoorTestSupport.isOpen(context, LOWER_HALF), style + " should be left to its redstone");
    } else {
      context.assertTrue(
          result == ActionResult.SUCCESS, style + " should claim a hand interaction");
      context.assertTrue(
          DoorTestSupport.isOpen(context, LOWER_HALF),
          style + " should open when a player uses it");
      context.assertTrue(
          DoorTestSupport.isOpen(context, LOWER_HALF.up()),
          style + " should carry its upper half open");
    }
    context.complete();
  }
}
