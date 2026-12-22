package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.hatch.HatchBlock;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.knock.DoorKnocking;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HatchGameTest implements FabricGameTest {

  private static final String TEMPLATE = HatchTestSupport.TEMPLATE;
  private static final String BATCH = "hatches";
  private static final String CONFIG_BATCH = "hatch-config";
  private static final String STYLE = "oak_hatch";
  private static final int TICK_LIMIT = 120;
  private static final int BIGGEST = HatchConfig.DEFAULT_MAX_HATCH_SIZE;

  private static RegisteredHatch oak() {
    return HatchTestSupport.hatch(STYLE);
  }

  private static DoorStructure placed(final TestContext context, final int sizeX, final int sizeZ) {
    HatchTestSupport.floorWithHole(context, sizeX, sizeZ);
    final ActionResult result =
        HatchTestSupport.place(
            context,
            DoorTestSupport.survivalPlayer(context),
            new ItemStack(oak().item()),
            HatchTestSupport.firstCell(),
            Direction.NORTH);
    context.assertTrue(result == ActionResult.SUCCESS, "The hatch should place");
    return HatchTestSupport.structureAt(context, HatchTestSupport.firstCell());
  }

  private static void toggle(final TestContext context, final DoorStructure hatch) {
    context.assertTrue(
        DoorStructureToggle.setOpen(
            context.getWorld(), hatch, !HatchTestSupport.isHeadedOpen(context, hatch), null),
        "The hatch should move");
  }

  private static int settle() {
    return HatchTestSupport.settleTicks(oak().block());
  }

  private static void withLimits(final UnaryOperator<HatchConfig> change, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withHatches(change.apply(original.hatches())));
      body.run();
    } finally {
      service.update(original);
    }
  }

  @CustomTestProvider
  public Collection<TestFunction> placesOpensAndBreaksWithOneItemBack() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final DoorTestSupport.DoorSize size :
        List.of(
            new DoorTestSupport.DoorSize(1, 1),
            new DoorTestSupport.DoorSize(2, 3),
            new DoorTestSupport.DoorSize(BIGGEST, BIGGEST))) {
      final int x = size.width();
      final int z = size.height();
      tests.add(
          new TestFunction(
              BATCH + "-sizes",
              "hatchgametest.size_" + x + "x" + z,
              TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              context -> runsTheWholeLife(context, x, z)));
    }
    return tests;
  }

  private static void runsTheWholeLife(
      final TestContext context, final int sizeX, final int sizeZ) {
    final DoorStructure hatch = placed(context, sizeX, sizeZ);
    context.assertTrue(
        hatch.positions().size() == sizeX * sizeZ, "The hatch should fill the whole hole");
    toggle(context, hatch);
    context.waitAndRun(
        settle(),
        () -> {
          HatchTestSupport.assertRestingAs(context, hatch, true);
          toggle(context, hatch);
          context.waitAndRun(
              settle(),
              () -> {
                HatchTestSupport.assertRestingAs(context, hatch, false);
                final BlockPos last = hatch.posAt(hatch.width() - 1, hatch.height() - 1);
                context.getWorld().breakBlock(last, true);
                for (final BlockPos pos : hatch.positions()) {
                  context.assertTrue(
                      context.getWorld().getBlockState(pos).isAir(), "No cell should stay");
                }
                context.assertEquals(
                    1,
                    HatchTestSupport.droppedItems(context, new ItemStack(oak().item())),
                    "One hatch should come back");
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anEvenLongerSideSplitsIntoTwoLeaves(final TestContext context) {
    final DoorStructure hatch = placed(context, 4, 3);
    context.assertTrue(hatch.isDouble(), "An even length should make a pair");
    context.assertEquals(4, hatch.width(), "The leaves should meet across the longer side");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOddLongerSideStaysOneLeafHingedAlongIt(final TestContext context) {
    final DoorStructure hatch = placed(context, 3, 2);
    context.assertFalse(hatch.isDouble(), "An odd length should stay one leaf");
    context.assertEquals(3, hatch.height(), "The hinge should run along the longer side");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakingForcesOneLeaf(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 4, 4);
    final PlayerEntity sneaker = DoorTestSupport.survivalPlayer(context);
    sneaker.setSneaking(true);
    HatchTestSupport.place(
        context,
        sneaker,
        new ItemStack(oak().item()),
        HatchTestSupport.firstCell(),
        Direction.NORTH);
    context.assertFalse(
        HatchTestSupport.structureAt(context, HatchTestSupport.firstCell()).isDouble(),
        "A sneaking placer should get one leaf");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = CONFIG_BATCH, tickLimit = TICK_LIMIT)
  public void turningSplittingOffKeepsOneLeaf(final TestContext context) {
    withLimits(
        limits -> limits.withSplitWideHatches(false),
        () -> context.assertFalse(placed(context, 2, 2).isDouble(), "Splitting is switched off"));
    context.complete();
  }

  private static void assertRefused(final TestContext context, final BlockPos clicked) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final ItemStack stack = new ItemStack(oak().item(), 3);
    final ActionResult result =
        HatchTestSupport.place(context, player, stack, clicked, Direction.NORTH);
    context.assertTrue(result == ActionResult.FAIL, "The hatch should be refused");
    context.assertEquals(3, stack.getCount(), "A refused hatch should keep the item");
    context.assertFalse(
        context.getBlockState(clicked).getBlock() instanceof HatchBlock, "Nothing should stand");
  }

  @GameTest(templateName = TEMPLATE, batchId = CONFIG_BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningBelowTheMinimumIsRefused(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 1, 3);
    withLimits(
        limits -> limits.withMinHatchSize(2),
        () -> assertRefused(context, HatchTestSupport.firstCell()));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void flatGroundIsRefused(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 0, 0);
    assertRefused(context, HatchTestSupport.CENTRE.up());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHoleInACeilingIsRefused(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 2, 2);
    for (int x = 0; x < HatchTestSupport.PAD_SIZE; x++) {
      for (int z = 0; z < HatchTestSupport.PAD_SIZE; z++) {
        context.setBlockState(new BlockPos(x, HatchTestSupport.FLOOR_Y + 1, z), Blocks.STONE);
      }
    }
    assertRefused(context, HatchTestSupport.firstCell());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHatchWithNoRoomToStandIsRefused(final TestContext context) {
    HatchTestSupport.floorWithHole(context, 3, 3);
    final BlockPos first = HatchTestSupport.firstCell();
    for (int across = 0; across < 3; across++) {
      context.setBlockState(first.east(across).up(3), Blocks.STONE);
    }
    assertRefused(context, first);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anyCellOpensTheWholeHatch(final TestContext context) {
    final DoorStructure hatch = placed(context, 3, 3);
    context.useBlock(
        DoorTestSupport.relative(context, hatch.posAt(2, 2)),
        DoorTestSupport.survivalPlayer(context));
    context.assertTrue(HatchTestSupport.isOpen(context, hatch), "The hatch should head open");
    context.waitAndRun(
        settle(),
        () -> {
          HatchTestSupport.assertRestingAs(context, hatch, true);
          context.useBlock(
              DoorTestSupport.relative(context, hatch.openPosAt(1, 1)),
              DoorTestSupport.survivalPlayer(context));
          context.waitAndRun(
              settle(),
              () -> {
                HatchTestSupport.assertRestingAs(context, hatch, false);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void redstoneWorksTheWholeHatch(final TestContext context) {
    final DoorStructure hatch = placed(context, 3, 3);
    final BlockPos rim = HatchTestSupport.firstCell().west();
    context.setBlockState(rim, Blocks.REDSTONE_BLOCK);
    context.waitAndRun(
        settle(),
        () -> {
          HatchTestSupport.assertRestingAs(context, hatch, true);
          context.setBlockState(rim, Blocks.STONE);
          context.waitAndRun(
              settle() + DoorStructureToggle.POWER_RECHECK_TICKS,
              () -> {
                HatchTestSupport.assertRestingAs(context, hatch, false);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersUsingOneHatchInATickLeaveItCoherent(final TestContext context) {
    final DoorStructure hatch = placed(context, 4, 4);
    final BlockPos near = DoorTestSupport.relative(context, hatch.posAt(0, 0));
    final BlockPos far = DoorTestSupport.relative(context, hatch.posAt(3, 3));
    context.useBlock(near, DoorTestSupport.survivalPlayer(context));
    context.useBlock(far, DoorTestSupport.survivalPlayer(context));
    context.waitAndRun(
        settle(),
        () -> {
          HatchTestSupport.assertRestingAs(context, hatch, false);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHatchWillNotCloseOntoAnEntity(final TestContext context) {
    final DoorStructure hatch = placed(context, 3, 3);
    toggle(context, hatch);
    context.waitAndRun(
        settle(),
        () -> {
          final ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, new BlockPos(4, 1, 4));
          zombie.setAiDisabled(true);
          zombie.setNoGravity(true);
          context.assertFalse(
              DoorStructureToggle.setOpen(context.getWorld(), hatch, false, null),
              "A hatch should not close onto a zombie");
          HatchTestSupport.assertRestingAs(context, hatch, true);
          zombie.discard();
          context.waitAndRun(
              1L,
              () -> {
                toggle(context, hatch);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCreatureOnAClosingLeafIsNeverTrapped(final TestContext context) {
    final DoorStructure hatch = placed(context, 3, 3);
    toggle(context, hatch);
    context.waitAndRun(
        settle(),
        () -> {
          toggle(context, hatch);
          final ZombieEntity zombie =
              context.spawnMob(EntityType.ZOMBIE, HatchTestSupport.CENTRE.up());
          zombie.setAiDisabled(true);
          context.waitAndRun(
              settle(),
              () -> {
                HatchTestSupport.assertRestingAs(context, hatch, false);
                context.assertFalse(
                    context
                        .getWorld()
                        .getBlockCollisions(zombie, zombie.getBoundingBox())
                        .iterator()
                        .hasNext(),
                    "A zombie on the leaf should be standing clear of it");
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHatchTakesAKnock(final TestContext context) {
    final DoorStructure hatch = placed(context, 2, 2);
    final ServerPlayerEntity knocker =
        AdvancementTestSupport.survivorAt(context, HatchTestSupport.CENTRE.up(1).west(3));
    context.assertTrue(
        DoorKnocking.knockIfAllowed(context.getWorld(), knocker, hatch.origin()),
        "A hatch should answer a knock");
    ConnectedTestPlayer.finish(context, knocker);
  }
}
