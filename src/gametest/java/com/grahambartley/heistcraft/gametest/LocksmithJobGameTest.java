package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerProfession;

public final class LocksmithJobGameTest implements FabricGameTest {

  private static final String JOB_BATCH = "locksmith-job";
  private static final String NO_JOB_BATCH = "locksmith-no-job";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final BlockPos BENCH = new BlockPos(2, 1, 1);
  private static final BlockPos STANDING = new BlockPos(2, 1, 2);
  private static final int TICK_LIMIT = 600;
  private static final int SETTLED_TICK = 300;

  private static VillagerProfession jobOf(final VillagerEntity villager) {
    return villager.getVillagerData().getProfession();
  }

  private static TestSettings.Restore locksmithsOff;

  private static VillagerEntity unemployedBesideABench(final TestContext context) {
    context.setBlockState(BENCH, Locksmiths.bench());
    return context.spawnEntity(EntityType.VILLAGER, STANDING);
  }

  @BeforeBatch(batchId = NO_JOB_BATCH)
  public void turnLocksmithsOff(ServerWorld world) {
    locksmithsOff = TestSettings.of(LocksmithConfig.LOCKSMITH_ENABLED, false).apply(world);
  }

  @AfterBatch(batchId = NO_JOB_BATCH)
  public void turnLocksmithsOn(ServerWorld world) {
    locksmithsOff.close();
  }

  @GameTest(templateName = TEMPLATE, batchId = JOB_BATCH, tickLimit = TICK_LIMIT)
  public void aVillagerTakesTheJobAndLosesItWithTheBench(TestContext context) {
    final VillagerEntity villager = unemployedBesideABench(context);
    final boolean[] employed = {false};

    context.runAtEveryTick(
        () -> {
          if (!employed[0] && jobOf(villager) == Locksmiths.profession()) {
            employed[0] = true;
            context.setBlockState(BENCH, Blocks.AIR);
          }
          if (employed[0] && jobOf(villager) == VillagerProfession.NONE) {
            context.complete();
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = NO_JOB_BATCH, tickLimit = TICK_LIMIT)
  public void withLocksmithsOffTheBenchGivesNoJob(TestContext context) {
    final VillagerEntity villager = unemployedBesideABench(context);

    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              jobOf(villager) == VillagerProfession.NONE,
              "The bench should give no job with locksmiths off");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = NO_JOB_BATCH, tickLimit = TICK_LIMIT)
  public void withLocksmithsOffAnExistingLocksmithKeepsItsJob(TestContext context) {
    context.setBlockState(BENCH, Locksmiths.bench());
    final VillagerEntity villager = LocksmithTestSupport.locksmith(context, STANDING, 1);
    villager.setAiDisabled(false);
    villager.setExperience(1);

    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              jobOf(villager) == Locksmiths.profession(),
              "An existing locksmith should keep the job");
          context.complete();
        });
  }
}
