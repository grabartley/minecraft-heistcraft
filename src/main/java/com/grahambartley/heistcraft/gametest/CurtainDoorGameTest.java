package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.entity.DyedSlidingDoorBlockEntity;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.dye.DoorDyeingRecipe;
import com.grahambartley.heistcraft.dye.DoorPainting;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class CurtainDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = PartingTestSupport.TEMPLATE;
  private static final String BATCH = "curtains";
  private static final int TICK_LIMIT = 60;
  private static final String STYLE = PartingTestSupport.CURTAIN;
  private static final Direction FACING = PartingTestSupport.FACING;

  private static ItemStack curtain(final DyeColor color) {
    final ItemStack stack = new ItemStack(DoorTestSupport.doorNamed(STYLE));
    if (color != null) {
      stack.set(DataComponentTypes.BASE_COLOR, color);
    }
    return stack;
  }

  private static DoorStructure place(
      final TestContext context, final ItemStack stack, final int width, final int height) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, width, height));
    final ActionResult placed = DoorTestSupport.placeDoorItem(context, stack, origin, FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, "the curtain should place");
    return DoorStructures.at(context.getWorld(), origin).orElseThrow();
  }

  private static void assertEveryCellIs(
      final TestContext context, final DoorStructure door, final DoorDye dye, final String when) {
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          DoorPainting.dyeAt(context.getWorld(), pos) == dye,
          "every part should show "
              + dye.asString()
              + " "
              + when
              + ", but "
              + pos
              + " shows "
              + DoorPainting.dyeAt(context.getWorld(), pos).asString());
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFiveByFiveCurtainShowsOneColourOnEveryPart(final TestContext context) {
    final DoorStructure door = place(context, curtain(DyeColor.RED), 5, 5);

    assertEveryCellIs(context, door, DoorDye.RED, "once placed");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUndyedCurtainIsUndyedOnEveryPart(final TestContext context) {
    final DoorStructure door = place(context, curtain(null), 3, 2);

    assertEveryCellIs(context, door, DoorDye.UNDYED, "once placed");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theColourStaysWhileTheCurtainParts(final TestContext context) {
    final DoorStructure door = place(context, curtain(DyeColor.BLUE), 2, 2);
    PartingTestSupport.interact(context, STYLE, door.origin());

    context.runAtTick(
        PartingTestSupport.fullTravelTicks(context, door) + 3,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true), "the curtain should part");
          assertEveryCellIs(context, door, DoorDye.BLUE, "while parted");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAnyPartReturnsOneCurtainInItsColour(final TestContext context) {
    final DoorStructure door = place(context, curtain(DyeColor.GREEN), 3, 2);
    final BlockPos broken = door.posAt(2, 1);

    context
        .getWorld()
        .getBlockState(broken)
        .getBlock()
        .onBreak(
            context.getWorld(),
            broken,
            context.getWorld().getBlockState(broken),
            DoorTestSupport.survivalPlayer(context));

    final List<ItemEntity> drops =
        context
            .getWorld()
            .getEntitiesByClass(ItemEntity.class, new Box(door.origin()).expand(4), item -> true);
    context.assertEquals(1, drops.size(), "breaking the curtain should drop exactly one item");
    context.assertTrue(
        drops.get(0).getStack().get(DataComponentTypes.BASE_COLOR) == DyeColor.GREEN,
        "the dropped curtain should keep its colour");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pickingAnyPartGivesTheCurtainInItsColour(final TestContext context) {
    final DoorStructure door = place(context, curtain(DyeColor.PURPLE), 2, 2);
    for (final BlockPos pos : door.positions()) {
      final ItemStack picked =
          context
              .getWorld()
              .getBlockState(pos)
              .getBlock()
              .getPickStack(context.getWorld(), pos, context.getWorld().getBlockState(pos));
      context.assertTrue(
          picked.get(DataComponentTypes.BASE_COLOR) == DyeColor.PURPLE,
          "picking " + pos + " should give the curtain in its colour");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theColourIsSavedWithTheChunk(final TestContext context) {
    final DoorStructure door = place(context, curtain(DyeColor.YELLOW), 1, 2);
    final DyedSlidingDoorBlockEntity saved =
        (DyedSlidingDoorBlockEntity) context.getWorld().getBlockEntity(door.origin());
    final NbtCompound nbt = saved.createNbt(context.getWorld().getRegistryManager());

    final DyedSlidingDoorBlockEntity loaded =
        new DyedSlidingDoorBlockEntity(
            door.origin(), context.getWorld().getBlockState(door.origin()));
    loaded.read(nbt, context.getWorld().getRegistryManager());

    context.assertTrue(loaded.dye() == DoorDye.YELLOW, "the colour should survive a save and load");
    context.assertTrue(
        loaded.structure().isPresent(), "the panel's structure should survive alongside it");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCurtainIsDyedLikeAnyDyedDoor(final TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(curtain(DyeColor.WHITE), new ItemStack(Items.BLACK_DYE));

    final ItemStack crafted =
        context
            .getWorld()
            .getRecipeManager()
            .getFirstMatch(RecipeType.CRAFTING, grid, context.getWorld())
            .filter(entry -> entry.value() instanceof DoorDyeingRecipe)
            .orElseThrow()
            .value()
            .craft(grid, context.getWorld().getRegistryManager());

    context.assertTrue(
        crafted.isOf(DoorTestSupport.doorNamed(STYLE).asItem()), "it is still a curtain");
    context.assertTrue(
        crafted.get(DataComponentTypes.BASE_COLOR) == DyeColor.BLACK, "the curtain takes the dye");
    context.complete();
  }
}
