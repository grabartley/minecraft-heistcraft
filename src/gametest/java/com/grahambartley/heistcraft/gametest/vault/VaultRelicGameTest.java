package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class VaultRelicGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-relic";
  private static final int LIMIT = 60;

  private static ServerPlayerEntity holder(final TestContext context, final ItemStack held) {
    return holder(ConnectedTestPlayer.join(context), context, held);
  }

  private static ServerPlayerEntity holder(
      final ConnectedTestPlayer joined, final TestContext context, final ItemStack held) {
    final ServerPlayerEntity player =
        joined.inSurvival().standingAt(context, VaultTestRig.OUTSIDE).player();
    player.setStackInHand(Hand.MAIN_HAND, held);
    return player;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSkeletonKeyOpensOneSealedDoorAndBreaks(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.skeletonKey()));
    rig.use(player);
    context.assertFalse(rig.lock().locked(), "The key should turn a sealed lock");
    context.assertTrue(player.getMainHandStack().isEmpty(), "It has one use");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSkeletonKeyCannotTurnNetherite(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.skeletonKey()));
    rig.use(player);
    context.assertTrue(rig.lock().locked(), "Netherite stays locked");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.skeletonKey()), "Key kept");
    rig.finish(player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSkeletonKeyDoesNothingToAPlayersLock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);
    final BlockPos anchor = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).inSurvival().player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultItems.skeletonKey()));
    VaultLootSupport.use(context, player, LockTestSupport.LOWER_HALF);
    context.assertTrue(
        DoorLocks.store(context.getWorld()).get(anchor).orElseThrow().locked(),
        "A player's lock should stay locked");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.skeletonKey()), "Key kept");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-relic-off", tickLimit = LIMIT)
  public void aSkeletonKeyTurnedOffDoesNothing(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.skeletonKey()));
    TestSettings.of(VaultConfig.SKELETON_KEY_ENABLED, false).during(context, () -> rig.use(player));
    context.assertTrue(rig.lock().locked(), "It stays locked with Skeleton Keys off");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.skeletonKey()), "Key kept");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSovereignKeyOpensNetheriteAndIsUsedUp(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.sovereignKey()));
    rig.use(player);
    context.assertFalse(rig.lock().locked(), "The Sovereign Key should open netherite");
    context.assertTrue(player.getMainHandStack().isEmpty(), "It is used up");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSovereignKeyFitsOnlyNetherite(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.sovereignKey()));
    rig.use(player);
    context.assertTrue(rig.lock().locked(), "Iron stays locked");
    context.assertTrue(player.getMainHandStack().isOf(VaultItems.sovereignKey()), "Key kept");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPickIsRefusedAtANetheriteDoor(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = holder(context, new ItemStack(LockItems.lockpick()));
    final ServerPlayerEntity whisperer = holder(context, new ItemStack(VaultItems.whisperPick()));
    player.setSneaking(true);
    whisperer.setSneaking(true);
    rig.use(player);
    rig.use(whisperer);
    context.assertTrue(rig.lock().locked(), "No pick opens netherite");
    context.assertFalse(
        com.grahambartley.heistcraft.lock.pick.PuzzleAttempts.shared()
                .of(player.getUuid())
                .isPresent()
            || com.grahambartley.heistcraft.lock.pick.PickAttempts.shared()
                .isPickingAt(player.getUuid(), rig.door().origin()),
        "No picking should even start");
    rig.finish(player, whisperer);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sealsForgeASovereignKeyAtTheBench(TestContext context) {
    final BlockPos bench = new BlockPos(5, 1, 1);
    context.setBlockState(bench, Locksmiths.bench());
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.seal()));
    final int required = VaultConfig.SEALS_REQUIRED.defaultValue();
    VaultLootSupport.use(context, player, bench);
    context.assertTrue(
        player.getInventory().count(VaultItems.seal()) == 1, "Too few Seals forge nothing");
    final PlayerInventory inventory = player.getInventory();
    inventory.insertStack(new ItemStack(VaultItems.seal(), required));
    VaultLootSupport.use(context, player, bench);
    context.assertTrue(
        inventory.count(VaultItems.seal()) == 1, "Only the Seals required should be used up");
    context.assertTrue(inventory.count(VaultItems.sovereignKey()) == 1, "One key is forged");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theCrownGoesOnTheHeadWithNoArmour(TestContext context) {
    final ServerPlayerEntity player = holder(context, new ItemStack(VaultItems.vaultCrown()));
    final double before = player.getArmor();
    player.getMainHandStack().use(context.getWorld(), player, Hand.MAIN_HAND);
    context.assertTrue(
        player.getEquippedStack(EquipmentSlot.HEAD).isOf(VaultItems.vaultCrown()),
        "The crown should go in the head slot");
    context.assertTrue(player.getArmor() == before, "The crown gives no armour");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aWhisperPickMakesNoScrape(TestContext context) {
    final BlockPos here = context.getAbsolutePos(VaultTestRig.OUTSIDE);
    final ConnectedTestPlayer joined = ConnectedTestPlayer.join(context);
    final ServerPlayerEntity player = holder(joined, context, new ItemStack(LockItems.lockpick()));
    context.assertTrue(Lockpicks.scrapes(player), "A plain pick scrapes");
    joined.forgetReceived();
    LockFeedback.scrape(context.getWorld(), here, player);
    context.assertTrue(joined.receivedSounds().size() == 1, "A plain pick is heard");
    joined.forgetReceived();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultItems.whisperPick()));
    LockFeedback.scrape(context.getWorld(), here, player);
    context.assertTrue(joined.receivedSounds().isEmpty(), "A Whisper Pick is silent");
    ConnectedTestPlayer.finish(context, player);
  }
}
