package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockFeedback;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.vault.VaultType;
import com.grahambartley.moredoors.vault.heat.HeatSource;
import com.grahambartley.moredoors.vault.loot.VaultItems;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.event.GameEvent;

public final class VaultSculkGameTest implements FabricGameTest {

  private static final String BATCH = "vault-sculk";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int HEARD_TICKS = 30;
  private static final BlockPos SENSOR = new BlockPos(6, 1, 2);
  private static final BlockPos NOISE = new BlockPos(2, 1, 2);

  private static VaultTestRig reserve(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultType.DEEP_RESERVE, LockMetal.DIAMOND);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    return rig;
  }

  private static ServerPlayerEntity picker(final TestContext context, final ItemStack pick) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    player.setStackInHand(Hand.MAIN_HAND, pick);
    return player;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSensorThatHearsANoiseRaisesHeat(TestContext context) {
    final VaultTestRig rig = reserve(context);
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(null, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(
                    rig.site().run().heat() == HeatSource.SCULK_NOISE.heat(),
                    "Heat should rise by one noise, got " + rig.site().run().heat());
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPicksScrapeIsHeardByTheSensor(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, new ItemStack(LockItems.lockpick()));
    context.waitAndRun(
        2,
        () -> {
          LockFeedback.scrape(context.getWorld(), rig.door().origin(), player);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() > 0, "A scrape should be heard");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theWhisperPickMakesNothingForASensorToHear(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, new ItemStack(VaultItems.whisperPick()));
    context.waitAndRun(
        2,
        () -> {
          LockFeedback.scrape(context.getWorld(), rig.door().origin(), player);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "A whisper should not be heard");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCreativePlayerIsNotHeard(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    player.changeGameMode(GameMode.CREATIVE);
    context.assertTrue(VaultWards.isExempt(player), "The test needs a creative player");
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(player, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "Creative stays unheard");
                rig.finish(player);
              });
        });
  }
}
