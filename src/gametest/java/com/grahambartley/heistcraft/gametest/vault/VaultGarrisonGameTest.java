package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.shrinkBounds;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;
import static com.grahambartley.heistcraft.gametest.wanted.WantedTestSupport.sees;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.SquadSize;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class VaultGarrisonGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-garrison";
  private static final int LIMIT = 200;
  private static final int DEFAULT_SCALE = 100;
  private static final BlockPos POST = new BlockPos(1, 1, 2);
  private static final BlockPos OTHER_POST = new BlockPos(7, 1, 2);
  private static final BlockPos BARRACKS = new BlockPos(4, 1, 1);
  private static final BlockPos SECOND_BARRACKS = new BlockPos(6, 1, 1);
  private static final BlockPos INSIDE_THE_BOUNDS = new BlockPos(2, 1, 2);
  private static final BlockPos OUTSIDE_THE_BOUNDS = new BlockPos(7, 1, 2);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos pos) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, pos).player();
  }

  private static List<CountingOrderEntity> enemies(
      final TestContext context, final VaultTestRig rig) {
    return VaultGarrison.enemies(context.getWorld(), rig.site());
  }

  private static void enter(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.ENTERED.invoker().onPlayerAtSite(context.getWorld(), rig.site(), player);
  }

  private static long calledOut(final TestContext context, final VaultTestRig rig) {
    return enemies(context, rig).stream()
        .filter(guard -> guard.getCommandTags().contains(VaultGarrison.CALLED_OUT))
        .count();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void enteringSpawnsTheGarrisonOnceFromItsPosts(TestContext context) {
    final VaultTestRig rig =
        rig(context)
            .with(VaultFixture.TURNKEY_POST, POST)
            .with(VaultFixture.BELLRINGER_POST, OTHER_POST);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    enter(context, rig, player);
    context.assertTrue(rig.site().run().garrisoned(), "The site should be marked garrisoned");
    context.assertTrue(enemies(context, rig).size() == 2, "One guard per post");
    enter(context, rig, player);
    context.assertTrue(enemies(context, rig).size() == 2, "A second entry adds nobody");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSiteWithoutPostsHasNoGuards(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    enter(context, rig, player);
    rig.heatTo(70);
    context.assertTrue(enemies(context, rig).isEmpty(), "No posts and no barracks, no enemies");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void reArmingReplacesTheGarrison(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.TURNKEY_POST, POST);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    final ServerWorld world = context.getWorld();
    enter(context, rig, player);
    final VaultSites sites = VaultSites.of(world);
    VaultEvents.ARMED
        .invoker()
        .onSiteChanged(world, sites.updateRun(rig.site().key(), VaultRun::rearmed));
    context.assertTrue(enemies(context, rig).isEmpty(), "Re-arming clears the old garrison");
    enter(context, rig, player);
    context.assertTrue(enemies(context, rig).size() == 1, "The next entry brings it back");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRetiredSiteLosesItsEnemies(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.TURNKEY_POST, POST);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    final ServerWorld world = context.getWorld();
    enter(context, rig, player);
    VaultEvents.RETIRED
        .invoker()
        .onSiteChanged(
            world, VaultSites.of(world).updateRun(rig.site().key(), VaultRun::asRetired));
    context.assertTrue(enemies(context, rig).isEmpty(), "A retired site keeps no guards");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardThatMissedTheRetirementStandsDownByItself(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::asRetired);
    when(context, 40, turnkey::isRemoved, "A guard of a retired site should leave", rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardTheReArmCouldNotReachStandsDownByItself(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextArming()));
    when(context, 40, turnkey::isRemoved, "A guard of the last shift should leave", rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadFromTheLastAlarmGoesButTheGarrisonStays(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity called = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    final TurnkeyEntity standing = stationed(context, rig, VaultEnemies.TURNKEY, OTHER_POST);
    called.callOut();
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextAlarm()));
    when(
        context,
        40,
        called::isRemoved,
        "The squad should leave",
        () -> {
          context.assertTrue(!standing.isRemoved(), "The garrison should stay");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardRemembersItsShiftAcrossASave(TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    turnkey.callOut();
    final TurnkeyEntity reloaded = VaultEnemies.TURNKEY.create(context.getWorld());
    reloaded.readNbt(turnkey.writeNbt(new NbtCompound()));
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextAlarm()));
    turnkey.discard();
    context.getWorld().spawnEntity(reloaded);
    when(context, 40, reloaded::isRemoved, "The saved stamp should still be stale", rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadFitsOnePlayer(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BARRACKS, BARRACKS);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    rig.heatTo(70);
    context.assertTrue(
        calledOut(context, rig) == SquadSize.of(1, DEFAULT_SCALE, false), "Squad for one player");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadGrowsWithASecondPlayerAndIgnoresCreative(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BARRACKS, BARRACKS);
    final ServerPlayerEntity first = survivor(context, VaultTestRig.OUTSIDE);
    final ServerPlayerEntity second = survivor(context, VaultTestRig.INSIDE);
    final ServerPlayerEntity watcher = survivor(context, VaultTestRig.INSIDE);
    watcher.changeGameMode(GameMode.CREATIVE);
    rig.heatTo(70);
    context.assertTrue(
        calledOut(context, rig) == SquadSize.of(2, DEFAULT_SCALE, false), "Squad for two players");
    rig.finish(first, second, watcher);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void eachSquadBringsOneMoreForANotoriousPlayersAlarm(TestContext context) {
    final VaultTestRig rig =
        rig(context)
            .with(VaultFixture.BARRACKS, BARRACKS)
            .with(VaultFixture.BARRACKS, SECOND_BARRACKS);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    final CountingOrderEntity witness = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    witness.setAiDisabled(true);
    sees(witness, player, Crime.KILLING);
    context.assertEquals(WantedRecord.NOTORIOUS, WantedLevels.of(player), "A seen killing");
    VaultHeat.raiseToBand(
        context.getWorld(), rig.site(), HeatBand.ALARM, HeatSource.BELL_RUNG.by(player));
    context.assertEquals(6L, calledOut(context, rig), "Two squads of three, not of two");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aStrangersAlarmBringsNobodyExtraForANotoriousCrewmate(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BARRACKS, BARRACKS);
    final ServerPlayerEntity notorious = survivor(context, VaultTestRig.OUTSIDE);
    final ServerPlayerEntity stranger = survivor(context, VaultTestRig.INSIDE);
    final CountingOrderEntity witness = stationed(context, rig, VaultEnemies.TURNKEY, POST);
    witness.setAiDisabled(true);
    sees(witness, notorious, Crime.KILLING);
    context.assertEquals(WantedRecord.NOTORIOUS, WantedLevels.of(notorious), "A seen killing");
    VaultHeat.raiseToBand(
        context.getWorld(), rig.site(), HeatBand.ALARM, HeatSource.BELL_RUNG.by(stranger));
    context.assertEquals(3L, calledOut(context, rig), "Two players bring a squad of three");
    rig.finish(notorious, stranger);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadGoesHomeWhenTheSiteFallsQuiet(TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BARRACKS, BARRACKS);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    rig.heatTo(70);
    rig.heatTo(0);
    context.assertTrue(calledOut(context, rig) == 0, "The squad should leave at quiet");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardPushedOutWalksBackIn(TestContext context) {
    final VaultTestRig rig = rig(context);
    shrinkBounds(context, rig, BlockPos.ORIGIN, new BlockPos(4, 7, 3));
    final List<CountingOrderEntity> guards =
        List.of(
            stationed(context, rig, VaultEnemies.TURNKEY, new BlockPos(7, 1, 1), POST),
            stationed(context, rig, VaultEnemies.BELLRINGER, new BlockPos(7, 1, 2), POST),
            stationed(context, rig, VaultEnemies.CLERK, new BlockPos(7, 1, 3), POST),
            stationed(context, rig, VaultEnemies.BAILIFF, new BlockPos(6, 1, 2), POST));
    when(
        context,
        LIMIT - 20,
        () -> guards.stream().allMatch(CountingOrderEntity::isInsideSite),
        "Every guard should come back inside",
        rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardDoesNotChaseAPlayerOutOfTheSite(TestContext context) {
    final VaultTestRig rig = rig(context);
    shrinkBounds(context, rig, BlockPos.ORIGIN, new BlockPos(4, 7, 3));
    final ServerPlayerEntity player = survivor(context, OUTSIDE_THE_BOUNDS);
    final TurnkeyEntity turnkey = stationed(context, rig, VaultEnemies.TURNKEY, INSIDE_THE_BOUNDS);
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(turnkey.getTarget() == null, "A player outside is not a target");
          context.assertTrue(turnkey.isInsideSite(), "The guard should stay inside");
          rig.finish(player);
        });
  }
}
