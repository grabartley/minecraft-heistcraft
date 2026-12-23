package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.Doorstep;
import com.grahambartley.heistcraft.vault.world.VaultThreshold;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class DoorstepGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "doorsteps";
  private static final int FAR = 8000;
  private static final int GAP = 40;
  private static final int HIGH = 120;
  private static final int REACH = 5;

  private static VaultStructureRig waystation(final TestContext context, final int row) {
    return VaultStructureRig.build(
        context.getWorld(),
        "waystation_plains",
        "vault/waystation/plains/cabin",
        new ChunkPos(FAR, FAR + row * GAP),
        HIGH,
        0L);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aPlayerWhoseHoldRanOutComesBackAtTheMainDoorOfARealVault(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultStructureRig rig = waystation(context, 0);
    try {
      final VaultSite site = rig.adoptAll();
      final VaultThreshold door = Doorstep.threshold(world, site).orElseThrow();
      VaultStructureRig.layGroundOutside(world, door);
      final GameProfile profile = new GameProfile(UUID.randomUUID(), "doorstep");
      final ServerPlayerEntity leaver =
          ConnectedTestPlayer.join(context, profile).inSurvival().player();
      final Vec3d deep = Vec3d.ofBottomCenter(site.wards().getFirst().getCenter());
      leaver.refreshPositionAndAngles(deep.x, deep.y, deep.z, 0.0f, 0.0f);
      ConnectedTestPlayer.leaveWithoutFinishing(context, leaver);
      VaultSites.of(world)
          .updateRun(site.key(), run -> run.withHeldUntil(profile.getId(), world.getTime() - 1L));

      final ServerPlayerEntity back = ConnectedTestPlayer.join(context, profile).player();
      final BlockPos feet = back.getBlockPos();
      ConnectedTestPlayer.leaveWithoutFinishing(context, back);

      context.assertTrue(
          feet.isWithinDistance(door.floor(), REACH),
          "They should be by the main door at " + door.floor() + ", got " + feet);
      context.assertTrue(world.isSkyVisible(feet), "They should be out in the open at " + feet);
    } finally {
      rig.remove();
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aBuriedMainDoorPutsThemOnTopOfWhatBuriesIt(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultStructureRig rig = waystation(context, 1);
    try {
      final VaultSite site = rig.adoptAll();
      final VaultThreshold door = Doorstep.threshold(world, site).orElseThrow();
      final BlockPos step = door.floor().up().offset(door.out());
      final Direction side = door.out().rotateYClockwise();
      for (final BlockPos buried :
          List.of(step, step.offset(door.out()), step.offset(side), step.offset(side, -1))) {
        world.setBlockState(buried, Blocks.STONE.getDefaultState());
        world.setBlockState(buried.up(), Blocks.STONE.getDefaultState());
      }
      context.assertTrue(
          Doorstep.walkedTo(world, site).isEmpty(), "There should be no way to walk out");

      final BlockPos doorstep = Doorstep.of(world, site);

      context.assertTrue(
          doorstep.getX() == step.getX() && doorstep.getZ() == step.getZ(),
          "They should be right outside the door at " + step + ", got " + doorstep);
      context.assertTrue(
          doorstep.getY() >= step.getY() + 2 && world.isSkyVisible(doorstep),
          "They should stand on top in the open, got " + doorstep);
    } finally {
      rig.remove();
    }
    context.complete();
  }
}
