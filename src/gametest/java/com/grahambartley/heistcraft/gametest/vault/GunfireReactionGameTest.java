package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.A_FEW_BLOCKS;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.LISTENER;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.fire;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.goalsOf;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardFacingAway;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.heardShot;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.mob;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ownGoal;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.prioritised;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.robber;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.hearing.ComeToLookGoal;
import com.grahambartley.heistcraft.hearing.FaceShotGoal;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.hearing.HopToShot;
import com.grahambartley.heistcraft.hearing.ShotReaction;
import com.grahambartley.heistcraft.hearing.ShotReactions;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.BellringerEntity;
import com.grahambartley.heistcraft.vault.enemy.ClerkEntity;
import com.grahambartley.heistcraft.vault.enemy.RingBellGoal;
import com.grahambartley.heistcraft.vault.enemy.RunToShotGoal;
import com.grahambartley.heistcraft.vault.enemy.TakeCoverGoal;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.WalkToNoiseGoal;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.shared.awareness.api.AwarenessSearchGoal;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.FleeTask;
import net.minecraft.entity.ai.brain.task.PanicTask;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.MathHelper;

public final class GunfireReactionGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int COVER_TICKS = 200;
  private static final int LONGEST_RUN_TICKS = 100;
  private static final int LONGEST_TURN_TICKS = 80;
  private static final int ALARM = 60;
  private static final int SLIME_CHECK_TICKS = 100;
  private static final int SLIME_LIMIT = 200;
  private static final float TOWARD_THE_SHOOTER = 90.0f;
  private static final float AWAY_FROM_THE_SHOOTER = -80.0f;
  private static final float SLIGHT_TURN = 10.0f;
  private static final int BELL_ABOVE_PULL = 3;
  private static final Set<SpawnGroup> UNCOUNTED = Set.of(SpawnGroup.MISC, SpawnGroup.MONSTER);
  private static final int HALF_TURN_TICKS = 2;
  private static final BlockPos NEARER_THAN_THE_SHOOTER = new BlockPos(5, 1, 2);
  private static final BlockPos PULL = new BlockPos(7, 1, 1);
  private static final BlockPos CRATE = new BlockPos(6, 1, 2);
  private static final BlockPos BESIDE_THE_CRATE = new BlockPos(6, 1, 1);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static void finish(final TestContext context, final ServerPlayerEntity player) {
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-turnkey", tickLimit = LIMIT)
  public void aTurnkeySetsOffForTheShot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    guard.setOnGround(true);
    final Goal run = ownGoal(guard, RunToShotGoal.class);
    context.assertFalse(run.canStart(), "A quiet ward gives him nowhere to go");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(run.canStart(), "He should go to the shot");
    run.start();
    context.assertEquals(
        guard.getNavigation().getTargetPos(), player.getBlockPos(), "where he goes");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-turnkey-alarm", tickLimit = LIMIT)
  public void atAlarmATurnkeyRunsToTheShotBeforeTheNearestPlayer(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity shooter = robber(context);
    final ServerPlayerEntity nearer =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, NEARER_THAN_THE_SHOOTER)
            .player();
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    guard.setOnGround(true);
    rig.heatTo(ALARM);
    final Goal hunt = ownGoal(guard, WalkToNoiseGoal.class);
    context.assertTrue(hunt.canStart(), "At alarm he hunts");
    hunt.start();
    context.assertEquals(
        guard.getNavigation().getTargetPos(), nearer.getBlockPos(), "whom he hunts");
    fire(shooter, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal run = ownGoal(guard, RunToShotGoal.class);
    context.assertTrue(run.canStart(), "He should go to the shot");
    context.assertTrue(
        prioritised(guard, hunt).canBeReplacedBy(prioritised(guard, run)),
        "The shot should come before the hunt");
    run.start();
    context.assertEquals(
        guard.getNavigation().getTargetPos(), shooter.getBlockPos(), "where he runs");
    rig.finish(shooter, nearer);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-turnkey-stuck", tickLimit = LIMIT)
  public void atAlarmATurnkeyGivesUpOnAShotHeCannotReach(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity shooter = robber(context);
    final ServerPlayerEntity nearer =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, NEARER_THAN_THE_SHOOTER)
            .player();
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    guard.setOnGround(true);
    rig.heatTo(ALARM);
    final Goal run = ownGoal(guard, RunToShotGoal.class);
    final Goal hunt = ownGoal(guard, WalkToNoiseGoal.class);
    for (int shot = 0; shot < 2; shot++) {
      fire(shooter, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
      context.assertTrue(run.canStart(), "He should go to the shot");
      run.start();
      walkEndsShort(guard, run);
      context.assertEquals(
          guard.getNavigation().getTargetPos(), shooter.getBlockPos(), "where he tries again");
      walkEndsShort(guard, run);
      context.assertFalse(run.shouldContinue(), "He should give up");
      context.assertTrue(hunt.canStart(), "He should go back to hunting");
      hunt.start();
      context.assertEquals(
          guard.getNavigation().getTargetPos(), nearer.getBlockPos(), "whom he hunts");
    }
    rig.finish(shooter, nearer);
  }

  private static void walkEndsShort(final MobEntity mob, final Goal walk) {
    mob.getNavigation().stop();
    walk.tick();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-turnkey-gives-up", tickLimit = LIMIT)
  public void aStirredTurnkeyDoesNotWalkBackToAShotHeGaveUpOn(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    guard.setOnGround(true);
    final Goal run = ownGoal(guard, RunToShotGoal.class);
    final Goal walk = ownGoal(guard, WalkToNoiseGoal.class);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(run.canStart(), "He should go to the shot");
    context.assertTrue(walk.canStart(), "A stirred guard has the vault's last noise to check");
    run.start();
    walkEndsShort(guard, run);
    walkEndsShort(guard, run);
    context.assertFalse(run.shouldContinue(), "He should give up");
    context.assertFalse(walk.canStart(), "He should not walk to it either");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-turnkey-search", tickLimit = LIMIT)
  public void aShotPullsATurnkeyOffASearchButAPlainNoiseDoesNot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    final PrioritizedGoal search = prioritised(guard, ownGoal(guard, AwarenessSearchGoal.class));
    context.assertTrue(
        search.canBeReplacedBy(prioritised(guard, ownGoal(guard, RunToShotGoal.class))),
        "A shot should pull him off his search");
    context.assertFalse(
        search.canBeReplacedBy(prioritised(guard, ownGoal(guard, WalkToNoiseGoal.class))),
        "A plain noise should wait until he has searched");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-bellringer", tickLimit = LIMIT)
  public void aBellringerRunsForHisPull(final TestContext context) {
    final BlockPos bell = PULL.up(BELL_ABOVE_PULL);
    context.setBlockState(bell, Blocks.BELL);
    context.setBlockState(PULL, VaultAlarmBlocks.bellPull());
    final VaultTestRig rig =
        rig(context).with(VaultFixture.BELL, bell).with(VaultFixture.BELL_PULL, PULL);
    final ServerPlayerEntity player = robber(context);
    final BellringerEntity ringer =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.BELLRINGER, LISTENER);
    ringer.setAiDisabled(true);
    final Goal ring = ownGoal(ringer, RingBellGoal.class);
    context.assertFalse(ring.canStart(), "A quiet ward gives him nothing to ring for");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(ring.canStart(), "He should run for his pull");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-bailiff", tickLimit = LIMIT)
  public void aBailiffTurnsToTheShotAndReadiesHimself(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final BailiffEntity bailiff =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.BAILIFF, LISTENER);
    bailiff.setAiDisabled(true);
    bailiff.setBodyYaw(AWAY_FROM_THE_SHOOTER);
    bailiff.setHeadYaw(AWAY_FROM_THE_SHOOTER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal face = ownGoal(bailiff, FaceShotGoal.class);
    context.assertTrue(face.canStart(), "He should answer the shot");
    face.start();
    context.assertTrue(bailiff.isAttacking(), "He should ready himself");
    context.assertTrue(bailiff.isWindingUp(), "He should raise his weapon");
    for (int tick = 0; tick < LONGEST_TURN_TICKS; tick++) {
      face.tick();
      bailiff.getLookControl().tick();
      bailiff.tick();
    }
    context.assertTrue(
        MathHelper.angleBetween(bailiff.bodyYaw, TOWARD_THE_SHOOTER) <= SLIGHT_TURN,
        "He should stand square to the shot, not at " + bailiff.bodyYaw);
    face.stop();
    context.assertFalse(bailiff.isAttacking(), "He should stand down");
    context.assertFalse(bailiff.isWindingUp(), "He should lower his weapon");
    rig.heatTo(ALARM);
    context.assertFalse(face.canStart(), "At alarm he goes after the robber instead");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-clerk", tickLimit = LIMIT)
  public void aClerkCrouchesBehindTheNearestBlockForTenSeconds(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    context.setBlockState(CRATE, Blocks.STONE);
    final ClerkEntity clerk =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.CLERK, BESIDE_THE_CRATE);
    clerk.setAiDisabled(true);
    clerk.setOnGround(true);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal cover = ownGoal(clerk, TakeCoverGoal.class);
    context.assertTrue(cover.canStart(), "He should take cover");
    cover.start();
    context.assertEquals(
        clerk.getNavigation().getTargetPos(),
        context.getAbsolutePos(CRATE.east()),
        "the far side of the crate");
    context.assertFalse(clerk.isHiding(), "He runs before he crouches");
    for (int tick = 0; tick < LONGEST_RUN_TICKS; tick++) {
      cover.tick();
    }
    context.assertTrue(clerk.isHiding(), "He should crouch");
    for (int tick = 0; tick < COVER_TICKS - 1; tick++) {
      cover.tick();
    }
    context.assertTrue(cover.shouldContinue(), "He should stay down for ten seconds");
    cover.tick();
    context.assertFalse(cover.shouldContinue(), "Then he should get up");
    cover.stop();
    context.assertFalse(clerk.isHiding(), "He should be standing");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-villager", tickLimit = LIMIT)
  public void aVillagerRunsForCoverOnlyWithinRange(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final VillagerEntity villager = mob(context, EntityType.VILLAGER, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, A_FEW_BLOCKS);
    context.assertFalse(isHiding(villager), "A shot out of earshot should not scare him");
    context.waitAndRun(
        1,
        () -> {
          fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
          context.assertTrue(isHiding(villager), "A shot he hears should send him for cover");
          finish(context, player);
        });
  }

  private static boolean isHiding(final VillagerEntity villager) {
    return villager.getBrain().hasMemoryModule(MemoryModuleType.HEARD_BELL_TIME)
        && villager.getBrain().hasMemoryModule(MemoryModuleType.HIDING_PLACE);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-villager-bed", tickLimit = LIMIT)
  public void aVillagerWithABedRunsForItAndOneWithoutRunsAway(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final VillagerEntity homeless = mob(context, EntityType.VILLAGER, LISTENER);
    final VillagerEntity housed = mob(context, EntityType.VILLAGER, LISTENER.south());
    homeless.setOnGround(true);
    homeless.getRandom().setSeed(0L);
    housed.setOnGround(true);
    housed
        .getBrain()
        .remember(
            MemoryModuleType.HOME,
            GlobalPos.create(
                context.getWorld().getRegistryKey(), context.getAbsolutePos(LISTENER.north())));
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertEquals(
        hidingPlaceOf(housed), housed.getBlockPos(), "a hiding place that leaves the bed to win");
    context.assertFalse(
        housed.getBrain().hasMemoryModule(MemoryModuleType.WALK_TARGET),
        "The game's own search for a bed should lead him");
    context.assertTrue(
        hidingPlaceOf(homeless).getSquaredDistance(player.getBlockPos())
            > homeless.getBlockPos().getSquaredDistance(player.getBlockPos()),
        "With no bed he should run further from the shot");
    context.assertTrue(
        homeless.getBrain().hasMemoryModule(MemoryModuleType.WALK_TARGET), "He should set off");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-villager-panic", tickLimit = LIMIT)
  public void aVillagerWhoIsHurtFleesInsteadOfHiding(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final VillagerEntity villager = mob(context, EntityType.VILLAGER, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(isHiding(villager), "A shot he hears should send him for cover");
    panicFromAWound(context, villager);
    assertFlees(context, villager, "A wound should make him flee, not hide");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    assertFlees(context, villager, "Another shot should not stop him fleeing");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-villager-bell", tickLimit = LIMIT)
  public void aWoundLeavesTheMemoryOfARealBellAlone(final TestContext context) {
    final VillagerEntity villager = mob(context, EntityType.VILLAGER, LISTENER);
    villager.getBrain().remember(MemoryModuleType.HEARD_BELL_TIME, context.getWorld().getTime());
    panicFromAWound(context, villager);
    context.assertTrue(
        villager.getBrain().hasMemoryModule(MemoryModuleType.HEARD_BELL_TIME),
        "Only a gunshot's bell should be forgotten");
    context.complete();
  }

  private static void panicFromAWound(final TestContext context, final VillagerEntity villager) {
    villager
        .getBrain()
        .remember(MemoryModuleType.HURT_BY, context.getWorld().getDamageSources().generic());
    new PanicTask().tryStarting(context.getWorld(), villager, context.getWorld().getTime());
  }

  private static void assertFlees(
      final TestContext context, final VillagerEntity villager, final String why) {
    context.assertTrue(villager.getBrain().hasActivity(Activity.PANIC), why);
    context.assertFalse(villager.getBrain().hasMemoryModule(MemoryModuleType.HEARD_BELL_TIME), why);
  }

  private static BlockPos hidingPlaceOf(final VillagerEntity villager) {
    return villager
        .getBrain()
        .getOptionalRegisteredMemory(MemoryModuleType.HIDING_PLACE)
        .orElseThrow()
        .pos();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-animal", tickLimit = LIMIT)
  public void aCowBoltsAsWhenHurt(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final CowEntity cow = mob(context, EntityType.COW, LISTENER);
    final Fright fright = new Fright(cow);
    context.assertFalse(fright.isInDanger(), "A calm cow has nothing to run from");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(fright.isInDanger(), "A cow that hears a shot should bolt");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-brains", tickLimit = LIMIT)
  public void animalsThatThinkWithABrainPanic(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final List<MobEntity> animals =
        List.of(
            mob(context, EntityType.GOAT, LISTENER),
            mob(context, EntityType.FROG, LISTENER.south()));
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    animals.forEach(
        animal ->
            context.assertTrue(
                animal.getBrain().hasMemoryModule(MemoryModuleType.IS_PANICKING),
                animal.getType() + " should panic"));
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-pets", tickLimit = LIMIT)
  public void aPetToldToSitStaysPut(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final CatEntity sitting = mob(context, EntityType.CAT, LISTENER);
    final CatEntity standing = mob(context, EntityType.CAT, LISTENER.south());
    sitting.setSitting(true);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertFalse(ShotReactions.isBolting(sitting), "A sitting cat should stay put");
    context.assertTrue(ShotReactions.isBolting(standing), "A standing cat should bolt");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-every-animal", tickLimit = LIMIT)
  public void everyWildCreatureThatShouldBoltHasAWayTo(final TestContext context) {
    final Set<EntityType<?>> movedByHand =
        Set.of(EntityType.BAT, EntityType.SQUID, EntityType.GLOW_SQUID);
    final List<String> stuck =
        Registries.ENTITY_TYPE.stream()
            .filter(type -> !UNCOUNTED.contains(type.getSpawnGroup()))
            .filter(type -> !movedByHand.contains(type))
            .map(type -> anyMob(context, type))
            .filter(mob -> ShotReaction.of(mob.getClass()) == ShotReaction.BOLT)
            .filter(mob -> !panicsByGoal(mob) && !panicsByBrain(context, mob))
            .map(mob -> EntityType.getId(mob.getType()).toString())
            .toList();
    context.killAllEntities();
    context.assertEquals(stuck, List.of(), "creatures with no way to bolt");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-bat-and-squid", tickLimit = LIMIT)
  public void aHangingBatTakesOffAndASquidSwimsAway(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final BatEntity bat = mob(context, EntityType.BAT, LISTENER);
    final SquidEntity squid = mob(context, EntityType.SQUID, LISTENER);
    bat.setRoosting(true);
    context.assertFalse(squid.hasSwimmingVector(), "The squid starts still");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertFalse(bat.isRoosting(), "The bat should take off");
    context.assertTrue(squid.hasSwimmingVector(), "The squid should swim off");
    finish(context, player);
  }

  @SuppressWarnings("unchecked")
  private static MobEntity anyMob(final TestContext context, final EntityType<?> type) {
    return mob(context, (EntityType<? extends MobEntity>) type, LISTENER);
  }

  private static boolean panicsByGoal(final MobEntity mob) {
    return goalsOf(mob).anyMatch(EscapeDangerGoal.class::isInstance);
  }

  @SuppressWarnings("unchecked")
  private static <E extends MobEntity> boolean panicsByBrain(
      final TestContext context, final E mob) {
    final Brain<E> brain = (Brain<E>) mob.getBrain();
    if (!brain.isMemoryInState(MemoryModuleType.IS_PANICKING, MemoryModuleState.REGISTERED)) {
      return false;
    }
    brain.remember(MemoryModuleType.IS_PANICKING, true, ShotReactions.BOLT_TICKS);
    brain.tick(context.getWorld(), mob);
    return brain.getRunningTasks().stream().anyMatch(FleeTask.class::isInstance);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-golem", tickLimit = LIMIT)
  public void anIronGolemTurnsToTheShot(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final MobEntity golem = mob(context, EntityType.IRON_GOLEM, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal face = ownGoal(golem, FaceShotGoal.class);
    context.assertTrue(face.canStart(), "The golem should answer the shot");
    face.start();
    face.tick();
    context.assertTrue(
        golem.getLookControl().getLookX() < golem.getX(), "It should look toward the shot");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-hostile", tickLimit = LIMIT)
  public void aZombieWithNoTargetComesToLook(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final ZombieEntity idle = mob(context, EntityType.ZOMBIE, LISTENER);
    final ZombieEntity hunting = mob(context, EntityType.ZOMBIE, LISTENER.south());
    hunting.setTarget(player);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    hunting.setTarget(null);
    context.assertTrue(
        ownGoal(idle, ComeToLookGoal.class).canStart(), "An idle zombie should come to look");
    context.assertFalse(
        ownGoal(hunting, ComeToLookGoal.class).canStart(),
        "A zombie on the hunt should ignore the shot");
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-zombie-walk", tickLimit = LIMIT)
  public void aZombieWalksToTheShotUntilItArrivesOrIsStuck(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final ZombieEntity zombie = mob(context, EntityType.ZOMBIE, LISTENER);
    zombie.setOnGround(true);
    final Goal look = ownGoal(zombie, ComeToLookGoal.class);
    setOffForAShot(context, player, look);
    context.assertEquals(
        zombie.getNavigation().getTargetPos(), player.getBlockPos(), "where it goes");
    walkEndsShort(zombie, look);
    context.assertFalse(look.shouldContinue(), "It should give up when it gets no nearer");
    setOffForAShot(context, player, look);
    assertLosesInterestOnArriving(context, player, zombie, look);
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-zombie-air", tickLimit = LIMIT)
  public void aZombieInMidAirWaitsToLandBeforeItSetsOff(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final ZombieEntity zombie = mob(context, EntityType.ZOMBIE, LISTENER);
    zombie.setOnGround(false);
    final Goal look = ownGoal(zombie, ComeToLookGoal.class);
    setOffForAShot(context, player, look);
    context.assertTrue(look.shouldContinue(), "It should not forget the shot as it falls");
    zombie.setOnGround(true);
    look.tick();
    context.assertEquals(
        zombie.getNavigation().getTargetPos(), player.getBlockPos(), "where it goes");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-piglin-walk", tickLimit = LIMIT)
  public void aPiglinKeepsWalkingToTheShotUntilItArrivesOrIsStuck(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final PiglinEntity piglin = mob(context, EntityType.PIGLIN, LISTENER);
    piglin.setOnGround(true);
    final Goal look = ownGoal(piglin, ComeToLookGoal.class);
    setOffForAShot(context, player, look);
    context.assertTrue(isBoundFor(piglin, player.getBlockPos()), "It should set off");
    piglin.setPosition(piglin.getPos().add(-2.0, 0.0, 0.0));
    brainDropsItsWalk(piglin, look);
    context.assertTrue(isBoundFor(piglin, player.getBlockPos()), "It should walk on");
    brainDropsItsWalk(piglin, look);
    context.assertFalse(look.shouldContinue(), "It should give up when it gets no nearer");
    setOffForAShot(context, player, look);
    assertLosesInterestOnArriving(context, player, piglin, look);
    finish(context, player);
  }

  private static void setOffForAShot(
      final TestContext context, final ServerPlayerEntity player, final Goal look) {
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(look.canStart(), "It should come to look");
    look.start();
    look.tick();
  }

  private static void brainDropsItsWalk(final MobEntity mob, final Goal look) {
    mob.getBrain().forget(MemoryModuleType.WALK_TARGET);
    look.tick();
  }

  private static boolean isBoundFor(final MobEntity mob, final BlockPos pos) {
    return mob.getBrain()
        .getOptionalRegisteredMemory(MemoryModuleType.WALK_TARGET)
        .filter(target -> target.getLookTarget().getBlockPos().equals(pos))
        .isPresent();
  }

  private static void assertLosesInterestOnArriving(
      final TestContext context,
      final ServerPlayerEntity player,
      final MobEntity mob,
      final Goal look) {
    mob.setPosition(player.getPos().add(2.0, 0.0, 0.0));
    look.tick();
    context.assertFalse(look.shouldContinue(), "It should lose interest once it is there");
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-every-monster", tickLimit = LIMIT)
  public void everyMonsterThatShouldComeHasAWayTo(final TestContext context) {
    final List<String> stuck =
        Registries.ENTITY_TYPE.stream()
            .filter(type -> type.getSpawnGroup() == SpawnGroup.MONSTER)
            .map(type -> anyMob(context, type))
            .filter(mob -> ShotReaction.of(mob.getClass()) == ShotReaction.COME_TO_LOOK)
            .filter(mob -> !(mob instanceof SlimeEntity))
            .filter(mob -> goalsOf(mob).noneMatch(ComeToLookGoal.class::isInstance))
            .map(mob -> EntityType.getId(mob.getType()).toString())
            .toList();
    context.killAllEntities();
    context.assertEquals(stuck, List.of(), "monsters with no way to come and look");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-and-noise", tickLimit = LIMIT)
  public void aNoisemakerAtTheSameMomentDoesNotDrownOutTheShot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    HeardNoises.lureGuards(context.getWorld(), guard.getBlockPos());
    context.assertTrue(heardShot(guard), "He should still answer the shot");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-slimes", tickLimit = LIMIT)
  public void slimesTurnToHopTowardTheShot(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final List<SlimeEntity> slimes =
        List.of(
            mob(context, EntityType.SLIME, LISTENER),
            mob(context, EntityType.MAGMA_CUBE, LISTENER));
    slimes.forEach(slime -> slime.setYaw(AWAY_FROM_THE_SHOOTER));
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    for (final SlimeEntity slime : slimes) {
      final Goal look =
          goalsOf(slime)
              .filter(goal -> goal.getClass().getName().endsWith("RandomLookGoal"))
              .findFirst()
              .orElseThrow();
      for (int tick = 0; tick < HALF_TURN_TICKS; tick++) {
        look.tick();
        slime.getMoveControl().tick();
      }
      context.assertTrue(
          MathHelper.angleBetween(slime.getYaw(), TOWARD_THE_SHOOTER) <= SLIGHT_TURN,
          "It should head for the shot, not " + slime.getYaw());
    }
    finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-slime-stuck", tickLimit = SLIME_LIMIT)
  public void aSlimeThatGetsNoNearerGivesUp(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final SlimeEntity slime = mob(context, EntityType.SLIME, LISTENER);
    slime.setNoGravity(true);
    final HopToShot hop = new HopToShot();
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(hop.yaw(slime).isPresent(), "It should head for the shot");
    context.waitAndRun(
        SLIME_CHECK_TICKS - 1,
        () -> context.assertTrue(hop.yaw(slime).isPresent(), "It has five seconds to get nearer"));
    context.waitAndRun(
        SLIME_CHECK_TICKS,
        () -> {
          context.assertTrue(hop.yaw(slime).isEmpty(), "Then it should give up");
          finish(context, player);
        });
  }

  private static final class Fright extends EscapeDangerGoal {

    private Fright(final PathAwareEntity mob) {
      super(mob, 1.0);
    }

    @Override
    protected boolean isInDanger() {
      return super.isInDanger();
    }
  }
}
