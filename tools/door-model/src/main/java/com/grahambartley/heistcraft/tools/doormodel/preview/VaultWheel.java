package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VaultWheel {

  private static final List<String> PARTS = List.of("vault_collar", "vault_wheel");

  private record Face(double y, long sign) {}

  private static final List<Face> FACES = List.of(new Face(16.0, 1L), new Face(12.0, -1L));

  private record Placement(long cx, double faceY, long sign, long cz, double scale) {

    List<Object> map(final List<Object> p) {
      return Docs.numbers(
          Py.add(cx, Py.mul(Py.sub(p.get(0), 8L), scale)),
          Py.add(faceY, Py.mul(sign, Py.sub(p.get(2), 8L))),
          Py.add(cz, Py.mul(Py.sub(p.get(1), 8L), scale)));
    }
  }

  private VaultWheel() {}

  public static void stage(
      final Stage stage,
      final int leafWidth,
      final int rows,
      final long hingeX,
      final boolean turn,
      final double degrees) {
    final double scale = 1 + (Math.min(leafWidth, rows) - 1) * 0.5;
    final long direction = turn ? -1 : 1;
    final long cx = hingeX + direction * leafWidth * 8;
    final long cz = rows * 8L;
    for (final String part : PARTS) {
      final Map<String, Object> doc = stage.resolve("heistcraft:block/mechanism/" + part);
      for (final Face face : FACES) {
        final int before = stage.elements().size();
        stage.add(doc, 0L, Docs.numbers(0L, 0L, 0L));
        final Placement placement = new Placement(cx, face.y(), face.sign(), cz, scale);
        for (final Map<String, Object> cube :
            stage.elements().subList(before, stage.elements().size())) {
          lay(cube, placement);
          if (degrees != 0) {
            StandTurn.apply(cube, hingeX, degrees, turn);
          }
        }
      }
    }
    if (degrees == 0) {
      final Map<String, Object> bolt = stage.resolve("heistcraft:block/mechanism/vault_bolt");
      final long edge = hingeX + direction * (leafWidth * 16L - 2);
      for (int row = 0; row < rows; row++) {
        stage.add(bolt, 90L, Docs.numbers(edge - 8, 5.5, row * 16L));
      }
    }
  }

  private static void lay(final Map<String, Object> cube, final Placement placement) {
    final List<Object> a = placement.map(Docs.list(cube.get("from")));
    final List<Object> b = placement.map(Docs.list(cube.get("to")));
    cube.put("from", Corners.low(a, b));
    cube.put("to", Corners.high(a, b));
    final Map<String, Object> faces = Docs.map(cube.get("faces"));
    final Map<String, Object> laid = new LinkedHashMap<>();
    laid.put("up", faces.get("south"));
    laid.put("down", faces.get("north"));
    laid.put("north", faces.get("up"));
    laid.put("south", faces.get("down"));
    laid.put("west", faces.get("west"));
    laid.put("east", faces.get("east"));
    cube.put("faces", laid);
    if (Py.truthy(cube.get("rotation"))) {
      final List<Object> rotation = Docs.list(cube.get("rotation"));
      final List<Object> origin = placement.map(Docs.list(cube.get("origin")));
      cube.put("rotation", Docs.numbers(0L, rotation.get(2), 0L));
      cube.put("origin", origin);
    }
  }
}
