package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_AWAY;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_THE_MIDDLE;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.LEFT;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.MIDDLE;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.RIGHT;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.awareness;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.guard;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.local;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.player;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.rig;
import static com.grahambartley.heistcraft.gametest.wanted.WantedTestSupport.sees;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.awareness.AwarenessScan;
import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.CrimeReports;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Onlookers;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.BailiffPursuitGoal;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class VaultAwarenessGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-awareness";
  private static final String SPEED_BATCH = "vault-awareness-speed";
  private static final String INDICATOR_BATCH = "vault-awareness-indicators";
  private static final int LIMIT = 200;
  private static final int STIRRING_HEAT = 30;
  private static final BlockPos BAILIFF_ONLY_FROM = new BlockPos(6, 0, 0);
  private static final BlockPos BAILIFF_ONLY_TO = new BlockPos(8, 7, 3);
  private static final int SETTLE_TICKS = 5;
  private static final int SOME_AWARENESS = 50;
  private static final int SLEEP_TICKS = 200;
  private static final int LOWEST_SPEED = 25;
  private static final double SPEED_RATIO = 4.0;
  private static final double CLOSE_ENOUGH = 1.0e-6;
  private static final List<String> SEE_THROUGH_DOORS =
      List.of("barred_door", "glass_door", "glass_hatch", "portcullis_door", "stained_glass_door");

  private static HeistCraftConfig savedConfig;

  private static void strike(final LivingEntity watcher, final ServerPlayerEntity player) {
    watcher.damage(player.getDamageSources().playerAttack(player), 1.0f);
  }

  private static void strikeFromBehind(
      final TestContext context, final BailiffEntity bailiff, final ServerPlayerEntity player) {
    bailiff.setHeadYaw(FACING_AWAY);
    strike(bailiff, player);
    context.assertTrue(
        bailiff.getHealth() < bailiff.getMaxHealth(), "The blow lands behind his shield");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardFacingAwayNeverNotices(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(
              awareness(guard, player) == 0.0, "A trespasser behind a guard is not noticed");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void beingSeenIsNotACrime(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(
              HeistWatchers.sighting(guard, player).isPresent(), "The guard should see the player");
          context.assertTrue(
              awareness(guard, player) == 0.0,
              "A player doing nothing wrong at quiet heat is not noticed");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void hittingAGuardFacingAwayAlertsHimAtOnce(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    strike(guard, player);
    context.assertTrue(HeistWatchers.alertedTo(guard, player), "A struck guard is alerted");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sleepWipesAWatchersAwareness(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    HeistWatchers.alert(guard, player);
    Stuns.sleep(guard, SLEEP_TICKS);
    context.assertTrue(awareness(guard, player) == 0.0, "A watcher put to sleep forgets");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void blindingForgetsOnlyWhatIsNotAlerted(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity alerted = player(context);
    final ServerPlayerEntity noticed = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    HeistWatchers.alert(guard, alerted);
    HeistWatchers.CHANNEL.set(Watcher.of(guard), noticed, SOME_AWARENESS);
    Stuns.blind(guard, SLEEP_TICKS);
    context.assertTrue(
        HeistWatchers.alertedTo(guard, alerted), "A blinded watcher stays alerted to who it knew");
    context.assertTrue(
        awareness(guard, noticed) == 0.0, "A blinded watcher forgets who it had half noticed");
    rig.finish(alerted, noticed);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void atAlarmAGuardIsAlertedTheMomentHeSeesAnIntruder(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(VaultConfig.DEFAULT_HEAT_ALARM);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    when(
        context,
        40,
        () -> awareness(guard, player) > 0.0,
        "A guard at alarm should notice an intruder he can see",
        () -> {
          context.assertTrue(
              HeistWatchers.alertedTo(guard, player),
              "At alarm the first look should alert the guard outright");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyAnAlertedGuardOnEdgeHunts(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    HeistWatchers.alert(guard, player);
    context.assertFalse(guard.huntsOnSight(player), "At quiet heat an alerted guard does not hunt");
    rig.heatTo(STIRRING_HEAT);
    context.assertTrue(guard.huntsOnSight(player), "At stirring an alerted guard hunts");
    HeistWatchers.forget(guard);
    context.assertFalse(guard.huntsOnSight(player), "A guard who is not alerted does not hunt");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffChasingAPlayerKeepsHisAwarenessHeld(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final BailiffEntity bailiff = guard(context, rig, VaultEnemies.BAILIFF, FACING_AWAY);
    final Watcher key = Watcher.of(bailiff);
    HeistWatchers.alert(bailiff, player);
    HeistWatchers.CHANNEL.release(key, player);
    bailiff.setTarget(player);
    final BailiffPursuitGoal pursuit = new BailiffPursuitGoal(bailiff);
    pursuit.tick();
    context.assertTrue(
        HeistWatchers.CHANNEL.held(key, player), "A Bailiff holds his awareness while he chases");
    pursuit.stop();
    context.assertFalse(
        HeistWatchers.CHANNEL.held(key, player), "Giving up the chase lets awareness fall");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theModsSeeThroughDoorsLetSightPass(TestContext context) {
    for (final String door : SEE_THROUGH_DOORS) {
      context.assertTrue(
          Registries.BLOCK
              .get(Identifier.of(HeistCraft.MOD_ID, door))
              .getDefaultState()
              .isIn(HeistWatchers.SEE_THROUGH),
          door + " should let a watcher see through it");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aVillagerNoticesOnlyATheftFromAVillage(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final LivingEntity villager = local(context, EntityType.VILLAGER);
    HeistWatchers.committed(player, rig.site(), Crime.TRESPASS);
    AwarenessScan.watch(context.getWorld(), player, Onlookers.ORDER);
    context.assertTrue(awareness(villager, player) == 0.0, "The Order's watch leaves him out");
    AwarenessScan.watch(context.getWorld(), player, Onlookers.VILLAGE);
    context.assertTrue(
        awareness(villager, player) == 0.0, "He does not mind who robs the Order either");
    HeistWatchers.stoleFrom(player, player.getBlockPos());
    AwarenessScan.watch(context.getWorld(), player, Onlookers.ORDER);
    context.assertTrue(awareness(villager, player) == 0.0, "The Order's watch still skips him");
    AwarenessScan.watch(context.getWorld(), player, Onlookers.VILLAGE);
    context.assertTrue(awareness(villager, player) > 0.0, "He minds a theft from a village");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKnownFaceIsNoticedTwiceAsFastUnlessMasked(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    HeistWatchers.committed(player, rig.site(), Crime.TRESPASS);
    final double stranger = noticedInOneLook(context, guard, player);
    context.assertTrue(stranger > 0.0, "The guard notices a stranger's crime");
    sees(guard, player, Crime.FIGHTING);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "The Order knows the face");
    context.assertEquals(
        2.0 * stranger, noticedInOneLook(context, guard, player), "How fast a known face fills");
    player.equipStack(EquipmentSlot.HEAD, new ItemStack(HeistGear.heistMask()));
    context.assertEquals(
        stranger, noticedInOneLook(context, guard, player), "How fast a masked face fills");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDisguiseHidesAKnownFaceOutsideTheVaultUntilItIsBlown(TestContext context) {
    final VaultTestRig rig = rig(context).withinBounds(RIGHT, VaultTestRig.WARD_MAX);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    HeistWatchers.committed(player, rig.site(), Crime.TRESPASS);
    final double stranger = noticedInOneLook(context, guard, player);
    context.assertTrue(stranger > 0.0, "The guard notices a stranger's crime");
    sees(guard, player, Crime.FIGHTING);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "The Order knows the face");
    player.equipStack(EquipmentSlot.CHEST, new ItemStack(HeistGear.uniform()));
    context.assertEquals(
        stranger, noticedInOneLook(context, guard, player), "How fast a disguised face fills");
    CoverBlowing.blow(context.getWorld(), rig.site(), player);
    context.assertEquals(
        2.0 * stranger, noticedInOneLook(context, guard, player), "How fast a blown one fills");
    rig.finish(player);
  }

  private static double noticedInOneLook(
      final TestContext context, final LivingEntity guard, final ServerPlayerEntity player) {
    HeistWatchers.forget(guard);
    AwarenessScan.watch(context.getWorld(), player, Onlookers.ORDER);
    return awareness(guard, player);
  }

  @BeforeBatch(batchId = SPEED_BATCH)
  public void saveConfigBeforeSpeed(ServerWorld world) {
    savedConfig = ServerConfigHolder.service().orElseThrow().get();
  }

  @AfterBatch(batchId = SPEED_BATCH)
  public void restoreConfigAfterSpeed(ServerWorld world) {
    ServerConfigHolder.service().orElseThrow().update(savedConfig);
  }

  @BeforeBatch(batchId = INDICATOR_BATCH)
  public void saveConfigBeforeIndicators(ServerWorld world) {
    savedConfig = ServerConfigHolder.service().orElseThrow().get();
  }

  @AfterBatch(batchId = INDICATOR_BATCH)
  public void restoreConfigAfterIndicators(ServerWorld world) {
    ServerConfigHolder.service().orElseThrow().update(savedConfig);
  }

  @GameTest(templateName = TEMPLATE, batchId = SPEED_BATCH, tickLimit = LIMIT)
  public void theNoticeSpeedSettingScalesHowFastAwarenessFills(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    when(
        context,
        40,
        () -> awareness(guard, player) > 0.0,
        "A guard facing a trespasser should start to notice them",
        () -> {
          final double atDefault = awareness(guard, player);
          service.update(original.withHeists(original.heists().withNoticeSpeed(LOWEST_SPEED)));
          when(
              context,
              10,
              () -> awareness(guard, player) > atDefault,
              "Awareness should keep rising at the lowest speed",
              () -> {
                final double atLowest = awareness(guard, player) - atDefault;
                context.assertTrue(
                    Math.abs(atDefault / atLowest - SPEED_RATIO) < CLOSE_ENOUGH,
                    "A quarter of the notice speed should fill a quarter as fast, was "
                        + atDefault
                        + " then "
                        + atLowest);
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = INDICATOR_BATCH, tickLimit = LIMIT)
  public void theIndicatorSettingSwitchesTheIndicators(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final var server = context.getWorld().getServer();
    service.update(original.withHeists(original.heists().withAwarenessIndicators(true)));
    context.assertTrue(
        HeistWatchers.CHANNEL.indicatorsOn(server),
        "Switching the setting on shows the indicators");
    service.update(original.withHeists(original.heists().withAwarenessIndicators(false)));
    context.assertFalse(
        HeistWatchers.CHANNEL.indicatorsOn(server),
        "Switching the setting off hides the indicators");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffLetsGoOfAPlayerWhoLeavesHisVault(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final BailiffEntity bailiff = guard(context, rig, VaultEnemies.BAILIFF, FACING_AWAY);
    final Watcher key = Watcher.of(bailiff);
    HeistWatchers.alert(bailiff, player);
    bailiff.setTarget(player);
    final BailiffPursuitGoal pursuit = new BailiffPursuitGoal(bailiff);
    pursuit.tick();
    context.assertTrue(
        HeistWatchers.CHANNEL.held(key, player), "He holds on while the player is inside");
    VaultEnemySupport.shrinkBounds(context, rig, BAILIFF_ONLY_FROM, BAILIFF_ONLY_TO);
    pursuit.tick();
    context.assertTrue(bailiff.getTarget() == null, "A player who left is no longer chased");
    context.assertFalse(
        HeistWatchers.CHANNEL.held(key, player), "A player who left lets his awareness fall");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffIgnoresAPlayerOutsideHisVault(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final BailiffEntity bailiff = guard(context, rig, VaultEnemies.BAILIFF, FACING_THE_MIDDLE);
    context.assertTrue(
        HeistWatchers.sighting(bailiff, player).isPresent(),
        "He sees the player while the player is inside");
    VaultEnemySupport.shrinkBounds(context, rig, BAILIFF_ONLY_FROM, BAILIFF_ONLY_TO);
    context.assertTrue(
        HeistWatchers.sighting(bailiff, player).isEmpty(),
        "He takes no notice of a player outside his vault");
    strikeFromBehind(context, bailiff, player);
    context.assertFalse(
        HeistWatchers.alertedTo(bailiff, player),
        "A blow from outside his vault does not alert him");
    HeistWatchers.alert(bailiff, player);
    context.assertFalse(bailiff.chases(player), "He never takes a player outside as a target");
    context.assertTrue(
        HeistWatchers.CHANNEL.lastSighting(Watcher.of(bailiff), player).isEmpty(),
        "He has no sighting outside his vault to search");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffWithNoVaultNoticesAPlayerHeSees(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final BailiffEntity bailiff = context.spawnEntity(VaultEnemies.BAILIFF, RIGHT);
    bailiff.setAiDisabled(true);
    bailiff.setHeadYaw(FACING_THE_MIDDLE);
    context.assertTrue(bailiff.site().isEmpty(), "This Bailiff belongs to no vault");
    context.assertTrue(
        HeistWatchers.sighting(bailiff, player).isPresent(),
        "A Bailiff with no vault notices a player wherever he is");
    strikeFromBehind(context, bailiff, player);
    context.assertTrue(HeistWatchers.alertedTo(bailiff, player), "A blow alerts him");
    context.assertTrue(bailiff.chases(player), "He chases the player who struck him");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyACrimeThatAddsHeatDrawsTheGuardsToIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    final long now = context.getWorld().getServer().getTicks();
    CrimeReports.seen(
        context.getWorld(),
        guard,
        player,
        new CrimeLog.Witnessed(
            new CrimeLog.Act(Crime.LOOTED, Optional.of(rig.site().key()), now, false), true));
    context.assertTrue(
        VaultNoise.last(context.getWorld(), rig.site()).isEmpty(),
        "Looting the first box adds no heat, so nobody comes to look");
    CrimeReports.seen(
        context.getWorld(),
        guard,
        player,
        new CrimeLog.Witnessed(
            new CrimeLog.Act(Crime.EXTRA_BOX, Optional.of(rig.site().key()), now, false), true));
    context.assertTrue(
        VaultNoise.last(context.getWorld(), rig.site())
            .filter(heard -> heard.pos().equals(player.getBlockPos()))
            .isPresent(),
        "Greed adds heat, so the guards come to where the player stood");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRemovedWatcherLeavesNoCrimeLogBehind(TestContext context) {
    final VaultTestRig rig = rig(context);
    final LivingEntity villager = local(context, EntityType.VILLAGER);
    final Watcher key = Watcher.of(villager);
    final UUID thief = UUID.randomUUID();
    final long now = context.getWorld().getServer().getTicks();
    CrimeLog.shared()
        .commit(thief, new CrimeLog.Act(Crime.TRESPASS, Optional.of(rig.site().key()), now, false));
    context.assertEquals(
        1,
        CrimeLog.shared().witness(key, Onlookers.ORDER, thief, now).size(),
        "The villager sees the trespass");
    context.assertEquals(
        0,
        CrimeLog.shared().witness(key, Onlookers.ORDER, thief, now).size(),
        "It sees an ongoing crime once per alert");
    villager.discard();
    context.assertEquals(
        1,
        CrimeLog.shared().witness(key, Onlookers.ORDER, thief, now).size(),
        "Once the villager is gone, nothing of what it saw is kept");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffWhoLostSightWalksToWhereHeLastSawThePlayer(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final BailiffEntity bailiff = guard(context, rig, VaultEnemies.BAILIFF, FACING_AWAY);
    final Vec3d lastSeen = Vec3d.ofBottomCenter(context.getAbsolutePos(LEFT));
    bailiff.move(MovementType.SELF, new Vec3d(0.0, -1.0, 0.0));
    context.assertTrue(bailiff.isOnGround(), "The Bailiff should stand on the floor");
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          HeistWatchers.alert(bailiff, player);
          HeistWatchers.CHANNEL.saw(Watcher.of(bailiff), player, lastSeen);
          context.waitAndRun(
              SETTLE_TICKS,
              () -> {
                context.assertFalse(
                    HeistWatchers.CHANNEL.inSight(Watcher.of(bailiff), player),
                    "The Bailiff faces away, so he has lost sight");
                bailiff.setTarget(player);
                new BailiffPursuitGoal(bailiff).tick();
                context.assertTrue(
                    BlockPos.ofFloored(lastSeen).equals(bailiff.getNavigation().getTargetPos()),
                    "He walks to the last sighting, not to the player");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSearchingVillagerTurnsToWhereItLastSawThePlayer(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, RIGHT);
    villager.setAiDisabled(true);
    villager.setHeadYaw(FACING_AWAY);
    final Vec3d lastSeen = Vec3d.ofBottomCenter(context.getAbsolutePos(LEFT));
    HeistWatchers.CHANNEL.set(Watcher.of(villager), player, SOME_AWARENESS);
    HeistWatchers.CHANNEL.saw(Watcher.of(villager), player, lastSeen);
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          AwarenessScan.watch(context.getWorld(), player, Onlookers.VILLAGE);
          context.assertTrue(
              villager
                  .getBrain()
                  .getOptionalRegisteredMemory(MemoryModuleType.LOOK_TARGET)
                  .filter(target -> target.getPos().equals(lastSeen))
                  .isPresent(),
              "A villager that lost sight of a player turns to where it last saw them");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyGuardsWhoFightFollowAnAlertedPlayer(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity turnkey = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    final CountingOrderEntity clerk = stationed(context, rig, VaultEnemies.CLERK, LEFT);
    final CountingOrderEntity bellringer = stationed(context, rig, VaultEnemies.BELLRINGER, LEFT);
    clerk.setAiDisabled(true);
    bellringer.setAiDisabled(true);
    rig.heatTo(STIRRING_HEAT);
    for (final CountingOrderEntity member : List.of(turnkey, clerk, bellringer)) {
      HeistWatchers.alert(member, player);
    }
    context.assertTrue(turnkey.followsWhileAlerted(player), "A Turnkey follows the player");
    context.assertFalse(clerk.followsWhileAlerted(player), "A Clerk never follows the player");
    context.assertFalse(
        bellringer.followsWhileAlerted(player), "A Bellringer never follows the player");
    rig.finish(player);
  }
}
