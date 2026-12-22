package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.ScaffoldingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.VineBlock;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.EmptyBlockView;

public final class GameCells implements CellSource {

  private static final double SIXTEENTHS = 16.0;
  private final Map<String, AuditCell> known = new ConcurrentHashMap<>();
  private final Map<BlockState, AuditCell> byState = new ConcurrentHashMap<>();

  @Override
  public AuditCell cell(
      final String block, final Map<String, String> properties, final int quarterTurns) {
    return known.computeIfAbsent(
        block + properties + quarterTurns, key -> of(state(block, properties, quarterTurns)));
  }

  private static BlockState state(
      final String name, final Map<String, String> properties, final int quarterTurns) {
    final Identifier id = Identifier.of(name);
    if (!Registries.BLOCK.containsId(id)) {
      throw new IllegalArgumentException("No block " + name);
    }
    final Block block = Registries.BLOCK.get(id);
    BlockState state = block.getDefaultState();
    for (final Map.Entry<String, String> entry : properties.entrySet()) {
      state = with(state, block.getStateManager().getProperty(entry.getKey()), entry.getValue());
    }
    return state.rotate(BlockRotation.values()[Math.floorMod(quarterTurns, 4)]);
  }

  private static <T extends Comparable<T>> BlockState with(
      final BlockState state, final Property<T> property, final String value) {
    return property == null
        ? state
        : property.parse(value).map(parsed -> state.with(property, parsed)).orElse(state);
  }

  public AuditCell of(final BlockState state) {
    return byState.computeIfAbsent(state, GameCells::measured);
  }

  private static AuditCell measured(final BlockState state) {
    return new AuditCell(
        Registries.BLOCK.getId(state.getBlock()).toString(),
        properties(state),
        shape(state),
        trait(state));
  }

  private static Map<String, String> properties(final BlockState state) {
    final Map<String, String> found = new TreeMap<>();
    for (final Property<?> property : state.getProperties()) {
      found.put(property.getName(), name(state, property));
    }
    return found;
  }

  private static <T extends Comparable<T>> String name(
      final BlockState state, final Property<T> property) {
    return property.name(state.get(property));
  }

  private static BlockShape shape(final BlockState state) {
    final List<Box> boxes =
        state
            .getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN, ShapeContext.absent())
            .getBoundingBoxes();
    final List<Double> edges = new ArrayList<>();
    for (final Box box : boxes) {
      edges.add(sixteenths(box.minX));
      edges.add(sixteenths(box.minY));
      edges.add(sixteenths(box.minZ));
      edges.add(sixteenths(box.maxX));
      edges.add(sixteenths(box.maxY));
      edges.add(sixteenths(box.maxZ));
    }
    return BlockShape.ofBoxes(edges.stream().mapToDouble(Double::doubleValue).toArray());
  }

  private static double sixteenths(final double edge) {
    return edge * SIXTEENTHS;
  }

  private static AuditCell.Trait trait(final BlockState state) {
    final Block block = state.getBlock();
    if (block instanceof LadderBlock
        || block instanceof VineBlock
        || block instanceof ScaffoldingBlock) {
      return AuditCell.Trait.CLIMBABLE;
    }
    if (state.getFluidState().getFluid() == Fluids.WATER
        || state.getFluidState().getFluid() == Fluids.FLOWING_WATER) {
      return AuditCell.Trait.WATER;
    }
    if (state.getFluidState().getFluid() == Fluids.LAVA
        || state.getFluidState().getFluid() == Fluids.FLOWING_LAVA
        || state.isOf(Blocks.FIRE)) {
      return AuditCell.Trait.HAZARD;
    }
    return AuditCell.Trait.PLAIN;
  }
}
