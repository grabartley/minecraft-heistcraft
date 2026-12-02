package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Underside {

  private Underside() {}

  public static void flip(final Stage stage, final List<Object> centre) {
    final Object twiceY = Py.mul(2L, centre.get(1));
    final Object twiceZ = Py.mul(2L, centre.get(2));
    for (final Map<String, Object> cube : stage.elements()) {
      final Object rotation = cube.get("rotation");
      final List<Object> angles = Py.truthy(rotation) ? Docs.list(rotation) : List.of(0L, 0L, 0L);
      if (angles.stream().noneMatch(Py::truthy)) {
        cube.put("origin", new ArrayList<>(centre));
        cube.put("rotation", Docs.numbers(180L, 0L, 0L));
        continue;
      }
      final List<Object> from = Docs.list(cube.get("from"));
      final List<Object> to = Docs.list(cube.get("to"));
      final List<Object> origin = Docs.list(cube.get("origin"));
      final Object lowY = from.get(1);
      final Object highY = to.get(1);
      from.set(1, Py.sub(twiceY, highY));
      to.set(1, Py.sub(twiceY, lowY));
      origin.set(1, Py.sub(twiceY, origin.get(1)));
      cube.put("rotation", new ArrayList<>(angles.stream().map(Py::neg).toList()));
      final Object lowZ = from.get(2);
      final Object highZ = to.get(2);
      from.set(2, Py.sub(twiceZ, highZ));
      to.set(2, Py.sub(twiceZ, lowZ));
      origin.set(2, Py.sub(twiceZ, origin.get(2)));
    }
  }
}
