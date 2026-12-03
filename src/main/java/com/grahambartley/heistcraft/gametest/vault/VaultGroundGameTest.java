package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultApproach;
import com.grahambartley.heistcraft.vault.world.VaultApproachSpec;
import com.grahambartley.heistcraft.vault.world.VaultGroundCap;
import com.grahambartley.heistcraft.vault.world.VaultLightWell;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultGroundGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final BlockPos PAD_MIN = new BlockPos(0, 1, 0);
  private static final BlockPos PAD_MAX = new BlockPos(8, 7, 8);
  private static final BlockPos ROOM_ROOF = new BlockPos(4, 2, 4);
  private static final BlockPos OVER_ROOM = ROOM_ROOF.up();
  private static final BlockPos SKIRT_TOP = new BlockPos(2, 3, 4);
  private static final int RING_MIN = 1;
  private static final int RING_MAX = 7;
  private static final BlockPos WINDOW = new BlockPos(4, 1, 4);
  private static final BlockPos OUT_ONE = WINDOW.east();
  private static final BlockPos OUT_TWO = WINDOW.east(2);
  private static final int WELL_TOP = 3;

  private static BlockBox box(final TestContext context, final BlockPos min, final BlockPos max) {
    return BlockBox.create(context.getAbsolutePos(min), context.getAbsolutePos(max));
  }

  private static List<BlockPos> window(final TestContext context) {
    return List.of(context.getAbsolutePos(WINDOW));
  }

  private static void sandstoneRing(final TestContext context) {
    for (int along = RING_MIN; along <= RING_MAX; along++) {
      context.setBlockState(RING_MIN, 1, along, Blocks.SANDSTONE);
      context.setBlockState(RING_MAX, 1, along, Blocks.SANDSTONE);
      context.setBlockState(along, 1, RING_MIN, Blocks.SANDSTONE);
      context.setBlockState(along, 1, RING_MAX, Blocks.SANDSTONE);
    }
  }

  private static void groundColumn(final TestContext context, final BlockPos bottom) {
    for (int y = bottom.getY(); y <= WELL_TOP; y++) {
      context.setBlockState(bottom.withY(y), Blocks.DIRT);
    }
  }

  private static void expectOpen(final TestContext context, final BlockPos bottom) {
    for (int y = bottom.getY(); y <= WELL_TOP; y++) {
      context.expectBlock(Blocks.AIR, bottom.withY(y));
    }
  }

  private static void layCap(final TestContext context, final List<BlockBox> others) {
    context.setBlockState(ROOM_ROOF, Blocks.STONE);
    sandstoneRing(context);
    final BlockBox room = box(context, ROOM_ROOF, ROOM_ROOF);
    VaultGroundCap.lay(
        context.getWorld(),
        box(context, PAD_MIN, PAD_MAX),
        room,
        1,
        Stream.concat(Stream.of(room), others.stream()).toList());
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void theCapTakesTheSurfaceBesideItAndFillsWithDirt(final TestContext context) {
    layCap(context, List.of());
    context.expectBlock(Blocks.SANDSTONE, OVER_ROOM);
    context.expectBlock(Blocks.SANDSTONE, SKIRT_TOP);
    context.expectBlock(Blocks.DIRT, SKIRT_TOP.down());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void theCapStopsAtTheChunkItIsWriting(final TestContext context) {
    context.setBlockState(ROOM_ROOF, Blocks.STONE);
    sandstoneRing(context);
    final BlockBox room = box(context, ROOM_ROOF, ROOM_ROOF);
    VaultGroundCap.lay(
        context.getWorld(), box(context, PAD_MIN, ROOM_ROOF.withY(7)), room, 1, List.of(room));
    context.expectBlock(Blocks.SANDSTONE, OVER_ROOM);
    context.expectBlock(Blocks.AIR, OVER_ROOM.east());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void theCapLeavesEveryOtherPieceAlone(final TestContext context) {
    layCap(
        context,
        List.of(box(context, OVER_ROOM, OVER_ROOM), box(context, SKIRT_TOP, SKIRT_TOP.down())));
    context.expectBlock(Blocks.AIR, OVER_ROOM);
    context.expectBlock(Blocks.AIR, SKIRT_TOP);
    context.expectBlock(Blocks.AIR, SKIRT_TOP.down());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void aWellClearsGroundLaidAboveTheWindow(final TestContext context) {
    context.setBlockState(WINDOW, Blocks.GLASS_PANE);
    groundColumn(context, OUT_ONE);
    groundColumn(context, OUT_TWO);
    final BlockBox piece = box(context, PAD_MIN, WINDOW.withY(WELL_TOP).south(4));
    VaultLightWell.cut(
        context.getWorld(), box(context, PAD_MIN, PAD_MAX), window(context), List.of(piece));
    expectOpen(context, OUT_ONE);
    expectOpen(context, OUT_TWO);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void aChunkReopensAWellItsNeighbourCut(final TestContext context) {
    context.setBlockState(WINDOW, Blocks.GLASS_PANE);
    groundColumn(context, OUT_TWO);
    final BlockBox piece = box(context, PAD_MIN, WINDOW.withY(WELL_TOP).south(4));
    final BlockBox chunkWithoutTheWindow = box(context, OUT_ONE.north(4), PAD_MAX);
    VaultLightWell.cut(context.getWorld(), chunkWithoutTheWindow, window(context), List.of(piece));
    expectOpen(context, OUT_TWO);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20, skyAccess = true)
  public void aWindowBetweenRoomsDigsNothing(final TestContext context) {
    context.setBlockState(WINDOW, Blocks.GLASS_PANE);
    groundColumn(context, OUT_TWO);
    final BlockBox piece = box(context, PAD_MIN, PAD_MAX);
    VaultLightWell.cut(context.getWorld(), piece, window(context), List.of(piece));
    context.expectBlock(Blocks.DIRT, OUT_TWO);
    context.complete();
  }

  private static PoolStructurePiece landing(
      final TestContext context, final String name, final BlockRotation rotation) {
    return new PoolStructurePiece(
        context.getWorld().getStructureTemplateManager(),
        StructurePoolElement.ofSingle(name).apply(StructurePool.Projection.RIGID),
        new BlockPos(100, 64, 200),
        0,
        rotation,
        new BlockBox(BlockPos.ORIGIN),
        StructureLiquidSettings.IGNORE_WATERLOGGING);
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void anApproachTurnsWithItsPiece(final TestContext context) {
    final VaultApproachSpec spec = new VaultApproachSpec("/landing_", 3, 1, 7, Direction.NORTH);
    final String name = "heistcraft:vault/test/landing_a";
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.NONE))
            .equals(Optional.of(new VaultApproach(new BlockPos(103, 65, 207), Direction.NORTH))),
        "Unturned");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.CLOCKWISE_90))
            .equals(Optional.of(new VaultApproach(new BlockPos(93, 65, 203), Direction.EAST))),
        "Clockwise");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.CLOCKWISE_180))
            .equals(Optional.of(new VaultApproach(new BlockPos(97, 65, 193), Direction.SOUTH))),
        "Half turn");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.COUNTERCLOCKWISE_90))
            .equals(Optional.of(new VaultApproach(new BlockPos(107, 65, 197), Direction.WEST))),
        "Counterclockwise");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void anApproachIgnoresOtherPieces(final TestContext context) {
    final VaultApproachSpec spec = new VaultApproachSpec("/landing_", 3, 1, 7, Direction.NORTH);
    final String name = "heistcraft:vault/test/hall_a";
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.NONE)).isEmpty(), "A hall has no landing");
    context.complete();
  }
}
