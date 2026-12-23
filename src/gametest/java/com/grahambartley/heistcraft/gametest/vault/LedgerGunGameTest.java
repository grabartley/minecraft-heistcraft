package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.AuditorEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LedgerGunGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "ledger-gun";
  private static final BlockPos BOSS = new BlockPos(4, 1, 1);
  private static final BlockPos FIRST = new BlockPos(1, 1, 3);
  private static final BlockPos SECOND = new BlockPos(7, 1, 3);

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos pos) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, pos).player();
  }

  private static List<ItemEntity> drops(final TestContext context, final Item item) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class, context.getTestBox().expand(1.0), drop -> drop.getStack().isOf(item));
  }

  private static UUID ownerOf(final ItemEntity drop) {
    return drop.writeNbt(new NbtCompound()).getUuid("Owner");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void everyPlayerInTheFightGetsTheirOwnLedgerGun(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity first = survivor(context, FIRST);
    final ServerPlayerEntity second = survivor(context, SECOND);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    auditor.setAiDisabled(true);
    auditor.kill();
    final List<ItemEntity> guns = drops(context, Gunsmithing.gun(Firearm.LEDGER_GUN));
    context.assertEquals(guns.size(), 2, "Ledger Guns on the ground");
    context.assertEquals(
        guns.stream().map(LedgerGunGameTest::ownerOf).collect(Collectors.toSet()),
        Set.of(first.getUuid(), second.getUuid()),
        "who the guns are for");
    rig.finish(first, second);
  }

  private static void killWithTheLedgerGun(
      final TestContext context, final EntityType<? extends MobEntity> type, final int emeralds) {
    final ServerPlayerEntity shooter = survivor(context, FirearmTestSupport.SHOOTER);
    final MobEntity target = FirearmTestSupport.facingAway(context, type);
    target.setHealth(1.0f);
    FirearmTestSupport.fireAt(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.LEDGER_GUN),
        target,
        FirearmTestSupport.BODY);
    TestWaits.when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> !target.isAlive(),
        "The shot should kill",
        () -> {
          final List<ItemEntity> paid = drops(context, Items.EMERALD);
          context.assertEquals(paid.size(), emeralds, "emeralds dropped");
          context.assertTrue(
              paid.stream().allMatch(drop -> StolenStamp.isStolen(drop.getStack())),
              "The emeralds count as stolen goods");
          ConnectedTestPlayer.finish(context, shooter);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aHostileMobPaysOneStolenEmerald(final TestContext context) {
    killWithTheLedgerGun(context, EntityType.HUSK, 1);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aHarmlessMobPaysNothing(final TestContext context) {
    killWithTheLedgerGun(context, EntityType.COW, 0);
  }
}
