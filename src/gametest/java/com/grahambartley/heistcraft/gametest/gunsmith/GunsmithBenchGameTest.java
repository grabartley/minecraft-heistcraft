package com.grahambartley.heistcraft.gametest.gunsmith;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.GunsmithBenchBlock;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.common.SynchronizeTagsS2CPacket;
import net.minecraft.network.packet.s2c.play.SynchronizeRecipesS2CPacket;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class GunsmithBenchGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "gunsmith-bench";
  private static final BlockPos BENCH = new BlockPos(2, 1, 2);
  private static final int FIRST_STORAGE_SLOT = 9;
  private static final int GRID = GunsmithScreenHandler.GRID_START;

  private static ServerPlayerEntity player(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(BENCH.south()));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 180.0f, 0.0f);
    player.getInventory().clear();
    return player;
  }

  private static GunsmithScreenHandler bench(
      final TestContext context, final ServerPlayerEntity player) {
    context.setBlockState(BENCH, Gunsmithing.bench().getDefaultState());
    final GunsmithScreenHandler handler =
        new GunsmithScreenHandler(
            0,
            player.getInventory(),
            ScreenHandlerContext.create(context.getWorld(), context.getAbsolutePos(BENCH)));
    player.currentScreenHandler = handler;
    return handler;
  }

  private static void put(
      final GunsmithScreenHandler handler, final int slot, final ItemStack stack) {
    handler.getSlot(slot).setStack(stack);
  }

  private static void grid(final GunsmithScreenHandler handler, final Item... items) {
    for (int index = 0; index < items.length; index++) {
      put(handler, GRID + index, new ItemStack(items[index]));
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

  private static UUID identityOf(final ServerPlayerEntity player, final Item item) {
    return player.getInventory().main.stream()
        .filter(stack -> stack.isOf(item))
        .findFirst()
        .flatMap(LockIdentity::of)
        .orElseThrow();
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

  private static ItemStack result(final GunsmithScreenHandler handler) {
    return slot(handler, GunsmithScreenHandler.RESULT);
  }

  private static ItemStack pistolWith(final ServerPlayerEntity player, final Item... mods) {
    final ItemStack gun = new ItemStack(TestPistol.ITEM);
    for (final Item mod : mods) {
      FittedMods.fit(player, gun, new ItemStack(mod)).orElseThrow();
    }
    return gun;
  }

  private static List<Item> listed(final GunsmithScreenHandler handler) {
    return handler.choices().stream().map(ItemStack::getItem).toList();
  }

  private static void roundParts(final GunsmithScreenHandler handler, final int each) {
    put(handler, GRID, new ItemStack(Items.IRON_NUGGET, each));
    put(handler, GRID + 3, new ItemStack(Items.COPPER_INGOT, each));
    put(handler, GRID + 5, new ItemStack(Items.IRON_NUGGET, each));
    put(handler, GRID + 8, new ItemStack(Items.GUNPOWDER, each));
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
    put(handler, GRID + 1, new ItemStack(Gunsmithing.part(GunPart.SHORT_BARREL), 2));
    final Item pistol = Gunsmithing.gun(Firearm.POCKET_PISTOL);
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.RESULT).isOf(pistol),
        "A frame, short barrel and trigger group should show a pocket pistol");
    context.assertTrue(
        listed(handler).equals(List.of(pistol, Gunsmithing.gun(Firearm.TRANQUILLISER_PISTOL))),
        "The tranquilliser pistol takes the same parts, so it should be listed too");
    handler.quickMove(player, GunsmithScreenHandler.RESULT);
    context.assertTrue(carried(player, pistol) == 1, "Taking the result gives one pocket pistol");
    context.assertTrue(
        slot(handler, GRID).isEmpty() && slot(handler, GRID + 2).isEmpty(),
        "The frame and trigger group should be used up");
    context.assertTrue(
        slot(handler, GRID + 1).getCount() == 1,
        "Only one of the two short barrels should be used");
    context.assertTrue(
        slot(handler, GunsmithScreenHandler.RESULT).isOf(Gunsmithing.mod(GunMod.SHORT_BARREL_KIT)),
        "The barrel left over should show only the kit it makes alone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGridMatchingOneRecipeShowsNoList(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    grid(handler, Items.IRON_NUGGET, Items.IRON_NUGGET);
    context.assertTrue(
        result(handler).isOf(Gunsmithing.part(GunPart.SPRING)), "Two iron nuggets make a spring");
    context.assertTrue(handler.choices().isEmpty(), "One match needs no list");
    context.assertFalse(
        handler.onButtonClick(player, 0), "There is nothing to pick when no list shows");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void theSameItemsListPistolAndRifleRoundsToPickFrom(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final Item pistol = Gunsmithing.round(Round.PISTOL);
    final Item rifle = Gunsmithing.round(Round.RIFLE);
    roundParts(handler, 1);
    context.assertTrue(
        listed(handler).equals(List.of(pistol, rifle)),
        "Pistol and rifle rounds should both be listed");
    context.assertTrue(
        handler.picked() == 0 && result(handler).isOf(pistol) && result(handler).getCount() == 12,
        "The first match, 12 pistol rounds, starts picked");
    context.assertTrue(handler.onButtonClick(player, 1), "Picking rifle rounds should work");
    context.assertTrue(
        handler.picked() == 1 && result(handler).isOf(rifle) && result(handler).getCount() == 6,
        "The output should change to 6 rifle rounds");
    context.assertFalse(handler.onButtonClick(player, 2), "Only listed matches can be picked");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void twoIronIngotsListTheModsTheyMakeToPickFrom(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    grid(handler, Items.IRON_INGOT, Items.IRON_INGOT);
    final Set<Item> mods =
        Set.of(Gunsmithing.mod(GunMod.FOLDING_STOCK), Gunsmithing.mod(GunMod.CHOKE));
    context.assertTrue(
        listed(handler).size() == 2 && Set.copyOf(listed(handler)).equals(mods),
        "The folding stock and the choke should both be listed");
    for (int pick = 1; pick >= 0; pick--) {
      context.assertTrue(handler.onButtonClick(player, pick), "Picking a listed mod should work");
      context.assertTrue(
          result(handler).isOf(listed(handler).get(pick)), "Each pick should make its own mod");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingTheOutputMakesAsManyOfThePickAsTheGridAllows(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    roundParts(handler, 3);
    put(handler, GRID + 8, new ItemStack(Items.GUNPOWDER, 5));
    handler.onButtonClick(player, 1);
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.QUICK_MOVE, player);
    context.assertEquals(
        carried(player, Gunsmithing.round(Round.RIFLE)), 18, "rifle rounds from three batches");
    context.assertEquals(
        carried(player, Gunsmithing.round(Round.PISTOL)),
        0,
        "pistol rounds, which were not picked");
    context.assertTrue(
        slot(handler, GRID).isEmpty()
            && slot(handler, GRID + 3).isEmpty()
            && slot(handler, GRID + 5).isEmpty()
            && slot(handler, GRID + 8).getCount() == 2,
        "Only the two spare gunpowder should be left");
    context.assertTrue(result(handler).isEmpty(), "Gunpowder alone makes nothing");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunsmith-guns-off")
  public void withGunsOffTheBenchMakesNoGunsRoundsOrMods(final TestContext context) {
    TestSettings.of(GunConfig.GUNS_ENABLED, false)
        .during(
            context,
            () -> {
              final GunsmithScreenHandler handler = bench(context, player(context));
              roundParts(handler, 1);
              context.assertTrue(result(handler).isEmpty(), "No rounds should be made");
              handler.getSlot(GRID + 8).setStack(ItemStack.EMPTY);
              handler.getSlot(GRID + 3).setStack(ItemStack.EMPTY);
              context.assertTrue(result(handler).isEmpty(), "No gun spring should be made");
              handler.getSlot(GRID + 5).setStack(ItemStack.EMPTY);
              final ItemStack worn = new ItemStack(Items.SHEARS);
              worn.setDamage(200);
              put(handler, GRID, worn);
              put(handler, GRID + 1, new ItemStack(Items.IRON_INGOT, 1));
              put(handler, GRID + 2, new ItemStack(Items.IRON_INGOT, 1));
              context.assertTrue(
                  result(handler).isOf(Items.SHEARS), "The bench should still mend other things");
            });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunsmith-guns-toggled")
  public void turningGunsOffClosesTheBenchTellsClientsAndKeepsAnAdvancementJustEarned(
      final TestContext context) {
    final ConnectedTestPlayer client =
        ConnectedTestPlayer.join(context).standingAt(context, BENCH.south());
    final ServerPlayerEntity player = client.player();
    bench(context, player);
    AdvancementTestSupport.earn(player, AdvancementTestSupport.entry(context, "root"));
    client.forgetReceived();
    TestSettings.of(GunConfig.GUNS_ENABLED, false)
        .during(
            context,
            () -> {
              context.assertFalse(
                  player.currentScreenHandler instanceof GunsmithScreenHandler,
                  "The bench should close, since its list is out of date");
              context.assertTrue(
                  client.received(SynchronizeTagsS2CPacket.class)
                      && client.received(SynchronizeRecipesS2CPacket.class),
                  "The client should be sent the tags and recipes its recipe viewer reloads on");
              context.assertTrue(
                  AdvancementTestSupport.earned(context, player, "root"),
                  "The advancement should still be earned");
            });
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aModifierConvertsUpToABatchOfRounds(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GRID + 2, new ItemStack(Gunsmithing.round(Round.PISTOL), 30));
    put(handler, GRID + 6, new ItemStack(Items.FLINT, 2));
    final Item hollow = Gunsmithing.round(Round.HOLLOW_POINT_PISTOL);
    context.assertTrue(
        result(handler).isOf(hollow) && result(handler).getCount() == 24,
        "Flint should convert up to 24 pistol rounds");
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.PICKUP, player);
    context.assertTrue(
        handler.getCursorStack().isOf(hollow) && handler.getCursorStack().getCount() == 24,
        "Clicking the output picks up 24 hollow points");
    context.assertTrue(
        slot(handler, GRID + 2).getCount() == 6 && slot(handler, GRID + 6).getCount() == 1,
        "24 rounds and one flint should be used");
    context.assertEquals(result(handler).getCount(), 6, "hollow points from the rounds left over");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aWornItemIsRebuiltWithTwoIronIngots(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final ItemStack worn = new ItemStack(Items.SHEARS);
    worn.setDamage(200);
    put(handler, GRID, worn);
    put(handler, GRID + 1, new ItemStack(Items.IRON_INGOT));
    context.assertTrue(result(handler).isEmpty(), "One ingot is not enough");
    put(handler, GRID + 2, new ItemStack(Items.IRON_INGOT));
    context.assertTrue(
        result(handler).isOf(Items.SHEARS) && !result(handler).isDamaged(),
        "Two ingots should rebuild the worn item as new");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGunAloneListsItsModsAndPickingOneTakesItOff(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final ItemStack gun = pistolWith(player, Items.SPYGLASS, Items.BUNDLE);
    put(handler, GRID + 4, gun);
    context.assertEquals(handler.choices().size(), 2, "the mods listed");
    context.assertTrue(result(handler).isEmpty(), "A gun with mods makes nothing by itself");
    final int spyglass = handler.button(listed(handler).indexOf(Items.SPYGLASS));
    context.assertTrue(handler.onButtonClick(player, spyglass), "Picking a mod works");
    context.assertFalse(
        handler.onButtonClick(player, spyglass),
        "A second click sent before the list changed should not take off another mod");
    context.assertEquals(carried(player, Items.SPYGLASS), 1, "spyglasses given back");
    context.assertTrue(
        handler.choices().size() == 1 && handler.choices().getFirst().isOf(Items.BUNDLE),
        "Only the magazine should still be listed");
    context.assertTrue(
        FittedMods.list(slot(handler, GRID + 4)).size() == 1, "The gun keeps only the magazine");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGildingKitFitsEveryGunChangesNoStatAndComesBack(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    for (final Firearm firearm : Firearm.values()) {
      player.getInventory().clear();
      final GunsmithScreenHandler handler = bench(context, player);
      final ItemStack plain = new ItemStack(Gunsmithing.gun(firearm));
      GunContents.of(plain).putIn(plain);
      player.setStackInHand(Hand.MAIN_HAND, plain.copy());
      final GunStats before = GunInfo.held(player, Hand.MAIN_HAND).orElseThrow().stats();
      final int held = handler.slots.size() - PlayerInventory.getHotbarSize();
      handler.setCursorStack(new ItemStack(UniqueItems.gildingKit()));
      handler.onSlotClick(held, 0, SlotActionType.PICKUP, player);
      context.assertTrue(
          handler.getCursorStack().isEmpty(), "Dropping a Gilding Kit on " + firearm + " fits it");
      final ItemStack gilded = player.getMainHandStack();
      context.assertTrue(
          FittedMods.list(gilded).values().stream()
              .anyMatch(mod -> mod.isOf(UniqueItems.gildingKit())),
          firearm + " should hold the kit");
      context.assertEquals(
          GunInfo.held(player, Hand.MAIN_HAND).orElseThrow().stats(),
          before,
          "stats of a gilded " + firearm);
      put(handler, GRID + 4, gilded.copy());
      player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
      context.assertTrue(handler.onButtonClick(player, handler.button(0)), "The kit comes off");
      context.assertEquals(carried(player, UniqueItems.gildingKit()), 1, "kits given back");
      context.assertTrue(
          ItemStack.areItemsAndComponentsEqual(slot(handler, GRID + 4), plain),
          firearm + " should be as it was");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aDroppedModFitsSwapsOrIsRefusedAndKeepsItsWear(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final int held = handler.slots.size() - PlayerInventory.getHotbarSize();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    final ItemStack suppressor = new ItemStack(Gunsmithing.mod(GunMod.SUPPRESSOR));
    suppressor.setDamage(40);

    handler.setCursorStack(suppressor.copy());
    handler.onSlotClick(held, 0, SlotActionType.PICKUP, player);
    context.assertTrue(handler.getCursorStack().isEmpty(), "Dropping a suppressor fits it");

    final ItemStack choke = new ItemStack(Gunsmithing.mod(GunMod.CHOKE));
    handler.setCursorStack(choke.copy());
    handler.onSlotClick(held, 0, SlotActionType.PICKUP, player);
    context.assertTrue(
        ItemStack.areItemsAndComponentsEqual(handler.getCursorStack(), choke),
        "A pistol refuses a choke, which stays on the cursor");

    handler.setCursorStack(new ItemStack(Gunsmithing.mod(GunMod.COMPENSATOR)));
    handler.onSlotClick(held, 0, SlotActionType.PICKUP, player);
    context.assertTrue(
        ItemStack.areItemsAndComponentsEqual(handler.getCursorStack(), suppressor),
        "A compensator swaps in and hands the suppressor back with its wear");

    handler.onSlotClick(held, 0, SlotActionType.PICKUP, player);
    handler.setCursorStack(ItemStack.EMPTY);
    put(handler, GRID + 4, player.getMainHandStack().copy());
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    context.assertTrue(handler.onButtonClick(player, handler.button(0)), "The mod comes off");
    context.assertTrue(
        player.getInventory().main.stream()
            .anyMatch(stack -> ItemStack.areItemsAndComponentsEqual(stack, suppressor)),
        "The bench gives the suppressor back with its wear");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGunWithCompanyInTheGridListsNoMods(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GRID, pistolWith(player, Items.SPYGLASS));
    put(handler, GRID + 1, new ItemStack(Items.STICK));
    context.assertTrue(handler.choices().isEmpty(), "The gun must be alone in the grid");
    context.assertFalse(handler.onButtonClick(player, 0), "Nothing can be taken off");
    context.assertEquals(carried(player, Items.SPYGLASS), 0, "spyglasses given back");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aGunWithModsIsNeverUsedUpByARecipe(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    grid(handler, TestPistol.ITEM, Items.BLAZE_POWDER);
    context.assertTrue(result(handler).isOf(Items.IRON_BLOCK), "A bare gun can be an ingredient");
    put(handler, GRID, pistolWith(player, Items.SPYGLASS));
    context.assertTrue(result(handler).isEmpty(), "A gun with a mod on it cannot");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void containersComeBackWhenTheirContentsAreUsed(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GRID, new ItemStack(Items.WATER_BUCKET));
    put(handler, GRID + 1, new ItemStack(Items.HONEY_BOTTLE, 3));
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.PICKUP, player);
    context.assertTrue(
        slot(handler, GRID).isOf(Items.BUCKET) && slot(handler, GRID).getCount() == 1,
        "The empty bucket should be left in its slot");
    context.assertTrue(
        slot(handler, GRID + 1).isOf(Items.HONEY_BOTTLE) && slot(handler, GRID + 1).getCount() == 2,
        "Two honey bottles should be left in their slot");
    context.assertEquals(
        carried(player, Items.GLASS_BOTTLE), 1, "empty bottles given to the player");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aToolUsedInARecipeComesBackMoreWorn(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final ItemStack cutters = new ItemStack(TestCutters.ITEM);
    cutters.setDamage(40);
    put(handler, GRID, cutters);
    put(handler, GRID + 1, new ItemStack(Items.WHITE_WOOL, 2));
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.QUICK_MOVE, player);
    context.assertEquals(carried(player, Items.STRING), 2, "string from two wool");
    context.assertTrue(
        slot(handler, GRID).isOf(TestCutters.ITEM), "The cutters should be left in their slot");
    context.assertEquals(slot(handler, GRID).getDamage(), 42, "damage after two batches");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aShiftClickedLockComesWithOneKeyThatFitsIt(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GRID, new ItemStack(Items.CHAIN));
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.QUICK_MOVE, player);
    final Item key = LockItems.key(LockMetal.IRON);
    context.assertEquals(carried(player, key), 1, "keys given with the lock");
    context.assertEquals(
        identityOf(player, key),
        identityOf(player, LockItems.lock(LockMetal.IRON)),
        "the key's lock");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingMakesEveryFixedBatchTheRoundsAllow(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    put(handler, GRID, new ItemStack(Gunsmithing.round(Round.RIFLE), 30));
    put(handler, GRID + 1, new ItemStack(Items.DIAMOND, 3));
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.QUICK_MOVE, player);
    context.assertEquals(
        carried(player, Gunsmithing.round(Round.ARMOUR_PIERCING_RIFLE)),
        24,
        "armour piercing rounds from two batches of 12");
    context.assertTrue(
        slot(handler, GRID).getCount() == 6 && slot(handler, GRID + 1).getCount() == 1,
        "Six rounds and one diamond should be left");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aModAndItsSpareRoundsDropWhenTheInventoryIsFull(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    player.changeGameMode(GameMode.SURVIVAL);
    final GunsmithScreenHandler handler = bench(context, player);
    final ItemStack gun = pistolWith(player, Items.BUNDLE);
    GunContents.loaded(ItemStack.EMPTY, List.of(new ItemStack(Items.ARROW, 7))).putIn(gun);
    put(handler, GRID, gun);
    for (int slot = 0; slot < PlayerInventory.MAIN_SIZE; slot++) {
      player.getInventory().setStack(slot, new ItemStack(Items.DIRT, 64));
    }
    handler.onButtonClick(player, handler.button(0));
    context.assertTrue(handler.choices().isEmpty(), "The magazine should be off the gun");
    context.assertEquals(
        GunContents.of(slot(handler, GRID)).count(), 4, "the rounds the gun keeps without it");
    context.assertEquals(
        droppedAt(context, context.getAbsolutePos(BENCH.south()), Items.ARROW),
        3,
        "the spare rounds at the player's feet");
    context.assertEquals(
        droppedAt(context, context.getAbsolutePos(BENCH.south()), Items.BUNDLE),
        1,
        "the magazine at the player's feet");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickingMovesItemsBetweenTheInventoryAndTheGrid(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    player.getInventory().setStack(FIRST_STORAGE_SLOT, new ItemStack(Items.GUNPOWDER, 5));
    handler.quickMove(player, GunsmithScreenHandler.INVENTORY_START);
    context.assertTrue(
        slot(handler, GRID).isOf(Items.GUNPOWDER) && carried(player, Items.GUNPOWDER) == 0,
        "Gunpowder should go to the first grid slot");
    handler.quickMove(player, GRID);
    context.assertTrue(
        slot(handler, GRID).isEmpty() && carried(player, Items.GUNPOWDER) == 5,
        "Gunpowder should come back to the inventory");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void closingTheBenchGivesEveryItemBack(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final GunsmithScreenHandler handler = bench(context, player);
    final List<Item> left =
        List.of(Items.IRON_INGOT, Items.GUNPOWDER, Gunsmithing.gun(Firearm.REVOLVER));
    put(handler, GRID, new ItemStack(left.get(0)));
    put(handler, GRID + 4, new ItemStack(left.get(1)));
    put(handler, GRID + 8, new ItemStack(left.get(2)));
    handler.onClosed(player);
    for (final Item item : left) {
      context.assertTrue(carried(player, item) == 1, item + " should be back with the player");
    }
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
    roundParts(handler, 1);
    handler.onSlotClick(GunsmithScreenHandler.RESULT, 0, SlotActionType.QUICK_MOVE, player);
    context.assertTrue(carried(player, round) == 64, "4 of the 12 rounds fit in the inventory");
    context.assertTrue(
        droppedAt(context, player.getBlockPos(), round) == 8,
        "The other 8 rounds should be dropped");
    context.assertTrue(slot(handler, GRID).isEmpty(), "The batch's nuggets should be used");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void twoPlayersAtOneBenchHaveTheirOwnGridsAndPicks(final TestContext context) {
    final ServerPlayerEntity first = player(context);
    final ServerPlayerEntity second = player(context);
    final GunsmithScreenHandler mine = bench(context, first);
    final GunsmithScreenHandler theirs = bench(context, second);
    roundParts(mine, 1);
    context.assertTrue(result(theirs).isEmpty(), "One player's items stay out of the other's grid");
    roundParts(theirs, 1);
    mine.onButtonClick(first, 1);
    context.assertTrue(
        result(mine).isOf(Gunsmithing.round(Round.RIFLE))
            && result(theirs).isOf(Gunsmithing.round(Round.PISTOL)),
        "One player's pick should not change the other's");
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
}
