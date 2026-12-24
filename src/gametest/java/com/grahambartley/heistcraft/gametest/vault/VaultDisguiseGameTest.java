package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import com.grahambartley.heistcraft.vault.disguise.CoverSync;
import com.grahambartley.heistcraft.vault.disguise.Disguises;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.shared.guns.api.FittedMods;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class VaultDisguiseGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-disguise";
  private static final String GAIN_BATCH = "vault-disguise-gain";
  private static final int LIMIT = 300;
  private static final float FACING_THE_MIDDLE = 90.0f;
  private static final float FACING_AWAY = -90.0f;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final int STIRRING_HEAT = 30;
  private static final int HIGHEST_GAIN = 500;
  private static final int HOLDS_FOR_TICKS = 40;

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity disguised(final TestContext context) {
    return disguised(context, MIDDLE);
  }

  private static ServerPlayerEntity disguised(final TestContext context, final BlockPos at) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, at).player();
    player.equipStack(EquipmentSlot.CHEST, new ItemStack(HeistGear.uniform()));
    return player;
  }

  private static void watching(final CountingOrderEntity guard) {
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_THE_MIDDLE);
  }

  private static CoverState state(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    return Disguises.stateOf(context.getWorld(), rig.site(), player);
  }

  private static int suspicion(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    return CoverSync.suspicion(context.getWorld(), rig.site(), player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDisguisedPlayerInAStaffOnlyAreaIsNotTrespassing(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = disguised(context);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "A uniform makes staff areas safe");
          context.assertTrue(state(context, rig, player) == CoverState.HELD, "Cover should hold");
          context.assertTrue(
              suspicion(context, rig, player) > 0, "Lingering near a guard should draw suspicion");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void fullSuspicionBlowsCoverAndRaisesTheAlarm(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    when(
        context,
        200,
        () ->
            state(context, rig, player) == CoverState.BLOWN
                && rig.site().run().band().atLeast(HeatBand.ALARM),
        "An armed player close to a guard should be found out and raise the alarm",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void suspicionFallsOnceNoGuardSeesThePlayer(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, RIGHT);
    watching(guard);
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(
              suspicion(context, rig, player) > 0, "A guard close by should draw suspicion");
          guard.setHeadYaw(FACING_AWAY);
          when(
              context,
              120,
              () -> suspicion(context, rig, player) == 0,
              "Out of sight, suspicion should fall back to nothing",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void hittingAClerkBlowsCoverAtOnce(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    final CountingOrderEntity clerk = stationed(context, rig, VaultEnemies.CLERK, LEFT);
    context.waitAndRun(
        5,
        () -> {
          clerk.damage(player.getDamageSources().playerAttack(player), 1.0f);
          context.assertTrue(
              state(context, rig, player) == CoverState.BLOWN,
              "A struck clerk is alerted at once, which blows cover");
          context.assertTrue(
              rig.site().run().band().atLeast(HeatBand.ALARM), "A blown cover raises the alarm");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrimeAGuardSeesBlowsCoverAtOnce(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    final BlockPos door = new BlockPos(4, 1, 3);
    LockTestSupport.placeVanillaDoor(context, door);
    final DoorLock lock = new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, true, false);
    DoorLocks.put(context.getWorld(), context.getAbsolutePos(door), lock);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    PuzzlePicking.open(player, context.getAbsolutePos(door), lock, PickTier.GOLD);
    when(
        context,
        80,
        () ->
            state(context, rig, player) == CoverState.BLOWN
                && rig.site().run().band().atLeast(HeatBand.ALARM),
        "Picking a lock in front of a guard should blow cover",
        () -> {
          PuzzleAttempts.shared().close(player.getUuid());
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlownCoverHoldsUntilTheVaultRearms(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    CoverBlowing.blow(context.getWorld(), rig.site(), player);
    context.assertTrue(state(context, rig, player) == CoverState.BLOWN, "Cover should be blown");
    context.assertFalse(
        Disguises.covered(context.getWorld(), rig.site(), player),
        "A blown cover no longer fools anyone");
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(
              state(context, rig, player) == CoverState.BLOWN,
              "A blown cover does not mend with time");
          final VaultSite site = rig.site();
          VaultEvents.ARMED.invoker().onSiteChanged(context.getWorld(), site);
          context.assertTrue(
              state(context, rig, player) == CoverState.HELD, "A re-armed vault forgets the face");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardLeavesADisguisedPlayerAloneAtStirring(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity staff = disguised(context);
    final ServerPlayerEntity stranger =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, RIGHT).player();
    rig.heatTo(STIRRING_HEAT);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    when(
        context,
        160,
        () -> stranger.equals(guard.getTarget()),
        "A guard on edge goes past staff for the stranger",
        () -> {
          context.assertTrue(
              staff.getHealth() == staff.getMaxHealth(), "A guard on edge should not attack staff");
          rig.finish(staff, stranger);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void eachPlayerBuildsTheirOwnSuspicion(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity armed = disguised(context);
    final ServerPlayerEntity crewmate = disguised(context);
    armed.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    context.waitAndRun(
        45,
        () -> {
          final int crewmateSuspicion = suspicion(context, rig, crewmate);
          context.assertTrue(crewmateSuspicion > 0, "A guard close by draws suspicion on each");
          context.assertTrue(
              suspicion(context, rig, armed) > crewmateSuspicion,
              "Only the player holding a weapon should draw the extra suspicion");
          rig.finish(armed, crewmate);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFoldedGunDrawsNoMoreSuspicionThanEmptyHands(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity armed = disguised(context);
    final ServerPlayerEntity concealing = disguised(context);
    final ServerPlayerEntity unarmed = disguised(context);
    final ItemStack folded = new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL));
    FittedMods.fit(concealing, folded, new ItemStack(Gunsmithing.mod(GunMod.FOLDING_STOCK)))
        .orElseThrow();
    armed.setStackInHand(Hand.MAIN_HAND, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    concealing.setStackInHand(Hand.MAIN_HAND, folded);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    context.waitAndRun(
        45,
        () -> {
          final int plain = suspicion(context, rig, unarmed);
          context.assertTrue(plain > 0, "A guard close by draws suspicion on each");
          context.assertEquals(
              suspicion(context, rig, concealing),
              plain,
              "suspicion of a player with a folded gun");
          context.assertTrue(
              suspicion(context, rig, armed) > plain,
              "A gun with a fixed stock should draw the extra suspicion");
          rig.finish(armed, concealing, unarmed);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void oneBlownCoverLeavesACrewmateDisguised(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity blown = disguised(context);
    final ServerPlayerEntity crewmate = disguised(context);
    CoverBlowing.blow(context.getWorld(), rig.site(), blown);
    context.assertTrue(state(context, rig, blown) == CoverState.BLOWN, "Cover should be blown");
    context.assertTrue(
        rig.site().run().band().atLeast(HeatBand.ALARM), "A blown cover raises the alarm for all");
    context.assertTrue(
        state(context, rig, crewmate) == CoverState.HELD
            && Disguises.covered(context.getWorld(), rig.site(), crewmate),
        "A crewmate's uniform still disguises them");
    context.assertTrue(
        suspicion(context, rig, crewmate) == 0, "A crewmate does not take on the suspicion");
    rig.finish(blown, crewmate);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardAtAlarmHuntsTheBlownPlayerNotTheCoveredCrewmate(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity crewmate = disguised(context);
    final ServerPlayerEntity blown = disguised(context, RIGHT);
    CoverBlowing.blow(context.getWorld(), rig.site(), blown);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    when(
        context,
        160,
        () -> blown.equals(guard.getTarget()),
        "A guard at alarm goes past the covered crewmate for the blown player",
        () ->
            context.waitAndRun(
                HOLDS_FOR_TICKS,
                () -> {
                  context.assertTrue(
                      blown.equals(guard.getTarget()), "The guard should stay on the blown player");
                  context.assertTrue(
                      crewmate.getHealth() == crewmate.getMaxHealth(),
                      "A guard at alarm should leave the covered crewmate alone");
                  rig.finish(blown, crewmate);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withoutTheUniformThereIsNoCover(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = disguised(context);
    player.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    when(
        context,
        80,
        () -> rig.site().run().heat() > 0 && state(context, rig, player) == CoverState.NONE,
        "Without the uniform a staff only area is trespassing",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = GAIN_BATCH, tickLimit = LIMIT)
  public void theGainSettingSpeedsSuspicion(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    service.update(original.withHeists(original.heists().withSuspicionGain(HIGHEST_GAIN)));
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = disguised(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    when(
        context,
        45,
        () -> state(context, rig, player) == CoverState.BLOWN,
        "At five times the gain an armed player is found out within two checks",
        () -> {
          service.update(original);
          rig.finish(player);
        });
  }
}
