package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;

public record VaultFooting(int y, Block block, int reach, Optional<Body> body) {

  private static final int WIDEST_REACH = 64;
  private static final int[][] CORNERS = {{0, 0}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

  public record Body(List<String> shore, Optional<VaultBasinPlan.Shape> basin) {

    public static final Codec<Body> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.STRING
                            .listOf()
                            .optionalFieldOf("shore", List.of())
                            .forGetter(Body::shore),
                        VaultBasinPlan.Shape.CODEC.optionalFieldOf("basin").forGetter(Body::basin))
                    .apply(instance, Body::new));

    boolean holds(final StructurePiece piece) {
      return piece instanceof PoolStructurePiece
          && shore.stream().noneMatch(name -> VaultAdoption.isPiece(piece, name));
    }

    boolean isShore(final StructurePiece piece) {
      return piece instanceof VaultSteps || piece instanceof PoolStructurePiece && !holds(piece);
    }
  }

  public static final Codec<VaultFooting> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("y").forGetter(VaultFooting::y),
                      Registries.BLOCK.getCodec().fieldOf("block").forGetter(VaultFooting::block),
                      Codec.intRange(0, WIDEST_REACH)
                          .optionalFieldOf("reach", 0)
                          .forGetter(VaultFooting::reach),
                      Body.CODEC.optionalFieldOf("body").forGetter(VaultFooting::body))
                  .apply(instance, VaultFooting::new));

  public boolean standsAt(
      final ChunkGenerator generator,
      final HeightLimitView world,
      final NoiseConfig noise,
      final int x,
      final int z) {
    for (final int[] corner : CORNERS) {
      final int sampleX = x + corner[0] * reach;
      final int sampleZ = z + corner[1] * reach;
      if (!generator.getColumnSample(sampleX, sampleZ, world, noise).getState(y).isOf(block)) {
        return false;
      }
    }
    return true;
  }

  public boolean carries(final List<StructurePiece> pieces, final VaultColumns blocks) {
    return body.map(
            whole ->
                pieces.stream()
                    .filter(whole::holds)
                    .allMatch(piece -> standsOver(piece.getBoundingBox(), blocks)))
        .orElse(true);
  }

  public Optional<VaultBasin> basinUnder(final List<StructurePiece> pieces, final long seed) {
    return body.flatMap(
        whole -> {
          final List<BlockBox> held = boxesOf(pieces, whole::holds);
          return held.isEmpty()
              ? Optional.empty()
              : whole
                  .basin()
                  .map(
                      shape ->
                          new VaultBasin(
                              new VaultBasinPlan(
                                  y, block, seed, shape, held, boxesOf(pieces, whole::isShore))));
        });
  }

  private static List<BlockBox> boxesOf(
      final List<StructurePiece> pieces, final Predicate<StructurePiece> kept) {
    return pieces.stream().filter(kept).map(StructurePiece::getBoundingBox).toList();
  }

  boolean standsOver(final BlockBox box, final VaultColumns blocks) {
    return VaultClear.columns(box).stream()
        .allMatch(point -> blocks.at(point.x(), y, point.z()).isOf(block));
  }
}
