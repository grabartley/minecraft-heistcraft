package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.door.DoorPathing;
import com.grahambartley.heistcraft.registry.ModDoors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class DoorPathingGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "door-pathing";

  private static Block blockNamed(final String name) {
    return ModDoors.doors().stream()
        .filter(door -> door.name().equals(name))
        .findFirst()
        .orElseThrow()
        .block();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void villagersRouteAroundADoorTheyWillNotOpen(final TestContext context) {
    context.assertTrue(
        DoorPathing.nodeFor(
                blockNamed("roller_shutter_door").getDefaultState(), PathNodeType.DOOR_WOOD_CLOSED)
            == PathNodeType.BLOCKED,
        "a roller shutter should read as a wall to a villager");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void villagersStillPathThroughADoorTheyOpen(final TestContext context) {
    context.assertTrue(
        DoorPathing.nodeFor(
                blockNamed("barn_door").getDefaultState(), PathNodeType.DOOR_WOOD_CLOSED)
            == PathNodeType.DOOR_WOOD_CLOSED,
        "a barn door should stay a door to a villager");
    context.complete();
  }
}
