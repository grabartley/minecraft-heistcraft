package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.bag.LootWeights;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.PrizeRoll;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.unique.ExtraChances;
import com.grahambartley.heistcraft.vault.unique.UniqueLuck;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultUniqueGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-uniques";
  private static final int LIMIT = 100;
  private static final int ROLL_WITHIN_TICKS = 40;
  private static final int RUNS = 40;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos BESIDE = new BlockPos(5, 1, 7);
  private static final BlockPos OUT_OF_REACH = BOX.up(40);
  private static final ChunkPos FIXED_SITE = new ChunkPos(4_150_000, 4_150_000);
  private static final UUID ONE = new UUID(415L, 1L);
  private static final UUID TWO = new UUID(415L, 2L);

  private static ServerPlayerEntity robber(
      final TestContext context, final String name, final BlockPos at) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.setNoGravity(true);
    return player;
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD)
        .with(VaultFixture.DEPOSIT_BOX, BOX);
  }

  private static boolean same(final PrizeRoll one, final PrizeRoll two) {
    return ItemStack.stacksEqual(one.stacks(), two.stacks());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void crewAtOneChestRollTheirOwnPrizes(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player = robber(context, "unique-roller", BESIDE);
    final VaultSite site =
        VaultSite.fresh(
            FIXED_SITE,
            VaultTypes.BLACK_TREASURY,
            new BlockBox(BlockPos.ORIGIN),
            List.of(new BlockBox(BlockPos.ORIGIN)),
            BlockPos.ORIGIN);
    int onlyOneFound = 0;
    for (int run = 0; run < RUNS; run++) {
      final VaultSite robbed = VaultLootSupport.inRun(site, VaultTypes.BLACK_TREASURY, run);
      final PrizeRoll one = PrizeRoll.of(world, robbed, BlockPos.ORIGIN, player, ONE);
      final PrizeRoll two = PrizeRoll.of(world, robbed, BlockPos.ORIGIN, player, TWO);
      context.assertTrue(
          same(one, PrizeRoll.of(world, robbed, BlockPos.ORIGIN, player, ONE)),
          "A player's prize should not change in one run");
      if (one.unique().isPresent() != two.unique().isPresent()) {
        onlyOneFound++;
      }
    }
    context.assertTrue(onlyOneFound > 0, "One crew member can find a unique alone");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPrizeIsRolledAtTheLockThenForEachPlayerWhoComesNear(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    context.setBlockState(BOX, context.getBlockState(BOX).with(DepositBoxBlock.LOCK, BoxLock.GOLD));
    final ServerPlayerEntity picker = robber(context, "unique-picker", BESIDE);
    final ServerPlayerEntity other = robber(context, "unique-other", OUT_OF_REACH);
    context.waitAndRun(
        ROLL_WITHIN_TICKS,
        () -> {
          context.assertTrue(
              box.prize(picker.getUuid()).isEmpty(), "A locked chest should roll nothing");
          box.spring(picker);
          final PrizeRoll first = box.prize(picker.getUuid()).orElseThrow();
          context.assertTrue(
              box.prize(other.getUuid()).isEmpty(), "A player far away has no prize yet");
          ConnectedTestPlayer.stand(context, other, BESIDE);
          TestWaits.when(
              context,
              ROLL_WITHIN_TICKS,
              () -> box.prize(other.getUuid()).isPresent(),
              "Coming near the unlocked chest should roll the other player's prize",
              () -> {
                context.assertTrue(
                    same(first, reloaded(context, box).prize(picker.getUuid()).orElseThrow()),
                    "The prize should survive a restart");
                VaultLootSupport.use(context, picker, BOX);
                context.assertTrue(
                    holdsAll(VaultLootSupport.shown(picker), first),
                    "The chest should show the prize that was rolled");
                picker.closeHandledScreen();
                rig.finish(picker, other);
              });
        });
  }

  private static DepositBoxBlockEntity reloaded(
      final TestContext context, final DepositBoxBlockEntity box) {
    final var registries = context.getWorld().getRegistryManager();
    return (DepositBoxBlockEntity)
        BlockEntity.createFromNbt(
            box.getPos(),
            box.getCachedState(),
            box.createNbtWithIdentifyingData(registries),
            registries);
  }

  private static boolean holdsAll(final List<ItemStack> shown, final PrizeRoll prize) {
    return prize.stacks().stream()
        .allMatch(
            wanted ->
                shown.stream()
                        .filter(stack -> ItemStack.areItemsAndComponentsEqual(stack, wanted))
                        .mapToInt(ItemStack::getCount)
                        .sum()
                    >= wanted.getCount());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPrizeWithNoUniqueRaisesTheChanceUntilOneIsFound(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context, "unique-luck", BESIDE);
    int extra = 0;
    int found = 0;
    int highest = 0;
    for (int run = 0; run < RUNS; run++) {
      takePrize(context, rig, player, run);
      final boolean unique =
          VaultLootSupport.shown(player).stream().anyMatch(stack -> stack.isIn(VaultItems.UNIQUES));
      VaultLootSupport.takeEverything(player);
      player.closeHandledScreen();
      extra = unique ? 0 : extra + ExtraChances.POINTS_PER_PRIZE;
      found += unique ? 1 : 0;
      highest = Math.max(highest, extra);
      context.assertEquals(
          UniqueLuck.extraPoints(player, VaultTypes.WAYSTATION), extra, "points after a prize");
    }
    context.assertTrue(found > 0 && highest > 0, "The runs should hold both outcomes");
    context.assertEquals(
        UniqueLuck.extraPoints(player, VaultTypes.MINT), 0, "points for another kind of vault");
    rig.finish(player);
  }

  private static void takePrize(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final int run) {
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> VaultLootSupport.inRun(site, site.type(), run));
    context.setBlockState(BOX, Blocks.AIR);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    player.getInventory().clear();
    VaultLootSupport.use(context, player, BOX);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSharedPrizeCountsOnceForThePlayerWhoTakesIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = robber(context, "unique-shared-one", BESIDE);
    final ServerPlayerEntity second = robber(context, "unique-shared-two", BESIDE);
    TestSettings.of(VaultConfig.PER_PLAYER_LOOT, false)
        .during(
            context,
            () -> {
              int run = 0;
              while (UniqueLuck.extraPoints(first, VaultTypes.WAYSTATION) == 0 && run < RUNS) {
                takePrize(context, rig, first, run++);
                VaultLootSupport.takeOne(first);
                first.closeHandledScreen();
                restartChest(context);
                VaultLootSupport.use(context, second, BOX);
                context.assertFalse(
                    VaultLootSupport.shown(second).isEmpty(),
                    "The second player should find the rest");
                VaultLootSupport.takeEverything(second);
                second.closeHandledScreen();
                context.assertEquals(
                    UniqueLuck.extraPoints(second, VaultTypes.WAYSTATION),
                    0,
                    "points for the player who came second");
              }
              context.assertEquals(
                  UniqueLuck.extraPoints(first, VaultTypes.WAYSTATION),
                  ExtraChances.POINTS_PER_PRIZE,
                  "points for the player who took the prize");
            });
    rig.finish(first, second);
  }

  private static void restartChest(final TestContext context) {
    final var registries = context.getWorld().getRegistryManager();
    final NbtCompound saved = VaultLootSupport.box(context, BOX).createNbt(registries);
    context.setBlockState(BOX, Blocks.AIR);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP).read(saved, registries);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lootHeldBeforePrizesWereRolledGetsNoPrizeOnTop(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ServerPlayerEntity holder = robber(context, "unique-holder", BESIDE);
    final ServerPlayerEntity other = robber(context, "unique-newcomer", BESIDE);
    box.hold(holder.getUuid(), List.of(new ItemStack(Items.EMERALD)));
    TestWaits.when(
        context,
        ROLL_WITHIN_TICKS,
        () -> box.prize(other.getUuid()).isPresent(),
        "A player with no loot here yet should get a prize",
        () -> {
          context.assertTrue(
              box.prize(holder.getUuid()).isEmpty(), "Loot already held should gain no prize");
          VaultLootSupport.use(context, holder, BOX);
          VaultLootSupport.takeEverything(holder);
          holder.closeHandledScreen();
          context.assertEquals(
              UniqueLuck.extraPoints(holder, VaultTypes.WAYSTATION), 0, "points for old loot");
          rig.finish(holder, other);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theExtraChanceSurvivesDeath(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context, "unique-death", BESIDE);
    int run = 0;
    while (UniqueLuck.extraPoints(player, VaultTypes.WAYSTATION) == 0 && run < RUNS) {
      takePrize(context, rig, player, run++);
      VaultLootSupport.takeEverything(player);
      player.closeHandledScreen();
    }
    final int before = UniqueLuck.extraPoints(player, VaultTypes.WAYSTATION);
    final ServerPlayerEntity back =
        context
            .getWorld()
            .getServer()
            .getPlayerManager()
            .respawnPlayer(player, false, Entity.RemovalReason.KILLED);
    context.assertEquals(before, ExtraChances.POINTS_PER_PRIZE, "points before dying");
    context.assertEquals(
        UniqueLuck.extraPoints(back, VaultTypes.WAYSTATION), before, "points after dying");
    rig.finish(back);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void everyUniqueWeighsOneInABag(final TestContext context) {
    final var registries = context.getWorld().getRegistryManager();
    final List<Item> uniques =
        Registries.ITEM.getOrCreateEntryList(VaultItems.UNIQUES).stream()
            .map(RegistryEntry::value)
            .toList();
    context.assertEquals(uniques.size(), 8, "uniques in the tag");
    for (final Item unique : uniques) {
      context.assertEquals(
          LootWeights.each(registries, new ItemStack(unique)), 1, "weight of " + unique);
    }
    context.complete();
  }
}
