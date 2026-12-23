package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.deed.DeedRecord;
import com.grahambartley.heistcraft.vault.enemy.AuditorEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class VaultAdvancementGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-advancements";
  private static final int LIMIT = 160;
  private static final int A_SECOND_PASSES = 22;
  private static final BlockPos INSIDE = new BlockPos(5, 1, 7);
  private static final BlockPos OUTSIDE_THE_SITE = new BlockPos(4, 1, -8);
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos BOSS = new BlockPos(4, 1, 1);
  private static final BlockPos DOOR_STAND = new BlockPos(4, 1, 2);
  private static final BlockPos GOLD_DOOR = new BlockPos(1, 1, 7);
  private static final BlockPos IRON_DOOR = new BlockPos(1, 3, 7);
  private static final BlockPos DIAMOND_DOOR = new BlockPos(1, 5, 7);
  private static final BlockPos GOLD_BOX = new BlockPos(7, 1, 7);
  private static final BlockPos IRON_BOX = new BlockPos(7, 3, 7);
  private static final BlockPos DIAMOND_BOX = new BlockPos(7, 5, 7);
  private static final long FAILSAFE_LATER = 100_000L;
  private static final int ALARM_HEAT = 60;

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos where) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, where).player();
  }

  private static void loot(
      final TestContext context,
      final ServerPlayerEntity player,
      final BlockPos box,
      final DepositBoxKind kind) {
    VaultLootSupport.place(context, box, kind);
    VaultLootSupport.use(context, player, box);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
  }

  private static void getAway(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.LEFT.invoker().onPlayerAtSite(context.getWorld(), rig.site(), player);
  }

  private static void moveTo(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relative) {
    final BlockPos to = context.getAbsolutePos(relative);
    player.refreshPositionAndAngles(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.0f, 0.0f);
  }

  private static void assertEarned(
      final TestContext context, final ServerPlayerEntity player, final String path) {
    context.assertTrue(AdvancementTestSupport.earned(context, player, path), path + " is earned");
  }

  private static void assertNotEarned(
      final TestContext context, final ServerPlayerEntity player, final String path) {
    context.assertFalse(AdvancementTestSupport.earned(context, player, path), path + " is not");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void enteringAVaultCasesTheJoint(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          assertEarned(context, player, "casing_the_joint");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAfterAQuietTopPrizeIsASmoothRun(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = survivor(context, INSIDE);

    loot(context, player, BOX, DepositBoxKind.TOP);

    assertNotEarned(context, player, "smooth_criminal");
    getAway(context, rig, player);
    assertEarned(context, player, "smooth_criminal");
    assertNotEarned(context, player, "quiet_as_a_mouse");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aQuietDeepReserveIsQuietAsAMouse(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    final ServerPlayerEntity player = survivor(context, INSIDE);

    loot(context, player, BOX, DepositBoxKind.TOP);

    assertEarned(context, player, "quiet_as_a_mouse");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLoudReserveEarnsNeither(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    rig.heatTo(ALARM_HEAT);

    loot(context, player, BOX, DepositBoxKind.TOP);
    getAway(context, rig, player);

    assertNotEarned(context, player, "quiet_as_a_mouse");
    assertNotEarned(context, player, "smooth_criminal");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lootingEveryBankLevelInOneRunIsABankJob(TestContext context) {
    final VaultTestRig rig = bank(context);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    final ServerPlayerEntity partner = survivor(context, INSIDE);

    loot(context, player, GOLD_BOX, DepositBoxKind.ORDINARY);
    loot(context, player, IRON_BOX, DepositBoxKind.ORDINARY);
    assertNotEarned(context, player, "bank_job");
    loot(context, partner, IRON_BOX.north(), DepositBoxKind.ORDINARY);
    loot(context, player, DIAMOND_BOX, DepositBoxKind.ORDINARY);

    assertEarned(context, player, "bank_job");
    assertNotEarned(context, partner, "bank_job");
    rig.finish(player, partner);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingEndsTheRunSoABankJobStartsOver(TestContext context) {
    final VaultTestRig rig = bank(context);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          loot(context, player, GOLD_BOX, DepositBoxKind.ORDINARY);
          loot(context, player, IRON_BOX, DepositBoxKind.ORDINARY);
          moveTo(context, player, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                moveTo(context, player, INSIDE);
                loot(context, player, DIAMOND_BOX, DepositBoxKind.ORDINARY);
                assertNotEarned(context, player, "bank_job");
                rig.finish(player);
              });
        });
  }

  private static VaultTestRig bank(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.GOLD);
    level(context, rig, GOLD_DOOR, LockMetal.GOLD);
    level(context, rig, IRON_DOOR, LockMetal.IRON);
    level(context, rig, DIAMOND_DOOR, LockMetal.DIAMOND);
    return rig;
  }

  private static void level(
      final TestContext context,
      final VaultTestRig rig,
      final BlockPos door,
      final LockMetal metal) {
    DoorLocks.put(
        context.getWorld(),
        context.getAbsolutePos(door),
        new DoorLock(UUID.randomUUID(), metal, true));
    rig.with(VaultFixture.SEALED_DOOR, door);
  }

  private void escape(
      final TestContext context,
      final RegistryKey<VaultType> type,
      final LockMetal metal,
      final String path) {
    final VaultTestRig rig = VaultTestRig.build(context, type, metal);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    final ServerWorld world = context.getWorld();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          VaultSites.of(world)
              .updateRun(rig.site().key(), run -> run.withFailsafe(world.getTime(), 0, 0L));
          moveTo(context, player, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                assertEarned(context, player, path);
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAFloodAliveIsSwimForIt(TestContext context) {
    escape(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER, "swim_for_it");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAPourAliveIsTheFloorIsLava(TestContext context) {
    escape(context, VaultTypes.MINT, LockMetal.IRON, "the_floor_is_lava");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingDuringTheWarningIsNotAnEscape(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    final ServerWorld world = context.getWorld();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          VaultSites.of(world)
              .updateRun(
                  rig.site().key(),
                  run -> run.withFailsafe(world.getTime() + FAILSAFE_LATER, 0, 0L));
          moveTo(context, player, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                assertNotEarned(context, player, "the_floor_is_lava");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingInTheFloodIsNotAnEscape(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerPlayerEntity player = survivor(context, INSIDE);
    final ServerWorld world = context.getWorld();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          VaultSites.of(world)
              .updateRun(rig.site().key(), run -> run.withFailsafe(world.getTime(), 0, 0L));
          player.kill();
          moveTo(context, player, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                assertNotEarned(context, player, "swim_for_it");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void beatingTheAuditorIsTaxEvasion(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = survivor(context, DOOR_STAND);
    final AuditorEntity auditor =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.AUDITOR, BOSS);

    auditor.kill();

    context.waitAndRun(
        2,
        () -> {
          assertEarned(context, player, "tax_evasion");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void retiringAVaultIsHomeSweetVault(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final VaultSite site = rig.site();
    final ServerPlayerEntity player = survivor(context, DOOR_STAND);
    final ItemStack deed = new ItemStack(VaultItems.deed());
    deed.set(
        VaultItems.deedRecord(),
        new DeedRecord(
            site.key(),
            site.type(),
            context.getWorld().getRegistryKey().getValue(),
            site.entrance()));
    player.setStackInHand(Hand.MAIN_HAND, deed);

    rig.use(player);
    assertNotEarned(context, player, "home_sweet_vault");
    rig.use(player);

    assertEarned(context, player, "home_sweet_vault");
    rig.finish(player);
  }
}
