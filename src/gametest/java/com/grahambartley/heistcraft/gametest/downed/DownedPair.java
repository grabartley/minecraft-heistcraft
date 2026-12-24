package com.grahambartley.heistcraft.gametest.downed;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

record DownedPair(
    TestContext context, VaultTestRig rig, ServerPlayerEntity hurt, ServerPlayerEntity mate) {

  static final int CAN_BE_HURT = 65;
  static final float LETHAL = 1000.0f;
  private static final BlockPos BESIDE = VaultTestRig.INSIDE.west();

  static DownedPair inside(final TestContext context) {
    return with(context, BESIDE);
  }

  static DownedPair with(final TestContext context, final BlockPos matePos) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity hurt = standing(context, "downed-hurt", VaultTestRig.INSIDE);
    final ServerPlayerEntity mate = standing(context, "downed-mate", matePos);
    CrewTestSupport.crewOf(hurt, mate);
    return new DownedPair(context, rig, hurt, mate);
  }

  static ServerPlayerEntity standing(
      final TestContext context, final String name, final BlockPos at) {
    return ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
  }

  void kill() {
    hurt.damage(hurt.getDamageSources().generic(), LETHAL);
  }

  void at(final int tick, final Runnable step) {
    context.runAtTick(tick, step);
  }

  void assertDown() {
    context.assertTrue(Downed.isDown(hurt) && hurt.isAlive(), "The player should be downed");
  }

  void assertDead(final String message) {
    context.assertTrue(!Downed.isDown(hurt) && hurt.isDead(), message);
  }

  HeistDeeds deeds() {
    return rig.site().run().deedsOf(hurt.getUuid());
  }

  void finish() {
    CrewTestSupport.disband(context.getWorld().getServer(), hurt, mate);
    rig.finish(hurt, mate);
  }
}
