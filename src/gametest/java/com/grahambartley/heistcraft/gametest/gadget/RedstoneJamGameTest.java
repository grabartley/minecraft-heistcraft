package com.grahambartley.heistcraft.gametest.gadget;

import com.grahambartley.heistcraft.gadget.LandingPropEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.alarm.VaultLampBlock;
import com.grahambartley.heistcraft.vault.alarm.VaultShutterBlock;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.block.RedstoneLampBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class RedstoneJamGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int SHORT_JAM = 30;
  private static final int LAMP_SETTLES = 6;
  private static final int BEFORE_THE_JAM_ENDS = 20;
  private static final int AFTER_THE_JAM_ENDS = 5;
  private static final BlockPos BACKSTOP = new BlockPos(4, 2, 5);
  private static final BlockPos LAMP = new BlockPos(1, 3, 3);
  private static final BlockPos POWER = LAMP.north();
  private static final BlockPos SHUTTER = new BlockPos(1, 2, 3);
  private static final BlockPos GUARD = new BlockPos(4, 1, 2);

  private static void litLamp(final TestContext context) {
    context.setBlockState(LAMP, Blocks.REDSTONE_LAMP);
    context.setBlockState(POWER, Blocks.REDSTONE_BLOCK);
  }

  private static boolean lit(final TestContext context) {
    return context.getBlockState(LAMP).get(RedstoneLampBlock.LIT);
  }

  @GameTest(templateName = TEMPLATE, batchId = "jam-dart", tickLimit = 700)
  public void aJammerDartCutsRedstoneForThirtySeconds(final TestContext context) {
    litLamp(context);
    context.setBlockState(BACKSTOP, Blocks.STONE);
    context.assertTrue(lit(context), "The lamp starts lit");
    final ServerPlayerEntity shooter = FirearmTestSupport.shooter(context);
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.REDSTONE_JAMMER),
        () -> context.getAbsolute(Vec3d.ofCenter(BACKSTOP)),
        () ->
            TestWaits.when(
                context,
                20,
                () -> !lit(context),
                "The dart should put the lamp out",
                () -> {
                  context.waitAndRun(
                      LandingPropEntity.WORKS_FOR_TICKS - BEFORE_THE_JAM_ENDS,
                      () -> {
                        context.assertTrue(!lit(context), "The jam should last its full time");
                        TestWaits.when(
                            context,
                            BEFORE_THE_JAM_ENDS + AFTER_THE_JAM_ENDS,
                            () -> lit(context),
                            "The lamp should come back on",
                            () -> ConnectedTestPlayer.finish(context, shooter));
                      });
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = "jam-vault", tickLimit = 100)
  public void aJamDarkensVaultLampsAndHoldsShuttersUp(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    context.setBlockState(LAMP, VaultAlarmBlocks.lamp());
    context.setBlockState(SHUTTER, VaultAlarmBlocks.shutter());
    rig.with(VaultFixture.LAMP, LAMP).with(VaultFixture.SHUTTER, SHUTTER);
    RedstoneJams.start(
        context.getWorld(), context.getAbsolutePos(LAMP), SHORT_JAM, Optional.empty());
    context.assertTrue(
        context.getBlockState(LAMP).get(VaultLampBlock.DARK), "A jammed vault lamp goes dark");
    rig.heatTo(70);
    context.waitAndRun(
        SHORT_JAM - 5,
        () ->
            context.assertFalse(
                context.getBlockState(SHUTTER).get(VaultShutterBlock.LOWERED),
                "A jammed shutter stays up through the alarm"));
    context.waitAndRun(
        SHORT_JAM + 15,
        () -> {
          context.assertFalse(
              context.getBlockState(LAMP).get(VaultLampBlock.DARK), "The lamp comes back");
          context.assertTrue(
              context.getBlockState(SHUTTER).get(VaultShutterBlock.LOWERED),
              "The shutter falls once the jam ends");
          rig.finish();
        });
  }

  private static void jamALampBesideAGuard(
      final TestContext context, final float turnedBy, final HeatBand expected) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    litLamp(context);
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, GUARD);
    guard.stationAt(rig.site(), context.getAbsolutePos(GUARD));
    guard.setAiDisabled(true);
    guard.lookAt(EntityAnchor.EYES, context.getAbsolute(Vec3d.ofCenter(LAMP)));
    guard.setYaw(guard.getYaw() + turnedBy);
    guard.setBodyYaw(guard.getYaw());
    guard.setHeadYaw(guard.getYaw());
    RedstoneJams.start(
        context.getWorld(), context.getAbsolutePos(LAMP), SHORT_JAM, Optional.empty());
    context.waitAndRun(
        LAMP_SETTLES,
        () -> {
          context.assertFalse(lit(context), "The jam should put the lamp out");
          context.assertEquals(rig.site().run().band(), expected, "the heat after the lamp");
        });
    context.waitAndRun(SHORT_JAM + 5, rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = "jam-seen", tickLimit = 80)
  public void aGuardWatchingALampGoDarkStirsTheVault(final TestContext context) {
    jamALampBesideAGuard(context, 0.0f, HeatBand.STIRRING);
  }

  @GameTest(templateName = TEMPLATE, batchId = "jam-unseen", tickLimit = 80)
  public void aLampGoingDarkBehindAGuardGoesUnnoticed(final TestContext context) {
    jamALampBesideAGuard(context, 180.0f, HeatBand.QUIET);
  }

  @GameTest(templateName = TEMPLATE, batchId = "jam-circuit", tickLimit = 80)
  public void aJamStopsRailsAndSignalsAndThenGivesThemBack(final TestContext context) {
    final BlockPos rail = new BlockPos(6, 1, 3);
    final BlockPos source = new BlockPos(1, 1, 3);
    final BlockPos repeater = source.east(2);
    final BlockPos far = repeater.east(2);
    BlockPos.stream(source.down(), rail.east().down())
        .forEach(floor -> context.setBlockState(floor, Blocks.STONE));
    context.setBlockState(rail, Blocks.POWERED_RAIL);
    context.setBlockState(rail.east(), Blocks.REDSTONE_BLOCK);
    context.setBlockState(source.east(), Blocks.REDSTONE_WIRE);
    context.setBlockState(
        repeater, Blocks.REPEATER.getDefaultState().with(RepeaterBlock.FACING, Direction.WEST));
    context.setBlockState(repeater.east(), Blocks.STONE);
    context.setBlockState(far, Blocks.REDSTONE_LAMP);
    context.setBlockState(source, Blocks.REDSTONE_BLOCK);
    final Predicate<Boolean> powered =
        on ->
            context.getBlockState(rail).get(PoweredRailBlock.POWERED) == on
                && context.getBlockState(far).get(RedstoneLampBlock.LIT) == on;
    context.waitAndRun(
        LAMP_SETTLES,
        () -> {
          context.assertTrue(powered.test(true), "The rail and the lamp start powered");
          RedstoneJams.start(
              context.getWorld(), context.getAbsolutePos(repeater), SHORT_JAM, Optional.empty());
        });
    context.waitAndRun(
        SHORT_JAM,
        () -> context.assertTrue(powered.test(false), "The jam should cut the rail and the lamp"));
    context.waitAndRun(
        LAMP_SETTLES + SHORT_JAM + 10,
        () -> {
          context.assertTrue(powered.test(true), "The circuit should come back as it was");
          context.complete();
        });
  }
}
