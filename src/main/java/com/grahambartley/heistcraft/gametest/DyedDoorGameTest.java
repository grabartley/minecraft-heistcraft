package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.DyedDoorBlock;
import com.grahambartley.heistcraft.block.entity.DyedAnimatedLeafBlockEntity;
import com.grahambartley.heistcraft.block.entity.DyedDoorBlockEntity;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.dye.DoorDyeing;
import com.grahambartley.heistcraft.dye.DoorDyeingRecipe;
import com.grahambartley.heistcraft.dye.DoorPainting;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.item.DyedDoorItem;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class DyedDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "dyed-doors";
  private static final int TICK_LIMIT = 40;
  private static final String STYLE = "stained_glass_door";
  private static final Direction FACING = Direction.NORTH;
  private static final int SIZE = 5;

  private static ItemStack door(final DyeColor color) {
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
    context.assertTrue(placed == ActionResult.SUCCESS, "the stained glass door should place");
    return DoorStructures.at(context.getWorld(), origin).orElseThrow();
  }

  private static void assertEveryCellIs(
      final TestContext context, final DoorStructure door, final DoorDye dye, final String when) {
    final List<BlockPos> cells =
        DoorStructureToggle.isOpen(context.getWorld(), door)
            ? door.openPositions()
            : door.positions();
    for (final BlockPos pos : cells) {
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
  public void aFiveByFiveDoorShowsOneColourOnEveryPart(final TestContext context) {
    final DoorStructure door = place(context, door(DyeColor.MAGENTA), SIZE, SIZE);

    assertEveryCellIs(context, door, DoorDye.MAGENTA, "once placed");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUndyedItemPlacesAnUndyedDoor(final TestContext context) {
    final DoorStructure door = place(context, door(null), 2, 2);

    assertEveryCellIs(context, door, DoorDye.UNDYED, "once placed");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theColourSwingsOpenAndShutWithTheDoor(final TestContext context) {
    final DoorStructure door = place(context, door(DyeColor.LIME), 3, 3);

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
    context.assertTrue(DoorStructureToggle.isOpen(context.getWorld(), door), "it should open");
    assertEveryCellIs(context, door, DoorDye.LIME, "while open");
    DoorStructureToggle.setOpen(context.getWorld(), door, false, null);
    assertEveryCellIs(context, door, DoorDye.LIME, "after closing again");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAnyPartReturnsOneDoorInItsColour(final TestContext context) {
    final DoorStructure door = place(context, door(DyeColor.CYAN), 3, 2);
    final BlockPos broken = door.posAt(2, 1);

    context
        .getBlockState(DoorTestSupport.relative(context, broken))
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
    context.assertEquals(1, drops.size(), "breaking the door should drop exactly one item");
    final ItemStack dropped = drops.get(0).getStack();
    context.assertEquals(1, dropped.getCount(), "the drop should be one door");
    context.assertTrue(
        dropped.get(DataComponentTypes.BASE_COLOR) == DyeColor.CYAN,
        "the dropped door should keep its colour");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBrokenDoorPlacesAgainInTheSameColour(final TestContext context) {
    final DoorStructure first = place(context, door(DyeColor.ORANGE), 2, 2);
    final ItemStack dropped =
        ((DyedDoorBlock) DoorTestSupport.doorNamed(STYLE))
            .droppedStack(
                context.getWorld(),
                first.origin(),
                context.getWorld().getBlockState(first.origin()));
    context.getWorld().breakBlock(first.origin(), false);

    final DoorStructure again = place(context, dropped, 2, 2);

    assertEveryCellIs(context, again, DoorDye.ORANGE, "after breaking and placing again");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theColourIsSavedWithTheChunk(final TestContext context) {
    final DoorStructure door = place(context, door(DyeColor.BROWN), 1, 2);
    final DyedDoorBlockEntity saved =
        (DyedDoorBlockEntity) context.getWorld().getBlockEntity(door.posAt(0, 1));
    final NbtCompound nbt = saved.createNbt(context.getWorld().getRegistryManager());

    final DyedDoorBlockEntity loaded =
        new DyedDoorBlockEntity(
            door.posAt(0, 1), context.getWorld().getBlockState(door.posAt(0, 1)));
    loaded.read(nbt, context.getWorld().getRegistryManager());

    context.assertTrue(loaded.dye() == DoorDye.BROWN, "the colour should survive a save and load");

    final DyedDoorBlockEntity onClient =
        new DyedDoorBlockEntity(
            door.posAt(0, 1), context.getWorld().getBlockState(door.posAt(0, 1)));
    onClient.read(
        saved.toInitialChunkDataNbt(context.getWorld().getRegistryManager()),
        context.getWorld().getRegistryManager());
    context.assertTrue(
        onClient.dye() == DoorDye.BROWN, "clients should be handed the colour to pick the block");

    final DyedAnimatedLeafBlockEntity controller =
        (DyedAnimatedLeafBlockEntity) context.getWorld().getBlockEntity(door.origin());
    final DyedAnimatedLeafBlockEntity controllerOnClient =
        new DyedAnimatedLeafBlockEntity(
            door.origin(), context.getWorld().getBlockState(door.origin()));
    controllerOnClient.read(
        controller.toInitialChunkDataNbt(context.getWorld().getRegistryManager()),
        context.getWorld().getRegistryManager());
    context.assertTrue(
        controllerOnClient.dye() == DoorDye.BROWN,
        "clients should be handed the colour the leaf is drawn in");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pickingTheBlockGivesTheDoorInItsColour(final TestContext context) {
    final DoorStructure door = place(context, door(DyeColor.PINK), 1, 2);
    final BlockPos top = door.posAt(0, 1);

    final ItemStack picked =
        context
            .getWorld()
            .getBlockState(top)
            .getBlock()
            .getPickStack(context.getWorld(), top, context.getWorld().getBlockState(top));

    context.assertTrue(
        picked.get(DataComponentTypes.BASE_COLOR) == DyeColor.PINK,
        "picking any part should give the door in its colour");
    context.complete();
  }

  private static Optional<RecipeEntry<CraftingRecipe>> dyeingMatch(
      final TestContext context, final CraftingRecipeInput grid) {
    return context
        .getWorld()
        .getRecipeManager()
        .getFirstMatch(RecipeType.CRAFTING, grid, context.getWorld())
        .filter(entry -> entry.value() instanceof DoorDyeingRecipe);
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void craftingWithADyeColoursTheDoorAndUsesTheDye(final TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(ItemStack.EMPTY, door(null), new ItemStack(Items.RED_DYE));

    final RecipeEntry<CraftingRecipe> recipe = dyeingMatch(context, grid).orElseThrow();
    final ItemStack crafted = recipe.value().craft(grid, context.getWorld().getRegistryManager());

    context.assertTrue(
        crafted.isOf(DoorTestSupport.doorNamed(STYLE).asItem()), "it is the same door");
    context.assertEquals(1, crafted.getCount(), "dyeing yields the one door it was given");
    context.assertTrue(
        crafted.get(DataComponentTypes.BASE_COLOR) == DyeColor.RED, "the door takes the dye");
    context.assertTrue(
        recipe.value().getRemainder(grid).stream().allMatch(ItemStack::isEmpty),
        "neither the dye nor the door should be handed back");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void dyeingAgainReplacesTheColour(final TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(door(DyeColor.YELLOW), new ItemStack(Items.BLUE_DYE));

    final ItemStack crafted =
        dyeingMatch(context, grid)
            .orElseThrow()
            .value()
            .craft(grid, context.getWorld().getRegistryManager());

    context.assertTrue(
        crafted.get(DataComponentTypes.BASE_COLOR) == DyeColor.BLUE,
        "a second dye should replace the first");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void onlyOneDoorAndOneDyeMakeADyeing(final TestContext context) {
    final ItemStack door = door(null);
    final ItemStack red = new ItemStack(Items.RED_DYE);
    final List<List<ItemStack>> grids =
        List.of(
            List.of(door.copy()),
            List.of(red.copy()),
            List.of(door.copy(), red.copy(), new ItemStack(Items.BLUE_DYE)),
            List.of(door.copy(), door.copy(), red.copy()),
            List.of(door.copy(), red.copy(), new ItemStack(Items.STICK)),
            List.of(new ItemStack(Items.OAK_DOOR), red.copy()));
    for (final List<ItemStack> grid : grids) {
      context.assertTrue(DoorDyeing.of(grid).isEmpty(), "nothing should dye from " + grid);
      context.assertTrue(
          dyeingMatch(context, CraftingRecipeInput.create(grid.size(), 1, grid)).isEmpty(),
          "the crafting grid should not offer a dyeing for " + grid);
    }
    context.assertTrue(
        DoorDyeing.of(List.of(new ItemStack(door.getItem(), 3), red))
                .orElseThrow()
                .result()
                .getCount()
            == 1,
        "a stack of doors still dyes into one door");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theTooltipNamesTheColour(final TestContext context) {
    final List<Text> undyed = new ArrayList<>();
    final List<Text> green = new ArrayList<>();
    final DyedDoorItem item = (DyedDoorItem) door(null).getItem();

    item.appendTooltip(door(null), Item.TooltipContext.DEFAULT, undyed, TooltipType.BASIC);
    item.appendTooltip(door(DyeColor.GREEN), Item.TooltipContext.DEFAULT, green, TooltipType.BASIC);

    context.assertEquals(
        DoorTestSupport.english(DyedDoorItem.UNDYED_KEY), undyed.get(0).getString(), "undyed text");
    context.assertEquals("Green", green.get(0).getString(), "the colour should be named");
    context.complete();
  }
}
