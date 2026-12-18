package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultBasin;
import com.grahambartley.heistcraft.vault.world.VaultBasinPlan;
import com.grahambartley.heistcraft.vault.world.VaultColumns;
import com.grahambartley.heistcraft.vault.world.VaultFooting;
import com.grahambartley.heistcraft.vault.world.VaultStepPlan;
import com.grahambartley.heistcraft.vault.world.VaultSteps;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;

public final class VaultFootingGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final int SEA = 63;
  private static final VaultFooting LAVA =
      new VaultFooting(
          SEA,
          Blocks.LAVA,
          0,
          Optional.of(new VaultFooting.Body(List.of("/landing_"), Optional.empty())));
  private static final VaultColumns OPEN_SEA =
      (x, y, z) -> (y <= SEA ? Blocks.LAVA : Blocks.AIR).getDefaultState();
  private static final VaultColumns SHORE =
      (x, y, z) -> (y <= SEA ? Blocks.NETHERRACK : Blocks.AIR).getDefaultState();

  private static final VaultBasinPlan.Shape SHAPE = new VaultBasinPlan.Shape(3, 0, 4, 8, 2);
  private static final VaultFooting BASIN =
      new VaultFooting(
          SEA,
          Blocks.LAVA,
          0,
          Optional.of(new VaultFooting.Body(List.of("/landing_"), Optional.of(SHAPE))));

  private static PoolStructurePiece piece(final TestContext context, final String name) {
    return piece(context, name, new BlockBox(BlockPos.ORIGIN));
  }

  private static PoolStructurePiece piece(
      final TestContext context, final String name, final BlockBox box) {
    return new PoolStructurePiece(
        context.getWorld().getStructureTemplateManager(),
        StructurePoolElement.ofSingle(name).apply(StructurePool.Projection.RIGID),
        new BlockPos(100, 64, 200),
        0,
        BlockRotation.NONE,
        box,
        StructureLiquidSettings.IGNORE_WATERLOGGING);
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theBasinSpreadsFromTheBodyAndKeepsClearOfTheShore(final TestContext context) {
    final BlockBox hall = new BlockBox(0, 70, 0, 9, 90, 9);
    final BlockBox landing = new BlockBox(14, 64, 0, 19, 70, 9);
    final VaultSteps steps =
        new VaultSteps(
            List.of(new VaultStepPlan.Step(new BlockPos(4, SEA + 2, -3), Direction.SOUTH, SEA)));
    final List<StructurePiece> pieces =
        List.of(
            piece(context, "heistcraft:vault/test/hall_a", hall),
            piece(context, "heistcraft:vault/test/landing_a", landing),
            steps);
    final VaultBasin basin = BASIN.basinUnder(pieces, 7L).orElseThrow();
    final int banked = SHAPE.margin() + SHAPE.spread() + 1;
    context.assertTrue(
        basin
            .getBoundingBox()
            .equals(
                new BlockBox(
                    -banked,
                    SEA - SHAPE.depth(),
                    -banked,
                    9 + banked,
                    SEA + SHAPE.headroom(),
                    9 + banked)),
        "The basin spreads from the hall alone, box " + basin.getBoundingBox());
    final Predicate<BlockPos> held = basin.cells(OPEN_SEA);
    context.assertTrue(held.test(new BlockPos(5, SEA, 5)), "The basin lies under the hall");
    context.assertFalse(
        held.test(new BlockPos(14 - SHAPE.shoreGap(), SEA, 5)), "The basin keeps off a landing");
    context.assertFalse(
        held.test(new BlockPos(4, SEA, -1)), "The basin keeps off the steps down to the shore");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theTreasuryLaysItsBasinBeforeItsBuildings(final TestContext context) {
    final VaultStructure treasury =
        (VaultStructure) VaultStructureRig.structure(context.getWorld(), "black_treasury");
    final List<StructurePiece> built =
        VaultStructureRig.layout(
                context.getWorld(),
                "vault/black_treasury/gatehouse",
                new ChunkPos(0, 0),
                0L,
                treasury.reach())
            .pieces();
    final List<StructurePiece> pieces = treasury.withBasin(built, 0L, new ChunkPos(0, 0));
    context.assertTrue(pieces.getFirst() instanceof VaultBasin, "The basin must come first");
    context.assertTrue(
        pieces.subList(1, pieces.size()).equals(built), "Every built piece follows the basin");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theBodyStandsOverOpenSea(final TestContext context) {
    final List<StructurePiece> pieces =
        List.of(
            piece(context, "heistcraft:vault/test/hall_a"),
            piece(context, "heistcraft:vault/test/landing_a"));
    context.assertTrue(LAVA.carries(pieces, OPEN_SEA), "Open sea carries the body");
    context.assertFalse(LAVA.carries(pieces, SHORE), "Shore under the hall refuses it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void onlyTheShorePiecesMayTouchTheShore(final TestContext context) {
    context.assertTrue(
        LAVA.carries(List.of(piece(context, "heistcraft:vault/test/landing_a")), SHORE),
        "A landing may stand on the shore");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aFootingWithoutABodyCarriesAnything(final TestContext context) {
    final VaultFooting centreOnly = new VaultFooting(SEA, Blocks.LAVA, 0, Optional.empty());
    context.assertTrue(
        centreOnly.carries(List.of(piece(context, "heistcraft:vault/test/hall_a")), SHORE),
        "Only the centre is checked");
    context.complete();
  }
}
