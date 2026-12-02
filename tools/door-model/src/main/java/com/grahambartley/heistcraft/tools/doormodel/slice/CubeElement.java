package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CubeElement {

  public static final Set<String> ALL_FACES = Set.copyOf(Faces.ORDER);
  private static final List<Double> ANGLES = List.of(-45.0, -22.5, 22.5, 45.0);

  private CubeElement() {}

  @SuppressWarnings("unchecked")
  public static Map<String, Object> element(
      final Map<String, Object> cube,
      final List<Project.Texture> textures,
      final List<Object> from,
      final List<Object> to,
      final Set<String> keep,
      final Slots slots,
      final List<Object> shift) {
    final List<Object> origFrom = (List<Object>) cube.get("from");
    final List<Object> origTo = (List<Object>) cube.get("to");
    final NamedMaterial material = NamedMaterial.parse((String) cube.getOrDefault("name", ""));
    if (material != null) {
      final Map<String, Object> faces = MaterialFaces.faces(material, from, to, keep, slots, shift);
      return faces.isEmpty() ? null : finish(cube, faces, from, to, shift);
    }
    final boolean cut = !sameValues(from, origFrom) || !sameValues(to, origTo);
    final Map<String, Object> cubeFaces = (Map<String, Object>) cube.get("faces");
    if (cut) {
      for (final Object f : cubeFaces.values()) {
        final Map<String, Object> face = (Map<String, Object>) f;
        if (face.get("texture") != null && Py.truthy(face.get("rotation"))) {
          throw new IllegalStateException(
              "cube " + cube.get("name") + " has rotated faces and is cut at a seam");
        }
      }
    }
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry : cubeFaces.entrySet()) {
      final Map<String, Object> face = (Map<String, Object>) entry.getValue();
      final String name = entry.getKey();
      if (face.get("texture") == null || !keep.contains(name)) {
        continue;
      }
      final Project.Texture texture = textures.get(((Number) face.get("texture")).intValue());
      final List<Object> uv = FaceClip.clip(name, face, origFrom, origTo, from, to);
      final Map<String, Object> out = new LinkedHashMap<>();
      out.put(
          "uv",
          List.of(
              Py.rounded(Py.d(uv.get(0)) * 16 / texture.width()),
              Py.rounded(Py.d(uv.get(1)) * 16 / texture.height()),
              Py.rounded(Py.d(uv.get(2)) * 16 / texture.width()),
              Py.rounded(Py.d(uv.get(3)) * 16 / texture.height())));
      out.put("texture", "#" + slots.slot(texture.id()));
      if (Py.truthy(face.get("rotation"))) {
        out.put("rotation", face.get("rotation"));
      }
      final Object tint = face.containsKey("tint") ? face.get("tint") : -1L;
      if (tint != null && Py.d(tint) >= 0) {
        out.put("tintindex", tint);
      }
      faces.put(name, out);
    }
    return faces.isEmpty() ? null : finish(cube, faces, from, to, shift);
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> finish(
      final Map<String, Object> cube,
      final Map<String, Object> faces,
      final List<Object> from,
      final List<Object> to,
      final List<Object> shift) {
    final Map<String, Object> e = new LinkedHashMap<>();
    e.put("from", shifted(from, shift));
    e.put("to", shifted(to, shift));
    e.put("faces", faces);
    final Object rotationValue = cube.get("rotation");
    final List<Object> rotation =
        Py.truthy(rotationValue) ? (List<Object>) rotationValue : List.of(0L, 0L, 0L);
    String axis = null;
    Object angle = null;
    int turned = 0;
    for (int k = 0; k < 3; k++) {
      if (Py.truthy(rotation.get(k))) {
        turned++;
        axis = "xyz".substring(k, k + 1);
        angle = rotation.get(k);
      }
    }
    if (turned > 1) {
      throw new IllegalStateException(
          "cube " + cube.get("name") + ": block models turn about one axis only");
    }
    if (turned == 1) {
      if (!ANGLES.contains(Py.d(angle))) {
        throw new IllegalStateException(
            "cube " + cube.get("name") + ": block models turn only by 22.5 or 45 degrees");
      }
      final Map<String, Object> r = new LinkedHashMap<>();
      r.put("origin", shifted((List<Object>) cube.get("origin"), shift));
      r.put("axis", axis);
      r.put("angle", angle);
      r.put("rescale", Py.truthy(cube.get("rescale")));
      e.put("rotation", r);
    }
    return e;
  }

  private static List<Object> shifted(final List<Object> values, final List<Object> shift) {
    final List<Object> out = new ArrayList<>();
    for (int k = 0; k < 3; k++) {
      out.add(Py.rounded(Py.sub(values.get(k), shift.get(k))));
    }
    return out;
  }

  private static boolean sameValues(final List<Object> a, final List<Object> b) {
    for (int k = 0; k < a.size(); k++) {
      if (!Py.eq(a.get(k), b.get(k))) {
        return false;
      }
    }
    return a.size() == b.size();
  }
}
