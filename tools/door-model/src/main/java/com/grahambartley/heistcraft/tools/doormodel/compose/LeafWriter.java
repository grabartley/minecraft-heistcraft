package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchBlockstate;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class LeafWriter {

  private static final String BLOCK_MODELS = "models/block";
  public static final String MODELS = BLOCK_MODELS + "/leaf";
  public static final String INDEXES = "door_leaves";
  public static final String GROW = "grow";
  private static final int NAME_LENGTH = 12;

  private LeafWriter() {}

  public static int write(final String style, final Map<String, Object> recipe, final Path assets) {
    final String particle = Spec.text(recipe, "particle");
    final Map<String, Map<String, Object>> pieces = new TreeMap<>();
    final Map<String, Object> sizes = new LinkedHashMap<>();
    final boolean hinged = LeafComposer.hinged(recipe);
    final LeafFrame frame = LeafFrame.of(recipe);
    final double front = LeafComposer.front(recipe);
    String wholeLeaf = null;
    for (final LeafSize size : frame.sizes()) {
      final List<Map<String, Object>> cubes = LeafComposer.compose(recipe, size);
      final List<String> left = new ArrayList<>();
      final List<String> right = new ArrayList<>();
      for (int row = 0; row < size.height(); row++) {
        for (int column = 0; column < size.width(); column++) {
          final LeafCells.Piece piece =
              LeafCells.piece(
                  cubes, frame, front, size.width(), size.height(), column, row, particle, hinged);
          left.add(named(pieces, piece.left()));
          piece.right().ifPresent(model -> right.add(named(pieces, model)));
        }
      }
      if (size.width() == 1 && size.height() == 1) {
        wholeLeaf = left.get(0);
      }
      final Map<String, Object> hinges = new LinkedHashMap<>();
      hinges.put("left", left);
      if (hinged) {
        hinges.put("right", right);
      }
      if (LeafComposer.hasFlap(recipe)) {
        hinges.put(LeafComposer.FLAP, flaps(pieces, recipe, size, particle, hinged));
      }
      final LeafGrowth growth = LeafComposer.growth(recipe, size);
      if (!growth.rows().seams().isEmpty() || !growth.columns().seams().isEmpty()) {
        hinges.put(GROW, grow(pieces, recipe, size, growth, particle, hinged));
      }
      sizes.put(size.id(), hinges);
    }
    final Path folder = assets.resolve(MODELS).resolve(style);
    clear(folder);
    pieces.forEach((name, model) -> BlockModels.write(folder.resolve(name + ".json"), model));
    final Map<String, Object> index = new LinkedHashMap<>();
    index.put("sizes", sizes);
    if (!hinged) {
      index.put(LeafComposer.HINGED, false);
    }
    if (DyedLeaves.dyed(recipe)) {
      DyedLeaves.write(style, recipe, pieces, folder);
      index.put(DyedLeaves.KEY, DyedLeaves.COLOURS);
    }
    BlockModels.write(assets.resolve(INDEXES).resolve(style + ".json"), index);
    BlockModels.write(
        assets.resolve(BLOCK_MODELS).resolve(style + ".json"),
        Map.of("textures", Map.of("particle", particle)));
    if (frame == LeafFrame.FLAT) {
      HatchModels.write(style, particle, Spec.child(recipe, "rail"), wholeLeaf, assets);
      BlockModels.writeIndented(blockstate(assets, style), HatchBlockstate.composed(style));
    } else {
      BlockModels.writeIndented(
          blockstate(assets, style),
          Map.of("variants", Map.of("", Map.of("model", "heistcraft:block/" + style))));
    }
    return pieces.size();
  }

  private static Path blockstate(final Path assets, final String style) {
    return assets.resolve("blockstates").resolve(style + ".json");
  }

  private static Map<String, Object> flaps(
      final Map<String, Map<String, Object>> pieces,
      final Map<String, Object> recipe,
      final LeafSize size,
      final String particle,
      final boolean hinged) {
    final List<Object> left = new ArrayList<>();
    final List<Object> right = new ArrayList<>();
    for (int column = 0; column < size.width(); column++) {
      final LeafCells.Piece piece =
          LeafCells.piece(
              LeafComposer.flapped(recipe, size, column),
              LeafFrame.of(recipe),
              LeafComposer.front(recipe),
              size.width(),
              size.height(),
              column,
              0,
              particle,
              hinged);
      left.add(named(pieces, piece.left()));
      piece.right().ifPresent(model -> right.add(named(pieces, model)));
    }
    final Map<String, Object> hinges = new LinkedHashMap<>();
    hinges.put("left", left);
    if (hinged) {
      hinges.put("right", right);
    }
    return hinges;
  }

  private static Map<String, Object> grow(
      final Map<String, Map<String, Object>> pieces,
      final Map<String, Object> recipe,
      final LeafSize size,
      final LeafGrowth growth,
      final String particle,
      final boolean hinged) {
    final LeafFrame frame = LeafFrame.of(recipe);
    final double front = LeafComposer.front(recipe);
    final Map<String, Object> left = new TreeMap<>();
    final Map<String, Object> right = new TreeMap<>();
    for (final OptionalInt row : seams(growth.rows())) {
      for (final OptionalInt column : seams(growth.columns())) {
        if (row.isEmpty() && column.isEmpty()) {
          continue;
        }
        final OptionalInt rowStretch = stretch(row, growth.rows());
        final OptionalInt columnStretch = stretch(column, growth.columns());
        final List<Map<String, Object>> cubes =
            LeafComposer.grown(recipe, size, rowStretch, columnStretch);
        final int width = size.width() + (columnStretch.isPresent() ? 1 : 0);
        final int height = size.height() + (rowStretch.isPresent() ? 1 : 0);
        for (final int cellRow : cells(row, growth.rows(), size.height())) {
          for (final int cellColumn : cells(column, growth.columns(), size.width())) {
            final LeafCells.Piece piece =
                LeafCells.piece(
                    cubes, frame, front, width, height, cellColumn, cellRow, particle, hinged);
            final String key = token(column, cellColumn) + "," + token(row, cellRow);
            left.put(key, named(pieces, piece.left()));
            piece.right().ifPresent(model -> right.put(key, named(pieces, model)));
          }
        }
      }
    }
    final Map<String, Object> grow = new LinkedHashMap<>();
    grow.put("rows", growth.rows().seams());
    grow.put("columns", growth.columns().seams());
    grow.put("left", left);
    if (hinged) {
      grow.put("right", right);
    }
    return grow;
  }

  private static List<OptionalInt> seams(final LeafGrowth.Axis axis) {
    final List<OptionalInt> seams = new ArrayList<>();
    seams.add(OptionalInt.empty());
    axis.all().forEach(seam -> seams.add(OptionalInt.of(seam)));
    return seams;
  }

  private static OptionalInt stretch(final OptionalInt seam, final LeafGrowth.Axis axis) {
    return axis.repeats() ? OptionalInt.empty() : seam;
  }

  private static List<Integer> cells(
      final OptionalInt seam, final LeafGrowth.Axis axis, final int count) {
    if (seam.isPresent()) {
      return List.of(axis.cell(seam.getAsInt()));
    }
    return IntStream.range(0, count).boxed().toList();
  }

  private static String token(final OptionalInt seam, final int cell) {
    return seam.isPresent() ? "g" + seam.getAsInt() : Integer.toString(cell);
  }

  static String named(
      final Map<String, Map<String, Object>> pieces, final Map<String, Object> model) {
    final String name = name(JsonWriter.compact(model));
    pieces.put(name, model);
    return name;
  }

  static String name(final String text) {
    try {
      final byte[] digest =
          MessageDigest.getInstance("SHA-1").digest(text.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest).substring(0, NAME_LENGTH);
    } catch (final NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  private static void clear(final Path folder) {
    if (!Files.isDirectory(folder)) {
      return;
    }
    try (Stream<Path> files = Files.walk(folder)) {
      for (final Path file : files.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(file);
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
