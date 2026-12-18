package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class GetawayRewardGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-getaway";
  private static final int LIMIT = 120;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  private static ServerPlayerEntity looting(
      final TestContext context, final VaultTestRig rig, final DepositBoxKind kind) {
    VaultLootSupport.place(context, BOX, kind);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
    player.getInventory().clear();
    return player;
  }

  private static void leave(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.LEFT.invoker().onPlayerAtSite(context.getWorld(), rig.site(), player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void gettingAwayWithTheTopPrizePaysOnce(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.TOP);
    context.assertTrue(
        rig.site().run().owesGetaway(player.getUuid()), "The top prize owes a getaway");

    leave(context, rig, player);
    final int paid = VaultLootSupport.carried(player);
    context.assertTrue(paid > 0, "Getting away should put a prize in the inventory");
    context.assertTrue(
        VaultItems.stolenCount(player) > 0, "The getaway always pays some stolen emeralds");
    context.assertFalse(
        rig.site().run().owesGetaway(player.getUuid()), "A getaway is paid only once");

    leave(context, rig, player);
    context.assertTrue(
        VaultLootSupport.carried(player) == paid, "Leaving again should pay nothing more");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingInsideLosesTheGetaway(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.TOP);

    player.kill();

    context.assertFalse(
        rig.site().run().owesGetaway(player.getUuid()), "Dying inside should lose the getaway");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingWithoutTheTopPrizePaysNothing(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.ORDINARY);

    leave(context, rig, player);
    context.assertTrue(
        VaultLootSupport.carried(player) == 0, "Only the top prize earns a getaway reward");
    rig.finish(player);
  }
}
