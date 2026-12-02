package com.grahambartley.heistcraft.tools.doormodel.hatch;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.CubeElement;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class HatchCells {

  public static final Map<String, Long> CELLS = CellSlicer.COLUMNS;

  private HatchCells() {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cell(
      final Project project, final String col, final String row, final Slots slots) {
    final long x0 = CELLS.get(col);
    final long z0 = CELLS.get(row);
    final boolean onlyCol = col.equals("only");
    final boolean onlyRow = row.equals("only");
    final List<Map<String, Object>> out = new ArrayList<>();
    for (final Map<String, Object> cube : project.elements()) {
      if (!"cube".equals(cube.getOrDefault("type", "cube"))
          || Boolean.FALSE.equals(cube.get("visibility"))) {
        continue;
      }
      final List<Object> from = new ArrayList<>((List<Object>) cube.get("from"));
      final List<Object> to = new ArrayList<>((List<Object>) cube.get("to"));
      if (Py.d(from.get(0)) >= 96) {
        continue;
      }
      if ((Py.d(from.get(0)) >= 56) != onlyCol || (Py.d(from.get(2)) >= 56) != onlyRow) {
        continue;
      }
      final List<Object> shift = List.of(x0, 0L, z0);
      if (CellSlicer.rotated(cube)) {
        final List<Object> o = (List<Object>) cube.get("origin");
        final double ox = Py.d(o.get(0));
        final double oz = Py.d(o.get(2));
        if (x0 <= ox && ox < x0 + 16 && z0 <= oz && oz < z0 + 16) {
          add(
              out,
              CubeElement.element(
                  cube, project.textures(), from, to, CubeElement.ALL_FACES, slots, shift));
        }
        continue;
      }
      final List<Object> newFrom = new ArrayList<>(from);
      final List<Object> newTo = new ArrayList<>(to);
      final Set<String> keep = new HashSet<>(CubeElement.ALL_FACES);
      if (!clip(0, x0, col, from, to, newFrom, newTo, keep, "west", "east")
          || !clip(2, z0, row, from, to, newFrom, newTo, keep, "north", "south")) {
        continue;
      }
      add(out, CubeElement.element(cube, project.textures(), newFrom, newTo, keep, slots, shift));
    }
    return out;
  }

  private static boolean clip(
      final int axis,
      final long lo,
      final String cell,
      final List<Object> from,
      final List<Object> to,
      final List<Object> newFrom,
      final List<Object> newTo,
      final Set<String> keep,
      final String lowFace,
      final String highFace) {
    final boolean first = cell.equals("first") || cell.equals("only");
    final boolean last = cell.equals("last") || cell.equals("only");
    final Object a =
        first ? from.get(axis) : Py.d(from.get(axis)) >= lo ? from.get(axis) : (Object) lo;
    final Object b =
        last ? to.get(axis) : Py.d(to.get(axis)) <= lo + 16 ? to.get(axis) : (Object) (lo + 16);
    if (Py.d(a) >= Py.d(b)) {
      return false;
    }
    newFrom.set(axis, a);
    newTo.set(axis, b);
    if (Py.d(a) > Py.d(from.get(axis))) {
      keep.remove(lowFace);
    }
    if (Py.d(b) < Py.d(to.get(axis))) {
      keep.remove(highFace);
    }
    return true;
  }

  private static void add(final List<Map<String, Object>> out, final Map<String, Object> element) {
    if (element != null) {
      out.add(element);
    }
  }
}
