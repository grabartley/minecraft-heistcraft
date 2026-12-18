package com.grahambartley.heistcraft.gametest.gunsmith;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.GunsmithBenchBlock;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithTab;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadMode;
import com.grahambartley.shared.guns.data.GunData;
import com.grahambartley.shared.guns.data.GunSpec;
import com.grahambartley.shared.guns.data.ItemMatch;
import com.grahambartley.shared.guns.data.ModSpec;
import com.grahambartley.shared.guns.data.StatChanges;
import com.grahambartley.shared.guns.state.GunComponents;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class GunsmithBenchGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "gunsmith-bench";
  private static final BlockPos BENCH = new BlockPos(2, 1, 2);
  private static final int FIRST_STORAGE_SLOT = 9;

  private static ServerPlayerEntity player(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(BENCH.south()));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 180.0f, 0.0f);
    player.getInventory().clear();
    return player;
  }

  private static GunsmithScreenHandler bench(
      final TestContext context, final ServerPlayerEntity player, final GunData data) {
    context.setBlockState(BENCH, Gunsmithing.bench().getDefaultState());
    final GunsmithScreenHandler handler =
        new GunsmithScreenHandler(
            0,
            player.getInventory(),
            ScreenHandlerContext.create(context.getWorld(), context.getAbsolutePos(BENCH)),
            () -> data,
            new ArrayPropertyDelegate(3));
    player.currentScreenHandler = handler;
    return handler;
  }

  private static GunsmithScreenHandler bench(
      final TestContext context, final ServerPlayerEntity player) {
    return bench(context, player, new GunData(Map.of(), Map.of(), Map.of()));
  }

  private static void put(
      final GunsmithScreenHandler handler, final int slot, final ItemStack stack) {
    handler.getSlot(slot).setStack(stack);
  }

  private static void grid(final GunsmithScreenHandler handler, final Item... items) {
    for (int index = 0; index < items.length; index++) {
      put(handler, GunsmithScreenHandler.GRID_START + index, new ItemStack(items[index]));
    }
  }

  private static ItemStack slot(final GunsmithScreenHandler handler, final int slot) {
    return handler.getSlot(slot).getStack();
  }

  private static int carried(final ServerPlayerEntity player, final Item item) {
    final PlayerInventory inventory = player.getInventory();
    int count = 0;
    for (int index = 0; index < inventory.size(); index++) {
      if (inventory.getStack(index).isOf(item)) {
        count += inventory.getStack(index).getCount();
      }
    }
    return count;
  }

  private static int droppedAt(final TestContext context, final BlockPos where, final Item item) {
    return context
        .getWorld()
        .getEntitiesByClass(ItemEntity.class, new Box(where).expand(2.0), drop -> true)
        .stream()
        .filter(drop -> drop.getStack().isOf(item))
        .mapToInt(drop -> drop.getStack().getCount())
        .sum();
  }

  private static GunData pistolTakingAScope() {
    final GunSpec pistol =
        GunSpec.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"feed\":\"by_hand\",\"ammo\":\"minecraft:arrow\","
                        + "\"reload_steps\":[{\"name\":\"load\",\"action\":\"insert_round\"}],"
                        + "\"stats\":{\"true_range\":10,\"spent_range\":20},"
                        + "\"mod_slots\":{\"optic\":[\"minecraft:spyglass\",\"minecraft:glass_pane\"],\"finish\":[]}}"))
            .getOrThrow();
    return new GunData(
        Map.of(Gunsmithing.id(Firearm.SERVICE_PISTOL.id()), pistol),
        Map.of(),
        Map.of(
            Identifier.of("heistcraft", "test_scope"),
            new ModSpec(
                ItemMatch.item(Identifier.ofVanilla("spyglass")),
                GunModSlots.OPTIC,
                StatChanges.NONE,
                Optional.empty()),
            Identifier.of("heistcraft", "test_lens"),
            new ModSpec(
                ItemMatch.item(Identifier.ofVanilla("glass_pane")),
                GunModSlots.OPTIC,
                StatChanges.NONE,
                Optional.empty())));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aPlacedBenchFacesThePlayerWhoPlacedIt(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    player.setYaw(90.0f);
    context.useStackOnBlock(
        player, new ItemStack(Gunsmithing.benchItem()), BENCH.down(), Direction.UP);
    context.checkBlockState(
        BENCH,
        state ->
            state.isOf(Gunsmithing.bench())
                && state.get(GunsmithBenchBlock.FACING) == Direction.EAST,
        () -> "A bench placed by a player looking west should face east, toward them");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void usingTheBenchOpensTheGunsmithMenu(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    context.setBlockState(BENCH, Gunsmithing.bench().getDefaultState());
    context.useBlock(BENCH, player);
    context.assertTrue(
        player.currentScreenHandler instanceof GunsmithScreenHandler,
        "Using the bench should open the Gunsmith's Bench menu");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void assemblingUsesOneOfEachPartInTheGrid(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    grid(
        handler,
        Gunsmithing.part(GunPart.FRAME),
        Gunsmithing.part(GunPart.SHORT_BARREL),
        Gunsmithing.part(GunPart.TRIGGER_GROUP));
    put(
        handler,
        GunsmithScreenHandler.GRID_START + 1,
        new ItemStack(Gunsmithing.part(GunPart.SHORT_BARREL), 2));
    final Item pistol = Gunsmithing.gun(Firearm.POCKET_PISTOL);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.ASSEMBLE_RESULT).isOf(pistol),
        "A frame, short barrel and trigger group should show a pocket pistol");
    handler.quickMove(player, GunsmithScreenHandler.ASSEMBLE_RESULT);
    context.assertTrue(carried(player, pistol) == 1, "Taking the result gives one pocket pistol");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.GRID_START).isEmpty()
            && slot(handler, GunsmithScreenHandler.GRID_START + 2).isEmpty(),
        "The frame and trigger group should be used up");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.GRID_START + 1).getCount() == 1,
        "Only one of the two short barrels should be used");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.ASSEMBLE_RESULT).isEmpty(),
        "One barrel alone makes nothing");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void makingAMagazineGivesTheGunBack(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final Item pistol = Gunsmithing.gun(Firearm.SERVICE_PISTOL);
    grid(handler, pistol, Items.IRON_INGOT, Items.IRON_INGOT);
    final ItemStack worn = slot(handler, GunsmithScreenHandler.GRID_START);
    worn.set(DataComponentTypes.DAMAGE, 7);
    worn.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Old Faithful"));
    final ItemStack before = worn.copy();
    final Item magazine = Gunsmithing.magazine(Firearm.SERVICE_PISTOL).orElseThrow();
    handler.quickMove(player, GunsmithScreenHandler.ASSEMBLE_RESULT);
    context.assertTrue(carried(player, magazine) == 1, "The player should get one magazine");
    context.assertTrue(
        ItemStack.areEqual(slot(handler, GunsmithScreenHandler.GRID_START), before),
        "The same service pistol, with its wear and name, should stay in the grid");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.GRID_START + 1).isEmpty()
            && slot(handler, GunsmithScreenHandler.GRID_START + 2).isEmpty(),
        "The iron ingots should be used up");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGridMatchingOneRecipeListsOnlyThatRecipe(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    grid(handler, Items.IRON_NUGGET, Items.IRON_NUGGET);
    context.assertTrue(handler.matches().size() == 1, "Two iron nuggets match only the spring");
    context.assertFalse(
        handler.onButtonClick(player, GunsmithScreenHandler.PICK_BUTTON + 1),
        "Picking a recipe the grid does not match should be refused");
    context.assertTrue(handler.picked() == 0, "The listed recipe should stay picked");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.ASSEMBLE_RESULT).isOf(Gunsmithing.part(GunPart.SPRING)),
        "The result should be the spring");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void loadingPistolRoundsUsesTheWholeBatch(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    handler.onButtonClick(player, GunsmithTab.LOAD.ordinal());
    put(handler, GunsmithScreenHandler.LOAD_START, new ItemStack(Items.COPPER_INGOT, 2));
    put(handler, GunsmithScreenHandler.LOAD_START + 1, new ItemStack(Items.GUNPOWDER, 2));
    put(handler, GunsmithScreenHandler.LOAD_START + 2, new ItemStack(Items.IRON_NUGGET, 3));
    final ItemStack shown = slot(handler, GunsmithScreenHandler.LOAD_RESULT);
    context.assertTrue(
        shown.isOf(Gunsmithing.round(Round.PISTOL)) && shown.getCount() == 12,
        "Pistol mode should show 12 pistol rounds");
    handler.quickMove(player, GunsmithScreenHandler.LOAD_RESULT);
    context.assertTrue(
        carried(player, Gunsmithing.round(Round.PISTOL)) == 12, "The player gets 12 rounds");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.LOAD_START).getCount() == 1
            && slot(handler, GunsmithScreenHandler.LOAD_START + 1).getCount() == 1
            && slot(handler, GunsmithScreenHandler.LOAD_START + 2).getCount() == 1,
        "One casing, one powder and two nuggets should be used");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void theModeButtonSwitchesToRifleRounds(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GunsmithScreenHandler.LOAD_START, new ItemStack(Items.COPPER_INGOT));
    put(handler, GunsmithScreenHandler.LOAD_START + 1, new ItemStack(Items.GUNPOWDER));
    put(handler, GunsmithScreenHandler.LOAD_START + 2, new ItemStack(Items.IRON_NUGGET, 2));
    context.assertTrue(
        handler.onButtonClick(player, GunsmithScreenHandler.MODE_BUTTON),
        "The mode button should be accepted");
    final ItemStack shown = slot(handler, GunsmithScreenHandler.LOAD_RESULT);
    context.assertTrue(handler.mode() == LoadMode.RIFLE, "The bench should be in rifle mode");
    context.assertTrue(
        shown.isOf(Gunsmithing.round(Round.RIFLE)) && shown.getCount() == 6,
        "Rifle mode should show 6 rifle rounds from the same inputs");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aModifierConvertsTheRoundsInTheBulletSlot(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(
        handler,
        GunsmithScreenHandler.LOAD_START + 2,
        new ItemStack(Gunsmithing.round(Round.PISTOL), 30));
    put(handler, GunsmithScreenHandler.LOAD_START + 3, new ItemStack(Items.FLINT, 2));
    final Item hollow = Gunsmithing.round(Round.HOLLOW_POINT_PISTOL);
    final ItemStack shown = slot(handler, GunsmithScreenHandler.LOAD_RESULT);
    context.assertTrue(
        shown.isOf(hollow) && shown.getCount() == 24,
        "Flint should convert up to 24 pistol rounds into hollow points");
    handler.quickMove(player, GunsmithScreenHandler.LOAD_RESULT);
    context.assertTrue(carried(player, hollow) == 24, "The player gets 24 hollow points");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.LOAD_START + 2).getCount() == 6
            && slot(handler, GunsmithScreenHandler.LOAD_START + 3).getCount() == 1,
        "24 rounds and one flint should be used");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void roundsBesideAMagazineFillIt(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final ItemStack magazine =
        new ItemStack(Gunsmithing.magazine(Firearm.SERVICE_PISTOL).orElseThrow());
    put(handler, GunsmithScreenHandler.MAGAZINE, magazine);
    put(handler, GunsmithScreenHandler.ROUNDS, new ItemStack(Gunsmithing.round(Round.PISTOL), 20));
    final int capacity = Firearm.SERVICE_PISTOL.magazineCapacity();
    context.assertTrue(
        GunComponents.magazine(slot(handler, GunsmithScreenHandler.MAGAZINE)).count() == capacity,
        "The magazine should hold " + capacity + " rounds");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.ROUNDS).getCount() == 20 - capacity,
        "The rounds that did not fit should stay in the rounds slot");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingAModOntoAGunFitsIt(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player, pistolTakingAScope());
    handler.onButtonClick(player, GunsmithTab.MODIFY.ordinal());
    put(handler, GunsmithScreenHandler.GUN, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    player.getInventory().setStack(FIRST_STORAGE_SLOT, new ItemStack(Items.SPYGLASS));
    handler.quickMove(player, GunsmithScreenHandler.INVENTORY_START);
    final int optic = GunModSlots.ALL.indexOf(GunModSlots.OPTIC);
    context.assertTrue(
        handler.mods().getStack(optic).isOf(Items.SPYGLASS), "The spyglass should sit as optic");
    context.assertTrue(carried(player, Items.SPYGLASS) == 0, "The spyglass leaves the inventory");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingAFittedModTakesItOff(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player, pistolTakingAScope());
    handler.onButtonClick(player, GunsmithTab.MODIFY.ordinal());
    put(handler, GunsmithScreenHandler.GUN, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    final int optic = GunModSlots.ALL.indexOf(GunModSlots.OPTIC);
    handler.mods().setStack(optic, new ItemStack(Items.SPYGLASS));
    handler.quickMove(player, GunsmithScreenHandler.MODS_START + optic);
    context.assertTrue(handler.mods().getStack(optic).isEmpty(), "The optic slot should be empty");
    context.assertTrue(
        carried(player, Items.SPYGLASS) == 1, "The spyglass goes back to the player");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingInTheLoadTabFindsTheRightSlot(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    handler.onButtonClick(player, GunsmithTab.LOAD.ordinal());
    player.getInventory().setStack(FIRST_STORAGE_SLOT, new ItemStack(Items.GUNPOWDER, 5));
    handler.quickMove(player, GunsmithScreenHandler.INVENTORY_START);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.LOAD_START + 1).isOf(Items.GUNPOWDER),
        "Gunpowder should go to the powder slot");
    final Item magazine = Gunsmithing.magazine(Firearm.CARBINE).orElseThrow();
    player.getInventory().setStack(FIRST_STORAGE_SLOT, new ItemStack(magazine));
    handler.quickMove(player, GunsmithScreenHandler.INVENTORY_START);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.MAGAZINE).isOf(magazine),
        "A magazine should go to the magazine slot");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void closingTheBenchGivesEveryItemBack(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final List<Item> left =
        List.of(Items.IRON_INGOT, Items.GUNPOWDER, Gunsmithing.gun(Firearm.REVOLVER));
    put(handler, GunsmithScreenHandler.GRID_START + 4, new ItemStack(left.get(0)));
    put(handler, GunsmithScreenHandler.LOAD_START + 1, new ItemStack(left.get(1)));
    put(handler, GunsmithScreenHandler.GUN, new ItemStack(left.get(2)));
    handler.onClosed(player);
    for (final Item item : left) {
      context.assertTrue(carried(player, item) == 1, item + " should be back with the player");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void roundsTheMagazineCannotTakeGoToTheBulletSlot(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    handler.onButtonClick(player, GunsmithTab.LOAD.ordinal());
    put(
        handler,
        GunsmithScreenHandler.MAGAZINE,
        new ItemStack(Gunsmithing.magazine(Firearm.CARBINE).orElseThrow()));
    player
        .getInventory()
        .setStack(FIRST_STORAGE_SLOT, new ItemStack(Gunsmithing.round(Round.PISTOL), 10));
    handler.quickMove(player, GunsmithScreenHandler.INVENTORY_START);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.ROUNDS).isEmpty(),
        "Pistol rounds should not go beside a carbine magazine");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.LOAD_START + 2).getCount() == 10,
        "Pistol rounds should go to the bullet slot instead");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aBatchThatDoesNotFitIsDroppedNotLost(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final PlayerInventory inventory = player.getInventory();
    for (int index = 0; index < PlayerInventory.MAIN_SIZE; index++) {
      inventory.setStack(index, new ItemStack(Items.DIRT, 64));
    }
    final Item round = Gunsmithing.round(Round.PISTOL);
    inventory.setStack(FIRST_STORAGE_SLOT, new ItemStack(round, 60));
    put(handler, GunsmithScreenHandler.LOAD_START, new ItemStack(Items.COPPER_INGOT));
    put(handler, GunsmithScreenHandler.LOAD_START + 1, new ItemStack(Items.GUNPOWDER));
    put(handler, GunsmithScreenHandler.LOAD_START + 2, new ItemStack(Items.IRON_NUGGET, 2));
    handler.onSlotClick(GunsmithScreenHandler.LOAD_RESULT, 0, SlotActionType.QUICK_MOVE, player);
    context.assertTrue(carried(player, round) == 64, "4 of the 12 rounds fit in the inventory");
    context.assertTrue(
        droppedAt(context, player.getBlockPos(), round) == 8,
        "The other 8 rounds should be dropped");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.LOAD_START + 2).isEmpty(),
        "The batch's nuggets should be used");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void collectingAStackSkipsTheTabsThatAreHidden(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GunsmithScreenHandler.GRID_START, new ItemStack(Items.IRON_INGOT, 5));
    handler.onButtonClick(player, GunsmithTab.LOAD.ordinal());
    player.getInventory().setStack(FIRST_STORAGE_SLOT, new ItemStack(Items.IRON_INGOT));
    handler.onSlotClick(GunsmithScreenHandler.INVENTORY_START, 0, SlotActionType.PICKUP, player);
    handler.onSlotClick(
        GunsmithScreenHandler.INVENTORY_START, 0, SlotActionType.PICKUP_ALL, player);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.GRID_START).getCount() == 5,
        "A double click on the Load tab should leave the hidden Assemble grid alone");
    context.assertTrue(
        handler.getCursorStack().getCount() == 1, "Only the picked up ingot is held");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void theBenchRecipeCraftsTheBench(final TestContext context) {
    final ItemStack iron = new ItemStack(Items.IRON_INGOT);
    final ItemStack plank = new ItemStack(Items.OAK_PLANKS);
    final CraftingRecipeInput grid =
        CraftingRecipeInput.create(
            3,
            3,
            List.of(
                iron,
                iron,
                iron,
                plank,
                new ItemStack(Items.SMITHING_TABLE),
                plank,
                plank,
                plank,
                plank));
    final ItemStack made =
        context
            .getWorld()
            .getRecipeManager()
            .getFirstMatch(RecipeType.CRAFTING, grid, context.getWorld())
            .map(entry -> entry.value().craft(grid, context.getWorld().getRegistryManager()))
            .orElse(ItemStack.EMPTY);
    context.assertTrue(
        made.isOf(Gunsmithing.benchItem()) && made.getCount() == 1,
        "Iron, planks and a smithing table should craft one Gunsmith's Bench");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aBrokenBenchDropsItself(final TestContext context) {
    context.setBlockState(BENCH, Gunsmithing.bench().getDefaultState());
    context.assertTrue(
        context.getBlockState(BENCH).isIn(BlockTags.AXE_MINEABLE), "An axe should mine the bench");
    context.getWorld().breakBlock(context.getAbsolutePos(BENCH), true);
    context.assertTrue(
        droppedAt(context, context.getAbsolutePos(BENCH), Gunsmithing.benchItem()) == 1,
        "A broken bench should drop one bench");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void clickingAModOntoAFittedOneSwapsThem(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player, pistolTakingAScope());
    handler.onButtonClick(player, GunsmithTab.MODIFY.ordinal());
    put(handler, GunsmithScreenHandler.GUN, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    final int optic = GunModSlots.ALL.indexOf(GunModSlots.OPTIC);
    final int opticSlot = GunsmithScreenHandler.MODS_START + optic;
    handler.setCursorStack(new ItemStack(Items.SPYGLASS));
    handler.onSlotClick(opticSlot, 0, SlotActionType.PICKUP, player);
    context.assertTrue(
        handler.mods().getStack(optic).isOf(Items.SPYGLASS) && handler.getCursorStack().isEmpty(),
        "Clicking the spyglass onto the empty optic slot should fit it");
    handler.setCursorStack(new ItemStack(Items.GLASS_PANE));
    handler.onSlotClick(opticSlot, 0, SlotActionType.PICKUP, player);
    final ItemStack fitted = handler.mods().getStack(optic);
    final ItemStack held = handler.getCursorStack();
    context.assertTrue(
        fitted.isOf(Items.GLASS_PANE) && fitted.getCount() == 1,
        "The glass pane should now be the optic");
    context.assertTrue(
        held.isOf(Items.SPYGLASS) && held.getCount() == 1,
        "The spyglass should come back on the cursor, once");
    context.complete();
  }
}
