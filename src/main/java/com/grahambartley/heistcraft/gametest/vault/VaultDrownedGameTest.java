package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.VaultDrowned;
import com.grahambartley.heistcraft.vault.enemy.VaultPostings;
import com.grahambartley.heistcraft.vault.failsafe.WardenCall;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultDrownedGameTest implements FabricGameTest {

  private static final String BATCH = "vault-drowned";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final BlockPos WATER = new BlockPos(6, 1, 2);
  private static final BlockPos DRY = new BlockPos(2, 2, 2);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void postsInWaterFillAtFirstEntryAndGoWhenTheVaultReArms(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    context.setBlockState(WATER, Blocks.WATER);
    rig.with(VaultFixture.DROWNED_POST, WATER.up()).with(VaultFixture.DROWNED_POST, DRY);
    VaultEvents.ENTERED.invoker().onPlayerAtSite(world, rig.site(), player);
    context.assertTrue(
        VaultDrowned.presentAt(world, rig.site()).size() == 1, "One post stands in water");
    VaultEvents.ENTERED.invoker().onPlayerAtSite(world, rig.site(), player);
    context.assertTrue(
        VaultDrowned.presentAt(world, rig.site()).size() == 1, "A second entry adds none");
    VaultEvents.ARMED.invoker().onSiteChanged(world, rig.site());
    context.assertTrue(
        VaultDrowned.presentAt(world, rig.site()).isEmpty(), "Re-arming clears them");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anyVaultWithAPostInWaterGetsItsDrowned(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    context.setBlockState(WATER, Blocks.WATER);
    rig.with(VaultFixture.DROWNED_POST, WATER.up());
    VaultEvents.ENTERED.invoker().onPlayerAtSite(world, rig.site(), player);
    context.assertTrue(
        VaultDrowned.presentAt(world, rig.site()).size() == 1,
        "A post in water stands a drowned whatever the vault");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theFloodBringsOneDrownedThroughEachSluice(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerWorld world = context.getWorld();
    rig.with(VaultFixture.FLUID_SOURCE, new BlockPos(3, 2, 7));
    rig.with(VaultFixture.FLUID_SOURCE, new BlockPos(5, 2, 7));
    VaultDrowned.riseWithTheTide(world, rig.site());
    context.assertTrue(VaultDrowned.presentAt(world, rig.site()).size() == 2, "One per sluice");
    VaultDrowned.presentAt(world, rig.site()).forEach(drowned -> drowned.discard());
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDrownedTheReArmCouldNotReachLeavesByItselfAndKeepsItsStampWhenSaved(
      TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerWorld world = context.getWorld();
    rig.with(VaultFixture.FLUID_SOURCE, new BlockPos(3, 2, 7));
    VaultDrowned.riseWithTheTide(world, rig.site());
    final DrownedEntity drowned = VaultDrowned.presentAt(world, rig.site()).getFirst();
    final DrownedEntity reloaded = EntityType.DROWNED.create(world);
    reloaded.readNbt(drowned.writeNbt(new NbtCompound()));
    context.assertTrue(
        VaultPostings.of(reloaded).equals(VaultPostings.of(drowned)), "The stamp should be saved");
    VaultSites.of(world)
        .update(rig.site().key(), site -> site.withShift(site.shift().nextArming()));
    TestWaits.when(context, 40, drowned::isRemoved, "A stale drowned should leave", rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aWardenCalledByALastAlarmLeavesByItself(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    final ServerWorld world = context.getWorld();
    rig.with(VaultFixture.WARDEN_POST, new BlockPos(2, 1, 2));
    WardenCall.call(world, rig.site());
    final List<WardenEntity> called =
        world.getEntitiesByClass(WardenEntity.class, Box.from(rig.site().bounds()), warden -> true);
    context.assertTrue(called.size() == 1, "One warden should come");
    VaultSites.of(world).update(rig.site().key(), site -> site.withShift(site.shift().nextAlarm()));
    TestWaits.when(
        context, 40, called.getFirst()::isRemoved, "A stale warden should leave", rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFallToQuietSendsTheTideHomeAndLeavesThePatrol(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerWorld world = context.getWorld();
    context.setBlockState(WATER, Blocks.WATER);
    rig.with(VaultFixture.DROWNED_POST, WATER.up());
    rig.with(VaultFixture.FLUID_SOURCE, new BlockPos(3, 2, 7));
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    VaultEvents.ENTERED.invoker().onPlayerAtSite(world, rig.site(), player);
    final DrownedEntity patrol = VaultDrowned.presentAt(world, rig.site()).getFirst();
    rig.heatTo(70);
    VaultDrowned.riseWithTheTide(world, rig.site());
    context.assertTrue(VaultDrowned.presentAt(world, rig.site()).size() == 2, "Patrol and tide");
    rig.heatTo(0);
    final List<DrownedEntity> left = VaultDrowned.presentAt(world, rig.site());
    context.assertTrue(left.equals(List.of(patrol)), "Only the patrol should stay, got " + left);
    patrol.discard();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anAlarmBeforeAnyEntryStillPostsThePatrol(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    final ServerWorld world = context.getWorld();
    context.setBlockState(WATER, Blocks.WATER);
    rig.with(VaultFixture.DROWNED_POST, WATER.up());
    rig.heatTo(70);
    final List<DrownedEntity> present = VaultDrowned.presentAt(world, rig.site());
    context.assertTrue(present.size() == 1, "The patrol comes with the garrison");
    present.getFirst().discard();
    rig.finish();
  }
}
