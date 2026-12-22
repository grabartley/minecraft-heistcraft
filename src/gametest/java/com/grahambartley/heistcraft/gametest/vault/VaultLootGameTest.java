package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;

import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class VaultLootGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-loot";
  private static final int LIMIT = 120;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos SECOND_BOX = new BlockPos(7, 1, 7);
  private static final BlockPos THIRD_BOX = new BlockPos(7, 1, 6);
  private static final BlockPos FOURTH_BOX = new BlockPos(6, 1, 6);
  private static final Item ADDED_BY_ANOTHER_MOD = Items.DRAGON_EGG;

  static {
    if (Boolean.getBoolean("fabric-api.gametest")) {
      LootTableEvents.MODIFY.register(
          (key, builder, source, registries) -> {
            if (key.equals(VaultLootRoll.tableFor(LockMetal.IRON))) {
              builder.pool(LootPool.builder().with(ItemEntry.builder(ADDED_BY_ANOTHER_MOD)));
            }
          });
    }
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoPlayersEachGetOneShareOnce(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity first = survivor(context);
    final ServerPlayerEntity second = survivor(context);
    VaultLootSupport.use(context, first, BOX);
    VaultLootSupport.use(context, second, BOX);
    final int firstShare = VaultLootSupport.total(VaultLootSupport.shown(first));
    final int secondShare = VaultLootSupport.total(VaultLootSupport.shown(second));
    context.assertTrue(firstShare > 0 && secondShare > 0, "Each player should see a roll");
    VaultLootSupport.takeEverything(first);
    VaultLootSupport.takeEverything(second);
    context.assertTrue(
        VaultLootSupport.carried(first) == firstShare, "Everything shown should reach the first");
    context.assertTrue(
        VaultLootSupport.carried(second) == secondShare,
        "Everything shown should reach the second");
    first.closeHandledScreen();
    VaultLootSupport.use(context, first, BOX);
    context.assertTrue(
        VaultLootSupport.shown(first).isEmpty(), "A taken share should not roll again");
    first.closeHandledScreen();
    second.closeHandledScreen();
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::rearmed);
    VaultLootSupport.place(context, SECOND_BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.use(context, first, SECOND_BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(first), "A share stays spent after the vault re-arms");
    final ServerPlayerEntity latecomer = survivor(context);
    VaultLootSupport.use(context, latecomer, SECOND_BOX);
    context.assertTrue(
        VaultLootSupport.isViewing(latecomer), "A re-armed vault still pays a new player");
    latecomer.closeHandledScreen();
    rig.finish(first, second, latecomer);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBoxShowsTheSameItemsOnEveryOpen(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.use(context, player, BOX);
    final List<ItemStack> firstLook = VaultLootSupport.shown(player);
    player.closeHandledScreen();
    VaultLootSupport.use(context, player, BOX);
    final List<ItemStack> secondLook = VaultLootSupport.shown(player);
    context.assertTrue(
        ItemStack.stacksEqual(firstLook, secondLook), "The roll should not change between opens");
    player.closeHandledScreen();
    context.assertTrue(
        rig.site().run().boxesLootedBy(player.getUuid()) == 0, "Looking takes nothing");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aShareSurvivesARestart(TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.use(context, player, BOX);
    final List<ItemStack> rolled = VaultLootSupport.shown(player);
    VaultLootSupport.takeOne(player);
    final List<ItemStack> left = box.share(player.getUuid()).orElseThrow().stacks();
    player.closeHandledScreen();
    final ServerWorld world = context.getWorld();
    final NbtCompound saved = box.createNbtWithIdentifyingData(world.getRegistryManager());
    final BlockPos pos = context.getAbsolutePos(BOX);
    final BlockState state = world.getBlockState(pos);
    final DepositBoxBlockEntity reloaded =
        (DepositBoxBlockEntity)
            BlockEntity.createFromNbt(pos, state, saved, world.getRegistryManager());
    final List<ItemStack> afterRestart = reloaded.share(player.getUuid()).orElseThrow().stacks();
    context.assertTrue(rolled.size() > left.size(), "One stack should have left the box");
    context.assertTrue(
        ItemStack.stacksEqual(left, afterRestart), "What is left should survive a restart");
    context.assertTrue(
        reloaded.leftovers().containsKey(player.getUuid()), "A restart keeps who took from it");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void overflowReachesThePlayerAndNothingCanBePutIn(TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity player = survivor(context);
    final List<ItemStack> rolled = new ArrayList<>();
    for (int stack = 0; stack < 60; stack++) {
      rolled.add(new ItemStack(Items.STONE, 1));
    }
    box.hold(player.getUuid(), rolled);
    player.getInventory().insertStack(new ItemStack(Items.STONE, 3));
    VaultLootSupport.use(context, player, BOX);
    context.assertTrue(VaultLootSupport.shown(player).size() == 54, "A screen tops out at 54");
    final var handler = player.currentScreenHandler;
    final int hotbarSlot = handler.slots.size() - 9;
    handler.onSlotClick(hotbarSlot, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, player);
    context.assertTrue(
        box.share(player.getUuid()).orElseThrow().total() == 60, "Nothing should go into a box");
    VaultLootSupport.takeEverything(player);
    context.assertTrue(
        VaultLootSupport.carried(player) == 63, "All sixty stacks should reach the player");
    context.assertTrue(box.share(player.getUuid()).orElseThrow().isEmpty(), "The box is empty");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anItemAddedByAnotherModReachesTheBox(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.use(context, player, BOX);
    context.assertTrue(
        VaultLootSupport.shown(player).stream().anyMatch(stack -> stack.isOf(ADDED_BY_ANOTHER_MOD)),
        "A MODIFY listener's item should be in the box");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void hoppersCannotReachABox(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos box = new BlockPos(6, 2, 7);
    final BlockPos hopper = box.down();
    final BlockPos chest = new BlockPos(7, 2, 7);
    final BlockPos controlHopper = chest.down();
    final DepositBoxBlockEntity deposit =
        VaultLootSupport.place(context, box, DepositBoxKind.ORDINARY);
    final UUID owner = UUID.randomUUID();
    deposit.hold(owner, List.of(new ItemStack(Items.DIAMOND, 8)));
    context.setBlockState(hopper, Blocks.HOPPER);
    context.setBlockState(controlHopper, Blocks.HOPPER);
    context.setBlockState(chest, Blocks.CHEST);
    final ServerWorld world = context.getWorld();
    ((ChestBlockEntity) world.getBlockEntity(context.getAbsolutePos(chest)))
        .setStack(0, new ItemStack(Items.DIAMOND, 8));
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(
              !((HopperBlockEntity) world.getBlockEntity(context.getAbsolutePos(controlHopper)))
                  .isEmpty(),
              "The control hopper should drain a chest, or this test proves nothing");
          context.assertTrue(
              ((HopperBlockEntity) world.getBlockEntity(context.getAbsolutePos(hopper))).isEmpty(),
              "A hopper should take nothing from a box");
          context.assertTrue(
              deposit.share(owner).orElseThrow().total() == 8, "The box should keep its items");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void hopperMinecartsCannotReachABox(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos box = new BlockPos(6, 2, 7);
    final BlockPos chest = new BlockPos(2, 2, 7);
    final DepositBoxBlockEntity deposit =
        VaultLootSupport.place(context, box, DepositBoxKind.ORDINARY);
    final UUID owner = UUID.randomUUID();
    deposit.hold(owner, List.of(new ItemStack(Items.DIAMOND, 8)));
    context.setBlockState(box.down(), Blocks.RAIL);
    context.setBlockState(chest.down(), Blocks.RAIL);
    context.setBlockState(chest, Blocks.CHEST);
    final ServerWorld world = context.getWorld();
    ((ChestBlockEntity) world.getBlockEntity(context.getAbsolutePos(chest)))
        .setStack(0, new ItemStack(Items.DIAMOND, 8));
    final HopperMinecartEntity cart = context.spawnEntity(EntityType.HOPPER_MINECART, box.down());
    final HopperMinecartEntity control =
        context.spawnEntity(EntityType.HOPPER_MINECART, chest.down());
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(
              !control.isEmpty(), "The control cart should drain a chest, or this proves nothing");
          context.assertTrue(cart.isEmpty(), "A hopper minecart should take nothing from a box");
          context.assertTrue(
              deposit.share(owner).orElseThrow().total() == 8, "The box should keep its items");
          cart.discard();
          control.discard();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void droppersCannotPutItemsInABox(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos dropper = new BlockPos(6, 1, 6);
    final DepositBoxBlockEntity deposit =
        VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final UUID owner = UUID.randomUUID();
    deposit.hold(owner, List.of(new ItemStack(Items.DIAMOND, 8)));
    context.setBlockState(
        dropper, Blocks.DROPPER.getDefaultState().with(DispenserBlock.FACING, Direction.SOUTH));
    final ServerWorld world = context.getWorld();
    final DropperBlockEntity loaded =
        (DropperBlockEntity) world.getBlockEntity(context.getAbsolutePos(dropper));
    loaded.setStack(0, new ItemStack(Items.COBBLESTONE, 1));
    context.setBlockState(dropper.east(), Blocks.REDSTONE_BLOCK);
    context.waitAndRun(
        20,
        () -> {
          context.assertTrue(loaded.isEmpty(), "The dropper should have fired");
          final Box around = context.getTestBox().expand(2.0);
          context.assertTrue(
              world.getEntitiesByClass(ItemEntity.class, around, ItemEntity::isAlive).stream()
                      .mapToInt(item -> item.getStack().getCount())
                      .sum()
                  == 1,
              "The fired item should land in the world, not vanish");
          context.assertTrue(
              deposit.share(owner).orElseThrow().total() == 8, "The box should be unchanged");
          world
              .getEntitiesByClass(ItemEntity.class, around, ItemEntity::isAlive)
              .forEach(ItemEntity::discard);
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void unseenGreedAddsNoHeatAndACleanTopPrizeOpensTheBonus(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.place(context, SECOND_BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.place(context, THIRD_BOX, DepositBoxKind.TOP);
    VaultLootSupport.place(context, FOURTH_BOX, DepositBoxKind.BONUS);
    final ServerPlayerEntity player = survivor(context);
    final AtomicInteger taken = new AtomicInteger();
    final AtomicInteger prizes = new AtomicInteger();
    final long siteKey = rig.site().key();
    VaultEvents.BOX_TAKEN.register(
        (world, site, who, box, top) -> {
          if (site.key() == siteKey) {
            taken.incrementAndGet();
            prizes.addAndGet(top ? 1 : 0);
          }
        });
    VaultLootSupport.use(context, player, FOURTH_BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(player), "The bonus box is shut before a clean run");
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeOne(player);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.assertTrue(rig.site().run().heat() == 0, "The first box should be free");
    context.assertTrue(taken.get() == 1, "One box should fire BOX_TAKEN once");
    context.assertTrue(rig.site().run().lastRobbedDay() >= 0, "The robbery should be dated");
    context.assertTrue(
        rig.site().run().sharesTaken().contains(player.getUuid()), "The share should be recorded");
    VaultLootSupport.use(context, player, SECOND_BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.assertTrue(rig.site().run().heat() == 0, "Looting a box nobody sees adds no heat");
    VaultLootSupport.use(context, player, THIRD_BOX);
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "Looking at a prize is free");
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "An unseen prize stays quiet");
    context.assertTrue(
        rig.site().run().cleanRuns().contains(player.getUuid()),
        "Heat is judged as it stood before the prize");
    context.assertTrue(
        rig.site().run().getawaysOwed().contains(player.getUuid()), "The prize is recorded");
    context.assertTrue(prizes.get() == 1, "The top prize should say so on BOX_TAKEN");
    VaultLootSupport.use(context, player, FOURTH_BOX);
    context.assertTrue(VaultLootSupport.isViewing(player), "A clean run opens the bonus box");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTopPrizeTakenInFrontOfAGuardRaisesTheAlarm(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ServerPlayerEntity player = survivor(context);
    final TurnkeyEntity guard = VaultEnemies.TURNKEY.create(context.getWorld());
    guard.setAiDisabled(true);
    guard.refreshPositionAndAngles(player.getX() + 3.0, player.getY(), player.getZ(), 90.0f, 0.0f);
    guard.setHeadYaw(90.0f);
    guard.stationAt(rig.site(), guard.getBlockPos());
    context.getWorld().spawnEntity(guard);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    when(
        context,
        (int) CrimeLog.NOTICE_TICKS,
        () -> rig.site().run().band() == HeatBand.ALARM,
        "A seen prize raises the alarm once the guard is alerted",
        () -> {
          guard.discard();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aHotTopPrizeEarnsNoBonus(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    VaultLootSupport.place(context, SECOND_BOX, DepositBoxKind.BONUS);
    final ServerPlayerEntity player = survivor(context);
    rig.heatTo(30);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.assertTrue(rig.site().run().heat() == 30, "An unseen prize adds no heat");
    VaultLootSupport.use(context, player, SECOND_BOX);
    context.assertFalse(VaultLootSupport.isViewing(player), "A hot run opens no bonus box");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyEmeraldsLeavingABoxAreStolen(TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity player = survivor(context);
    player.getInventory().insertStack(new ItemStack(Items.OAK_LOG, 5));
    VaultLootSupport.use(context, player, BOX);
    final List<ItemStack> shown = VaultLootSupport.shown(player);
    final int emeralds =
        VaultLootSupport.total(shown.stream().filter(stack -> stack.isOf(Items.EMERALD)).toList());
    context.assertTrue(
        shown.stream().allMatch(stack -> StolenStamp.isStolen(stack) == stack.isOf(Items.EMERALD)),
        "Only emeralds from a box are stamped stolen");
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
    context.assertTrue(
        VaultItems.stolenCount(player) == emeralds, "Only emeralds from a box count as stolen");
    context.assertFalse(
        StolenStamp.isStolen(new ItemStack(Items.OAK_LOG)), "Plain items stay plain");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFootlockerStaysShutUntilTheAlarm(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.LOCKER, BOX);
    VaultLootSupport.place(context, BOX, DepositBoxKind.LOCKER);
    final ServerPlayerEntity player = survivor(context);
    rig.heatTo(VaultConfig.DEFAULT_HEAT_ALARM - 1);
    VaultLootSupport.use(context, player, BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(player), "A footlocker stays shut before the alarm");
    rig.heatTo(VaultConfig.DEFAULT_HEAT_ALARM);
    VaultLootSupport.use(context, player, BOX);
    context.assertTrue(VaultLootSupport.isViewing(player), "A footlocker opens at the alarm");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFootlockerPaysEachPlayerTheirOwnStolenShare(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.LOCKER, BOX);
    VaultLootSupport.place(context, BOX, DepositBoxKind.LOCKER);
    final ServerPlayerEntity first = survivor(context);
    final ServerPlayerEntity second = survivor(context);
    rig.heatTo(VaultConfig.DEFAULT_HEAT_ALARM);
    VaultLootSupport.use(context, first, BOX);
    VaultLootSupport.use(context, second, BOX);
    final List<ItemStack> firstShare = VaultLootSupport.shown(first);
    context.assertTrue(
        !firstShare.isEmpty() && !VaultLootSupport.shown(second).isEmpty(),
        "Each player should see a roll from the footlocker");
    context.assertTrue(
        firstShare.stream()
            .allMatch(stack -> StolenStamp.isStolen(stack) == stack.isOf(Items.EMERALD)),
        "Only emeralds from a footlocker are stamped stolen");
    VaultLootSupport.takeEverything(first);
    first.closeHandledScreen();
    second.closeHandledScreen();
    context.assertTrue(
        rig.site().run().boxesLootedBy(first.getUuid()) == 1,
        "Emptying a footlocker counts as a box taken");
    VaultLootSupport.use(context, first, BOX);
    context.assertTrue(
        VaultLootSupport.shown(first).isEmpty(), "A taken footlocker share does not roll again");
    first.closeHandledScreen();
    rig.finish(first, second);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyTheOwnerCanOpenARescuedStack(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.RESCUE_BOX, BOX);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.RESCUE);
    final ServerPlayerEntity owner = survivor(context);
    final ServerPlayerEntity stranger = survivor(context);
    final VaultSite site = rig.site();
    RescueBoxes.deposit(
        context.getWorld(), site, owner.getUuid(), new ItemStack(Items.DIAMOND_SWORD));
    VaultLootSupport.use(context, stranger, BOX);
    context.assertFalse(VaultLootSupport.isViewing(stranger), "A stranger sees nothing");
    VaultLootSupport.use(context, owner, BOX);
    context.assertTrue(VaultLootSupport.isViewing(owner), "The owner opens their rescue box");
    VaultLootSupport.takeEverything(owner);
    owner.closeHandledScreen();
    context.assertTrue(owner.getInventory().contains(new ItemStack(Items.DIAMOND_SWORD)), "Sword");
    context.assertTrue(box.share(owner.getUuid()).orElseThrow().isEmpty(), "The box is empty");
    context.assertTrue(rig.site().run().heat() == 0, "A rescue box is not loot");
    context.assertFalse(
        rig.site().run().sharesTaken().contains(owner.getUuid()), "A rescue box is not a share");
    rig.finish(owner, stranger);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRescueBoxHoldsMoreThanItsScreen(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.RESCUE_BOX, BOX);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.RESCUE);
    final UUID owner = UUID.randomUUID();
    for (int stack = 0; stack < 30; stack++) {
      RescueBoxes.deposit(context.getWorld(), rig.site(), owner, new ItemStack(Items.STONE, 64));
    }
    context.assertTrue(
        box.share(owner).orElseThrow().total() == 30 * 64, "No rescued stack should be lost");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withNoRescueBoxAStackStaysAtTheEntrance(TestContext context) {
    final VaultTestRig rig = rig(context);
    final UUID owner = UUID.randomUUID();
    RescueBoxes.deposit(context.getWorld(), rig.site(), owner, new ItemStack(Items.DIAMOND_SWORD));
    final List<ItemEntity> left =
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                new Box(context.getAbsolutePos(VaultTestRig.ENTRANCE)).expand(1.0),
                ItemEntity::isAlive);
    context.assertTrue(left.size() == 1, "The stack should wait at the entrance");
    left.forEach(ItemEntity::discard);
    rig.finish();
  }
}
