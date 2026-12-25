package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.BellringerEntity;
import com.grahambartley.heistcraft.vault.enemy.ClerkEntity;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.RingBellGoal;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.enemy.WindUpMeleeGoal;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public final class VaultEnemyGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-enemy";
  private static final int LIMIT = 300;
  private static final int SHORT_WIND_UP = 3;
  private static final int PAST_THE_NOTICE_WINDOW = (int) CrimeLog.NOTICE_TICKS + 2;
  private static final float FACING_THE_MIDDLE = 90.0f;
  private static final float FACING_LEFT = 90.0f;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final BlockPos RIGHT_FAR = new BlockPos(7, 1, 1);
  private static final BlockPos WARDED_BELL = new BlockPos(1, 1, 7);
  private static final int ALMOST_ONE_HEAT_IN_TENTHS = 9;
  private static final int HOLDS_FOR_TICKS = 60;
  private static final int MOST_TICKS_TO_RING = 40;

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static final int HIGH_BELL = 3;

  private static VaultTestRig belled(
      final TestContext context, final VaultTestRig rig, final BlockPos pull) {
    final BlockPos bell = pull.up(HIGH_BELL);
    context.setBlockState(bell, Blocks.BELL);
    context.setBlockState(pull, VaultAlarmBlocks.bellPull());
    return rig.with(VaultFixture.BELL, bell).with(VaultFixture.BELL_PULL, pull);
  }

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos pos) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, pos).player();
  }

  private static boolean near(
      final TestContext context,
      final net.minecraft.entity.Entity entity,
      final BlockPos pos,
      final double reach) {
    return entity.squaredDistanceTo(context.getAbsolutePos(pos).toCenterPos()) <= reach * reach;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTurnkeyWalksItsRoute(TestContext context) {
    final VaultTestRig rig =
        rig(context).with(VaultFixture.ROUTE, LEFT).with(VaultFixture.ROUTE, RIGHT);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    when(
        context,
        100,
        () -> near(context, turnkey, LEFT, 2.5),
        "The Turnkey should reach one end of the route",
        () ->
            when(
                context,
                160,
                () -> near(context, turnkey, RIGHT, 2.5),
                "The Turnkey should walk on to the other end",
                rig::finish));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTurnkeyClosesADoorLeftOpenAndReportsIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(RIGHT, Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.OPEN, true));
    context.setBlockState(
        RIGHT.up(),
        Blocks.OAK_DOOR
            .getDefaultState()
            .with(DoorBlock.OPEN, true)
            .with(DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
    stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    when(
        context,
        200,
        () -> !context.getBlockState(RIGHT).get(DoorBlock.OPEN),
        "The Turnkey should shut the open door",
        () -> {
          context.assertTrue(rig.site().run().heat() > 0, "A door left open should raise heat");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTurnkeysBlowLandsAfterItsWindUp(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    turnkey.setAiDisabled(true);
    final VillagerEntity target = context.spawnEntity(EntityType.VILLAGER, LEFT.east());
    target.setAiDisabled(true);
    turnkey.setTarget(target);
    final WindUpMeleeGoal goal = new WindUpMeleeGoal(turnkey, 1.0, SHORT_WIND_UP);
    goal.start();
    for (int tick = 0; tick < SHORT_WIND_UP; tick++) {
      goal.tick();
    }
    context.assertTrue(
        target.getHealth() == target.getMaxHealth(), "The blow waits for the wind up");
    goal.tick();
    context.assertTrue(target.getHealth() < target.getMaxHealth(), "The Turnkey lands a blow");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTurnkeyNeverOpensTheSealedDoor(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.INSIDE);
    stationed(context, rig, VaultEnemies.TURNKEY, VaultTestRig.OUTSIDE);
    context.waitAndRun(
        120,
        () -> {
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void atStirringAGuardWalksToTheLastNoise(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    VaultNoise.hear(context.getWorld(), rig.site(), context.getAbsolutePos(RIGHT));
    rig.heatTo(30);
    when(
        context,
        160,
        () -> near(context, turnkey, RIGHT, 3.0),
        "The guard should go to the noise",
        rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardThatSeesAPlayerWalkingAddsNoHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    stationed(context, rig, VaultEnemies.TURNKEY, RIGHT);
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "Being seen is not a crime");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardThatSeesATrespasserAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    when(
        context,
        80,
        () -> rig.site().run().heat() >= HeatSource.TRESPASS.heat(),
        "Being seen in a staff only area should add heat",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardHoldsFireAtQuietHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(
              player.getHealth() == player.getMaxHealth(), "A quiet guard should leave you be");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffHitAtQuietHeatFightsBack(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, RIGHT);
    context.waitAndRun(
        2,
        () -> {
          bailiff.damage(player.getDamageSources().playerAttack(player), 1.0f);
          when(
              context,
              38,
              () -> player.equals(bailiff.getTarget()),
              "A struck Bailiff should turn on the player",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSeenPickerAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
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
        () -> rig.site().run().heat() >= HeatSource.PICKING_SEEN.heat(),
        "A guard watching a lock get picked should add heat",
        () -> {
          PuzzleAttempts.shared().close(player.getUuid());
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSnappedPickAddsHeatOnlyIfSeen(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    final BlockPos door = context.getAbsolutePos(MIDDLE);
    LockTamperEvents.TAMPERED
        .invoker()
        .onTampered(context.getWorld(), door, LockTamper.SNAPPED, player);
    context.waitAndRun(
        PAST_THE_NOTICE_WINDOW,
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "An unseen snap adds no heat");
          watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
          LockTamperEvents.TAMPERED
              .invoker()
              .onTampered(context.getWorld(), door, LockTamper.SNAPPED, player);
          when(
              context,
              (int) CrimeLog.NOTICE_TICKS,
              () -> rig.site().run().heat() >= HeatSource.SNAPPED_PICK.heat(),
              "A seen snap adds heat once the guard is alerted",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKillNobodySeesAddsNoHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    final ClerkEntity clerk = stationed(context, rig, VaultEnemies.CLERK, RIGHT);
    context.waitAndRun(
        5,
        () -> {
          clerk.damage(player.getDamageSources().playerAttack(player), 100.0f);
          context.assertTrue(clerk.isDead(), "The hit should kill");
          context.waitAndRun(
              PAST_THE_NOTICE_WINDOW,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "An unseen kill adds no heat");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKillAnotherGuardSeesAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    final ClerkEntity clerk = stationed(context, rig, VaultEnemies.CLERK, LEFT);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    context.waitAndRun(
        5,
        () -> {
          clerk.damage(player.getDamageSources().playerAttack(player), 100.0f);
          when(
              context,
              (int) CrimeLog.NOTICE_TICKS,
              () -> rig.site().run().heat() >= HeatSource.FIGHTING.heat(),
              "A seen kill adds heat once the guard is alerted",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCreativePlayerIsNotSeen(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.with(VaultFixture.BARRACKS, MIDDLE);
    final ServerPlayerEntity player = survivor(context, MIDDLE);
    player.changeGameMode(GameMode.CREATIVE);
    watching(stationed(context, rig, VaultEnemies.TURNKEY, RIGHT));
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "A creative player adds no heat");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBellringerSprintsToTheBellAndRingsTheAlarm(TestContext context) {
    final VaultTestRig rig = belled(context, rig(context), RIGHT_FAR);
    final BellringerEntity ringer = stationed(context, rig, VaultEnemies.BELLRINGER, LEFT);
    rig.heatTo(30);
    when(
        context,
        40,
        ringer::isRunning,
        "The Bellringer should start running at stirring",
        () ->
            when(
                context,
                160,
                () -> rig.site().run().band().atLeast(HeatBand.ALARM),
                "A rung bell should raise the alarm",
                () -> {
                  context.assertTrue(
                      ((BellBlockEntity) context.getBlockEntity(RIGHT_FAR.up(HIGH_BELL))).ringing,
                      "The bell should swing");
                  rig.finish();
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBellringerWhoHasRungTicksOnSafely(TestContext context) {
    final VaultTestRig rig = belled(context, rig(context), RIGHT_FAR);
    final BellringerEntity ringer = stationed(context, rig, VaultEnemies.BELLRINGER, RIGHT);
    ringer.setAiDisabled(true);
    rig.heatTo(30);
    final RingBellGoal goal = new RingBellGoal(ringer);
    context.assertTrue(goal.canStart(), "A Bellringer beside the pull should go for it");
    goal.start();
    final BellBlockEntity bell = (BellBlockEntity) context.getBlockEntity(RIGHT_FAR.up(HIGH_BELL));
    for (int tick = 0; tick < MOST_TICKS_TO_RING && !bell.ringing; tick++) {
      goal.tick();
    }
    context.assertTrue(bell.ringing, "The Bellringer should have rung the bell");
    goal.tick();
    context.assertFalse(goal.canStart(), "A Bellringer does not go back to ring at alarm");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCutBellDoesNotSendTheBellringer(TestContext context) {
    final VaultTestRig rig = belled(context, rig(context), RIGHT_FAR);
    final BlockPos bell = context.getAbsolutePos(RIGHT_FAR.up(HIGH_BELL));
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.withCutBell(bell));
    final BellringerEntity ringer = stationed(context, rig, VaultEnemies.BELLRINGER, LEFT);
    rig.heatTo(30);
    context.waitAndRun(
        30,
        () -> {
          context.assertTrue(!ringer.isRunning(), "No uncut bell, so nothing to run for");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void heatHoldsWhileABellringerRunsAndCoolsOnceHeIsStopped(TestContext context) {
    final VaultTestRig rig = belled(context, rig(context), WARDED_BELL);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.INSIDE);
    final BellringerEntity ringer = stationed(context, rig, VaultEnemies.BELLRINGER, LEFT);
    rig.heatTo(40);
    final int heat = rig.site().run().heat();
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withCooling(ALMOST_ONE_HEAT_IN_TENTHS));
    context.waitAndRun(
        HOLDS_FOR_TICKS,
        () -> {
          context.assertTrue(
              VaultGarrison.bellringerRunning(context.getWorld(), rig.site()),
              "A Bellringer cut off from the bell should still be running");
          context.assertTrue(rig.site().run().heat() == heat, "Heat holds while he runs");
          ringer.kill();
          context.assertTrue(
              !VaultGarrison.bellringerRunning(context.getWorld(), rig.site()),
              "A dead Bellringer is not running");
          when(
              context,
              40,
              () -> rig.site().run().heat() < heat,
              "Heat should cool once the Bellringer is stopped",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aClerkHidesThenCallsForHelpIfIgnored(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, LEFT);
    final ClerkEntity clerk = stationed(context, rig, VaultEnemies.CLERK, MIDDLE);
    clerk.setHeadYaw(FACING_LEFT);
    when(
        context,
        20,
        clerk::isHiding,
        "The Clerk should hide from a nearby player he sees",
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "A nearby Clerk adds no heat");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffWaitsAtHisPostThenWalksAfterTheAlarm(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BAILIFF_POST, RIGHT);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, RIGHT);
    context.waitAndRun(
        20,
        () -> {
          context.assertTrue(near(context, bailiff, RIGHT, 2.0), "He should wait at his post");
          final ServerPlayerEntity player = survivor(context, LEFT);
          rig.heatTo(70);
          when(
              context,
              200,
              () -> near(context, bailiff, LEFT, 3.5),
              "He should walk after the player at the alarm",
              () -> {
                context.assertTrue(!bailiff.isSprinting(), "He never sprints");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffWindsUpBeforeHisBash(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, MIDDLE);
    final ServerPlayerEntity player = survivor(context, MIDDLE.east(2));
    final float full = player.getHealth();
    bailiff.setTarget(player);
    when(
        context,
        40,
        bailiff::isWindingUp,
        "He should wind up in reach",
        () -> {
          context.assertTrue(player.getHealth() == full, "The wind up leaves time to dodge");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTurnkeyWindsUpBeforeHisSwing(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    final ServerPlayerEntity player = survivor(context, MIDDLE.east(2));
    final float full = player.getHealth();
    turnkey.setTarget(player);
    when(
        context,
        60,
        turnkey::isWindingUp,
        "He should wind up in reach",
        () -> {
          context.assertTrue(player.getHealth() == full, "The wind up leaves time to dodge");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffWalksBackOnceTheSiteIsEmpty(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, RIGHT);
    bailiff.refreshPositionAndAngles(context.getAbsolutePos(LEFT), 0.0f, 0.0f);
    when(
        context,
        200,
        () -> near(context, bailiff, RIGHT, 2.0),
        "He should walk back to his post",
        rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTowerShieldStopsBlowsFromTheFrontOnly(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, MIDDLE);
    bailiff.setAiDisabled(true);
    bailiff.setHeadYaw(-90.0f);
    final ServerPlayerEntity player = survivor(context, RIGHT);
    final DamageSource blow = context.getWorld().getDamageSources().playerAttack(player);
    final float full = bailiff.getHealth();
    context.assertTrue(!bailiff.damage(blow, 6.0f), "The shield should stop a blow from the front");
    context.assertTrue(bailiff.getHealth() == full, "A blocked blow should do nothing");
    player.teleport(
        context.getWorld(),
        context.getAbsolutePos(LEFT).getX() + 0.5,
        context.getAbsolutePos(LEFT).getY(),
        context.getAbsolutePos(LEFT).getZ() + 0.5,
        0.0f,
        0.0f);
    context.assertTrue(bailiff.damage(blow, 6.0f), "A blow from behind should land");
    context.assertTrue(bailiff.getHealth() < full, "A blow from behind should hurt");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anAxeKnocksTheTowerShieldDown(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BailiffEntity bailiff = stationed(context, rig, VaultEnemies.BAILIFF, MIDDLE);
    bailiff.setAiDisabled(true);
    bailiff.setHeadYaw(-90.0f);
    final ServerPlayerEntity player = survivor(context, RIGHT);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
    final DamageSource blow = context.getWorld().getDamageSources().playerAttack(player);
    bailiff.damage(blow, 6.0f);
    context.assertTrue(!bailiff.isShieldUp(), "An axe should knock the shield down");
    context.assertTrue(bailiff.damage(blow, 6.0f), "With the shield down a blow lands");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aNoiseIsOnlyHeardInItsOwnDimension(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final ServerWorld nether = world.getServer().getWorld(World.NETHER);
    VaultNoise.hear(world, rig.site(), context.getAbsolutePos(RIGHT));
    context.assertTrue(VaultNoise.last(world, rig.site()).isPresent(), "It was heard here");
    context.assertTrue(VaultNoise.last(nether, rig.site()).isEmpty(), "Not in the Nether");
    rig.finish();
  }

  private static void watching(final CountingOrderEntity guard) {
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_THE_MIDDLE);
  }
}
