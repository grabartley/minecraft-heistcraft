package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ownGoal;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CheckOpenDoorGoal;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.ShiftBreak;
import com.grahambartley.heistcraft.vault.enemy.ShiftChangeGoal;
import com.grahambartley.heistcraft.vault.enemy.ShiftChanges;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

public final class ShiftChangeGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String TURNS = "shift-change-turns";
  private static final String WALK = "shift-change-walk";
  private static final String BUSY = "shift-change-busy";
  private static final String ALERTED = "shift-change-alerted";
  private static final String ALARM = "shift-change-alarm";
  private static final String NOBODY_NEAR = "shift-change-nobody-near";
  private static final long NOON = 6_000L;
  private static final long DUSK = 13_000L;
  private static final long NEXT_DAWN = 24_000L;
  private static final int NEXT_SECOND = 40;
  private static final int UNTIL_WALKING_BACK = 420;
  private static final int LIMIT = 600;
  private static final int ALARM_HEAT = 70;
  private static final double WELL_AWAY_SQUARED = 16.0;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 1);

  private static long timeBefore;

  private static void standStillAtNoon(final ServerWorld world) {
    timeBefore = world.getTimeOfDay();
    world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, world.getServer());
    world.setTimeOfDay(NOON);
  }

  private static void moveOnAgain(final ServerWorld world) {
    world.setTimeOfDay(timeBefore);
    world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, world.getServer());
  }

  private static VaultTestRig garrisoned(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.withGarrisoned(true));
    return rig;
  }

  private static TurnkeyEntity guardAt(
      final TestContext context, final VaultTestRig rig, final BlockPos post) {
    rig.with(VaultFixture.TURNKEY_POST, post);
    final TurnkeyEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, post);
    guard.setAiDisabled(true);
    guard.setOnGround(true);
    return guard;
  }

  private static ServerPlayerEntity bystander(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.INSIDE).player();
    player.changeGameMode(GameMode.CREATIVE);
    return player;
  }

  private static Set<CountingOrderEntity> onBreak(
      final TestContext context, final VaultTestRig rig) {
    return VaultGarrison.enemies(context.getWorld(), rig.site()).stream()
        .filter(guard -> guard.shiftBreak().isPresent())
        .collect(Collectors.toSet());
  }

  private static int changesTaken(final VaultTestRig rig) {
    return rig.site().run().shiftTurns().taken();
  }

  private static void changeShift(final TestContext context, final VaultTestRig rig) {
    context.getWorld().setTimeOfDay(DUSK);
    ShiftChanges.tick(context.getWorld());
    ShiftChanges.second(context.getWorld(), rig.site());
  }

  private static NbtCompound onAShiftChange(final CountingOrderEntity guard) {
    final NbtCompound saved = guard.writeNbt(new NbtCompound());
    saved.putLong("vault_shift_break", 1234L);
    saved.put("vault_left_from", NbtHelper.fromBlockPos(new BlockPos(5, 6, 7)));
    return saved;
  }

  private static void openDoorAt(final TestContext context, final BlockPos pos) {
    for (final DoubleBlockHalf half : DoubleBlockHalf.values()) {
      context.setBlockState(
          half == DoubleBlockHalf.LOWER ? pos : pos.up(),
          Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.OPEN, true).with(DoorBlock.HALF, half));
    }
  }

  @BeforeBatch(batchId = TURNS)
  public void beforeTurns(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = TURNS)
  public void afterTurns(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = TURNS, tickLimit = LIMIT)
  public void theOddPostWaitsAtDuskAndTheOtherHalfLeavesAtDawn(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final Set<CountingOrderEntity> everyone =
        Set.of(
            guardAt(context, rig, LEFT),
            guardAt(context, rig, MIDDLE),
            guardAt(context, rig, RIGHT));
    final ServerPlayerEntity player = bystander(context);
    context.getWorld().setTimeOfDay(DUSK);
    TestWaits.when(
        context,
        NEXT_SECOND,
        () -> changesTaken(rig) == 1,
        "The guards should change shift at dusk",
        () -> {
          final Set<CountingOrderEntity> first = onBreak(context, rig);
          context.assertEquals(1, first.size(), "guards leaving three posts at dusk");
          context.getWorld().setTimeOfDay(NEXT_DAWN);
          TestWaits.when(
              context,
              NEXT_SECOND,
              () -> changesTaken(rig) == 2,
              "The guards should change shift at dawn",
              () -> {
                final Set<CountingOrderEntity> others = new HashSet<>(everyone);
                others.removeAll(first);
                others.forEach(
                    guard ->
                        context.assertTrue(
                            guard.shiftBreak().map(on -> phase(guard, on)).orElseThrow()
                                != ShiftBreak.Phase.WALK_BACK,
                            "Each guard of the other half should leave at dawn"));
                first.forEach(
                    guard ->
                        context.assertEquals(
                            ShiftBreak.Phase.WALK_BACK,
                            guard.shiftBreak().map(on -> phase(guard, on)).orElseThrow(),
                            "what a guard still away does at the next change"));
                rig.finish(player);
              });
        });
  }

  private static ShiftBreak.Phase phase(final CountingOrderEntity guard, final ShiftBreak onBreak) {
    return onBreak.at(guard.getWorld().getTime());
  }

  @BeforeBatch(batchId = WALK)
  public void beforeWalk(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = WALK)
  public void afterWalk(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = WALK, tickLimit = LIMIT)
  public void aGuardWalksOffToTheBarracksAndBackToWhereHeLeft(final TestContext context) {
    final VaultTestRig rig = garrisoned(context).withBarracks(MIDDLE.east(2));
    guardAt(context, rig, LEFT);
    guardAt(context, rig, LEFT.north());
    VaultGarrison.enemies(context.getWorld(), rig.site())
        .forEach(guard -> guard.refreshPositionAndAngles(guard.post().east(2), 0.0f, 0.0f));
    final ServerPlayerEntity player = bystander(context);
    changeShift(context, rig);
    final CountingOrderEntity guard = onBreak(context, rig).iterator().next();
    final BlockPos leftFrom = guard.getBlockPos();
    final ShiftChangeGoal goal = ownGoal(guard, ShiftChangeGoal.class);
    context.assertTrue(goal.canStart(), "A guard on a shift change should walk off");
    goal.start();
    final BlockPos away = guard.getNavigation().getCurrentPath().getEnd().getBlockPos();
    context.assertTrue(
        away.getSquaredDistance(guard.post()) >= WELL_AWAY_SQUARED,
        "He should walk well away from his post, not to " + away);
    guard.refreshPositionAndAngles(away, 0.0f, 0.0f);
    TestWaits.when(
        context,
        UNTIL_WALKING_BACK,
        () -> phase(guard, guard.shiftBreak().orElseThrow()) == ShiftBreak.Phase.WALK_BACK,
        "He should head back after 20 seconds",
        () -> {
          context.assertTrue(goal.shouldContinue(), "He still has to walk back");
          goal.tick();
          context.assertTrue(
              guard.getNavigation().getTargetPos().isWithinDistance(leftFrom, 1.5),
              "He should walk back to where he left his round");
          guard.refreshPositionAndAngles(leftFrom, 0.0f, 0.0f);
          context.assertFalse(goal.shouldContinue(), "He is back");
          context.assertTrue(guard.shiftBreak().isEmpty(), "His shift change is over");
          rig.finish(player);
        });
  }

  @BeforeBatch(batchId = BUSY)
  public void beforeBusy(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = BUSY)
  public void afterBusy(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = BUSY, tickLimit = LIMIT)
  public void guardsWhoHeardANoiseSkipTheShiftChange(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final CountingOrderEntity left = guardAt(context, rig, LEFT);
    guardAt(context, rig, RIGHT);
    final ServerPlayerEntity player = bystander(context);
    HeardNoises.lureGuards(context.getWorld(), left.getBlockPos());
    changeShift(context, rig);
    context.assertEquals(1, changesTaken(rig), "shift changes the structure had");
    context.assertTrue(onBreak(context, rig).isEmpty(), "Guards with a noise to check stay on it");
    rig.finish(player);
  }

  @BeforeBatch(batchId = ALERTED)
  public void beforeAlerted(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = ALERTED)
  public void afterAlerted(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = ALERTED, tickLimit = LIMIT)
  public void guardsAlertedToAPlayerSkipTheShiftChange(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final List<TurnkeyEntity> guards =
        List.of(guardAt(context, rig, LEFT), guardAt(context, rig, RIGHT));
    final ServerPlayerEntity player = bystander(context);
    player.changeGameMode(GameMode.SURVIVAL);
    guards.forEach(guard -> HeistWatchers.alert(guard, player));
    guards.forEach(guard -> guard.setTarget(null));
    changeShift(context, rig);
    context.assertEquals(1, changesTaken(rig), "shift changes the structure had");
    context.assertTrue(onBreak(context, rig).isEmpty(), "Alerted guards stay on the player");
    rig.finish(player);
  }

  @BeforeBatch(batchId = ALARM)
  public void beforeAlarm(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = ALARM)
  public void afterAlarm(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = ALARM, tickLimit = LIMIT)
  public void noShiftChangesDuringAnAlarm(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    guardAt(context, rig, LEFT);
    guardAt(context, rig, RIGHT);
    final ServerPlayerEntity player = bystander(context);
    rig.heatTo(ALARM_HEAT);
    changeShift(context, rig);
    context.assertTrue(onBreak(context, rig).isEmpty(), "Every guard stays during an alarm");
    rig.heatTo(0);
    changeShift(context, rig);
    context.assertEquals(1, onBreak(context, rig).size(), "guards leaving once all is quiet");
    rig.finish(player);
  }

  @BeforeBatch(batchId = NOBODY_NEAR)
  public void beforeNobodyNear(final ServerWorld world) {
    standStillAtNoon(world);
  }

  @AfterBatch(batchId = NOBODY_NEAR)
  public void afterNobodyNear(final ServerWorld world) {
    moveOnAgain(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = NOBODY_NEAR, tickLimit = LIMIT)
  public void aStructureNobodyIsNearChangesNoShift(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    guardAt(context, rig, LEFT);
    guardAt(context, rig, RIGHT);
    changeShift(context, rig);
    context.assertEquals(0, changesTaken(rig), "shift changes with nobody near");
    final ServerPlayerEntity player = bystander(context);
    changeShift(context, rig);
    context.assertEquals(1, changesTaken(rig), "shift changes once somebody is near");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "shift-change-saved", tickLimit = LIMIT)
  public void aGuardOnAShiftChangeIsStillOnItAfterAReload(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final NbtCompound saved = onAShiftChange(guardAt(context, rig, LEFT));
    final TurnkeyEntity reloaded = VaultEnemies.TURNKEY.create(context.getWorld());
    reloaded.readNbt(saved);
    final NbtCompound savedAgain = reloaded.writeNbt(new NbtCompound());
    context.assertEquals(
        saved.get("vault_left_from"), savedAgain.get("vault_left_from"), "where he goes back to");
    context.assertEquals(
        1234L, savedAgain.getLong("vault_shift_break"), "when the shift change he is on began");
    context.assertTrue(reloaded.shiftBreak().isPresent(), "He should still be on it");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "shift-change-minecart", tickLimit = LIMIT)
  public void aGuardWhoBrushesAgainstAMinecartIsNotPickedUp(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final TurnkeyEntity guard = guardAt(context, rig, LEFT);
    final MinecartEntity minecart = context.spawnEntity(EntityType.MINECART, MIDDLE);
    context.assertFalse(guard.startRiding(minecart), "A guard on duty should stay on his feet");
    minecart.discard();
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "shift-change-rails", tickLimit = LIMIT)
  public void aGuardWalksStraightOverRails(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    final TurnkeyEntity guard = guardAt(context, rig, LEFT);
    for (int z = 0; z <= 8; z++) {
      context.setBlockState(new BlockPos(MIDDLE.getX(), 1, z), Blocks.RAIL);
    }
    final BlockPos over = context.getAbsolutePos(RIGHT);
    final Path path = guard.getNavigation().findPathTo(over.getX(), over.getY(), over.getZ(), 0);
    context.assertTrue(path.reachesTarget(), "Rails should not stand in a guard's way");
    context.assertTrue(
        path.getLength() <= RIGHT.getX() - LEFT.getX() + 1, "He should not go round them");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "shift-change-door", tickLimit = LIMIT)
  public void aDoorIsNotFoundOpenOnlyWhileAnotherGuardWalksThroughIt(final TestContext context) {
    final VaultTestRig rig = garrisoned(context);
    openDoorAt(context, RIGHT);
    final TurnkeyEntity watching = guardAt(context, rig, LEFT);
    final TurnkeyEntity other = guardAt(context, rig, RIGHT.west());
    context.assertTrue(
        new CheckOpenDoorGoal(watching).canStart(), "A guard standing by does not hide the door");
    other.readNbt(onAShiftChange(other));
    context.assertTrue(
        new CheckOpenDoorGoal(watching).canStart(),
        "Nor does one who stands by it on his shift change");
    other.getNavigation().startMovingTo(watching, 1.0);
    context.assertFalse(
        new CheckOpenDoorGoal(watching).canStart(), "A guard is walking through that door");
    other.discard();
    context.assertTrue(
        new CheckOpenDoorGoal(watching).canStart(), "Nobody is, so the door was left open");
    rig.finish();
  }
}
