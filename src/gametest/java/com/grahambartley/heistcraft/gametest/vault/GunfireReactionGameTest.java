package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.A_FEW_BLOCKS;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.LISTENER;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.fire;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardFacingAway;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.mob;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.robber;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.hearing.ComeToLookGoal;
import com.grahambartley.heistcraft.hearing.FaceShotGoal;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.ClerkEntity;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.TakeCoverGoal;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.WalkToNoiseGoal;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class GunfireReactionGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int COVER_TICKS = 200;
  private static final int LONGEST_RUN_TICKS = 100;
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
    final Goal walk = new WalkToNoiseGoal((CountingOrderEntity) guard);
    context.assertFalse(walk.canStart(), "A quiet ward gives him nowhere to go");
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    context.assertTrue(walk.canStart(), "He should go to the shot");
    walk.start();
    context.assertEquals(
        guard.getNavigation().getTargetPos(), player.getBlockPos(), "where he goes");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-bailiff", tickLimit = LIMIT)
  public void aBailiffTurnsToTheShotAndReadiesHimself(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context);
    final BailiffEntity bailiff =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.BAILIFF, LISTENER);
    bailiff.setAiDisabled(true);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal face = new FaceShotGoal(bailiff, () -> true, bailiff::setAttacking);
    context.assertTrue(face.canStart(), "He should answer the shot");
    face.start();
    face.tick();
    context.assertTrue(bailiff.isAttacking(), "He should ready himself");
    context.assertTrue(
        bailiff.getLookControl().getLookX() < bailiff.getX(), "He should look toward the shot");
    face.stop();
    context.assertFalse(bailiff.isAttacking(), "He should stand down");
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
    final Goal cover = new TakeCoverGoal(clerk);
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

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-golem", tickLimit = LIMIT)
  public void anIronGolemTurnsToTheShot(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final MobEntity golem = mob(context, EntityType.IRON_GOLEM, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    final Goal face = new FaceShotGoal(golem, () -> true, ready -> {});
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
    context.assertTrue(new ComeToLookGoal(idle).canStart(), "An idle zombie should come to look");
    context.assertFalse(
        new ComeToLookGoal(hunting).canStart(), "A zombie on the hunt should ignore the shot");
    finish(context, player);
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
