package com.grahambartley.heistcraft.gametest.skill;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.skill.TaughtSkills.teach;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gametest.lock.MinigameTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultLootSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.skill.DoorwayRush;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.bag.BagBurden;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlockEntity;
import com.grahambartley.heistcraft.vault.kit.ThermalDrilling;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LoudPassivesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String PICKED = "loud-picked-door";
  private static final int LIMIT = 300;
  private static final int PICK_LIMIT = 80;
  private static final int CAN_BE_HURT = 65;
  private static final int RUSH_OVER = 110;
  private static final int SAFETY_OVER = 50;
  private static final int BAG_SLOT = 9;
  private static final int SKILLED_DRILL_SECONDS = 126;
  private static final float BLOW = 10.0f;
  private static final float LETHAL = 1000.0f;
  private static final double CLOSE = 1.0e-3;
  private static final float BLAST = 2.0f;
  private static final BlockPos STAND = VaultTestRig.INSIDE;
  private static final BlockPos BESIDE = STAND.west();
  private static final BlockPos TARGET = STAND.east(2);
  private static final BlockPos OUTER_DOOR = new BlockPos(4, 1, 1);
  private static final BlockPos WARD_DOOR = new BlockPos(2, 1, 7);
  private static final BlockPos IN_FRONT_OF_WARD_DOOR = WARD_DOOR.north(2);
  private static final String[] FIRST_THROUGH_THE_DOOR = {
    "loud/grit", "loud/kick_it_in", "loud/first_through_the_door"
  };

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity player(
      final TestContext context, final String name, final BlockPos at, final String... skills) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.getInventory().clear();
    teach(context, player, skills);
    return player;
  }

  private static double stat(final ServerPlayerEntity player, final GunStat stat) {
    return GunInfo.held(player, Hand.MAIN_HAND).orElseThrow().stats().get(stat);
  }

  private static void assertClose(
      final TestContext context, final double found, final double wanted, final String what) {
    context.assertTrue(
        Math.abs(found - wanted) < CLOSE, what + " should be " + wanted + ", not " + found);
  }

  private static double shoot(
      final TestContext context, final ServerPlayerEntity shooter, final MobEntity target) {
    final float before = target.getHealth();
    FirearmTestSupport.fireAt(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL),
        target,
        FirearmTestSupport.BODY);
    return before - target.getHealth();
  }

  private static void rushesOnceInside(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    context.assertFalse(DoorwayRush.isOn(player), "Out here the rush does nothing");
    ConnectedTestPlayer.stand(context, player, STAND);
    when(
        context,
        2,
        () -> DoorwayRush.isOn(player),
        "Stepping inside should bring the rush on",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-grit", tickLimit = LIMIT)
  public void gritTakesTheEdgeOffABlowInsideAWard(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity plain = player(context, "plain", BESIDE);
    final ServerPlayerEntity skilled =
        player(context, "skilled", STAND, "loud/grit", "loud/grit", "loud/grit");
    context.waitAndRun(
        CAN_BE_HURT,
        () -> {
          plain.damage(plain.getDamageSources().generic(), BLOW);
          skilled.damage(skilled.getDamageSources().generic(), BLOW);
          assertClose(context, plain.getHealth(), 10.0, "health without Grit");
          assertClose(context, skilled.getHealth(), 13.0, "health with Grit");
          rig.finish(plain, skilled);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-fast-hands", tickLimit = LIMIT)
  public void fastHandsHandleAHeistCraftGunQuicker(final TestContext context) {
    final ServerPlayerEntity plain = player(context, "plain", BESIDE);
    final ServerPlayerEntity skilled =
        player(
            context,
            "skilled",
            STAND,
            "loud/grit",
            "loud/fast_hands",
            "loud/fast_hands",
            "loud/fast_hands");
    for (final ServerPlayerEntity player : new ServerPlayerEntity[] {plain, skilled}) {
      player.setStackInHand(Hand.MAIN_HAND, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL));
    }
    for (final GunStat stat : new GunStat[] {GunStat.RELOAD_TICKS, GunStat.RECOIL}) {
      assertClose(context, stat(skilled, stat), stat(plain, stat) * 0.7, stat.key());
    }
    ConnectedTestPlayer.leaveWithoutFinishing(context, plain);
    ConnectedTestPlayer.finish(context, skilled);
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-heavy-lifter", tickLimit = LIMIT)
  public void aHeavyLifterSprintsWithAVeryHeavyBag(final TestContext context) {
    final ServerPlayerEntity player =
        player(context, "lifter", STAND, "loud/grit", "loud/heavy_lifter");
    final double walking = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    player
        .getInventory()
        .setStack(BAG_SLOT, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_INGOT, 21)));
    BagBurden.weigh(player);
    assertClose(
        context,
        player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED),
        walking * 0.85,
        "speed at rank 1");
    TaughtSkills.learn(context, player, "loud/heavy_lifter");
    BagBurden.weigh(player);
    assertClose(
        context,
        player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED),
        walking * 0.90,
        "speed at rank 2");
    player.setSprinting(true);
    BagBurden.weigh(player);
    context.assertTrue(player.isSprinting(), "Rank 2 should sprint with any bag");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-drill-hand", tickLimit = LIMIT)
  public void aSkilledDrillGetsThroughSoonerAndRushesWhoeverPlacedIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        player(
            context,
            "driller",
            VaultTestRig.OUTSIDE,
            "loud/grit",
            "loud/kick_it_in",
            "loud/drill_hand",
            "loud/drill_hand",
            "loud/drill_hand",
            "loud/first_through_the_door");
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.thermalDrill()));
    rig.use(player);
    final ThermalDrillBlockEntity drill =
        (ThermalDrillBlockEntity) context.getWorld().getBlockEntity(rig.door().origin().north());
    context.assertTrue(
        SKILLED_DRILL_SECONDS < VaultConfig.DRILL_SECONDS.defaultValue(),
        "It should be a shorter wait");
    drill.advanceTo(SKILLED_DRILL_SECONDS - 1);
    ThermalDrilling.second(context.getWorld(), drill);
    context.assertFalse(rig.lock().locked(), "The lock should spring after 126 seconds");
    rushesOnceInside(context, rig, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-first-through", tickLimit = LIMIT)
  public void aForcedDoorMakesForFasterAndHarderShotsForAWhile(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, "breacher", STAND, FIRST_THROUGH_THE_DOOR);
    final MobEntity target = FirearmTestSupport.roomy(context, EntityType.HUSK, TARGET);
    final double usualHit = shoot(context, player, target);
    final double usualAim = stat(player, GunStat.AIM_TICKS);
    final double usualSprint = stat(player, GunStat.SPRINT_TO_FIRE_TICKS);

    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultItems.skeletonKey()));
    rig.use(player);
    context.assertFalse(rig.lock().locked(), "The key should turn");
    assertClose(context, shoot(context, player, target), usualHit * 1.25, "a rushed hit");
    assertClose(context, stat(player, GunStat.AIM_TICKS), usualAim / 2, "aim ticks");
    assertClose(
        context, stat(player, GunStat.SPRINT_TO_FIRE_TICKS), usualSprint / 2, "sprint ticks");
    when(
        context,
        RUSH_OVER,
        () -> !DoorwayRush.isOn(player),
        "The rush should end after five seconds",
        () -> {
          assertClose(context, stat(player, GunStat.AIM_TICKS), usualAim, "aim ticks after");
          rig.finish(player);
        });
  }

  @BeforeBatch(batchId = PICKED)
  public void pickQuickly(final ServerWorld world) {
    MinigameTestSupport.picking(world, false);
  }

  @AfterBatch(batchId = PICKED)
  public void pickAsUsual(final ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @GameTest(templateName = TEMPLATE, batchId = PICKED, tickLimit = LIMIT)
  public void aPickedLockStartsTheRush(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        player(context, "picker", VaultTestRig.OUTSIDE, FIRST_THROUGH_THE_DOOR);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    rig.use(player);
    context.assertTrue(rig.lock().locked(), "It takes a moment to pick");
    when(
        context,
        PICK_LIMIT,
        () -> !rig.lock().locked(),
        "The lock should be picked",
        () -> rushesOnceInside(context, rig, player));
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-blown-wall", tickLimit = LIMIT)
  public void aBlownWeakWallStartsTheRush(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, "breacher", STAND, FIRST_THROUGH_THE_DOOR);
    context.setBlockState(TARGET, Blocks.CRACKED_STONE_BRICKS);
    BreachingChargeEntity.openWall(
        context.getWorld(),
        context.getAbsolutePos(TARGET),
        state -> state.isOf(Blocks.CRACKED_STONE_BRICKS),
        player);
    context.assertTrue(DoorwayRush.isOn(player), "Blowing a wall open should start the rush");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-blown-door", tickLimit = LIMIT)
  public void aLockedDoorBlownApartStartsTheRush(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, "breacher", STAND, FIRST_THROUGH_THE_DOOR);
    LockTestSupport.placeVanillaDoor(context, OUTER_DOOR);
    LockTestSupport.fit(context, OUTER_DOOR, true);
    final BlockPos at = context.getAbsolutePos(OUTER_DOOR);
    context
        .getWorld()
        .createExplosion(
            player,
            at.getX() + 0.5,
            at.getY() + 0.5,
            at.getZ() + 0.5,
            BLAST,
            World.ExplosionSourceType.TNT);
    context.expectBlock(Blocks.AIR, OUTER_DOOR);
    context.assertTrue(DoorwayRush.isOn(player), "Blowing a locked door should start the rush");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-breaching-shell", tickLimit = LIMIT)
  public void aBreachingShellOpensALockedDoorAndStartsTheRush(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        player(context, "breacher", IN_FRONT_OF_WARD_DOOR, FIRST_THROUGH_THE_DOOR);
    LockTestSupport.placeVanillaDoor(context, WARD_DOOR);
    LockTestSupport.fit(context, WARD_DOOR, true);
    FirearmTestSupport.fireAtBlock(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        WARD_DOOR);
    when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> DoorTestSupport.isOpen(context, WARD_DOOR),
        "The shell should swing the door open",
        () -> {
          context.assertTrue(
              DoorLocks.store(context.getWorld()).get(context.getAbsolutePos(WARD_DOOR)).isEmpty(),
              "The shell should break the lock");
          context.assertTrue(
              DoorwayRush.isOn(player), "Breaching a locked door should start the rush");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-breaching-unlocked", tickLimit = LIMIT)
  public void breachingAnUnlockedDoorBreaksTheLockWithNoRushOrClock(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        player(context, "breacher", IN_FRONT_OF_WARD_DOOR, FIRST_THROUGH_THE_DOOR);
    LockTestSupport.placeVanillaDoor(context, WARD_DOOR);
    LockTestSupport.fit(context, WARD_DOOR, false);
    FirearmTestSupport.fireAtBlock(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        WARD_DOOR);
    when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> DoorTestSupport.isOpen(context, WARD_DOOR),
        "The shell should swing the door open",
        () -> {
          context.assertTrue(
              DoorLocks.store(context.getWorld()).get(context.getAbsolutePos(WARD_DOOR)).isEmpty(),
              "The shell should break the lock");
          context.assertFalse(DoorwayRush.isOn(player), "Nothing was forced, so no rush");
          context.assertTrue(
              rig.site().run().clocks().isEmpty(), "Nothing was forced, so no clock");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-breaching-vault", tickLimit = LIMIT)
  public void aBreachingShellDoesNothingToASealedVaultDoor(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, "breacher", VaultTestRig.OUTSIDE);
    FirearmTestSupport.fireAtBlock(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        DoorTestSupport.relative(context, rig.door().origin()));
    context.waitAndRun(
        FirearmTestSupport.FLIGHT_TICKS,
        () -> {
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "loud-last-stand", tickLimit = LIMIT)
  public void theLastOneStandingIsSparedOnceBeforeAnyTotem(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        player(
            context,
            "standing",
            STAND,
            "loud/grit",
            "loud/kick_it_in",
            "loud/first_through_the_door",
            "loud/fast_hands",
            "loud/heads_down",
            "loud/showdown",
            "loud/last_one_standing");
    final ServerPlayerEntity mate = player(context, "mate", BESIDE);
    CrewTestSupport.crewOf(player, mate);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    context.waitAndRun(
        CAN_BE_HURT,
        () -> {
          hit(player);
          assertStanding(context, rig, player);
          hit(player);
          assertStanding(context, rig, player);
          context.waitAndRun(
              SAFETY_OVER,
              () -> {
                hit(player);
                context.assertTrue(
                    player.getOffHandStack().isEmpty(), "The second blow should cost the totem");
                CrewTestSupport.disband(context.getWorld().getServer(), player, mate);
                rig.finish(player, mate);
              });
        });
  }

  private static void hit(final ServerPlayerEntity player) {
    player.damage(player.getDamageSources().generic(), LETHAL);
  }

  private static void assertStanding(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    context.assertTrue(player.isAlive() && !Downed.isDown(player), "They should stay standing");
    context.assertEquals(player.getHealth(), 4.0f, "health left");
    context.assertTrue(
        player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING), "The totem should be kept");
    context.assertEquals(
        rig.site().run().deedsOf(player.getUuid()),
        HeistDeeds.NONE.withLastStand(),
        "what the vault recorded");
  }
}
