package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.loot.BoxScreenSize;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.ShulkerBoxSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class HeavyLootClicksGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-heavy-loot-clicks";
  private static final int LIMIT = 60;
  private static final int BLOCKS = 3;
  private static final int FIT_IN_A_BAG = 2;
  private static final int LEFT_CLICK = 0;
  private static final int RIGHT_CLICK = 1;
  private static final int OFF_HAND = 40;
  private static final int BAG_SLOT = 8;
  private static final int BAG_ON_SCREEN = 44;
  private static final int EMPTY_ON_SCREEN = 20;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos STAND = new BlockPos(5, 1, 7);

  private record Click(SlotActionType action, int button) {}

  private static final List<Click> TAKING =
      List.of(
          new Click(SlotActionType.PICKUP, LEFT_CLICK),
          new Click(SlotActionType.PICKUP, RIGHT_CLICK),
          new Click(SlotActionType.QUICK_MOVE, LEFT_CLICK),
          new Click(SlotActionType.SWAP, 0),
          new Click(SlotActionType.SWAP, OFF_HAND),
          new Click(SlotActionType.THROW, 0),
          new Click(SlotActionType.THROW, 1));

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND).player();
  }

  private static ItemStack bagOf(final ItemStack... loot) {
    final ItemStack bag = new ItemStack(LootBags.item());
    bag.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(List.of(loot)));
    return bag;
  }

  private static int goldIn(final Stream<ItemStack> stacks) {
    return stacks.filter(stack -> stack.isOf(Items.GOLD_BLOCK)).mapToInt(ItemStack::getCount).sum();
  }

  private static int looseGold(final TestContext context, final ServerPlayerEntity player) {
    final Stream<ItemStack> dropped =
        context
            .getWorld()
            .getEntitiesByClass(ItemEntity.class, context.getTestBox().expand(1.0), Entity::isAlive)
            .stream()
            .map(ItemEntity::getStack);
    return player.getInventory().count(Items.GOLD_BLOCK)
        + goldIn(Stream.concat(dropped, Stream.of(player.currentScreenHandler.getCursorStack())));
  }

  private static int baggedGold(final ServerPlayerEntity player) {
    return goldIn(
        Stream.concat(
                LootBags.carriedBy(player), Stream.of(player.currentScreenHandler.getCursorStack()))
            .filter(LootBags::isBag)
            .flatMap(bag -> ItemStore.contents(bag).stream()));
  }

  private static DepositBoxBlockEntity openBoxOfGold(
      final TestContext context, final ServerPlayerEntity player) {
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    box.empty();
    box.hold(player.getUuid(), List.of(new ItemStack(Items.GOLD_BLOCK, BLOCKS)));
    VaultLootSupport.use(context, player, BOX);
    return box;
  }

  private static int left(final DepositBoxBlockEntity box, final ServerPlayerEntity player) {
    return box.share(player.getUuid()).orElseThrow().total();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withoutABagNoClickTakesHeavyLootFromABox(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    for (final Click click : TAKING) {
      final DepositBoxBlockEntity box = openBoxOfGold(context, player);
      player.currentScreenHandler.onSlotClick(0, click.button(), click.action(), player);
      context.assertTrue(left(box, player) == BLOCKS, click + " should leave the gold in the box");
      context.assertTrue(looseGold(context, player) == 0, click + " should hand over nothing");
      player.closeHandledScreen();
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void everyTakingClickPutsHeavyLootInACarriedBag(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    for (final Click click : TAKING) {
      final DepositBoxBlockEntity box = openBoxOfGold(context, player);
      player.getInventory().setStack(BAG_SLOT, new ItemStack(LootBags.item()));
      player.currentScreenHandler.onSlotClick(0, click.button(), click.action(), player);
      assertBagged(context, player, box, click.toString());
      player.closeHandledScreen();
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBagOnTheCursorTakesHeavyLootFromABox(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    for (final int button : List.of(LEFT_CLICK, RIGHT_CLICK)) {
      final DepositBoxBlockEntity box = openBoxOfGold(context, player);
      player.currentScreenHandler.setCursorStack(new ItemStack(LootBags.item()));
      player.currentScreenHandler.onSlotClick(0, button, SlotActionType.PICKUP, player);
      assertBagged(context, player, box, "Button " + button);
      player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
      player.closeHandledScreen();
    }
    rig.finish(player);
  }

  private static void assertBagged(
      final TestContext context,
      final ServerPlayerEntity player,
      final DepositBoxBlockEntity box,
      final String click) {
    context.assertTrue(baggedGold(player) == FIT_IN_A_BAG, click + " should fill the bag");
    context.assertTrue(
        left(box, player) == BLOCKS - FIT_IN_A_BAG, click + " should leave the rest in the box");
    context.assertTrue(looseGold(context, player) == 0, click + " should leave none loose");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void gatheringOntoTheCursorLeavesHeavyLootInABox(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    final DepositBoxBlockEntity box = openBoxOfGold(context, player);
    final ScreenHandler screen = player.currentScreenHandler;
    screen.setCursorStack(new ItemStack(Items.GOLD_BLOCK));
    screen.onSlotClick(BoxScreenSize.SLOTS_PER_ROW, LEFT_CLICK, SlotActionType.PICKUP_ALL, player);
    context.assertTrue(left(box, player) == BLOCKS, "A double click should not gather the gold");
    context.assertTrue(looseGold(context, player) == 1, "Only the block already held is loose");
    screen.setCursorStack(ItemStack.EMPTY);
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void heavyLootStaysInItsBagUntilTheVaultIsRetired(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    final ScreenHandler screen = player.playerScreenHandler;
    player.getInventory().setStack(BAG_SLOT, bagOf(new ItemStack(Items.GOLD_BLOCK, FIT_IN_A_BAG)));
    screen.onSlotClick(BAG_ON_SCREEN, RIGHT_CLICK, SlotActionType.PICKUP, player);
    context.assertTrue(baggedGold(player) == FIT_IN_A_BAG, "An empty hand takes no gold out");
    screen.onSlotClick(BAG_ON_SCREEN, LEFT_CLICK, SlotActionType.PICKUP, player);
    screen.onSlotClick(EMPTY_ON_SCREEN, RIGHT_CLICK, SlotActionType.PICKUP, player);
    context.assertTrue(baggedGold(player) == FIT_IN_A_BAG, "Nor does an empty slot");
    context.assertTrue(looseGold(context, player) == 0, "No gold should be loose");
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::asRetired);
    screen.onSlotClick(EMPTY_ON_SCREEN, RIGHT_CLICK, SlotActionType.PICKUP, player);
    context.assertTrue(
        baggedGold(player) == 0 && looseGold(context, player) == FIT_IN_A_BAG,
        "In a retired vault the bag gives its gold up");
    screen.setCursorStack(ItemStack.EMPTY);
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRescueBoxInARetiredVaultHandsOverHeavyLoot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.RESCUE);
    box.deposit(player.getUuid(), new ItemStack(Items.GOLD_BLOCK, BLOCKS));
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::asRetired);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.click(player, 0);
    context.assertTrue(left(box, player) == 0, "The rescue box should be empty");
    context.assertTrue(looseGold(context, player) == BLOCKS, "All of it should be carried loose");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLootBagGoesInNoOtherContainerYouCanCarry(final TestContext context) {
    final ServerPlayerEntity player = survivor(context);
    final ScreenHandler screen = player.playerScreenHandler;
    final ItemStack bundle = new ItemStack(Items.BUNDLE);
    bundle.set(
        DataComponentTypes.BUNDLE_CONTENTS,
        new BundleContentsComponent(List.of(new ItemStack(Items.GOLD_BLOCK))));
    final ItemStack full = bagOf(new ItemStack(Items.GOLD_BLOCK, FIT_IN_A_BAG));
    for (final ItemStack inner : List.of(new ItemStack(LootBags.item()), full, bundle)) {
      final ItemStack outer = new ItemStack(LootBags.item());
      player.getInventory().setStack(BAG_SLOT, outer);
      screen.setCursorStack(inner.copy());
      screen.onSlotClick(BAG_ON_SCREEN, RIGHT_CLICK, SlotActionType.PICKUP, player);
      context.assertTrue(
          ItemStore.contents(outer).isEmpty(), "A loot bag should not hold " + inner);
      context.assertTrue(
          Stream.of(screen.getCursorStack(), player.getInventory().getStack(BAG_SLOT))
              .anyMatch(stack -> ItemStack.areEqual(stack, inner)),
          "Nothing should be lost trying to put " + inner + " in a bag");
    }
    screen.setCursorStack(ItemStack.EMPTY);
    context.assertTrue(
        new BundleContentsComponent.Builder(BundleContentsComponent.DEFAULT).add(full.copy()) == 0,
        "A bundle should not hold a loot bag");
    context.assertFalse(
        new ShulkerBoxSlot(new SimpleInventory(1), 0, 0, 0).canInsert(full),
        "A shulker box should not hold a loot bag");
    ConnectedTestPlayer.finish(context, player);
  }
}
