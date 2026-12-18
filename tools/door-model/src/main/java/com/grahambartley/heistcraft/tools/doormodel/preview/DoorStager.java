package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.compose.LeafIndex;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DoorStager {

  private static final String PET_FLAP = "heistcraft:block/mechanism/pet_flap";
  private static final List<Object> FLAP_PIVOT = Docs.numbers(1.5, 7.0, 8.0);
  private static final double FLAP_SWING = 45.0;
  private static final long SOUTH_TURN = 90;
  private static final long QUARTER_TURN = 90;

  private DoorStager() {}

  public static void stageWall(
      final Stage stage, final String block, final int width, final int height, final long atX) {
    final Map<String, Object> doc = BlockDoc.of(block);
    for (int column = -1; column <= width; column++) {
      for (int row = -1; row <= height; row++) {
        if (!(0 <= column && column < width && 0 <= row && row < height)) {
          stage.add(doc, 0L, Docs.numbers(atX + column * 16L, row * 16L, 0L));
        }
      }
    }
  }

  public static void stageDoor(
      final Stage stage,
      final String style,
      final int width,
      final int height,
      final long atX,
      final Opening opening,
      final boolean split,
      final CellState cellState) {
    final Optional<PanelDoors.PanelDoor> panel = Optional.ofNullable(PanelDoors.DOORS.get(style));
    final boolean swings = panel.isEmpty();
    final boolean twoLeaves = swings && split && width % 2 == 0;
    final int left = twoLeaves ? width / 2 : width;
    final Optional<LeafIndex> leaves = LeafIndex.of(style, stage.assets());
    final Map<String, Object> states =
        leaves.isPresent()
            ? Map.of()
            : Docs.map(
                JsonReader.object(stage.assets().resolve("blockstates").resolve(style + ".json"))
                    .get("variants"));
    for (int column = 0; column < width; column++) {
      final int leaf = column < left ? 0 : 1;
      final int leafWidth = leaf == 0 ? left : width - left;
      final int local = leaf == 0 ? column : width - 1 - column;
      for (int row = 0; row < height; row++) {
        final boolean opened = opening.open(row, height);
        final String hingeSide = leaf == 0 ? "right" : "left";
        final Map<String, String> want = new LinkedHashMap<>();
        want.put("facing", "south");
        want.put("segment", CellNames.segment(row, height));
        want.put("column", CellNames.column(local, leafWidth));
        if (swings) {
          want.put("hinge", hingeSide);
          want.put("open", Boolean.toString(opened));
        }
        cellState.add(want, row, column, width, height);
        final int cellRow = row;
        final String side = panel.isPresent() || (leaf == 0) == opened ? "left" : "right";
        final boolean flap = !"none".equals(want.getOrDefault("flap", "none"));
        final List<Map<String, Object>> docs = new ArrayList<>();
        final long yRotation;
        if (leaves.isPresent()) {
          final LeafIndex index = leaves.get();
          docs.add(
              stage.resolve(
                  (flap
                          ? index.flapModel(leafWidth, height, local, side)
                          : index.model(leafWidth, height, local, cellRow, side))
                      .orElseThrow(
                          () ->
                              new IllegalStateException(
                                  "No composed " + style + " is " + leafWidth + "x" + height))));
          if (flap) {
            docs.add(swung(stage.resolve(PET_FLAP), want.get("flap")));
          }
          yRotation =
              panel.map(PanelDoors.PanelDoor::southTurn).orElse(leafTurn(opened, hingeSide));
        } else {
          final Object found = Variants.lookup(states, want);
          final Map<String, Object> variant =
              Docs.map(found instanceof List<?> options ? options.get(0) : found);
          docs.add(stage.resolve((String) variant.get("model")));
          yRotation = ((Number) variant.getOrDefault("y", 0L)).longValue();
        }
        final long hinge = leaf == 0 ? 0 : width - 1;
        final List<Object> at =
            swings && opened
                ? Docs.numbers(atX + hinge * 16, row * 16L, local * 16L)
                : Docs.numbers(atX + column * 16L, row * 16L, 0L);
        docs.forEach(doc -> stage.add(doc, yRotation, at));
      }
    }
  }

  static long leafTurn(final boolean opened, final String hingeSide) {
    if (!opened) {
      return SOUTH_TURN;
    }
    return "left".equals(hingeSide) ? SOUTH_TURN + QUARTER_TURN : SOUTH_TURN - QUARTER_TURN;
  }

  static Map<String, Object> swung(final Map<String, Object> flap, final String state) {
    final double angle =
        switch (state) {
          case "shut" -> 0.0;
          case "forward" -> FLAP_SWING;
          case "back" -> -FLAP_SWING;
          default ->
              throw new IllegalArgumentException("A flap is shut, forward or back, not " + state);
        };
    if (angle == 0.0) {
      return flap;
    }
    final Map<String, Object> rotation = new LinkedHashMap<>();
    rotation.put("origin", FLAP_PIVOT);
    rotation.put("axis", "z");
    rotation.put("angle", angle);
    final List<Object> elements = new ArrayList<>();
    for (final Object element : Docs.list(flap.get("elements"))) {
      final Map<String, Object> turned = new LinkedHashMap<>(Docs.map(element));
      turned.put("rotation", rotation);
      elements.add(turned);
    }
    final Map<String, Object> out = new LinkedHashMap<>(flap);
    out.put("elements", elements);
    return out;
  }
}
