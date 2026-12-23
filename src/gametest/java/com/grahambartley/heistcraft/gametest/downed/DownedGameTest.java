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
import com.grahambartley.heistcraft.downed.CrawlClips;
import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.ReviveHolds;
import com.grahambartley.heistcraft.downed.Reviving;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;

public final class DownedGameTest implements FabricGameTest {

  private static final String BATCH = "DownedGameTest";
  private static final String SETTING_BATCH = "DownedGameTest.withTheSettingOffAPlayerDies";
  private static final Identifier PINNED_BY_NIGHTBORN = Identifier.of("nightborn", "downed_pinned");
  private static final int LIMIT = 200;
  private static final int LONG_LIMIT = 800;
  private static final int LATER_BLOW = DownedPair.CAN_BE_HURT + 20;

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayerBesideACrewmateGoesDownInsteadOfDying(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final double walking = hurt.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          context.assertEquals(hurt.getHealth(), 6.0f, "health while downed");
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
        DownedPair.CAN_BE_HURT + 3,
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
    final DownedPair pair = DownedPair.with(context, VaultTestRig.OUTSIDE);
    pair.at(
        DownedPair.CAN_BE_HURT,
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
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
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
    final DownedPair pair = DownedPair.inside(context);
    pair.hurt().setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    pair.at(
        DownedPair.CAN_BE_HURT,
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
    final DownedPair pair = DownedPair.inside(context);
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
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.assertEquals(
              Downed.bleeding(hurt).map(BleedOut::left).orElse(0), 900, "ticks a Muscle has");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateWhoHoldsForThreeSecondsRevivesThem(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
        });
    pair.at(
        LATER_BLOW,
        () -> {
          pair.hurt().damage(pair.hurt().getDamageSources().generic(), 3.0f);
          context.assertTrue(pair.hurt().getHealth() < 6.0f, "The blow should take health");
        });
    pair.at(DownedPair.CAN_BE_HURT + ReviveHolds.TICKS - 1, pair::assertDown);
    pair.at(
        DownedPair.CAN_BE_HURT + ReviveHolds.TICKS,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "Three seconds should revive them");
          context.assertEquals(pair.hurt().getHealth(), 6.0f, "health after a revive");
          context.assertTrue(
              PlayerClips.playing(pair.hurt(), ClipChannel.POSE).isEmpty(),
              "They should stop lying down");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerPointsTheGunInTheirHand(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final PlayerInventory pockets = pair.hurt().getInventory();
    pockets.setStack(pockets.selectedSlot, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL));
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.assertTrue(pointsAGun(pair.hurt()), "The arm should point the pistol");
          pockets.selectedSlot++;
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 2,
        () -> {
          context.assertTrue(!pointsAGun(pair.hurt()), "An empty hand should crawl");
          pockets.selectedSlot--;
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 4,
        () -> {
          context.assertTrue(pointsAGun(pair.hurt()), "Drawing it again should point it again");
          pair.hurt().changeGameMode(GameMode.CREATIVE);
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 6,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "Creative should stand them up");
          context.assertTrue(!pointsAGun(pair.hurt()), "Standing up should let the arm go");
          pair.finish();
        });
  }

  private static boolean pointsAGun(final ServerPlayerEntity player) {
    return PlayerClips.playing(player, CrawlClips.GUN_ARM).isPresent();
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lettingGoOfUseStartsTheReviveAgain(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final int again = DownedPair.CAN_BE_HURT + 40;
    pair.at(
        DownedPair.CAN_BE_HURT,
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
    final DownedPair pair = DownedPair.inside(context);
    final MobEntity attacker = context.spawnEntity(EntityType.HUSK, VaultTestRig.OUTSIDE);
    attacker.setAiDisabled(true);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () ->
            pair.hurt().damage(attacker.getDamageSources().mobAttack(attacker), DownedPair.LETHAL));
    pair.at(DownedPair.CAN_BE_HURT + BleedOut.TICKS - 1, pair::assertDown);
    pair.at(
        DownedPair.CAN_BE_HURT + BleedOut.TICKS,
        () -> {
          pair.assertDead("They should die when the time runs out");
          context.assertTrue(
              pair.hurt().getPrimeAdversary() == attacker, "The attacker should get the kill");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LONG_LIMIT)
  public void aPlayerWhoHitsThemLaterDoesNotTakeTheKill(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final MobEntity attacker = context.spawnEntity(EntityType.HUSK, VaultTestRig.OUTSIDE);
    attacker.setAiDisabled(true);
    final int end = DownedPair.CAN_BE_HURT + BleedOut.TICKS;
    pair.at(
        DownedPair.CAN_BE_HURT,
        () ->
            pair.hurt().damage(attacker.getDamageSources().mobAttack(attacker), DownedPair.LETHAL));
    pair.at(
        end - 20,
        () -> {
          pair.hurt().setAttacking(pair.mate());
          context.assertTrue(
              pair.hurt().getPrimeAdversary() == pair.mate(), "The mate's blow should count first");
        });
    pair.at(
        end,
        () -> {
          pair.assertDead("They should die when the time runs out");
          context.assertTrue(
              pair.hurt().getPrimeAdversary() == attacker,
              "Whoever put them down should get the kill");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LONG_LIMIT)
  public void nobodyGetsTheKillWhenWhoeverPutThemDownIsGone(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final MobEntity attacker = context.spawnEntity(EntityType.HUSK, VaultTestRig.OUTSIDE);
    attacker.setAiDisabled(true);
    final int end = DownedPair.CAN_BE_HURT + BleedOut.TICKS;
    pair.at(
        DownedPair.CAN_BE_HURT,
        () ->
            pair.hurt().damage(attacker.getDamageSources().mobAttack(attacker), DownedPair.LETHAL));
    pair.at(
        end - 20,
        () -> {
          attacker.discard();
          pair.hurt().setAttacking(pair.mate());
          pair.hurt().setAttacker(pair.mate());
        });
    pair.at(
        end,
        () -> {
          pair.assertDead("They should die when the time runs out");
          context.assertTrue(
              pair.hurt().getPrimeAdversary() == null, "A later attacker should not get the kill");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aVampireAlreadyDownNightbornsWayDies(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          SpeedModifiers.scale(pair.hurt(), PINNED_BY_NIGHTBORN, -1.0);
          pair.kill();
          pair.assertDead("A vampire Nightborn already has down should die");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerNightbornTakesOverIsDownOnlyItsWay(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          SpeedModifiers.scale(pair.hurt(), PINNED_BY_NIGHTBORN, -1.0);
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 2,
        () -> {
          context.assertTrue(
              !Downed.isDown(pair.hurt()) && Downed.bleeding(pair.hurt()).isEmpty(),
              "Nightborn's downed state should replace this one");
          context.assertTrue(pair.hurt().isAlive(), "Handing over should not kill them");
          pair.finish();
        });
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void bleedingOutIsTaggedToKillVampiresForGood(TestContext context) {
    final TagKey<DamageType> kills =
        TagKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of("nightborn", "kills_vampires"));
    context.assertTrue(
        context.getWorld().getDamageSources().create(Downed.BLED_OUT).isIn(kills),
        "Bleeding out should count as a death a vampire cannot walk away from");
    context.complete();
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlowThatWouldKillADownedPlayerKillsThem(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          pair.assertDown();
          pair.hurt().damage(pair.hurt().getDamageSources().generic(), 2 * DownedPair.LETHAL);
          pair.assertDead("A downed player can be finished off");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSecondHitAtOnceDoesNotFinishThem(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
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
    final DownedPair pair = DownedPair.inside(context);
    final CountingOrderEntity guard =
        context.spawnEntity(VaultEnemies.TURNKEY, VaultTestRig.INSIDE.east());
    guard.setAiDisabled(true);
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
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
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.mate().damage(pair.mate().getDamageSources().generic(), DownedPair.LETHAL);
          pair.assertDown();
          context.assertTrue(Downed.isDown(pair.mate()), "The crewmate should be downed as well");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theKillCommandKillsOutright(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.hurt().kill();
          pair.assertDead("The kill command should not put anyone down");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingAndComingBackDoesNotGetThemUp(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final int back = DownedPair.CAN_BE_HURT + 10;
    final AtomicReference<ServerPlayerEntity> returned = new AtomicReference<>();
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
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
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity other =
        DownedPair.standing(context, "downed-other", VaultTestRig.INSIDE.east());
    CrewTestSupport.join(pair.hurt(), other);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
          Reviving.hold(other, pair.hurt().getId());
        });
    pair.at(DownedPair.CAN_BE_HURT + ReviveHolds.TICKS - 1, pair::assertDown);
    pair.at(
        DownedPair.CAN_BE_HURT + ReviveHolds.TICKS,
        () -> {
          context.assertTrue(!Downed.isDown(pair.hurt()), "They should be up");
          pair.kill();
        });
    pair.at(
        DownedPair.CAN_BE_HURT + ReviveHolds.TICKS + 2,
        () -> {
          pair.assertDown();
          CrewTestSupport.disband(context.getWorld().getServer(), other);
          ConnectedTestPlayer.leaveWithoutFinishing(context, other);
          pair.finish();
        });
  }
}
