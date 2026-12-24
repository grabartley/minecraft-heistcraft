package com.grahambartley.heistcraft.gametest.downed;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.crew.Crew;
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
import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.mojang.serialization.Codec;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class DownedGameTest implements FabricGameTest {

  private static final String BATCH = "DownedGameTest";
  private static final String SETTING_BATCH = "DownedGameTest.withTheSettingOffAPlayerDies";
  private static final AttachmentType<String> NIGHTBORN_FACTION =
      AttachmentRegistry.create(
          Identifier.of("nightborn", "faction"), builder -> builder.persistent(Codec.STRING));
  private static final AttachmentType<NbtCompound> NIGHTBORN_DOWNED =
      AttachmentRegistry.create(
          Identifier.of("nightborn", "downed"), builder -> builder.persistent(NbtCompound.CODEC));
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
          context.assertEquals(hurt.getHealth(), 10.0f, "health while downed");
          context.assertEquals(
              Downed.bleeding(hurt).map(BleedOut::left).orElse(0), 600, "ticks to live");
          context.assertEquals(pair.deeds(), HeistDeeds.NONE.withDown(), "what the vault recorded");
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
          context.assertEquals(shownTo(pair.mate()), CrewState.DOWNED, "state the crew sees");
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
          context.assertEquals(
              pair.deeds(), HeistDeeds.NONE.withDeath(), "what the vault recorded");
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
          context.assertTrue(
              pair.deeds().unhurt(), "Beside a crewmate a totem should not count as going down");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTotemUsedAloneInAWardCountsAsGoingDown(TestContext context) {
    final DownedPair pair = DownedPair.with(context, VaultTestRig.OUTSIDE);
    pair.hurt().setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.assertTrue(pair.hurt().isAlive(), "The totem should save them");
          context.assertEquals(pair.deeds(), HeistDeeds.NONE.withDown(), "what the vault recorded");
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
          context.assertTrue(pair.hurt().getHealth() < 10.0f, "The blow should take health");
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
  public void aVampireDiesInsteadOfGoingDown(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.hurt().setAttached(NIGHTBORN_FACTION, "vampire");
          pair.kill();
          pair.assertDead("A vampire should never be downed");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerWhoTurnsIntoAVampireStopsBeingDowned(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          pair.hurt().setAttached(NIGHTBORN_FACTION, "vampire");
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 21,
        () -> {
          context.assertTrue(
              !Downed.isDown(pair.hurt()) && Downed.bleeding(pair.hurt()).isEmpty(),
              "A vampire should not stay downed");
          context.assertTrue(pair.hurt().isAlive(), "Turning should not kill them");
          pair.finish();
        });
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
  public void whenTheLastOneStandingFallsEveryoneDies(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          pair.mate().damage(pair.mate().getDamageSources().generic(), DownedPair.LETHAL);
          context.assertTrue(pair.mate().isDead(), "The last one standing should die");
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 1,
        () -> {
          pair.assertDead("Nobody is left standing to revive them");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void whenTheLastOneStandingLeavesTheWardTheyDie(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          pair.assertDown();
          pair.mate()
              .setPosition(Vec3d.ofBottomCenter(context.getAbsolutePos(VaultTestRig.OUTSIDE)));
        });
    pair.at(
        LATER_BLOW + 1,
        () -> {
          pair.assertDead("Nobody is left standing in the ward");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void whenTheLastOneStandingLogsOutTheyDie(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          ConnectedTestPlayer.leaveWithoutFinishing(context, pair.mate());
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 1,
        () -> {
          pair.assertDead("Nobody is left on the server to revive them");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateHelplessUnderNightbornIsNotStanding(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          context.assertEquals(shownTo(pair.hurt()), CrewState.FINE, "state while standing");
          pair.mate().setAttached(NIGHTBORN_DOWNED, nightbornPhase("downed"));
          context.assertEquals(shownTo(pair.hurt()), CrewState.DOWNED, "state while helpless");
          pair.kill();
          pair.assertDead("A helpless crewmate should save nobody");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateEscapingUnderNightbornIsStanding(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.mate().setAttached(NIGHTBORN_DOWNED, nightbornPhase("escaping"));
          pair.kill();
          pair.assertDown();
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateHelplessUnderNightbornCannotRevive(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity other =
        DownedPair.standing(context, "downed-other", VaultTestRig.INSIDE.east());
    CrewTestSupport.join(pair.hurt(), other);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          Reviving.hold(pair.mate(), pair.hurt().getId());
          pair.mate().setAttached(NIGHTBORN_DOWNED, nightbornPhase("downed"));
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

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerLoadedFromASaveIsStillDown(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final NbtCompound saved = new NbtCompound();
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          hurt.writeNbt(saved);
          hurt.changeGameMode(GameMode.CREATIVE);
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 1,
        () -> {
          context.assertTrue(Downed.bleeding(hurt).isEmpty(), "Creative should stand them up");
          hurt.changeGameMode(GameMode.SURVIVAL);
          hurt.readNbt(saved);
          context.assertTrue(!Downed.isDown(hurt), "A save does not hold the slowdown");
        });
    pair.at(
        DownedPair.CAN_BE_HURT + 2,
        () -> {
          pair.assertDown();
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
  public void disconnectingWhileDownedIsADeath(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          pair.assertDown();
          ConnectedTestPlayer.leaveWithoutFinishing(context, pair.hurt());
          pair.assertDead("Leaving should not save them");
          context.assertTrue(!holdsAPlace(pair, pair.hurt()), "The dead should hold no place");
          ConnectedTestPlayer.leaveWithoutFinishing(context, pair.mate());
          context.assertTrue(holdsAPlace(pair, pair.mate()), "The living should keep theirs");
          pair.finish();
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

  private static CrewState shownTo(final ServerPlayerEntity viewer) {
    final Crew crew = Crews.of(viewer.getServer()).roster().crewOf(viewer.getUuid()).orElseThrow();
    return CrewViews.matesOf(viewer.getServer(), crew, viewer).getFirst().state();
  }

  private static NbtCompound nightbornPhase(final String phase) {
    final NbtCompound state = new NbtCompound();
    state.putString("phase", phase);
    state.putInt("ticksLeft", 600);
    return state;
  }

  private static boolean holdsAPlace(final DownedPair pair, final ServerPlayerEntity player) {
    return pair.rig().site().run().heldUntil().containsKey(player.getUuid());
  }
}
