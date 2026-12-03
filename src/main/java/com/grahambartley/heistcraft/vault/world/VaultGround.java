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
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;

public record VaultGround(VaultApproachSpec entrance, boolean dry, int maxRise) {

  private static final int SPACING = 8;
  private static final int STEEPEST_RISE = 64;

  public static final Codec<VaultGround> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      VaultApproachSpec.CODEC.fieldOf("entrance").forGetter(VaultGround::entrance),
                      Codec.BOOL.optionalFieldOf("dry", true).forGetter(VaultGround::dry),
                      Codec.intRange(0, STEEPEST_RISE)
                          .fieldOf("max_rise")
                          .forGetter(VaultGround::maxRise))
                  .apply(instance, VaultGround::new));

  public record Column(int surface, int floor) {

    public boolean underWater() {
      return surface > floor;
    }
  }

  @FunctionalInterface
  public interface Heights {

    int at(ColumnPos point, Heightmap.Type type);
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

  public List<ColumnPos> samples(final BlockBox box, final ColumnPos outside) {
    final List<ColumnPos> points = new ArrayList<>();
    points.add(outside);
    for (final int x : steps(box.getMinX(), box.getMaxX())) {
      for (final int z : steps(box.getMinZ(), box.getMaxZ())) {
        points.add(new ColumnPos(x, z));
      }
    }
    return points;
  }

  private static List<Integer> steps(final int min, final int max) {
    final List<Integer> steps = new ArrayList<>();
    for (int v = min; v < max; v += SPACING) {
      steps.add(v);
    }
    steps.add(max);
    return steps;
  }

  public Optional<Structure.StructurePosition> settle(
      final Structure.Context context, final Structure.StructurePosition position) {
    return settle(
        position,
        (point, type) ->
            context
                .chunkGenerator()
                .getHeight(point.x(), point.z(), type, context.world(), context.noiseConfig()));
  }

  public Optional<Structure.StructurePosition> settle(
      final Structure.StructurePosition position, final Heights heights) {
    final StructurePiecesCollector collector = position.generate();
    final List<StructurePiece> pieces = collector.toList().pieces();
    for (final StructurePiece piece : pieces) {
      final Optional<VaultApproach> door = entrance.on(piece);
      if (door.isPresent()) {
        final ColumnPos outside = door.get().outside();
        final int lift = door.get().lift(heights.at(outside, Heightmap.Type.WORLD_SURFACE_WG));
        pieces.forEach(each -> each.translate(0, lift, 0));
        return fits(heights, piece.getBoundingBox(), outside)
            ? Optional.of(
                new Structure.StructurePosition(
                    position.position().up(lift), Either.right(collector)))
            : Optional.empty();
      }
    }
    return Optional.empty();
  }

  private boolean fits(final Heights heights, final BlockBox box, final ColumnPos outside) {
    return accepts(
        samples(box, outside).stream()
            .map(
                point ->
                    new Column(
                        heights.at(point, Heightmap.Type.WORLD_SURFACE_WG),
                        heights.at(point, Heightmap.Type.OCEAN_FLOOR_WG))));
  }
}
