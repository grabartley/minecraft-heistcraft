package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultApproach;
import com.grahambartley.heistcraft.vault.world.VaultApproachSpec;
import com.grahambartley.heistcraft.vault.world.VaultGround;
import com.grahambartley.heistcraft.vault.world.VaultGroundCap;
import com.grahambartley.heistcraft.vault.world.VaultLightWell;
import com.grahambartley.heistcraft.vault.world.VaultWindows;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;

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

  private static final VaultGround GROUND =
      new VaultGround(new VaultApproachSpec("/landing_", 3, 1, 7, Direction.NORTH), true, 6);
  private static final ColumnPos OUTSIDE_THE_DOOR = new ColumnPos(103, 206);
  private static final int DOOR_GROUND = 70;

  private static Structure.StructurePosition placed(final PoolStructurePiece piece) {
    final StructurePiecesCollector collector = new StructurePiecesCollector();
    collector.addPiece(piece);
    return new Structure.StructurePosition(new BlockPos(100, 64, 200), Either.right(collector));
  }

  private static Optional<Structure.StructurePosition> settled(
      final TestContext context, final String name, final VaultGround.Heights heights) {
    return GROUND.settle(placed(landing(context, name, BlockRotation.NONE)), heights);
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aSettledLayoutPutsItsDoorFloorOnTheGroundOutside(final TestContext context) {
    final Optional<Structure.StructurePosition> settled =
        settled(context, "heistcraft:vault/test/landing_a", (point, type) -> DOOR_GROUND);
    context.assertTrue(settled.isPresent(), "Level ground is accepted");
    context.assertTrue(settled.get().position().getY() == 68, "The start moves up four");
    final StructurePiece piece = settled.get().generate().toList().pieces().get(0);
    context.assertTrue(piece.getBoundingBox().getMinY() == 4, "The piece moves up four");
    context.assertTrue(
        GROUND.entrance().on(piece).orElseThrow().floor().getY() == DOOR_GROUND - 1,
        "The door floor is the top block outside");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aLayoutIsRefusedOnSteepGround(final TestContext context) {
    context.assertTrue(
        settled(
                context,
                "heistcraft:vault/test/landing_a",
                (point, type) -> point.equals(OUTSIDE_THE_DOOR) ? DOOR_GROUND : DOOR_GROUND + 7)
            .isEmpty(),
        "Seven blocks of rise is refused");
    context.assertTrue(
        settled(
                context,
                "heistcraft:vault/test/landing_a",
                (point, type) -> point.equals(OUTSIDE_THE_DOOR) ? DOOR_GROUND : DOOR_GROUND + 6)
            .isPresent(),
        "Six blocks of rise is accepted");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aLayoutIsRefusedOnWetGround(final TestContext context) {
    context.assertTrue(
        settled(
                context,
                "heistcraft:vault/test/landing_a",
                (point, type) ->
                    type == Heightmap.Type.OCEAN_FLOOR_WG ? DOOR_GROUND - 2 : DOOR_GROUND)
            .isEmpty(),
        "Water over the floor is refused");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aLayoutWithNoEntranceIsRefused(final TestContext context) {
    context.assertTrue(
        settled(context, "heistcraft:vault/test/hall_a", (point, type) -> DOOR_GROUND).isEmpty(),
        "A hall has no door to settle");
    context.complete();
  }

  private static List<BlockPos> windowsOf(
      final TestContext context, final String name, final BlockRotation rotation) {
    final StructureTemplateManager templates = context.getWorld().getStructureTemplateManager();
    final PoolStructurePiece piece =
        new PoolStructurePiece(
            templates,
            StructurePoolElement.ofSingle(name).apply(StructurePool.Projection.RIGID),
            new BlockPos(100, 64, 200),
            0,
            rotation,
            new BlockBox(90, 60, 190, 110, 70, 210),
            StructureLiquidSettings.IGNORE_WATERLOGGING);
    return VaultWindows.near(List.of(piece), templates, new BlockBox(0, 0, 0, 300, 100, 300));
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void windowsAreReadFromTheTemplateAndTurnWithThePiece(final TestContext context) {
    final String name = "heistcraft:qa_windows";
    context.setBlockState(1, 1, 3, Blocks.GLASS_PANE);
    context.setBlockState(2, 1, 1, Blocks.IRON_BARS);
    context
        .getWorld()
        .getStructureTemplateManager()
        .getTemplateOrBlank(Identifier.of(name))
        .saveFromWorld(
            context.getWorld(),
            context.getAbsolutePos(new BlockPos(0, 1, 0)),
            new Vec3i(4, 1, 4),
            false,
            null);
    context.assertTrue(
        windowsOf(context, name, BlockRotation.NONE).equals(List.of(new BlockPos(101, 64, 203))),
        "Unturned, and bars are not a window");
    context.assertTrue(
        windowsOf(context, name, BlockRotation.CLOCKWISE_90)
            .equals(List.of(new BlockPos(97, 64, 201))),
        "Clockwise");
    context.assertTrue(
        windowsOf(context, name, BlockRotation.CLOCKWISE_180)
            .equals(List.of(new BlockPos(99, 64, 197))),
        "Half turn");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aPieceOutsideTheAreaGivesNoWindows(final TestContext context) {
    final StructureTemplateManager templates = context.getWorld().getStructureTemplateManager();
    context.assertTrue(
        VaultWindows.near(
                List.of(landing(context, "heistcraft:vault/test/landing_a", BlockRotation.NONE)),
                templates,
                new BlockBox(500, 0, 500, 600, 100, 600))
            .isEmpty(),
        "A piece away from the chunk is not read");
    context.complete();
  }
}
