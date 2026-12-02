package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.registry.DoorItemGroup;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class ModDoorsGameTest implements FabricGameTest {

  private static final String BATCH = "door-registration";
  private static final int TICK_LIMIT = 20;

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyDefinedDoorWasRegistered(TestContext context) {
    context.assertTrue(
        ModDoors.doors().size() == ModDoors.DEFINITIONS.size(),
        "Every definition should have produced exactly one registered door");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyRegisteredDoorResolvesByIdentifier(TestContext context) {
    for (final RegisteredDoor door : ModDoors.doors()) {
      context.assertTrue(
          Registries.BLOCK.get(door.id()) == door.block(),
          "Block " + door.id() + " should resolve to the door that was registered");
      context.assertTrue(
          Registries.ITEM.get(door.id()) == door.item(),
          "Item " + door.id() + " should resolve to the door item that was registered");
      context.assertTrue(
          door.item().getBlock() == door.block(),
          "Item " + door.id() + " should place the block it was registered alongside");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theCreativeTabIsRegisteredAndListsEveryDoor(TestContext context) {
    context.assertTrue(
        Registries.ITEM_GROUP.get(DoorItemGroup.ID) != null,
        "The HeistCraft creative tab should be registered");
    context.assertTrue(
        DoorItemGroup.entries(ModDoors.doors(), LockItems.all()).size()
            == ModDoors.doors().size() + LockItems.all().size(),
        "The creative tab should list every registered door and lock item");
    context.complete();
  }
}
