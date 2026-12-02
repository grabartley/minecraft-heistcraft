package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gametest.audit.BlockShape;
import com.grahambartley.heistcraft.gametest.audit.ShapeBook;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.state.property.Property;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.EmptyBlockView;

public final class ShapeBookGameTest implements FabricGameTest {

  private static final String BATCH = "shape-book";
  private static final String FOLDER = "structure";
  private static final double SIXTEENTHS = 16.0;
  private static final int SHOWN = 8;
  private static final ShapeBook BOOK = new ShapeBook();

  private static Set<BlockState> shippedStates(final TestContext context) {
    final Set<BlockState> states = new HashSet<>();
    final Map<Identifier, Resource> found =
        context
            .getWorld()
            .getServer()
            .getResourceManager()
            .findResources(
                FOLDER,
                id -> id.getNamespace().equals(HeistCraft.MOD_ID) && id.getPath().endsWith(".nbt"));
    found.values().forEach(resource -> states.addAll(paletteOf(resource)));
    return states;
  }

  private static List<BlockState> paletteOf(final Resource resource) {
    try (InputStream in = resource.getInputStream()) {
      final NbtCompound template = NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes());
      final List<BlockState> states = new ArrayList<>();
      for (final NbtElement element : template.getList("palette", NbtElement.COMPOUND_TYPE)) {
        states.add(state((NbtCompound) element));
      }
      return states;
    } catch (final IOException failure) {
      throw new IllegalStateException("Cannot read a template", failure);
    }
  }

  private static BlockState state(final NbtCompound entry) {
    final Block block = Registries.BLOCK.get(Identifier.of(entry.getString("Name")));
    BlockState state = block.getDefaultState();
    final NbtCompound properties = entry.getCompound("Properties");
    for (final String key : properties.getKeys()) {
      state = with(state, block.getStateManager().getProperty(key), properties.getString(key));
    }
    return state;
  }

  private static <T extends Comparable<T>> BlockState with(
      final BlockState state, final Property<T> property, final String value) {
    return property.parse(value).map(parsed -> state.with(property, parsed)).orElse(state);
  }

  private static <T extends Comparable<T>> String valueOf(
      final BlockState state, final Property<T> property) {
    return property.name(state.get(property));
  }

  private static Map<String, String> properties(final BlockState state) {
    final Map<String, String> found = new TreeMap<>();
    state
        .getProperties()
        .forEach(property -> found.put(property.getName(), valueOf(state, property)));
    return found;
  }

  private static VoxelShape tableShape(final BlockState state) {
    final BlockShape shape =
        BOOK.cell(Registries.BLOCK.getId(state.getBlock()).toString(), properties(state)).shape();
    VoxelShape built = VoxelShapes.empty();
    for (int box = 0; box < shape.boxes(); box++) {
      built =
          VoxelShapes.union(
              built,
              VoxelShapes.cuboid(
                  shape.minX(box) / SIXTEENTHS,
                  shape.minY(box) / SIXTEENTHS,
                  shape.minZ(box) / SIXTEENTHS,
                  shape.maxX(box) / SIXTEENTHS,
                  shape.maxY(box) / SIXTEENTHS,
                  shape.maxZ(box) / SIXTEENTHS));
    }
    return built;
  }

  private static boolean matches(final BlockState state) {
    final VoxelShape real =
        state.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN, ShapeContext.absent());
    return !VoxelShapes.matchesAnywhere(real, tableShape(state), BooleanBiFunction.NOT_SAME);
  }

  private static List<String> firstFew(final List<String> wrong) {
    return wrong.subList(0, Math.min(wrong.size(), SHOWN));
  }

  private static List<BlockState> variants(final BlockState state) {
    final List<BlockState> all = new ArrayList<>();
    for (final BlockRotation rotation : BlockRotation.values()) {
      all.add(state.rotate(rotation));
    }
    return all;
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void theShapeTableMatchesTheGameForEveryShippedState(final TestContext context) {
    final List<String> wrong = new ArrayList<>();
    for (final BlockState state : shippedStates(context)) {
      for (final BlockState turned : variants(state)) {
        if (!matches(turned)) {
          wrong.add(turned.toString());
        }
      }
    }
    context.assertTrue(wrong.isEmpty(), "The shape table is wrong for " + firstFew(wrong));
    context.complete();
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void theTableTurnsAStateTheWayTheGameDoes(final TestContext context) {
    final List<String> wrong = new ArrayList<>();
    for (final BlockState state : shippedStates(context)) {
      for (int turns = 1; turns < BlockRotation.values().length; turns++) {
        final BlockState turned = state.rotate(BlockRotation.values()[turns]);
        final BlockShape table =
            BOOK.cell(Registries.BLOCK.getId(state.getBlock()).toString(), properties(state), turns)
                .shape();
        final BlockShape game =
            BOOK.cell(Registries.BLOCK.getId(turned.getBlock()).toString(), properties(turned))
                .shape();
        if (table.boxes() != game.boxes() || table.top() != game.top()) {
          wrong.add(state + " turned " + turns);
        }
      }
    }
    context.assertTrue(wrong.isEmpty(), "The table turns these wrongly: " + firstFew(wrong));
    context.complete();
  }
}
