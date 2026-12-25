package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardAbove;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.heardShot;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.robber;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class RainCoverGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String IN_RAIN = "rain-cover";
  private static final String IN_THE_CLEAR = "rain-cover-clear";
  private static final int LIMIT = 100;
  private static final int LIGHT_SETTLES = 40;
  private static final int WEATHER_LASTS = 6_000;
  private static final double FORTY_BLOCKS = 40.0;
  private static final double FOURTEEN_BLOCKS = 14.0;

  @BeforeBatch(batchId = IN_RAIN)
  public void letItRain(final ServerWorld world) {
    world.setWeather(0, WEATHER_LASTS, true, false);
    world.setRainGradient(1.0f);
  }

  @AfterBatch(batchId = IN_RAIN)
  public void letItClear(final ServerWorld world) {
    world.setWeather(WEATHER_LASTS, 0, false, false);
    world.setRainGradient(0.0f);
  }

  private static void shoot(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final MobEntity listener,
      final boolean heard,
      final String message) {
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL),
        shooter::getPos,
        () -> {
          context.assertEquals(heard, heardShot(listener), message);
          listener.discard();
          ConnectedTestPlayer.finish(context, shooter);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = IN_THE_CLEAR, tickLimit = LIMIT)
  public void aPistolIsHeard40BlocksAwayInClearWeather(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    shoot(context, shooter, guardAbove(context, shooter, FORTY_BLOCKS), true, "heard in the clear");
  }

  @GameTest(templateName = TEMPLATE, batchId = IN_RAIN, tickLimit = LIMIT)
  public void rainHidesAPistolFrom40BlocksAway(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    shoot(context, shooter, guardAbove(context, shooter, FORTY_BLOCKS), false, "heard in the rain");
  }

  @GameTest(templateName = TEMPLATE, batchId = IN_RAIN, tickLimit = LIMIT)
  public void aRoofOverTheShooterKeepsTheRainFromHidingTheShot(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    final MobEntity guard = guardAbove(context, shooter, FORTY_BLOCKS);
    context.setBlockState(GunfireScene.SHOOTER.up(4), Blocks.STONE);
    TestWaits.when(
        context,
        LIGHT_SETTLES,
        () -> !context.getWorld().isSkyVisible(BlockPos.ofFloored(shooter.getEyePos())),
        "The roof should hide the sky from the shooter",
        () -> shoot(context, shooter, guard, true, "heard under a roof"));
  }

  @GameTest(templateName = TEMPLATE, batchId = IN_RAIN, tickLimit = LIMIT)
  public void rainHidesANoisemakerFrom14BlocksAway(final TestContext context) {
    final ServerPlayerEntity thrower = robber(context);
    final MobEntity guard = guardAbove(context, thrower, FOURTEEN_BLOCKS);
    final BlockPos landed = thrower.getBlockPos();
    HeardNoises.lureGuards(context.getWorld(), landed);
    context.assertTrue(HeardNoises.of(guard).isEmpty(), "Rain should hide it from 14 blocks away");
    guard.setPosition(guard.getPos().subtract(0.0, 3.0, 0.0));
    HeardNoises.lureGuards(context.getWorld(), landed);
    context.assertTrue(HeardNoises.of(guard).isPresent(), "11 blocks is close enough in rain");
    guard.discard();
    ConnectedTestPlayer.finish(context, thrower);
  }
}
