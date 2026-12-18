package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.util.math.random.CheckedRandom;
import net.minecraft.world.EmptyBlockView;

public final class VaultBasinPlan {

  private static final double EDGE_SCALE = 1.0 / 14.0;
  private static final double DEPTH_OFFSET = 4096.0;
  private static final int HIGHEST_CLEAR = 96;
  private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  private static final int[][] SUPPORTS = {
    {0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}
  };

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

  record Column(int floor, int top, int ceiling, boolean sealed) {

    static final Column NONE = new Column(0, -1, -1, false);

    boolean open() {
      return top >= floor;
    }

    boolean lavaAt(final int y, final int sea) {
      return open() && y >= floor && y <= sea;
    }

    int lowest() {
      return sealed ? floor - 1 : floor;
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

  public Predicate<BlockPos> cells(final VaultColumns terrain) {
    return new Planner(terrain)::holds;
  }

  public void place(
      final BlockBox chunkBox,
      final VaultColumns terrain,
      final VaultColumns placed,
      final BiConsumer<BlockPos, BlockState> set) {
    new Planner(terrain).place(chunkBox, placed, set);
  }

  Planner planner(final VaultColumns terrain) {
    return new Planner(terrain);
  }

  final class Planner {

    private final VaultColumns terrain;
    private final Long2ObjectOpenHashMap<Column> columns = new Long2ObjectOpenHashMap<>();
    private final Long2IntOpenHashMap banks = new Long2IntOpenHashMap();

    private Planner(final VaultColumns terrain) {
      this.terrain = terrain;
    }

    boolean holds(final BlockPos pos) {
      if (!box.intersectsXZ(pos.getX(), pos.getZ(), pos.getX(), pos.getZ())) {
        return false;
      }
      final Column column = column(pos.getX(), pos.getZ());
      return column.open() && pos.getY() >= column.lowest() && pos.getY() <= column.ceiling()
          || isBank(pos.getX(), pos.getY(), pos.getZ());
    }

    void place(
        final BlockBox chunkBox,
        final VaultColumns placed,
        final BiConsumer<BlockPos, BlockState> set) {
      final BlockPos.Mutable pos = new BlockPos.Mutable();
      for (int x = Math.max(chunkBox.getMinX(), box.getMinX());
          x <= Math.min(chunkBox.getMaxX(), box.getMaxX());
          x++) {
        for (int z = Math.max(chunkBox.getMinZ(), box.getMinZ());
            z <= Math.min(chunkBox.getMaxZ(), box.getMaxZ());
            z++) {
          final Column column = column(x, z);
          if (column.open()) {
            fill(pos, x, z, column, placed, set);
          }
          for (int y = deepest(); y <= sea; y++) {
            if (isBank(x, y, z)) {
              patch(pos, x, y, z, placed, set);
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
        final VaultColumns placed,
        final BiConsumer<BlockPos, BlockState> set) {
      if (column.sealed()) {
        patch(pos, x, column.floor() - 1, z, placed, set);
      }
      final BlockState lava = fluid.getDefaultState();
      for (int y = column.floor(); y <= sea; y++) {
        set.accept(pos.set(x, y, z), lava);
      }
      for (int y = sea + 1; y <= column.top(); y++) {
        set.accept(pos.set(x, y, z), Blocks.AIR.getDefaultState());
      }
      for (int y = column.top() + 1; y <= column.ceiling(); y++) {
        if (!placed.at(x, y, z).isAir()) {
          set.accept(pos.set(x, y, z), Blocks.AIR.getDefaultState());
        }
      }
    }

    private void patch(
        final BlockPos.Mutable pos,
        final int x,
        final int y,
        final int z,
        final VaultColumns placed,
        final BiConsumer<BlockPos, BlockState> set) {
      if (placed.cell(x, y, z) == VaultStepPlan.Cell.SOLID) {
        return;
      }
      for (final int[] side : SUPPORTS) {
        final BlockState beside = placed.at(x + side[0], y + side[1], z + side[2]);
        if (isSound(beside)) {
          set.accept(pos.set(x, y, z), beside);
          return;
        }
      }
      set.accept(pos.set(x, y, z), terrain.at(x, y, z));
    }

    private boolean isBank(final int x, final int y, final int z) {
      return y >= deepest() && y <= sea && (bankMask(x, z) & (1 << (y - deepest()))) != 0;
    }

    private int bankMask(final int x, final int z) {
      final long key = ColumnPos.pack(x, z);
      if (!banks.containsKey(key)) {
        banks.put(key, banksOf(x, z));
      }
      return banks.get(key);
    }

    private int banksOf(final int x, final int z) {
      final Column own = column(x, z);
      final int below = own.open() ? own.lowest() - 1 : sea;
      int mask = 0;
      for (int y = deepest(); y <= below; y++) {
        if (terrain.cell(x, y, z) == VaultStepPlan.Cell.SOLID && besideLava(x, y, z)) {
          mask |= 1 << (y - deepest());
        }
      }
      return mask;
    }

    private boolean besideLava(final int x, final int y, final int z) {
      for (final int[] side : SIDES) {
        if (column(x + side[0], z + side[1]).lavaAt(y, sea)) {
          return true;
        }
      }
      return false;
    }

    Column column(final int x, final int z) {
      return columns.computeIfAbsent(ColumnPos.pack(x, z), key -> plan(x, z));
    }

    private Column plan(final int x, final int z) {
      final double distance = distanceToBody(x, z);
      final double reach = shape.margin() + shape.spread() * unit(x * EDGE_SCALE, z * EDGE_SCALE);
      final int top = sea + shape.headroom();
      if (distance > reach
          || nearShore(x, z)
          || terrain.cell(x, top, z) == VaultStepPlan.Cell.SOLID) {
        return Column.NONE;
      }
      final double inland = reach <= 0 ? 1 : MathHelper.clamp(1 - distance / reach, 0, 1);
      final double ripple = unit(x * EDGE_SCALE + DEPTH_OFFSET, z * EDGE_SCALE + DEPTH_OFFSET);
      final int depth = 1 + (int) Math.round((shape.depth() - 1) * inland * (0.5 + 0.5 * ripple));
      final int floor = sea - depth + 1;
      int ceiling = top;
      while (ceiling < top + HIGHEST_CLEAR
          && terrain.cell(x, ceiling + 1, z) != VaultStepPlan.Cell.SOLID) {
        ceiling++;
      }
      return new Column(
          floor, top, ceiling, terrain.cell(x, floor - 1, z) == VaultStepPlan.Cell.SOLID);
    }
  }

  private int deepest() {
    return sea - shape.depth() + 1;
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
        .anyMatch(piece -> piece.expand(shape.shoreGap()).intersectsXZ(x, z, x, z));
  }

  private static boolean isSound(final BlockState state) {
    return state.isOpaqueFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
        && !(state.getBlock() instanceof FallingBlock);
  }
}
