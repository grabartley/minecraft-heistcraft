package com.grahambartley.heistcraft.vault.world;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;

public record VaultSiting(
    Optional<VaultDoor> entrance,
    boolean dry,
    int maxRise,
    List<VaultDoor> doors,
    int cover,
    List<VaultClear> clear) {

  private static final int SPACING = 8;
  private static final int COVER_SPACING = 4;
  private static final int SKIRT = 2;
  private static final int STEEPEST_RISE = 64;
  private static final int DEEPEST_COVER = 32;

  public static final Codec<VaultSiting> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      VaultDoor.CODEC.optionalFieldOf("entrance").forGetter(VaultSiting::entrance),
                      Codec.BOOL.optionalFieldOf("dry", true).forGetter(VaultSiting::dry),
                      Codec.intRange(0, STEEPEST_RISE)
                          .optionalFieldOf("max_rise", STEEPEST_RISE)
                          .forGetter(VaultSiting::maxRise),
                      VaultDoor.CODEC
                          .listOf()
                          .optionalFieldOf("doors", List.of())
                          .forGetter(VaultSiting::doors),
                      Codec.intRange(0, DEEPEST_COVER)
                          .optionalFieldOf("cover", 0)
                          .forGetter(VaultSiting::cover),
                      VaultClear.CODEC
                          .listOf()
                          .optionalFieldOf("clear", List.of())
                          .forGetter(VaultSiting::clear))
                  .apply(instance, VaultSiting::new));

  public record Column(int surface, int floor) {

    public boolean underWater() {
      return surface > floor;
    }
  }

  @FunctionalInterface
  public interface Heights {

    int at(ColumnPos point, Heightmap.Type type);
  }

  @FunctionalInterface
  public interface Solid {

    boolean at(int x, int y, int z);
  }

  public interface Ground extends Heights, Solid, VaultStepPlan.Terrain {

    int bottomY();

    @Override
    default boolean at(final int x, final int y, final int z) {
      return cell(x, y, z) == VaultStepPlan.Cell.SOLID;
    }

    @Override
    default int surface(final int x, final int z) {
      return at(new ColumnPos(x, z), Heightmap.Type.WORLD_SURFACE_WG);
    }
  }

  @FunctionalInterface
  public interface Windows {

    List<BlockPos> near(List<StructurePiece> pieces);
  }

  public boolean accepts(final Stream<Column> columns) {
    int lowest = Integer.MAX_VALUE;
    int highest = Integer.MIN_VALUE;
    final Iterator<Column> each = columns.iterator();
    if (!each.hasNext()) {
      return false;
    }
    while (each.hasNext()) {
      final Column column = each.next();
      if (dry && column.underWater()) {
        return false;
      }
      lowest = Math.min(lowest, column.floor());
      highest = Math.max(highest, column.floor());
      if (highest - lowest > maxRise) {
        return false;
      }
    }
    return true;
  }

  public static List<ColumnPos> samples(
      final BlockBox box, final ColumnPos outside, final int spacing) {
    final List<ColumnPos> points = new ArrayList<>();
    points.add(outside);
    for (final int x : steps(box.getMinX(), box.getMaxX(), spacing)) {
      for (final int z : steps(box.getMinZ(), box.getMaxZ(), spacing)) {
        points.add(new ColumnPos(x, z));
      }
    }
    return points;
  }

  private static List<Integer> steps(final int min, final int max, final int spacing) {
    final List<Integer> steps = new ArrayList<>();
    for (int v = min; v < max; v += spacing) {
      steps.add(v);
    }
    steps.add(max);
    return steps;
  }

  public Optional<Structure.StructurePosition> settle(
      final Structure.Context context,
      final VaultColumns blocks,
      final Structure.StructurePosition position) {
    final StructureTemplateManager templates = context.structureTemplateManager();
    return settle(
        position,
        new Ground() {
          @Override
          public int at(final ColumnPos point, final Heightmap.Type type) {
            return context
                .chunkGenerator()
                .getHeight(point.x(), point.z(), type, context.world(), context.noiseConfig());
          }

          @Override
          public int bottomY() {
            return context.chunkGenerator().getMinimumY();
          }

          @Override
          public VaultStepPlan.Cell cell(final int x, final int y, final int z) {
            return blocks.cell(x, y, z);
          }
        },
        pieces -> {
          final BlockBox around =
              BlockBox.encompass(pieces.stream().map(StructurePiece::getBoundingBox).toList())
                  .orElseThrow();
          return VaultWindows.near(pieces, templates, around);
        });
  }

  public Optional<Structure.StructurePosition> settle(
      final Structure.StructurePosition position, final Ground ground, final Windows windows) {
    final StructurePiecesCollector collector = position.generate();
    final List<StructurePiece> pieces = collector.toList().pieces();
    int lift = 0;
    if (entrance.isPresent()) {
      final Optional<Lifted> lifted = meetEntrance(pieces, ground);
      if (lifted.isEmpty()) {
        return Optional.empty();
      }
      lift = lifted.get().lift();
      final int by = lift;
      pieces.forEach(each -> each.translate(0, by, 0));
      if (!accepts(
          samples(lifted.get().piece().getBoundingBox(), lifted.get().outside(), SPACING).stream()
              .map(
                  point ->
                      new Column(
                          ground.at(point, Heightmap.Type.WORLD_SURFACE_WG),
                          ground.at(point, Heightmap.Type.OCEAN_FLOOR_WG))))) {
        return Optional.empty();
      }
    }
    final Optional<List<VaultSteps>> steps = steps(pieces, ground);
    if (steps.isEmpty()
        || !standsClear(pieces, ground)
        || !roomsAreCovered(pieces, ground)
        || !windowsAreClear(pieces, ground, windows)) {
      return Optional.empty();
    }
    steps.get().forEach(collector::addPiece);
    return Optional.of(
        new Structure.StructurePosition(position.position().up(lift), Either.right(collector)));
  }

  private record Lifted(StructurePiece piece, ColumnPos outside, int lift) {}

  Optional<VaultThreshold> mainDoor(final List<StructurePiece> pieces) {
    return entrance.flatMap(
        door -> pieces.stream().flatMap(piece -> door.on(piece).stream()).findFirst());
  }

  private Optional<Lifted> meetEntrance(final List<StructurePiece> pieces, final Heights heights) {
    for (final StructurePiece piece : pieces) {
      final Optional<VaultThreshold> door = entrance.orElseThrow().on(piece);
      if (door.isPresent()) {
        final ColumnPos outside = door.get().outside();
        return Optional.of(
            new Lifted(
                piece,
                outside,
                door.get().lift(heights.at(outside, Heightmap.Type.WORLD_SURFACE_WG))));
      }
    }
    return Optional.empty();
  }

  private Optional<List<VaultSteps>> steps(final List<StructurePiece> pieces, final Ground ground) {
    final List<VaultSteps> laid = new ArrayList<>();
    for (final VaultDoor door : doors) {
      for (final StructurePiece piece : pieces) {
        final Optional<VaultThreshold> found = door.on(piece);
        if (found.isEmpty()) {
          continue;
        }
        final Optional<List<VaultStepPlan.Step>> planned =
            VaultStepPlan.plan(
                found.get(),
                door.surface(),
                piece.getBoundingBox(),
                pieces.stream()
                    .filter(other -> other != piece)
                    .map(StructurePiece::getBoundingBox)
                    .toList(),
                ground,
                ground.bottomY());
        if (planned.isEmpty()) {
          return Optional.empty();
        }
        if (!planned.get().isEmpty()) {
          laid.add(new VaultSteps(planned.get()));
        }
      }
    }
    return Optional.of(laid);
  }

  private boolean standsClear(final List<StructurePiece> pieces, final Solid solid) {
    for (final VaultClear rule : clear) {
      for (final StructurePiece piece : pieces) {
        if (rule.appliesTo(piece) && !rule.isClear(piece.getBoundingBox(), solid)) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean roomsAreCovered(final List<StructurePiece> pieces, final Heights heights) {
    if (cover == 0) {
      return true;
    }
    for (final StructurePiece piece : pieces) {
      if (VaultAdoption.isVaultRoom(piece)) {
        final BlockBox room = piece.getBoundingBox();
        final BlockBox footprint = room.expand(SKIRT, 0, SKIRT);
        for (final ColumnPos point :
            samples(
                footprint,
                new ColumnPos(footprint.getMinX(), footprint.getMinZ()),
                COVER_SPACING)) {
          if (!isInAnotherPiece(pieces, piece, point)
              && heights.at(point, Heightmap.Type.OCEAN_FLOOR_WG) <= room.getMaxY() + cover) {
            return false;
          }
        }
      }
    }
    return true;
  }

  private boolean windowsAreClear(
      final List<StructurePiece> pieces, final Heights heights, final Windows windows) {
    if (cover == 0) {
      return true;
    }
    for (final BlockPos window : windows.near(pieces)) {
      for (final Direction side : Direction.Type.HORIZONTAL) {
        final BlockPos beside = window.offset(side);
        if (pieces.stream().noneMatch(piece -> piece.getBoundingBox().contains(beside))
            && heights.at(
                    new ColumnPos(beside.getX(), beside.getZ()), Heightmap.Type.OCEAN_FLOOR_WG)
                > window.getY()) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean isInAnotherPiece(
      final List<StructurePiece> pieces, final StructurePiece room, final ColumnPos point) {
    return pieces.stream()
        .anyMatch(
            other ->
                other != room
                    && other
                        .getBoundingBox()
                        .intersectsXZ(point.x(), point.z(), point.x(), point.z()));
  }
}
