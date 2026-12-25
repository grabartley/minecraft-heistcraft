package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gametest.lock.MinigameTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitches;
import com.grahambartley.heistcraft.keyhole.KeyholeUse;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlockEntity;
import com.grahambartley.heistcraft.vault.kit.ThermalDrilling;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.HeistClock;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;

public final class HeistClockGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "heist-clock";
  private static final String PICKED_BATCH = "heist-clock-picked";
  private static final int LIMIT = 160;
  private static final int A_SECOND_PASSES = 22;
  private static final int LONGEST_DRILLING = 1000;
  private static final int LONGEST_PICK = 20;
  private static final float BLAST = 2.0f;
  private static final int EMERALDS = 7;
  private static final int HEAT_AT_ALARM = 60;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos BY_THE_BOX = new BlockPos(5, 1, 7);
  private static final BlockPos LEFT_KEYHOLE = new BlockPos(1, 2, 7);
  private static final BlockPos RIGHT_KEYHOLE = new BlockPos(7, 2, 7);
  private static final BlockPos CREW_BOX = new BlockPos(4, 1, 7);
  private static final BlockPos BETWEEN_THE_KEYHOLES = new BlockPos(4, 1, 6);
  private static final BlockPos LOCKED_DOOR = new BlockPos(2, 1, 7);
  private static final BlockPos IN_FRONT_OF_THE_DOOR = LOCKED_DOOR.north(2);
  private static final BlockPos PLATE = new BlockPos(2, 1, 2);
  private static final BlockPos BESIDE_THE_DRILL = new BlockPos(5, 1, 2);
  private static final BlockPos GUARD_POST = new BlockPos(6, 1, 2);
  private static final BlockPos OUTSIDE_THE_SITE = new BlockPos(4, 12, 4);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ConnectedTestPlayer survivor(final TestContext context, final BlockPos where) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, where);
  }

  private static HeistClock clockOf(final VaultTestRig rig, final ServerPlayerEntity player) {
    return rig.site().run().clockOf(player.getUuid()).orElseThrow();
  }

  private static void assertRunning(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final String act) {
    context.assertTrue(
        rig.site().run().clockOf(player.getUuid()).filter(HeistClock::running).isPresent(),
        act + " should start the clock");
  }

  private static void assertNotStarted(
      final TestContext context, final VaultTestRig rig, final String act) {
    context.assertTrue(rig.site().run().clocks().isEmpty(), act + " should not start the clock");
  }

  private static void lockedDoor(final TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOCKED_DOOR);
    LockTestSupport.fit(context, LOCKED_DOOR, true);
  }

  private static BlockPos drillSpot(final VaultTestRig rig) {
    return rig.door().origin().north();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKeyTurnedInALockStartsItAndLockingUpDoesNot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    LockTestSupport.placeVanillaDoor(context, LOCKED_DOOR);
    final UUID lock = LockTestSupport.fit(context, LOCKED_DOOR, false).id();
    player.setStackInHand(Hand.MAIN_HAND, LockTestSupport.key(LockMetal.IRON, lock));

    player.setSneaking(true);
    VaultLootSupport.use(context, player, LOCKED_DOOR);
    context.assertTrue(isLocked(context), "The key should lock the door");
    assertNotStarted(context, rig, "Locking a door");

    VaultLootSupport.use(context, player, LOCKED_DOOR);
    context.assertFalse(isLocked(context), "The key should unlock the door");
    assertRunning(context, rig, player, "Unlocking a door");
    rig.finish(player);
  }

  private static boolean isLocked(final TestContext context) {
    return DoorLocks.store(context.getWorld())
        .get(context.getAbsolutePos(LOCKED_DOOR))
        .orElseThrow()
        .locked();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKeyInAKeyholeSwitchStartsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE).player();
    context.setBlockState(
        PLATE,
        KeyholeSwitches.block(LockMetal.IRON)
            .getDefaultState()
            .with(WallMountedBlock.FACE, BlockFace.FLOOR));
    player.setStackInHand(
        Hand.MAIN_HAND, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));

    useKeyhole(context, player);
    assertNotStarted(context, rig, "Binding a switch to a key");
    useKeyhole(context, player);

    assertRunning(context, rig, player, "Turning a keyhole switch");
    rig.finish(player);
  }

  private static void useKeyhole(final TestContext context, final ServerPlayerEntity player) {
    final BlockPos plate = context.getAbsolutePos(PLATE);
    KeyholeUse.onUseBlock(
        player,
        context.getWorld(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(plate), Direction.UP, plate, false));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLockedDoorBrokenByHandStartsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    lockedDoor(context);

    player.interactionManager.tryBreakBlock(context.getAbsolutePos(LOCKED_DOOR));

    context.assertTrue(context.getBlockState(LOCKED_DOOR).isAir(), "The door should break");
    assertRunning(context, rig, player, "Breaking a locked door");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLockedDoorBlownOpenStartsItForWhoeverSetTheCharge(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, GUARD_POST).player();
    lockedDoor(context);
    final Vec3d at = Vec3d.ofCenter(context.getAbsolutePos(LOCKED_DOOR));

    context
        .getWorld()
        .createExplosion(player, at.x, at.y, at.z, BLAST, World.ExplosionSourceType.TNT);

    context.assertTrue(context.getBlockState(LOCKED_DOOR).isAir(), "The door should blow open");
    assertRunning(context, rig, player, "Blowing a locked door open");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-clock-breached", tickLimit = LIMIT)
  public void aLockedDoorOpenedByABreachingShellStartsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, IN_FRONT_OF_THE_DOOR).player();
    lockedDoor(context);
    FirearmTestSupport.fireAtBlock(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        LOCKED_DOOR);
    TestWaits.when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> DoorTestSupport.isOpen(context, LOCKED_DOOR),
        "The shell should swing the door open",
        () -> {
          assertRunning(context, rig, player, "Breaching a locked door");
          rig.finish(player);
        });
  }

  @BeforeBatch(batchId = PICKED_BATCH)
  public void pickQuickly(final ServerWorld world) {
    MinigameTestSupport.picking(world, false);
  }

  @AfterBatch(batchId = PICKED_BATCH)
  public void pickAsUsual(final ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @GameTest(templateName = TEMPLATE, batchId = PICKED_BATCH, tickLimit = LIMIT)
  public void aFinishedPickStartsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, IN_FRONT_OF_THE_DOOR).player();
    lockedDoor(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    VaultLootSupport.use(context, player, LOCKED_DOOR);
    assertNotStarted(context, rig, "Putting a pick in a lock");
    TestWaits.when(
        context,
        LONGEST_PICK,
        () -> !isLocked(context),
        "The lock should be picked",
        () -> {
          assertRunning(context, rig, player, "Picking a lock");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlastSetOffByAnotherDoesNotTakeTheCredit(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, GUARD_POST).player();
    lockedDoor(context);
    final ServerWorld world = context.getWorld();
    final Vec3d at = Vec3d.ofCenter(context.getAbsolutePos(LOCKED_DOOR));
    final AtomicBoolean another = new AtomicBoolean();
    final ExplosionBehavior setsOffAnother =
        new ExplosionBehavior() {
          @Override
          public boolean canDestroyBlock(
              final Explosion explosion,
              final BlockView view,
              final BlockPos pos,
              final BlockState state,
              final float power) {
            if (another.compareAndSet(false, true)) {
              world.createExplosion(
                  null, at.x, at.y + BLAST * 4, at.z, 0.0f, World.ExplosionSourceType.NONE);
            }
            return true;
          }
        };

    world.createExplosion(
        player, null, setsOffAnother, at, BLAST, false, World.ExplosionSourceType.TNT);

    context.assertTrue(context.getBlockState(LOCKED_DOOR).isAir(), "The door should blow open");
    context.assertTrue(another.get(), "The second blast should go off inside the first");
    assertRunning(context, rig, player, "Setting off the first blast");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSkeletonKeyInTheVaultDoorStartsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultItems.skeletonKey()));

    rig.use(player);

    assertRunning(context, rig, player, "Opening the vault door with a key");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void openingAnUnlockedVaultDoorStartsItFromOutsideOnly(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer joined = survivor(context, rig.clearOfTheSwing());
    final ServerPlayerEntity player = joined.player();
    rig.use(player);
    context.assertFalse(rig.isShut(), "The door should let a player out");
    assertNotStarted(context, rig, "Letting yourself out");
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          rig.use(player);
          context.assertTrue(rig.isShut(), "The door should shut again");
          DoorLocks.store(context.getWorld())
              .get(rig.door().origin())
              .filter(lock -> lock.locked())
              .ifPresent(
                  lock -> DoorLocks.put(context.getWorld(), rig.door().origin(), lock.toggled()));
          joined.standingAt(context, VaultTestRig.OUTSIDE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                rig.use(player);
                context.assertFalse(rig.isShut(), "The unlocked door should open");
                assertRunning(context, rig, player, "Opening the vault door");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThermalDrillStartsItForWhoeverMountsItAndWhoeverGuardsIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity driller = survivor(context, VaultTestRig.OUTSIDE).player();
    final ServerPlayerEntity helper = survivor(context, BESIDE_THE_DRILL).player();
    driller.setInvulnerable(true);
    helper.setInvulnerable(true);
    driller.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.thermalDrill()));

    rig.use(driller);
    assertRunning(context, rig, driller, "Mounting a drill");
    context.assertTrue(
        rig.site().run().clockOf(helper.getUuid()).isEmpty(), "A bystander's clock waits");

    final ThermalDrillBlockEntity drill =
        (ThermalDrillBlockEntity) world.getBlockEntity(drillSpot(rig));
    for (int second = 0; second < LONGEST_DRILLING && rig.lock().locked(); second++) {
      ThermalDrilling.second(world, drill);
    }
    context.assertFalse(rig.lock().locked(), "The drill should get through");
    assertRunning(context, rig, helper, "Drilling the vault door open");
    world.removeBlock(drillSpot(rig), false);
    rig.finish(driller, helper);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void openingABoxStartsItForTheWholeCrewButNotForAStranger(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    final ServerPlayerEntity mate = survivor(context, OUTSIDE_THE_SITE).player();
    final ServerPlayerEntity stranger = survivor(context, BY_THE_BOX).player();
    CrewTestSupport.crewOf(player, mate);
    rig.spendInside(VaultRun.EARNING_SECONDS, player);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);

    VaultLootSupport.use(context, player, BOX);

    assertRunning(context, rig, player, "Opening a box");
    assertRunning(context, rig, mate, "A crew member opening a box");
    context.assertTrue(
        rig.site().run().clockOf(stranger.getUuid()).isEmpty(), "A stranger has their own clock");
    CrewTestSupport.disband(context.getWorld().getServer(), player, mate);
    rig.finish(player, mate, stranger);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoKeyholesTurnedTogetherStartItForBothHands(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, CREW_BOX, DepositBoxKind.CREW);
    context.setBlockState(
        CREW_BOX, context.getBlockState(CREW_BOX).with(DepositBoxBlock.LOCK, BoxLock.TWIN));
    context.setBlockState(LEFT_KEYHOLE, TwinKeyholes.block());
    context.setBlockState(RIGHT_KEYHOLE, TwinKeyholes.block());
    final ServerPlayerEntity left = survivor(context, BETWEEN_THE_KEYHOLES).player();
    final ServerPlayerEntity right = survivor(context, BETWEEN_THE_KEYHOLES).player();

    VaultLootSupport.use(context, left, LEFT_KEYHOLE);
    assertNotStarted(context, rig, "One keyhole of two");
    VaultLootSupport.use(context, right, RIGHT_KEYHOLE);

    assertRunning(context, rig, left, "Turning both keyholes");
    assertRunning(context, rig, right, "Turning both keyholes");
    rig.finish(left, right);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void attackingACountingOrderMemberStartsItAndTalkingToOneDoesNot(
      final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BESIDE_THE_DRILL).player();
    final TurnkeyEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, GUARD_POST);
    guard.setAiDisabled(true);

    player.interact(guard, Hand.MAIN_HAND);
    assertNotStarted(context, rig, "Using a guard");
    player.attack(guard);

    assertRunning(context, rig, player, "Attacking a guard");
    guard.discard();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRescueBoxAndACreativePlayerDoNotStartIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    VaultLootSupport.place(context, BOX, DepositBoxKind.RESCUE)
        .hold(player.getUuid(), List.of(new ItemStack(Items.EMERALD)));
    VaultLootSupport.use(context, player, BOX);
    context.assertTrue(VaultLootSupport.isViewing(player), "The rescue box should open");
    assertNotStarted(context, rig, "Opening a rescue box");
    player.closeHandledScreen();

    final ServerPlayerEntity creative = survivor(context, BY_THE_BOX).player();
    creative.changeGameMode(GameMode.CREATIVE);
    lockedDoor(context);

    creative.interactionManager.tryBreakBlock(context.getAbsolutePos(LOCKED_DOOR));

    context.assertTrue(context.getBlockState(LOCKED_DOOR).isAir(), "The door should break");
    assertNotStarted(context, rig, "A creative player");
    rig.finish(player, creative);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAndComingBackKeepsItRunningUntilTheGetaway(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer joined = survivor(context, BY_THE_BOX);
    final ServerPlayerEntity player = joined.player();
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    VaultLootSupport.use(context, player, BOX);
    player.closeHandledScreen();
    final long started = context.getWorld().getTime();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          joined.standingAt(context, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                assertRunning(context, rig, player, "Leaving with no prize");
                joined.standingAt(context, BY_THE_BOX);
                VaultLootSupport.use(context, player, BOX);
                VaultLootSupport.takeOne(player);
                player.closeHandledScreen();
                context.waitAndRun(
                    A_SECOND_PASSES,
                    () -> {
                      final long ran = context.getWorld().getTime() - started;
                      VaultEvents.LEFT
                          .invoker()
                          .onPlayerAtSite(context.getWorld(), rig.site(), player);
                      final HeistClock clock = clockOf(rig, player);
                      context.assertTrue(clock.stopped(), "The getaway should stop the clock");
                      context.assertTrue(
                          clock.ticks() == ran,
                          "The clock should show " + ran + ", got " + clock.ticks());
                      rig.finish(player);
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingWithThePrizeKeepsItRunningUntilALaterVisitIsLeftAlive(
      final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          player.kill();
          final ServerPlayerEntity back =
              context
                  .getWorld()
                  .getServer()
                  .getPlayerManager()
                  .respawnPlayer(player, false, Entity.RemovalReason.KILLED);
          back.changeGameMode(GameMode.SURVIVAL);
          ConnectedTestPlayer.stand(context, back, OUTSIDE_THE_SITE);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                context.assertTrue(clockOf(rig, back).running(), "Dying should not stop the clock");
                context.assertFalse(
                    AdvancementTestSupport.earned(context, back, "smooth_criminal"),
                    "Coming back to life outside is not a getaway");
                ConnectedTestPlayer.stand(context, back, BY_THE_BOX);
                context.waitAndRun(
                    A_SECOND_PASSES,
                    () -> {
                      ConnectedTestPlayer.stand(context, back, OUTSIDE_THE_SITE);
                      context.waitAndRun(
                          A_SECOND_PASSES,
                          () -> {
                            context.assertTrue(
                                clockOf(rig, back).stopped(), "Leaving alive should stop it");
                            context.assertTrue(
                                AdvancementTestSupport.earned(context, back, "smooth_criminal"),
                                "The later getaway ends the quiet run");
                            rig.finish(back);
                          });
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aChargeWhoseBlastStartsItCountsItsOwnAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    final TurnkeyEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, GUARD_POST);
    guard.setAiDisabled(true);
    final BreachingChargeEntity charge =
        BreachingChargeEntity.placedOn(
            world, context.getAbsolutePos(GUARD_POST.down()), Direction.UP, player);
    world.spawnEntity(charge);
    context.waitAndRun(
        BreachingChargeEntity.FUSE_TICKS + 1,
        () -> {
          context.assertTrue(charge.isRemoved(), "The charge should have gone off");
          assertRunning(context, rig, player, "Blowing up a guard");
          context.assertTrue(clockOf(rig, player).alarmed(), "The charge's own alarm should count");
          guard.discard();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void disconnectingPausesItForThatPlayerOnly(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final GameProfile profile = new GameProfile(UUID.randomUUID(), "clock-pauser");
    final ServerPlayerEntity leaver =
        ConnectedTestPlayer.join(context, profile)
            .inSurvival()
            .standingAt(context, BY_THE_BOX)
            .player();
    final ServerPlayerEntity mate = survivor(context, BY_THE_BOX).player();
    CrewTestSupport.crewOf(leaver, mate);
    rig.spendInside(VaultRun.EARNING_SECONDS, leaver);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.use(context, leaver, BOX);
    leaver.closeHandledScreen();
    final long started = context.getWorld().getTime();
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          final long played = context.getWorld().getTime() - started;
          ConnectedTestPlayer.leaveWithoutFinishing(context, leaver);
          context.waitAndRun(
              A_SECOND_PASSES,
              () -> {
                context.assertFalse(clockOf(rig, leaver).running(), "Their clock should pause");
                context.assertTrue(
                    clockOf(rig, leaver).ticks() == played, "Time away should not count");
                assertRunning(context, rig, mate, "A crewmate who stayed online");
                final ServerPlayerEntity back = ConnectedTestPlayer.join(context, profile).player();
                assertRunning(context, rig, back, "Coming back");
                context.assertTrue(
                    clockOf(rig, back).ticks() == played, "The clock should go on from there");
                context.assertTrue(
                    rig.site().contains(back.getBlockPos()), "They should be where they were");
                CrewTestSupport.disband(context.getWorld().getServer(), back, mate);
                rig.finish(back, mate);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aHoldThatRunsOutPutsThePlayerOutsideWithEverythingTheyCarried(
      final TestContext context) {
    returnsOutside(
        context,
        "clock-held",
        (rig, id) ->
            VaultSites.of(context.getWorld())
                .updateRun(
                    rig.site().key(),
                    run -> run.withHeldUntil(id, context.getWorld().getTime() - 1L)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aReArmDuringAHoldPutsThePlayerOutsideWithEverythingTheyCarried(
      final TestContext context) {
    returnsOutside(
        context,
        "clock-rearmed",
        (rig, id) ->
            VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.rearmed()));
  }

  private static void returnsOutside(
      final TestContext context, final String name, final HoldEnder ending) {
    final VaultTestRig rig = rig(context);
    final GameProfile profile = new GameProfile(UUID.randomUUID(), name);
    final ServerPlayerEntity leaver =
        ConnectedTestPlayer.join(context, profile)
            .inSurvival()
            .standingAt(context, BY_THE_BOX)
            .player();
    leaver.giveItemStack(new ItemStack(Items.EMERALD, EMERALDS));
    ConnectedTestPlayer.leaveWithoutFinishing(context, leaver);
    context.assertTrue(
        rig.site().run().heldUntil().containsKey(profile.getId()), "Their place should be held");
    ending.end(rig, profile.getId());
    context.waitAndRun(
        A_SECOND_PASSES,
        () -> {
          context.assertFalse(
              rig.site().run().heldUntil().containsKey(profile.getId()), "The hold should be over");
          final ServerPlayerEntity back = ConnectedTestPlayer.join(context, profile).player();
          context.assertFalse(
              rig.site().warded(back.getBlockPos()),
              "They should be out of the ward, got " + back.getBlockPos());
          context.assertTrue(
              back.getInventory().count(Items.EMERALD) == EMERALDS, "They should keep it all");
          rig.finish(back);
        });
  }

  private interface HoldEnder {

    void end(VaultTestRig rig, UUID player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyAnAlarmAfterTheClockStartsSpoilsAQuietRun(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, BY_THE_BOX).player();
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    rig.heatTo(HEAT_AT_ALARM);
    context.assertTrue(rig.site().run().band().atLeast(HeatBand.ALARM), "Heat should reach alarm");
    rig.heatTo(0);

    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    context.assertTrue(
        rig.site().run().quietRun(player.getUuid()), "An alarm before the clock should not count");

    rig.heatTo(HEAT_AT_ALARM);
    context.assertFalse(
        rig.site().run().quietRun(player.getUuid()), "An alarm on the clock should count");
    rig.finish(player);
  }
}
