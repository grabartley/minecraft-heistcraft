package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HatchStager {

  private record Leaf(int width, long hingeX, boolean turn) {}

  private HatchStager() {}

  public static void stageHatch(
      final Stage stage,
      final String style,
      final int width,
      final int rows,
      final long x0,
      final double degrees,
      final boolean split) {
    final boolean twoLeaves = split && width % 2 == 0;
    final List<Leaf> leaves = new ArrayList<>();
    if (twoLeaves) {
      leaves.add(new Leaf(width / 2, x0, false));
      leaves.add(new Leaf(width / 2, x0 + width * 16L, true));
    } else {
      leaves.add(new Leaf(width, x0, false));
    }
    for (final Leaf leaf : leaves) {
      addLeaf(stage, style, leaf.width(), rows, 0L, leaf.hingeX(), leaf.turn(), degrees);
      addHandle(stage, style, leaf.width(), rows, leaf.hingeX(), leaf.turn(), degrees);
      if (style.equals("vault_hatch")) {
        VaultWheel.stage(stage, leaf.width(), rows, leaf.hingeX(), leaf.turn(), degrees);
      }
    }
    if (degrees != 0) {
      addRails(stage, style, rows, x0, 0L, false);
      if (twoLeaves) {
        addRails(stage, style, rows, x0 + width * 16L, 0L, true);
      }
    }
  }

  public static void stageFloor(
      final Stage stage,
      final String texture,
      final String wall,
      final long x0,
      final int width,
      final int depth,
      final int ring,
      final int shaft) {
    final Map<String, Object> top = BlockDoc.of(texture);
    final Map<String, Object> side = BlockDoc.of(wall);
    for (int x = -ring; x < width + ring; x++) {
      for (int z = -ring; z < depth + ring; z++) {
        if (!inside(x, z, width, depth)) {
          stage.add(top, 0L, Docs.numbers(x0 + x * 16L, 0L, z * 16L));
        }
      }
    }
    for (int x = -1; x < width + 1; x++) {
      for (int z = -1; z < depth + 1; z++) {
        if (inside(x, z, width, depth)) {
          continue;
        }
        for (int y = 1; y <= shaft; y++) {
          stage.add(side, 0L, Docs.numbers(x0 + x * 16L, -y * 16L, z * 16L));
        }
      }
    }
  }

  public static void addLeaf(
      final Stage stage,
      final String style,
      final int leafWidth,
      final int rows,
      final long z0,
      final long hingeX,
      final boolean turn,
      final double degrees) {
    for (int col = 0; col < leafWidth; col++) {
      for (int row = 0; row < rows; row++) {
        final String name =
            style
                + "_"
                + CellNames.column(col, leafWidth)
                + "_"
                + CellNames.column(turn ? rows - 1 - row : row, rows);
        final Map<String, Object> doc = stage.resolve("heistcraft:block/" + name);
        final int before = stage.elements().size();
        if (turn) {
          stage.add(doc, 180L, Docs.numbers(hingeX - col * 16L - 16, 0L, z0 + row * 16L));
        } else {
          stage.add(doc, 0L, Docs.numbers(hingeX + col * 16L, 0L, z0 + row * 16L));
        }
        standAddedSince(stage, before, hingeX, degrees, turn);
      }
    }
  }

  public static void addHandle(
      final Stage stage,
      final String style,
      final int leafWidth,
      final int rows,
      final long hingeX,
      final boolean turn,
      final double degrees) {
    if (!Files.exists(
        stage
            .assets()
            .resolve("models")
            .resolve("block")
            .resolve("mechanism")
            .resolve(style + "_handle.json"))) {
      return;
    }
    final Map<String, Object> doc =
        stage.resolve("heistcraft:block/mechanism/" + style + "_handle");
    final long z = (rows - 1) * 8L;
    final int before = stage.elements().size();
    final long x = turn ? hingeX - leafWidth * 16L : hingeX + (leafWidth - 1) * 16L;
    stage.add(doc, turn ? 180L : 0L, Docs.numbers(x, 0L, z));
    standAddedSince(stage, before, hingeX, degrees, turn);
  }

  public static void addRails(
      final Stage stage,
      final String style,
      final int rows,
      final long hingeX,
      final long z0,
      final boolean turn) {
    final Map<String, Object> doc = stage.resolve("heistcraft:block/" + style + "_hinge");
    for (int row = 0; row < rows; row++) {
      stage.add(
          doc, turn ? 180L : 0L, Docs.numbers(turn ? hingeX - 16 : hingeX, 0L, z0 + row * 16L));
    }
  }

  private static void standAddedSince(
      final Stage stage,
      final int before,
      final long hingeX,
      final double degrees,
      final boolean turn) {
    if (degrees == 0) {
      return;
    }
    for (final Map<String, Object> cube :
        stage.elements().subList(before, stage.elements().size())) {
      StandTurn.apply(cube, hingeX, degrees, turn);
    }
  }

  private static boolean inside(final int x, final int z, final int width, final int depth) {
    return 0 <= x && x < width && 0 <= z && z < depth;
  }
}
