package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultClear;
import com.grahambartley.heistcraft.vault.world.VaultDoor;
import com.grahambartley.heistcraft.vault.world.VaultSiting;
import com.grahambartley.heistcraft.vault.world.VaultSteps;
import com.grahambartley.heistcraft.vault.world.VaultThreshold;
import com.grahambartley.heistcraft.vault.world.VaultWindows;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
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

public final class VaultSitingGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;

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
  public void aDoorTurnsWithItsPiece(final TestContext context) {
    final VaultDoor spec = new VaultDoor("/landing_", 3, 1, 7, Direction.NORTH);
    final String name = "heistcraft:vault/test/landing_a";
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.NONE))
            .equals(Optional.of(new VaultThreshold(new BlockPos(103, 65, 207), Direction.NORTH))),
        "Unturned");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.CLOCKWISE_90))
            .equals(Optional.of(new VaultThreshold(new BlockPos(93, 65, 203), Direction.EAST))),
        "Clockwise");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.CLOCKWISE_180))
            .equals(Optional.of(new VaultThreshold(new BlockPos(97, 65, 193), Direction.SOUTH))),
        "Half turn");
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.COUNTERCLOCKWISE_90))
            .equals(Optional.of(new VaultThreshold(new BlockPos(107, 65, 197), Direction.WEST))),
        "Counterclockwise");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aDoorIgnoresOtherPieces(final TestContext context) {
    final VaultDoor spec = new VaultDoor("/landing_", 3, 1, 7, Direction.NORTH);
    final String name = "heistcraft:vault/test/hall_a";
    context.assertTrue(
        spec.on(landing(context, name, BlockRotation.NONE)).isEmpty(), "A hall has no landing");
    context.complete();
  }

  private static final VaultSiting GROUND =
      new VaultSiting(
          Optional.of(new VaultDoor("/landing_", 3, 1, 7, Direction.NORTH)),
          true,
          6,
          List.of(),
          0,
          List.of());
  private static final ColumnPos OUTSIDE_THE_DOOR = new ColumnPos(103, 206);
  private static final int DOOR_GROUND = 70;

  private static Structure.StructurePosition placed(final PoolStructurePiece piece) {
    final StructurePiecesCollector collector = new StructurePiecesCollector();
    collector.addPiece(piece);
    return new Structure.StructurePosition(new BlockPos(100, 64, 200), Either.right(collector));
  }

  private static Optional<Structure.StructurePosition> settled(
      final TestContext context, final String name, final VaultSiting.Heights heights) {
    return GROUND.settle(
        placed(landing(context, name, BlockRotation.NONE)), ground(heights, OPEN), NO_WINDOWS);
  }

  private static final VaultSiting.Solid OPEN = (x, y, z) -> false;
  private static final VaultSiting.Windows NO_WINDOWS = pieces -> List.of();

  private static VaultSiting.Ground ground(
      final VaultSiting.Heights heights, final VaultSiting.Solid solid) {
    return new VaultSiting.Ground() {
      @Override
      public int at(final ColumnPos point, final Heightmap.Type type) {
        return heights.at(point, type);
      }

      @Override
      public boolean at(final int x, final int y, final int z) {
        return solid.at(x, y, z);
      }

      @Override
      public int bottomY() {
        return -64;
      }
    };
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aDoorGetsStepsDownToTheGround(final TestContext context) {
    final VaultSiting doors =
        new VaultSiting(
            Optional.empty(),
            true,
            6,
            List.of(new VaultDoor("/landing_", 3, 1, 7, Direction.NORTH)),
            0,
            List.of());
    final List<StructurePiece> laid =
        doors
            .settle(
                placed(landing(context, "heistcraft:vault/test/landing_a", BlockRotation.NONE)),
                ground((point, type) -> DOOR_GROUND, (x, y, z) -> y <= 60),
                NO_WINDOWS)
            .orElseThrow()
            .generate()
            .toList()
            .pieces();
    context.assertTrue(laid.size() == 2, "The landing gains one piece of steps");
    context.assertTrue(
        laid.get(1) instanceof VaultSteps steps && !steps.steps().isEmpty(),
        "The steps lead down to the ground");
    final List<StructurePiece> level =
        doors
            .settle(
                placed(landing(context, "heistcraft:vault/test/landing_a", BlockRotation.NONE)),
                ground((point, type) -> DOOR_GROUND, (x, y, z) -> y <= 65),
                NO_WINDOWS)
            .orElseThrow()
            .generate()
            .toList()
            .pieces();
    context.assertTrue(level.size() == 1, "A door level with the ground needs no steps");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aShallowVaultRoomIsRefused(final TestContext context) {
    final VaultSiting covered = new VaultSiting(Optional.empty(), true, 6, List.of(), 3, List.of());
    final String room = "heistcraft:vault/test/vault_room_a";
    final int roof = landing(context, room, BlockRotation.NONE).getBoundingBox().getMaxY();
    context.assertTrue(
        covered
            .settle(
                placed(landing(context, room, BlockRotation.NONE)),
                ground((point, type) -> roof + 3, OPEN),
                NO_WINDOWS)
            .isEmpty(),
        "Three blocks over the roof is too thin");
    context.assertTrue(
        covered
            .settle(
                placed(landing(context, room, BlockRotation.NONE)),
                ground((point, type) -> roof + 4, OPEN),
                NO_WINDOWS)
            .isPresent(),
        "Four blocks over the roof covers it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aWindowAgainstTheGroundIsRefused(final TestContext context) {
    final VaultSiting covered = new VaultSiting(Optional.empty(), true, 6, List.of(), 3, List.of());
    final BlockPos window = new BlockPos(100, 64, 200);
    final VaultSiting.Windows one = pieces -> List.of(window);
    final String hall = "heistcraft:vault/test/hall_a";
    context.assertTrue(
        covered
            .settle(
                placed(landing(context, hall, BlockRotation.NONE)),
                ground((point, type) -> window.getY() + 1, OPEN),
                one)
            .isEmpty(),
        "Ground above a window is refused");
    context.assertTrue(
        covered
            .settle(
                placed(landing(context, hall, BlockRotation.NONE)),
                ground((point, type) -> window.getY(), OPEN),
                one)
            .isPresent(),
        "Ground below a window is kept");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void groundRisingOverAClearPieceIsRefused(final TestContext context) {
    final VaultSiting clear =
        new VaultSiting(
            Optional.empty(), true, 6, List.of(), 0, List.of(new VaultClear("/hall_", 2)));
    final String hall = "heistcraft:vault/test/hall_a";
    context.assertTrue(
        clear
            .settle(
                placed(landing(context, hall, BlockRotation.NONE)),
                ground((point, type) -> 3, OPEN),
                NO_WINDOWS)
            .isEmpty(),
        "Ground three over the hall's base is refused");
    context.assertTrue(
        clear
            .settle(
                placed(landing(context, hall, BlockRotation.NONE)),
                ground((point, type) -> 2, OPEN),
                NO_WINDOWS)
            .isPresent(),
        "Ground two over the hall's base is kept");
    context.complete();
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
        GROUND.entrance().orElseThrow().on(piece).orElseThrow().floor().getY() == DOOR_GROUND - 1,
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
