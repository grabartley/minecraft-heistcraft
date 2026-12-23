package com.grahambartley.heistcraft.gametest.downed;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.CrewState;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.downed.BleedOut;
import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.ReviveHolds;
import com.grahambartley.heistcraft.downed.Reviving;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.bag.LootBagEntity;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class DownedGameTest implements FabricGameTest {

  private static final String BATCH = "DownedGameTest";
  private static final String SETTING_BATCH = "DownedGameTest.withTheSettingOffAPlayerDies";
  private static final int LIMIT = 200;
  private static final int LONG_LIMIT = 800;
  private static final int CAN_BE_HURT = 65;
  private static final int LATER_BLOW = CAN_BE_HURT + 20;
  private static final BlockPos BESIDE = VaultTestRig.INSIDE.west();
  private static final float LETHAL = 1000.0f;

  private record Pair(
      TestContext context, VaultTestRig rig, ServerPlayerEntity hurt, ServerPlayerEntity mate) {

    static Pair inside(final TestContext context) {
      return with(context, BESIDE);
    }

    static Pair with(final TestContext context, final BlockPos matePos) {
      final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
      final ServerPlayerEntity hurt = standing(context, "downed-hurt", VaultTestRig.INSIDE);
      final ServerPlayerEntity mate = standing(context, "downed-mate", matePos);
      CrewTestSupport.crewOf(hurt, mate);
      return new Pair(context, rig, hurt, mate);
    }

    static ServerPlayerEntity standing(
        final TestContext context, final String name, final BlockPos at) {
      return ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    }

    void kill() {
      hurt.damage(hurt.getDamageSources().generic(), LETHAL);
    }

    void at(final int tick, final Runnable step) {
      context.runAtTick(tick, step);
    }

    void assertDown() {
      context.assertTrue(Downed.isDown(hurt) && hurt.isAlive(), "The player should be downed");
    }

    void assertDead(final String message) {
      context.assertTrue(!Downed.isDown(hurt) && hurt.isDead(), message);
    }

    void finish() {
      CrewTestSupport.disband(context.getWorld().getServer(), hurt, mate);
      rig.finish(hurt, mate);
    }
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayerBesideACrewmateGoesDownInsteadOfDying(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final double walking = hurt.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          context.assertEquals(hurt.getHealth(), Downed.HEALTH, "health while downed");
          context.assertEquals(
              Downed.bleeding(hurt).map(BleedOut::left).orElse(0), 600, "ticks to live");
          context.assertTrue(
              Math.abs(
                      hurt.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)
                          - walking * 0.3)
                  < 1.0e-6,
              "A downed player should move at 30% speed");
        });
    pair.at(
        CAN_BE_HURT + 3,
        () -> {
          hurt.playerTick();
          context.assertEquals(hurt.getPose(), EntityPose.SWIMMING, "pose of a crawling player");
          context.assertEquals(
              CrewViews.matesOf(
                      hurt.getServer(),
                      Crews.of(hurt.getServer())
                          .roster()
                          .crewOf(pair.mate().getUuid())
                          .orElseThrow(),
                      pair.mate())
                  .getFirst()
                  .state(),
              CrewState.DOWNED,
              "state the crew sees");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayerWhoseCrewmateIsOutsideTheWardDies(TestContext context) {
    final Pair pair = Pair.with(context, VaultTestRig.OUTSIDE);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDead("A player alone in a ward is never downed");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = SETTING_BATCH, tickLimit = LIMIT)
  public void withTheSettingOffAPlayerDies(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final Pair pair = Pair.inside(context);
    pair.at(
        CAN_BE_HURT,
        () -> {
          service.update(original.withHeists(original.heists().withDownedEnabled(false)));
          pair.kill();
          service.update(original);
          pair.assertDead("With downedEnabled off nobody goes down");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTotemIsUsedBeforeAPlayerGoesDown(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.hurt().setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          context.assertTrue(
              pair.hurt().isAlive() && !Downed.isDown(pair.hurt()), "The totem should save them");
          context.assertTrue(pair.hurt().getOffHandStack().isEmpty(), "The totem should be spent");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMuscleHasLongerToLive(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    hurt.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
    hurt.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
    hurt.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
    final DimensionKey site = DimensionKey.of(context.getWorld(), pair.rig().site());
    context.assertEquals(
        Crews.of(hurt.getServer())
            .change(
                roster ->
                    roster.commit(
                        hurt.getUuid(),
                        CrewPlans.withRoles(site, Map.of(hurt.getUuid(), Role.MUSCLE)))),
        CrewOutcome.COMMITTED,
        "outcome of the plan");
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          context.assertEquals(
              Downed.bleeding(hurt).map(BleedOut::left).orElse(0), 900, "ticks a Muscle has");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateWhoHoldsForThreeSecondsRevivesThem(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
        });
    pair.at(CAN_BE_HURT + ReviveHolds.TICKS - 1, pair::assertDown);
    pair.at(
        CAN_BE_HURT + ReviveHolds.TICKS,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "Three seconds should revive them");
          context.assertEquals(pair.hurt().getHealth(), 6.0f, "health after a revive");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lettingGoOfUseStartsTheReviveAgain(TestContext context) {
    final Pair pair = Pair.inside(context);
    final int again = CAN_BE_HURT + 40;
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
        });
    pair.at(
        again,
        () -> {
          Reviving.hold(pair.mate(), ReviveHoldPayload.NOBODY);
          Reviving.hold(pair.mate(), pair.hurt().getId());
        });
    pair.at(again + ReviveHolds.TICKS - 1, pair::assertDown);
    pair.at(
        again + ReviveHolds.TICKS,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "A full second hold should revive them");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LONG_LIMIT)
  public void afterThirtySecondsTheyDieToWhoeverPutThemDown(TestContext context) {
    final Pair pair = Pair.inside(context);
    final MobEntity attacker = context.spawnEntity(EntityType.HUSK, VaultTestRig.OUTSIDE);
    attacker.setAiDisabled(true);
    pair.at(
        CAN_BE_HURT,
        () -> pair.hurt().damage(attacker.getDamageSources().mobAttack(attacker), LETHAL));
    pair.at(CAN_BE_HURT + BleedOut.TICKS - 1, pair::assertDown);
    pair.at(
        CAN_BE_HURT + BleedOut.TICKS,
        () -> {
          pair.assertDead("They should die when the time runs out");
          context.assertTrue(
              pair.hurt().getPrimeAdversary() == attacker, "The attacker should get the kill");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlowThatWouldKillADownedPlayerKillsThem(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.at(CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          pair.assertDown();
          pair.hurt().damage(pair.hurt().getDamageSources().generic(), 2 * LETHAL);
          pair.assertDead("A downed player can be finished off");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerFiresOnlyAOneHandedGun(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    hurt.setStackInHand(Hand.MAIN_HAND, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL));
    pair.at(CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          context.assertEquals(
              GunShooting.fire(context.getWorld(), hurt, Hand.MAIN_HAND, 0.0f, null),
              GunShooting.Outcome.FIRED,
              "outcome of a pistol shot while downed");
          hurt.getInventory()
              .setStack(
                  hurt.getInventory().selectedSlot, FirearmTestSupport.loaded(Firearm.CARBINE));
          context.assertTrue(
              GunShooting.fire(context.getWorld(), hurt, Hand.MAIN_HAND, 0.0f, null)
                  != GunShooting.Outcome.FIRED,
              "A downed player should not fire a two-handed gun");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCanDoNothingElse(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final int slot = hurt.getInventory().selectedSlot;
    hurt.getInventory().setStack(slot, new ItemStack(Items.STONE, 5));
    pair.at(CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          context.assertTrue(hurt.getMainHandStack().isEmpty(), "Their hands should be empty");
          hurt.networkHandler.onPlayerAction(
              new PlayerActionC2SPacket(
                  PlayerActionC2SPacket.Action.DROP_ALL_ITEMS, BlockPos.ORIGIN, Direction.DOWN));
          final BlockPos floor = hurt.getBlockPos().down();
          context.assertEquals(
              hurt.interactionManager.interactBlock(
                  hurt,
                  context.getWorld(),
                  hurt.getInventory().getStack(slot),
                  Hand.MAIN_HAND,
                  new BlockHitResult(Vec3d.ofCenter(floor), Direction.UP, floor, false)),
              ActionResult.FAIL,
              "result of using a block while downed");
          hurt.heal(4.0f);
          context.assertEquals(hurt.getHealth(), Downed.HEALTH, "health after healing");
          context.assertEquals(
              hurt.getInventory().getStack(slot).getCount(), 5, "stones they still carry");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSecondHitAtOnceDoesNotFinishThem(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.hurt().timeUntilRegen = 0;
          pair.kill();
          pair.assertDown();
          context.assertEquals(pair.hurt().getHealth(), Downed.HEALTH, "health after both hits");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardStillAttacksADownedPlayer(TestContext context) {
    final Pair pair = Pair.inside(context);
    final CountingOrderEntity guard =
        context.spawnEntity(VaultEnemies.TURNKEY, VaultTestRig.INSIDE.east());
    guard.setAiDisabled(true);
    pair.at(CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          pair.assertDown();
          context.assertTrue(guard.canTarget(pair.hurt()), "A guard should pick them as a target");
          context.assertTrue(guard.tryAttack(pair.hurt()), "A guard's blow should land");
          context.assertTrue(pair.hurt().getHealth() < Downed.HEALTH, "The blow should hurt");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theLastOfACrewToFallGoesDownToo(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.mate().damage(pair.mate().getDamageSources().generic(), LETHAL);
          pair.assertDown();
          context.assertTrue(Downed.isDown(pair.mate()), "The crewmate should be downed as well");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theKillCommandKillsOutright(TestContext context) {
    final Pair pair = Pair.inside(context);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.hurt().kill();
          pair.assertDead("The kill command should not put anyone down");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAndComingBackDoesNotGetThemUp(TestContext context) {
    final Pair pair = Pair.inside(context);
    final int back = CAN_BE_HURT + 10;
    final AtomicReference<ServerPlayerEntity> returned = new AtomicReference<>();
    pair.at(CAN_BE_HURT, pair::kill);
    pair.at(back, () -> returned.set(ConnectedTestPlayer.rejoin(context, pair.hurt()).player()));
    pair.at(
        back + 2,
        () -> {
          final ServerPlayerEntity hurt = returned.get();
          context.assertTrue(Downed.isDown(hurt), "They should still be downed");
          context.assertTrue(
              Downed.bleeding(hurt).orElseThrow().left() <= BleedOut.TICKS - 10,
              "The time already spent should still be gone");
          CrewTestSupport.disband(context.getWorld().getServer(), hurt, pair.mate());
          pair.rig().finish(hurt, pair.mate());
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoCrewmatesRevivingAtOnceGetThemUpOnce(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity other =
        Pair.standing(context, "downed-other", VaultTestRig.INSIDE.east());
    CrewTestSupport.join(pair.hurt(), other);
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
          Reviving.hold(other, pair.hurt().getId());
        });
    pair.at(CAN_BE_HURT + ReviveHolds.TICKS - 1, pair::assertDown);
    pair.at(
        CAN_BE_HURT + ReviveHolds.TICKS,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "They should be up");
          pair.kill();
        });
    pair.at(
        CAN_BE_HURT + ReviveHolds.TICKS + 2,
        () -> {
          pair.assertDown();
          CrewTestSupport.disband(context.getWorld().getServer(), other);
          ConnectedTestPlayer.leaveWithoutFinishing(context, other);
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerPicksNothingUp(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final LootBagEntity bag =
        LootBagEntity.thrown(context.getWorld(), pair.mate(), new ItemStack(LootBags.item()));
    final ItemEntity bread =
        new ItemEntity(
            context.getWorld(), hurt.getX(), hurt.getY(), hurt.getZ(), new ItemStack(Items.BREAD));
    bread.resetPickupDelay();
    pair.at(
        CAN_BE_HURT,
        () -> {
          pair.kill();
          bag.setPosition(hurt.getPos());
          context.getWorld().spawnEntity(bag);
          context.getWorld().spawnEntity(bread);
          hurt.playerTick();
          context.assertTrue(hurt.getInventory().isEmpty(), "They should pick nothing up");
          context.assertTrue(!bag.isRemoved() && !bread.isRemoved(), "Both should still lie there");
          bag.discard();
          bread.discard();
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotClimbOrGlide(TestContext context) {
    final Pair pair = Pair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    context.setBlockState(VaultTestRig.INSIDE, Blocks.VINE.getDefaultState());
    hurt.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
    pair.at(
        CAN_BE_HURT,
        () -> {
          context.assertTrue(hurt.isClimbing(), "The vine should be climbable at first");
          hurt.setOnGround(false);
          pair.kill();
          context.assertTrue(!hurt.isClimbing(), "A downed player should not climb");
          context.assertTrue(!hurt.checkFallFlying(), "A downed player should not glide");
          pair.finish();
        });
  }
}
