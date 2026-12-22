package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.hatch.HatchFalls;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HatchAdvancementGameTest implements FabricGameTest {

  private static final String TEMPLATE = HatchTestSupport.TEMPLATE;
  private static final String BATCH = "hatch-advancements";
  private static final int TICK_LIMIT = 80;
  private static final String BIG = "hatch_me_if_you_can";
  private static final String GAP = "mind_the_gap";
  private static final BlockPos BELOW = new BlockPos(4, 1, 4);
  private static final BlockPos ASIDE = new BlockPos(1, 3, 1);

  private static RegisteredHatch oak() {
    return HatchTestSupport.hatch("oak_hatch");
  }

  private static DoorStructure place(
      final TestContext context,
      final ServerPlayerEntity player,
      final int sizeX,
      final int sizeZ) {
    HatchTestSupport.floorWithHole(context, sizeX, sizeZ);
    HatchTestSupport.place(
        context,
        player,
        new ItemStack(oak().item()),
        HatchTestSupport.firstCell(),
        Direction.NORTH);
    return HatchTestSupport.structureAt(context, HatchTestSupport.firstCell());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aThreeByThreeHatchEarnsHatchMeIfYouCan(final TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, ASIDE);
    place(context, player, 3, 3);
    context.assertTrue(
        AdvancementTestSupport.earned(context, player, BIG), "A big hatch should count");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSmallHatchDoesNotEarnIt(final TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, ASIDE);
    place(context, player, 3, 2);
    context.assertFalse(
        AdvancementTestSupport.earned(context, player, BIG), "A small hatch should not count");
    ConnectedTestPlayer.finish(context, player);
  }

  private static ServerPlayerEntity fallenBelow(
      final TestContext context, final DoorStructure hatch, final float distance) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BELOW);
    AdvancementTestSupport.earn(player, AdvancementTestSupport.entry(context, BIG));
    player.fallDistance = distance;
    return player;
  }

  private static DoorStructure openedHatch(final TestContext context) {
    final ServerPlayerEntity placer = AdvancementTestSupport.survivorAt(context, ASIDE);
    final DoorStructure hatch = place(context, placer, 3, 3);
    ConnectedTestPlayer.leaveWithoutFinishing(context, placer);
    DoorStructureToggle.setOpen(context.getWorld(), hatch, true, null);
    return hatch;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "-gap", tickLimit = TICK_LIMIT)
  public void fallingTenBlocksThroughAnOpenHatchEarnsMindTheGap(final TestContext context) {
    final DoorStructure hatch = openedHatch(context);
    context.waitAndRun(
        HatchTestSupport.settleTicks(oak().block()),
        () -> {
          final ServerPlayerEntity player = fallenBelow(context, hatch, HatchFalls.GAP_DISTANCE);
          HatchFalls.shared().watch(player);
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, GAP), "The fall should count");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "-short", tickLimit = TICK_LIMIT)
  public void aShortFallDoesNotEarnIt(final TestContext context) {
    final DoorStructure hatch = openedHatch(context);
    context.waitAndRun(
        HatchTestSupport.settleTicks(oak().block()),
        () -> {
          final ServerPlayerEntity player =
              fallenBelow(context, hatch, HatchFalls.GAP_DISTANCE - 1.0f);
          HatchFalls.shared().watch(player);
          context.assertFalse(
              AdvancementTestSupport.earned(context, player, GAP), "A short fall should not count");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "-shut", tickLimit = TICK_LIMIT)
  public void aFallBesideAShutHatchDoesNotEarnIt(final TestContext context) {
    final ServerPlayerEntity placer = AdvancementTestSupport.survivorAt(context, ASIDE);
    final DoorStructure hatch = place(context, placer, 3, 3);
    ConnectedTestPlayer.leaveWithoutFinishing(context, placer);
    final ServerPlayerEntity player = fallenBelow(context, hatch, HatchFalls.GAP_DISTANCE);
    HatchFalls.shared().watch(player);
    context.assertFalse(
        AdvancementTestSupport.earned(context, player, GAP), "A shut hatch has no gap");
    ConnectedTestPlayer.finish(context, player);
  }
}
