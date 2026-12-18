package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.util.math.random.CheckedRandom;

public final class VaultBasinPlan {

  private static final double EDGE_SCALE = 1.0 / 14.0;
  private static final double DEPTH_OFFSET = 4096.0;
  private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

  public static final Codec<VaultBasinPlan> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("sea").forGetter(plan -> plan.sea),
                      Registries.BLOCK.getCodec().fieldOf("fluid").forGetter(plan -> plan.fluid),
                      Codec.LONG.fieldOf("seed").forGetter(plan -> plan.seed),
                      Shape.CODEC.fieldOf("shape").forGetter(plan -> plan.shape),
                      BlockBox.CODEC.listOf().fieldOf("body").forGetter(plan -> plan.body),
                      BlockBox.CODEC.listOf().fieldOf("shore").forGetter(plan -> plan.shore))
                  .apply(instance, VaultBasinPlan::new));

  public record Shape(int margin, int spread, int depth, int headroom, int shoreGap) {

    private static final int WIDEST = 16;

    public static final Codec<Shape> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.intRange(0, WIDEST).fieldOf("margin").forGetter(Shape::margin),
                        Codec.intRange(0, WIDEST).fieldOf("spread").forGetter(Shape::spread),
                        Codec.intRange(1, WIDEST).fieldOf("depth").forGetter(Shape::depth),
                        Codec.intRange(1, WIDEST).fieldOf("headroom").forGetter(Shape::headroom),
                        Codec.intRange(0, WIDEST).fieldOf("shore_gap").forGetter(Shape::shoreGap))
                    .apply(instance, Shape::new));

    int reach() {
      return margin + spread;
    }
  }

  record Column(int floor, int top, BlockState bed) {

    static final Column NONE = new Column(0, -1, null);

    boolean open() {
      return top >= floor;
    }

    boolean lavaAt(final int y, final int sea) {
      return open() && y >= floor && y <= sea;
    }

    int lowest() {
      return bed == null ? floor : floor - 1;
    }
  }

  private final int sea;
  private final Block fluid;
  private final long seed;
  private final Shape shape;
  private final List<BlockBox> body;
  private final List<BlockBox> shore;
  private final BlockBox box;
  private final SimplexNoiseSampler noise;
  private final Map<Long, Column> columns = new ConcurrentHashMap<>();
  private final Map<Long, Integer> banks = new ConcurrentHashMap<>();

  public VaultBasinPlan(
      final int sea,
      final Block fluid,
      final long seed,
      final Shape shape,
      final List<BlockBox> body,
      final List<BlockBox> shore) {
    this.sea = sea;
    this.fluid = fluid;
    this.seed = seed;
    this.shape = shape;
    this.body = List.copyOf(body);
    this.shore = List.copyOf(shore);
    this.box = around(sea, shape, this.body);
    this.noise = new SimplexNoiseSampler(new CheckedRandom(seed));
  }

  private static BlockBox around(final int sea, final Shape shape, final List<BlockBox> body) {
    final BlockBox all = BlockBox.encompass(body).orElseThrow();
    final int banked = shape.reach() + 1;
    return new BlockBox(
        all.getMinX() - banked,
        sea - shape.depth(),
        all.getMinZ() - banked,
        all.getMaxX() + banked,
        sea + shape.headroom(),
        all.getMaxZ() + banked);
  }

  public BlockBox box() {
    return box;
  }

  public boolean holds(final BlockPos pos, final VaultColumns terrain) {
    if (!box.contains(pos)) {
      return false;
    }
    final Column column = column(pos.getX(), pos.getZ(), terrain);
    return column.open() && pos.getY() >= column.lowest() && pos.getY() <= column.top()
        || isBank(pos.getX(), pos.getY(), pos.getZ(), terrain);
  }

  public void place(
      final BlockBox chunkBox,
      final VaultColumns terrain,
      final BiConsumer<BlockPos, BlockState> set) {
    final BlockPos.Mutable pos = new BlockPos.Mutable();
    for (int x = Math.max(chunkBox.getMinX(), box.getMinX());
        x <= Math.min(chunkBox.getMaxX(), box.getMaxX());
        x++) {
      for (int z = Math.max(chunkBox.getMinZ(), box.getMinZ());
          z <= Math.min(chunkBox.getMaxZ(), box.getMaxZ());
          z++) {
        final Column column = column(x, z, terrain);
        if (column.open()) {
          fill(pos, x, z, column, set);
        }
        for (int y = deepest(); y <= sea; y++) {
          if (isBank(x, y, z, terrain)) {
            set.accept(pos.set(x, y, z), terrain.at(x, y, z));
          }
        }
      }
    }
  }

  private void fill(
      final BlockPos.Mutable pos,
      final int x,
      final int z,
      final Column column,
      final BiConsumer<BlockPos, BlockState> set) {
    if (column.bed() != null) {
      set.accept(pos.set(x, column.floor() - 1, z), column.bed());
    }
    final BlockState lava = fluid.getDefaultState();
    for (int y = column.floor(); y <= sea; y++) {
      set.accept(pos.set(x, y, z), lava);
    }
    for (int y = sea + 1; y <= column.top(); y++) {
      set.accept(pos.set(x, y, z), Blocks.AIR.getDefaultState());
    }
  }

  private int deepest() {
    return sea - shape.depth() + 1;
  }

  private boolean isBank(final int x, final int y, final int z, final VaultColumns terrain) {
    return y >= deepest() && y <= sea && (bankMask(x, z, terrain) & (1 << (y - deepest()))) != 0;
  }

  private int bankMask(final int x, final int z, final VaultColumns terrain) {
    return banks.computeIfAbsent(ColumnPos.pack(x, z), key -> banksOf(x, z, terrain));
  }

  private int banksOf(final int x, final int z, final VaultColumns terrain) {
    final Column own = column(x, z, terrain);
    final int below = own.open() ? own.lowest() - 1 : sea;
    int mask = 0;
    for (int y = deepest(); y <= below; y++) {
      if (isSolid(terrain.at(x, y, z)) && besideLava(x, y, z, terrain)) {
        mask |= 1 << (y - deepest());
      }
    }
    return mask;
  }

  private boolean besideLava(final int x, final int y, final int z, final VaultColumns terrain) {
    for (final int[] side : SIDES) {
      if (column(x + side[0], z + side[1], terrain).lavaAt(y, sea)) {
        return true;
      }
    }
    return false;
  }

  Column column(final int x, final int z, final VaultColumns terrain) {
    return columns.computeIfAbsent(ColumnPos.pack(x, z), key -> plan(x, z, terrain));
  }

  private Column plan(final int x, final int z, final VaultColumns terrain) {
    final double distance = distanceToBody(x, z);
    final double reach = shape.margin() + shape.spread() * unit(x * EDGE_SCALE, z * EDGE_SCALE);
    if (distance > reach || nearShore(x, z)) {
      return Column.NONE;
    }
    final int top = sea + shape.headroom();
    if (isSolid(terrain.at(x, top, z)) && isSolid(terrain.at(x, top + 1, z))) {
      return Column.NONE;
    }
    final double inland = reach <= 0 ? 1 : MathHelper.clamp(1 - distance / reach, 0, 1);
    final double ripple = unit(x * EDGE_SCALE + DEPTH_OFFSET, z * EDGE_SCALE + DEPTH_OFFSET);
    final int depth = 1 + (int) Math.round((shape.depth() - 1) * inland * (0.5 + 0.5 * ripple));
    final int floor = sea - depth + 1;
    final BlockState below = terrain.at(x, floor - 1, z);
    return new Column(floor, top, isSolid(below) ? below : null);
  }

  private double unit(final double x, final double z) {
    return (noise.sample(x, z) + 1) / 2;
  }

  private double distanceToBody(final int x, final int z) {
    double nearest = Double.MAX_VALUE;
    for (final BlockBox piece : body) {
      final int dx = Math.max(Math.max(piece.getMinX() - x, 0), x - piece.getMaxX());
      final int dz = Math.max(Math.max(piece.getMinZ() - z, 0), z - piece.getMaxZ());
      nearest = Math.min(nearest, Math.sqrt((double) dx * dx + (double) dz * dz));
    }
    return nearest;
  }

  private boolean nearShore(final int x, final int z) {
    return shore.stream()
        .anyMatch(
            piece ->
                x >= piece.getMinX() - shape.shoreGap()
                    && x <= piece.getMaxX() + shape.shoreGap()
                    && z >= piece.getMinZ() - shape.shoreGap()
                    && z <= piece.getMaxZ() + shape.shoreGap());
  }

  private static boolean isSolid(final BlockState state) {
    return !state.isAir() && state.getFluidState().isEmpty();
  }
}
