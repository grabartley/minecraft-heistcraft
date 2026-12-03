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

public record VaultGround(
    VaultApproachSpec entrance, boolean dry, int maxRise, int spacing, Optional<Integer> maxLift) {

  private static final int WIDEST_SPACING = 16;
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
                          .forGetter(VaultGround::maxRise),
                      Codec.intRange(1, WIDEST_SPACING)
                          .optionalFieldOf("spacing", 8)
                          .forGetter(VaultGround::spacing),
                      Codec.intRange(0, STEEPEST_RISE)
                          .optionalFieldOf("max_lift")
                          .forGetter(VaultGround::maxLift))
                  .apply(instance, VaultGround::new));

  public record Column(int surface, int floor) {

    public boolean underWater() {
      return surface > floor;
    }
  }

  public boolean allowsLift(final int lift) {
    return maxLift.map(limit -> Math.abs(lift) <= limit).orElse(true);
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

  private List<Integer> steps(final int min, final int max) {
    final List<Integer> steps = new ArrayList<>();
    for (int v = min; v < max; v += spacing) {
      steps.add(v);
    }
    steps.add(max);
    return steps;
  }

  public Optional<Structure.StructurePosition> settle(
      final Structure.Context context, final Structure.StructurePosition position) {
    final StructurePiecesCollector collector = position.generate();
    final List<StructurePiece> pieces = collector.toList().pieces();
    for (final StructurePiece piece : pieces) {
      final Optional<VaultApproach> door = entrance.on(piece);
      if (door.isPresent()) {
        final VaultDoorstep step = new VaultDoorstep(door.get().floor(), door.get().out());
        final int lift =
            step.lift(height(context, step.outside(), Heightmap.Type.WORLD_SURFACE_WG));
        if (!allowsLift(lift)) {
          return Optional.empty();
        }
        pieces.forEach(each -> each.translate(0, lift, 0));
        return fits(context, piece.getBoundingBox(), step.outside())
            ? Optional.of(
                new Structure.StructurePosition(
                    position.position().up(lift), Either.right(collector)))
            : Optional.empty();
      }
    }
    return Optional.empty();
  }

  private boolean fits(
      final Structure.Context context, final BlockBox box, final ColumnPos outside) {
    return accepts(
        samples(box, outside).stream()
            .map(
                point ->
                    new Column(
                        height(context, point, Heightmap.Type.WORLD_SURFACE_WG),
                        height(context, point, Heightmap.Type.OCEAN_FLOOR_WG))));
  }

  private static int height(
      final Structure.Context context, final ColumnPos point, final Heightmap.Type type) {
    return context
        .chunkGenerator()
        .getHeight(point.x(), point.z(), type, context.world(), context.noiseConfig());
  }
}
