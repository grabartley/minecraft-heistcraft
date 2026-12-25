package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.deed.VaultRetirement;
import com.grahambartley.heistcraft.vault.deed.VaultRetirements;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafes;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.DepositBoxes;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.site.SiteRecord;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

public final class VaultDeedGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-deed";
  private static final int LIMIT = 100;
  private static final int SWEEP_TICKS = 20;
  private static final int FAR_LIMIT = 600;
  private static final int FAR_BLOCKS = 400;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos TAKEN_BOX = new BlockPos(7, 1, 7);
  private static final BlockPos RESCUE = new BlockPos(7, 1, 6);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity holder(final TestContext context, final ItemStack deed) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, new BlockPos(4, 1, 2))
            .player();
    player.setStackInHand(Hand.MAIN_HAND, deed);
    return player;
  }

  private static ItemStack deedFor(final TestContext context, final VaultSite site) {
    final ItemStack deed = new ItemStack(VaultItems.deed());
    deed.set(VaultItems.siteRecord(), SiteRecord.of(context.getWorld(), site));
    return deed;
  }

  private static int keys(final ServerPlayerEntity player) {
    return player.getInventory().count(LockItems.key(LockMetal.GOLD));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeedRetiresItsVaultOnTheSecondUse(TestContext context) {
    final VaultTestRig rig =
        rig(context).with(VaultFixture.RESCUE_BOX, RESCUE).with(VaultFixture.DEPOSIT_BOX, BOX);
    final ServerWorld world = context.getWorld();
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final DepositBoxBlockEntity rescue =
        VaultLootSupport.place(context, RESCUE, DepositBoxKind.RESCUE);
    final UUID rescued = UUID.randomUUID();
    RescueBoxes.deposit(world, rig.site(), rescued, new ItemStack(Items.DIAMOND_SWORD));
    final ServerPlayerEntity looter =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, new BlockPos(6, 1, 6))
            .player();
    VaultLootSupport.place(context, TAKEN_BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.use(context, looter, TAKEN_BOX);
    VaultLootSupport.takeOne(looter);
    final int left = VaultLootSupport.total(VaultLootSupport.shown(looter));
    looter.closeHandledScreen();
    context.assertTrue(left > 0, "The looter should leave something behind");
    final ServerPlayerEntity player = holder(context, deedFor(context, rig.site()));
    final AtomicInteger retired = new AtomicInteger();
    final AtomicInteger deeds = new AtomicInteger();
    final long key = rig.site().key();
    VaultEvents.RETIRED.register((at, site) -> retired.addAndGet(site.key() == key ? 1 : 0));
    VaultEvents.DEED_USED.register((at, site, who) -> deeds.addAndGet(site.key() == key ? 1 : 0));
    final DoorLock sealedLock = rig.lock();
    final BlockPos door = rig.door().origin();
    final BlockPos ward = context.getAbsolutePos(VaultTestRig.INSIDE);
    rig.use(player);
    context.assertFalse(rig.site().run().retired(), "The first use only warns");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.deed()), "The Deed is kept");
    context.assertTrue(VaultSites.of(world).warded(ward), "The ward still stands");
    rig.use(player);
    context.assertTrue(rig.site().run().retired(), "The second use retires the vault");
    context.assertTrue(player.getMainHandStack().isEmpty(), "The Deed is used up");
    context.assertTrue(
        retired.get() == 1 && deeds.get() == 1, "RETIRED and DEED_USED should each fire once");
    context.assertFalse(VaultSites.of(world).warded(ward), "The ward lifts at once");
    context.waitAndRun(
        SWEEP_TICKS,
        () -> {
          for (final BlockPos pos :
              BlockPos.iterate(
                  context.getAbsolutePos(BlockPos.ORIGIN),
                  context.getAbsolutePos(VaultTestRig.WARD_MAX))) {
            final Block block = world.getBlockState(pos).getBlock();
            context.assertFalse(
                VaultBlocks.shells().contains(block), "A shell block remains at " + pos);
            context.assertFalse(
                SealedDoors.isSealed(world.getBlockState(pos)), "A sealed cell remains at " + pos);
          }
          context.assertTrue(
              context.getBlockState(VaultTestRig.SHELL).isOf(Blocks.STONE_BRICKS),
              "A shell should become its plain block");
          final Block plain =
              ModDoors.doors().stream()
                  .filter(found -> found.definition().name().equals("vault_door"))
                  .findFirst()
                  .orElseThrow()
                  .block();
          context.assertTrue(world.getBlockState(door).isOf(plain), "The door is a plain door");
          final DoorLock lock = DoorLocks.store(world).get(door).orElseThrow();
          context.assertTrue(lock.metal() == LockMetal.GOLD, "The door keeps its metal");
          context.assertTrue(keys(player) == 1, "One key per door");
          context.assertTrue(KeyAccess.hasAccess(player, lock.id()), "The key fits the door");
          context.assertTrue(lock.id().equals(sealedLock.id()), "The lock stays the same lock");
          context.assertFalse(
              context.getBlockState(BOX).isOf(DepositBoxes.block()), "Untaken boxes go");
          context.assertFalse(
              context.getBlockState(TAKEN_BOX).isOf(DepositBoxes.block()), "Taken boxes go too");
          context.assertTrue(
              context.getBlockState(RESCUE).isOf(DepositBoxes.block()), "Rescue boxes stay");
          context.assertTrue(
              rescue.share(rescued).orElseThrow().total() == 1, "A rescue box keeps its items");
          context.assertTrue(
              rescue.share(looter.getUuid()).orElseThrow().total() == left,
              "What a player left in a box they took from moves to the rescue box");
          rig.finish(player, looter);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeedRefusesAnotherVault(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ItemStack foreign = new ItemStack(VaultItems.deed());
    foreign.set(
        VaultItems.siteRecord(),
        new SiteRecord(
            rig.site().key() + 1L,
            rig.site().type(),
            context.getWorld().getRegistryKey().getValue(),
            rig.site().entrance()));
    final ServerPlayerEntity player = holder(context, foreign);
    rig.use(player);
    rig.use(player);
    context.assertFalse(rig.site().run().retired(), "Another vault's Deed does nothing");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.deed()), "The Deed is kept");
    rig.assertSealed();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeedWaitsForQuietHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = holder(context, deedFor(context, rig.site()));
    rig.heatTo(30);
    rig.use(player);
    rig.use(player);
    context.assertFalse(rig.site().run().retired(), "A stirring vault cannot retire");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-deed-off", tickLimit = LIMIT)
  public void deedsTurnedOffDoNothing(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = holder(context, deedFor(context, rig.site()));
    TestSettings.of(VaultConfig.DEEDS_ENABLED, false)
        .during(
            context,
            () -> {
              rig.use(player);
              rig.use(player);
            });
    context.assertFalse(rig.site().run().retired(), "With Deeds off a Deed does nothing");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.deed()), "The Deed is kept");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-deed-far", tickLimit = FAR_LIMIT)
  public void retirementLoadsAndWalksChunksNobodyIsNear(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final VaultSite near = rig.site();
    final BlockBox bounds = near.bounds();
    final BlockBox reaching =
        new BlockBox(
            bounds.getMinX(),
            bounds.getMinY(),
            bounds.getMinZ(),
            bounds.getMaxX() + FAR_BLOCKS,
            bounds.getMaxY(),
            bounds.getMaxZ());
    final ChunkPos far = new ChunkPos((bounds.getMaxX() + FAR_BLOCKS) >> 4, bounds.getMinZ() >> 4);
    context.assertFalse(world.isChunkLoaded(far.x, far.z), "The far chunk should start unloaded");
    VaultSites.of(world)
        .put(
            new VaultSite(
                near.key(),
                near.type(),
                reaching,
                near.wards(),
                near.entrance(),
                near.fixtures(),
                near.run(),
                near.shift(),
                near.runs(),
                near.rooms(),
                near.sockets(),
                near.staffRooms()));
    final ServerPlayerEntity player = holder(context, new ItemStack(Items.AIR));
    VaultRetirement.retire(world, rig.site(), player);
    context.assertTrue(
        VaultRetirements.of(world).isRunning(near.key()), "The walk should span many ticks");
    awaitWalk(context, rig, player, near.key());
  }

  private static void awaitWalk(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final long site) {
    if (VaultRetirements.of(context.getWorld()).isRunning(site)) {
      context.waitAndRun(1, () -> awaitWalk(context, rig, player, site));
      return;
    }
    context.assertTrue(
        context.getBlockState(VaultTestRig.SHELL).isOf(Blocks.STONE_BRICKS),
        "The walk should have reached the shell");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anEnemyDoesNotOutliveRetirement(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.TURNKEY_POST, new BlockPos(2, 1, 7));
    final ServerPlayerEntity player = holder(context, deedFor(context, rig.site()));
    final ServerPlayerEntity inside =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    context.waitAndRun(
        30,
        () -> {
          rig.use(player);
          rig.use(player);
          context.waitAndRun(
              SWEEP_TICKS,
              () -> {
                final List<?> guards =
                    context
                        .getWorld()
                        .getEntitiesByClass(
                            com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity.class,
                            new net.minecraft.util.math.Box(
                                    context.getAbsolutePos(VaultTestRig.INSIDE))
                                .expand(12.0),
                            guard -> true);
                context.assertTrue(guards.isEmpty(), "No guard should remain");
                rig.finish(player, inside);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-deed-abandon", tickLimit = LIMIT)
  public void anAbandonedVaultStopsItsFailsafeAndDrains(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final BlockPos source = new BlockPos(8, 5, 8);
    rig.with(VaultFixture.FLUID_SOURCE, source);
    rig.heatTo(95);
    final long at = world.getTime();
    VaultSites.of(world).updateRun(rig.site().key(), run -> run.withFailsafe(at, 0, 0L));
    VaultFailsafes.of(VaultTypes.of(context.getWorld(), VaultTypes.MINT))
        .run(world, rig.site(), 0L);
    context.assertTrue(context.getBlockState(source).isOf(Blocks.LAVA), "The pour should start");
    final long key = rig.site().key();
    VaultRetirement.abandon(world, rig.site());
    context.assertTrue(!rig.site().run().failsafeRunning(), "The clock should stop");
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "A retired site is quiet");
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> !VaultRestores.of(world).isRunning(key),
        "The restore should not wait on a band that can no longer fall",
        () -> {
          context.assertTrue(context.getBlockState(source).isAir(), "The lava should drain");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-deed-parked", tickLimit = LIMIT)
  public void aRetiredSiteDoesNotHoldARestoreAtItsLastBand(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final long key = rig.site().key();
    VaultRestoration.afterFailsafe(world, rig.site());
    VaultSites.of(world).updateRun(key, run -> run.withHeat(70, HeatBand.ALARM).asRetired());
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> !VaultRestores.of(world).isRunning(key),
        "A retired site never falls quiet, so its restore must not wait for that",
        rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-deed-abandon-door", tickLimit = LIMIT)
  public void anAbandonedVaultLeavesItsDoorUnlockedWithNoKey(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerWorld world = context.getWorld();
    final long key = rig.site().key();
    final BlockPos door = rig.door().origin();
    VaultRetirement.abandon(world, rig.site());
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> !VaultRetirements.of(world).isRunning(key),
        "The walk should finish",
        () -> {
          context.assertTrue(!SealedDoors.isSealed(world.getBlockState(door)), "A plain door");
          context.assertTrue(
              !DoorLocks.store(world).get(door).orElseThrow().locked(),
              "Nobody has a key, so the door must not stay locked");
          context.assertTrue(
              world
                  .getEntitiesByClass(ItemEntity.class, Box.from(rig.site().bounds()), item -> true)
                  .isEmpty(),
              "No key should drop");
          rig.finish();
        });
  }
}
