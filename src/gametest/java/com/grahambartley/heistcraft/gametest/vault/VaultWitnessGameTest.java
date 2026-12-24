package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_AWAY;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_THE_MIDDLE;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.LEFT;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.MIDDLE;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.awareness;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.guard;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.local;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.player;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.rig;

import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class VaultWitnessGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-awareness";
  private static final String HEAT_BATCH = "vault-awareness-heat";
  private static final String PICKING_BATCH = "vault-awareness-picking";
  private static final int LIMIT = 200;
  private static final int HEAT_OF_A_SEEN_THROW = 15;
  private static final BlockPos WARD_LEFT = new BlockPos(1, 1, 7);
  private static final BlockPos PICKED_DOOR = new BlockPos(4, 1, 1);
  private static final BlockPos BOX = new BlockPos(4, 1, 1);
  private static final int SETTLE_TICKS = 5;
  private static final int TICKS_TO_ALERT_A_GUARD = 100;
  private static final double GUNSHOT_HEARD_AT = 32.0;

  @GameTest(templateName = TEMPLATE, batchId = HEAT_BATCH, tickLimit = LIMIT)
  public void trespassFillsAwarenessThenAddsHeatOnce(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    when(
        context,
        40,
        () -> awareness(guard, player) > 0.0,
        "A guard facing a trespasser should start to notice them",
        () -> {
          context.assertTrue(
              awareness(guard, player) < AwarenessChannel.MAX,
              "Awareness should build up, not jump straight to alerted");
          context.assertTrue(rig.site().run().heat() == 0, "Heat waits for the alert");
          when(
              context,
              60,
              () -> HeistWatchers.alertedTo(guard, player) && rig.site().run().heat() > 0,
              "Once alerted, the guard should add heat for the trespass",
              () -> {
                final int heat = rig.site().run().heat();
                context.waitAndRun(
                    60,
                    () -> {
                      context.assertTrue(
                          rig.site().run().heat() <= heat,
                          "One alert should add heat for the trespass once, not every check");
                      rig.finish(player);
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-awareness-shot-inside", tickLimit = LIMIT)
  public void aGunFiredInsideTheWardAlertsAWatcherWhoSeesIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, WARD_LEFT);
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_AWAY);
    context.assertTrue(
        HeistWatchers.sighting(guard, player).isPresent(), "The guard sees the shooter");
    fire(player);
    context.assertTrue(HeistWatchers.alertedTo(guard, player), "A shot in the ward alerts at once");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-awareness-shot-outside", tickLimit = LIMIT)
  public void aGunFiredOutsideTheWardIsNoticedOverTime(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    fire(player);
    context.assertFalse(
        HeistWatchers.alertedTo(guard, player), "Outside the ward a shot is not an instant alert");
    when(
        context,
        (int) CrimeLog.NOTICE_TICKS,
        () -> HeistWatchers.alertedTo(guard, player),
        "A guard who saw the shot is alerted as his awareness fills",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anExplosiveThrownInsideTheWardAlertsAndAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context).withoutStaffRooms();
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, WARD_LEFT);
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_AWAY);
    context.assertTrue(
        HeistWatchers.sighting(guard, player).isPresent(), "The guard sees the thrower");
    Provocations.threw(player);
    context.assertTrue(
        HeistWatchers.alertedTo(guard, player), "A throw in the ward alerts at once");
    when(
        context,
        (int) CrimeLog.NOTICE_TICKS,
        () -> rig.site().run().heat() > 0,
        "A seen throw adds heat",
        () -> {
          context.assertTrue(
              rig.site().run().heat() == HEAT_OF_A_SEEN_THROW,
              "A seen throw adds 15, not " + rig.site().run().heat());
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = HEAT_BATCH, tickLimit = LIMIT)
  public void aVillagerAndAGolemWatchARobberyAndDoNothing(TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(MIDDLE);
    final ServerPlayerEntity player = player(context);
    final LivingEntity villager = local(context, EntityType.VILLAGER);
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, LEFT);
    golem.setAiDisabled(true);
    golem.setHeadYaw(FACING_AWAY);
    final List<LivingEntity> onlookers = List.of(villager, golem);
    for (final LivingEntity onlooker : onlookers) {
      context.assertTrue(
          HeistWatchers.sighting(onlooker, player).isPresent(), onlooker + " sees the robber");
    }
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
    context.assertTrue(
        rig.site().run().tookTopPrize(player.getUuid()), "The player takes the top prize");
    context.waitAndRun(
        TICKS_TO_ALERT_A_GUARD,
        () -> {
          for (final LivingEntity onlooker : onlookers) {
            context.assertTrue(
                awareness(onlooker, player) == 0.0, onlooker + " takes no notice of the robber");
          }
          context.assertTrue(golem.getTarget() == null, "The golem goes for nobody");
          context.assertEquals(
              WantedRecord.NONE, WantedLevels.of(player), "Nobody the Order listens to saw it");
          context.assertEquals(0, rig.site().run().heat(), "The vault stays cold");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PICKING_BATCH, tickLimit = LIMIT)
  public void aGuardWhoSeesAPlayerPickingALockAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    LockTestSupport.placeVanillaDoor(context, PICKED_DOOR);
    final DoorLock lock = LockTestSupport.fit(context, PICKED_DOOR, true);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_THE_MIDDLE);
    context.assertTrue(
        PickAttempts.shared()
            .start(
                player,
                context.getAbsolutePos(PICKED_DOOR),
                lock,
                ServerConfigHolder.current().locks().picking().durations()),
        "The player starts picking the lock");
    when(
        context,
        LIMIT - SETTLE_TICKS,
        () -> HeistWatchers.alertedTo(guard, player) && rig.site().run().heat() > 0,
        "A guard who watches a player pick a lock is alerted and adds heat",
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isPresent(),
              "The pick was still going while the guard watched");
          PickAttempts.shared().clear();
          rig.finish(player);
        });
  }

  private static void fire(final ServerPlayerEntity player) {
    GunEvents.FIRED
        .invoker()
        .fired(
            new GunEvents.Shot(
                player, Hand.MAIN_HAND, ItemStack.EMPTY, ItemStack.EMPTY, null, GUNSHOT_HEARD_AT));
  }
}
