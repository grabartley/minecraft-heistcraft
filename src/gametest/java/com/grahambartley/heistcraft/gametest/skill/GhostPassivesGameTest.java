package com.grahambartley.heistcraft.gametest.skill;

import static com.grahambartley.heistcraft.gametest.skill.TaughtSkills.teach;

import com.grahambartley.heistcraft.explosive.ExplosiveCloud;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class GhostPassivesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 200;
  private static final int SOON = 25;
  private static final int SWING_READY = 30;
  private static final int WIRE_TICKS = 60;
  private static final int SPRINT_BEATS = 4;
  private static final int SPRINT_TICKS = 120;
  private static final float AWAY_FROM_THE_PLAYER = -90.0f;
  private static final BlockPos PLAYER = new BlockPos(3, 1, 2);
  private static final BlockPos TARGET = new BlockPos(5, 1, 2);
  private static final BlockPos BESIDE = new BlockPos(3, 1, 5);
  private static final BlockPos BYSTANDER = new BlockPos(4, 1, 1);
  private static final String PUT_DOWN = "heistcraft.body.put_down";

  private static ConnectedTestPlayer thief(
      final TestContext context, final Item held, final String... skills) {
    final ConnectedTestPlayer thief =
        ConnectedTestPlayer.join(context, "thief")
            .inSurvival()
            .standingAt(context, PLAYER)
            .ticking();
    final ServerPlayerEntity player = thief.player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(held));
    teach(context, player, skills);
    return thief;
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static <M extends MobEntity> M target(
      final TestContext context, final EntityType<M> type) {
    return target(context, type, TARGET);
  }

  private static <M extends MobEntity> M target(
      final TestContext context, final EntityType<M> type, final BlockPos at) {
    final M mob = context.spawnEntity(type, at);
    mob.setAiDisabled(true);
    mob.setYaw(AWAY_FROM_THE_PLAYER);
    mob.setBodyYaw(AWAY_FROM_THE_PLAYER);
    mob.setHeadYaw(AWAY_FROM_THE_PLAYER);
    return mob;
  }

  private static CountingOrderEntity turnkey(final TestContext context, final VaultTestRig rig) {
    final CountingOrderEntity guard = target(context, VaultEnemies.TURNKEY);
    guard.stationAt(rig.site(), context.getAbsolutePos(TARGET));
    return guard;
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-cosh-catch", tickLimit = LIMIT)
  public void aCoshedGuardFallsIntoASneakingThiefsArmsWithoutASound(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer thief =
        thief(
            context,
            StealthWeapons.cosh(),
            "ghost/light_feet",
            "ghost/whistle",
            "ghost/dead_weight",
            "ghost/dead_weight");
    final ConnectedTestPlayer bystander =
        ConnectedTestPlayer.join(context, "bystander").inSurvival().standingAt(context, BYSTANDER);
    final ServerPlayerEntity player = thief.player();
    final CountingOrderEntity guard = turnkey(context, rig);
    final double walking = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    context.runAtTick(
        SWING_READY,
        () -> {
          player.setSneaking(true);
          thief.forgetReceived();
          bystander.forgetReceived();
          player.attack(guard);
          context.assertEquals(guard.carrierId(), player.getId(), "who has the guard");
          context.assertTrue(guard.bodyState().lying(), "He should already be lying");
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED),
              walking,
              "the carrier's speed");
          context.assertEquals(sounds(thief), List.of(), "sounds the thief hears");
          context.assertEquals(sounds(bystander), List.of(), "sounds the bystander hears");
          context.assertTrue(
              thief.receivedMessageKeys().contains(PUT_DOWN), "The thief should be told what next");
          BodyCarrying.putDown(player);
          rig.finish(player, bystander.player());
        });
  }

  private static List<Identifier> sounds(final ConnectedTestPlayer listener) {
    return Stream.concat(
            listener.receivedSoundIds().stream(),
            listener.receivedSounds().stream().map(RangedSoundPayload::sound))
        .toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-cosh-fall", tickLimit = LIMIT)
  public void aCoshedGuardFallsToTheFloorWithoutTheSecondRank(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        thief(
                context,
                StealthWeapons.cosh(),
                "ghost/light_feet",
                "ghost/whistle",
                "ghost/dead_weight")
            .player();
    final CountingOrderEntity guard = turnkey(context, rig);
    final double walking = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    context.runAtTick(
        SWING_READY,
        () -> {
          player.setSneaking(true);
          player.attack(guard);
          context.assertTrue(Stuns.isKnockedOut(guard), "The guard should be out");
          context.assertFalse(BodyCarrying.isCarrying(player), "His body should fall");
          TestWaits.when(
              context,
              SOON,
              guard::isLying,
              "He should lie down",
              () -> {
                BodyCarrying.pickUp(player, guard);
                context.assertTrue(
                    Math.abs(
                            player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)
                                - walking * 0.8)
                        < 1e-6,
                    "The first rank carries at 80% of walking speed");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-wire-catch", tickLimit = LIMIT)
  public void everyoneLearnsAtOnceThatAWiredGuardDiedInASneakingThiefsArms(
      final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        thief(
                context,
                StealthWeapons.fibreWire(),
                "ghost/light_feet",
                "ghost/whistle",
                "ghost/dead_weight",
                "ghost/dead_weight")
            .player();
    final CountingOrderEntity guard = turnkey(context, rig);
    final ConnectedTestPlayer bystander =
        ConnectedTestPlayer.join(context, "bystander").inSurvival().standingAt(context, BYSTANDER);
    context.getWorld().getChunkManager().updatePosition(bystander.player());
    final List<Boolean> toldOfCarrier = new ArrayList<>();
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (toldOfCarrier.isEmpty() && bystander.toldOfDeath(guard)) {
            toldOfCarrier.add(bystander.toldOfTrackedValue(guard, player.getId()));
          }
        });
    player.setSneaking(true);
    context.runAtTick(
        1,
        () -> {
          UseEntityCallback.EVENT
              .invoker()
              .interact(player, context.getWorld(), Hand.MAIN_HAND, guard, null);
          TestWaits.when(
              context,
              WIRE_TICKS,
              () -> !toldOfCarrier.isEmpty(),
              "The bystander should learn that the wire killed him",
              () -> {
                context.assertTrue(guard.bodyState() == BodyState.DEAD, "He should be dead");
                context.assertEquals(guard.carrierId(), player.getId(), "who has the guard");
                context.assertEquals(
                    toldOfCarrier,
                    List.of(true),
                    "whether the bystander learned of the carrier with the death");
                rig.finish(player, bystander.player());
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-guards", tickLimit = LIMIT)
  public void onlyPlainGuardsCanBeCaught(final TestContext context) {
    Stream.of(VaultEnemies.TURNKEY, VaultEnemies.CLERK, VaultEnemies.BELLRINGER)
        .forEach(
            type ->
                context.assertTrue(
                    type.create(context.getWorld()).isGuard(), type + " should be a guard"));
    Stream.of(VaultEnemies.BAILIFF, VaultEnemies.AUDITOR)
        .forEach(
            type ->
                context.assertFalse(
                    type.create(context.getWorld()).isGuard(), type + " should not be a guard"));
    final CountingOrderEntity hunter = VaultEnemies.TURNKEY.create(context.getWorld());
    hunter.joinBountyParty(UUID.randomUUID(), UUID.randomUUID());
    context.assertFalse(hunter.isGuard(), "A bounty hunter should not be a guard");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-long-night", tickLimit = LIMIT)
  public void aThiefWithLongNightKeepsCreaturesDownLonger(final TestContext context) {
    final ServerPlayerEntity player =
        thief(
                context,
                StealthWeapons.cosh(),
                "ghost/light_feet",
                "ghost/low_profile",
                "ghost/whistle",
                "ghost/dead_weight",
                "ghost/slip_away",
                "ghost/blind_spot",
                "ghost/long_night")
            .player();
    final CowEntity coshed = target(context, EntityType.COW);
    final CowEntity gassed = target(context, EntityType.COW);
    final CowEntity darted = target(context, EntityType.COW, BESIDE);
    ExplosiveClouds.affect(
        context.getWorld(),
        ExplosiveCloud.opened(
            ExplosiveCloud.Kind.SLEEP_GAS,
            gassed.getPos(),
            context.getWorld().getTime(),
            player.getUuid()),
        gassed);
    context.assertEquals(Stuns.asleepFor(gassed), 1800L, "ticks the gassed cow sleeps");
    context.runAtTick(
        SWING_READY,
        () -> {
          player.attack(coshed);
          context.assertEquals(Stuns.knockedOutFor(coshed), 3600L, "ticks the coshed cow is out");
          FirearmTestSupport.fireAt(
              context,
              player,
              FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
              darted,
              FirearmTestSupport.BODY);
          TestWaits.when(
              context,
              FirearmTestSupport.FLIGHT_TICKS,
              () -> Stuns.isAsleep(darted),
              "The dart should put the cow to sleep",
              () -> {
                context.assertTrue(
                    Stuns.asleepFor(darted) > 1800L - FirearmTestSupport.FLIGHT_TICKS,
                    "The darted cow should sleep for 1800 ticks, not " + Stuns.asleepFor(darted));
                ConnectedTestPlayer.finish(context, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-movement", tickLimit = LIMIT)
  public void lightFeetAndQuickCrouchChangeHowTheThiefMoves(final TestContext context) {
    final ServerPlayerEntity player =
        thief(
                context,
                StealthWeapons.cosh(),
                "ghost/light_feet",
                "ghost/light_feet",
                "ghost/light_feet",
                "ghost/low_profile",
                "ghost/quick_crouch",
                "ghost/quick_crouch")
            .player();
    TestWaits.when(
        context,
        SOON,
        () -> player.getAttributeValue(EntityAttributes.GENERIC_SAFE_FALL_DISTANCE) == 6.0,
        "Light Feet should add three blocks to a safe fall",
        () -> {
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.PLAYER_SNEAKING_SPEED),
              0.6,
              "the sneaking speed");
          context.assertFalse(fallHurts(player, 6.0f), "Six blocks should not hurt");
          context.assertTrue(fallHurts(player, 7.0f), "Seven blocks should hurt");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static boolean fallHurts(final ServerPlayerEntity player, final float blocks) {
    return player.handleFallDamage(blocks, 1.0f, player.getDamageSources().fall());
  }

  @GameTest(templateName = TEMPLATE, batchId = "ghost-sprint", tickLimit = LIMIT)
  public void aSprintInLightFeetAddsAQuarterOfTheHeat(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        thief(
                context,
                StealthWeapons.cosh(),
                "ghost/light_feet",
                "ghost/light_feet",
                "ghost/light_feet")
            .player();
    final long key = rig.site().key();
    final List<Integer> beats = new ArrayList<>();
    VaultEvents.NOISE.register(
        (world, site, heard) -> {
          if (site.key() == key) {
            beats.add(0);
          }
        });
    VaultEvents.HEAT_CHANGED.register(
        (world, site, source, rise) -> {
          if (site.key() == key && source.equals(Optional.of(HeatSource.LOUD_MOVEMENT))) {
            beats.set(beats.size() - 1, rise);
          }
        });
    TestWaits.when(
        context,
        SPRINT_TICKS,
        () -> {
          player.setSprinting(true);
          player.setOnGround(true);
          return beats.size() > SPRINT_BEATS;
        },
        "The sprint should be heard every second",
        () -> {
          context.assertEquals(
              beats.stream().limit(SPRINT_BEATS).mapToInt(Integer::intValue).sum(),
              1,
              "heat from four seconds of sprinting");
          rig.finish(player);
        });
  }
}
