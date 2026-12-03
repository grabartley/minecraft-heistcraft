package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonCopy;
import com.grahambartley.heistcraft.tools.common.JsonWriter;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Stage {

  private static final int MAX_TEXTURE_HOPS = 8;

  private final Path assets;
  private final Path vanilla;
  private final List<Map<String, Object>> elements = new ArrayList<>();
  private final List<Map<String, Object>> textures = new ArrayList<>();
  private final Map<String, Long> index = new HashMap<>();
  private ModelSwap swap = ModelSwap.NONE;

  public Stage(final Path assets, final Path vanilla) {
    this.assets = assets;
    this.vanilla = vanilla;
  }

  public Path assets() {
    return assets;
  }

  public Path vanilla() {
    return vanilla;
  }

  public List<Map<String, Object>> elements() {
    return elements;
  }

  public List<Map<String, Object>> textures() {
    return textures;
  }

  public void useSwap(final ModelSwap swap) {
    this.swap = swap;
  }

  public Map<String, Object> resolve(final String ref) {
    return swap.doc(ModelResolver.resolve(swap.ref(ref), assets, vanilla));
  }

  public long texture(final String textureId) {
    final Long known = index.get(textureId);
    if (known != null) {
      return known;
    }
    final long id = textures.size();
    index.put(textureId, id);
    textures.add(
        PngTexture.entry(textureId, ModelResolver.texturePath(textureId, assets, vanilla), id));
    return id;
  }

  public void add(final Map<String, Object> doc, final long yRotation, final List<Object> at) {
    final Map<String, Object> slots = Docs.map(doc.getOrDefault("textures", Map.of()));
    final int quarters = (int) Math.floorMod(Math.floorDiv(yRotation, 90L), 4L);
    for (final Object raw : Docs.list(doc.getOrDefault("elements", List.of()))) {
      final Map<String, Object> element = YTurn.turn(Docs.map(JsonCopy.deep(raw)), quarters);
      elements.add(cube(element, faces(element, slots), at));
    }
  }

  public void raise(final int first, final long by) {
    if (by == 0) {
      return;
    }
    for (final Map<String, Object> cube : elements.subList(first, elements.size())) {
      for (final String key : List.of("from", "to", "origin")) {
        final List<Object> point = Docs.list(cube.get(key));
        point.set(1, Py.add(point.get(1), by));
      }
    }
  }

  public String save(final Path path) {
    final Map<String, Object> meta = new LinkedHashMap<>();
    meta.put("format_version", "5.0");
    meta.put("model_format", "free");
    meta.put("box_uv", false);
    final Map<String, Object> resolution = new LinkedHashMap<>();
    resolution.put("width", 16L);
    resolution.put("height", 16L);
    final List<Object> outliner = new ArrayList<>();
    for (final Map<String, Object> element : elements) {
      outliner.add(element.get("uuid"));
    }
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("meta", meta);
    doc.put("name", "preview");
    doc.put("model_identifier", "");
    doc.put("visible_box", Docs.numbers(1L, 1L, 0L));
    doc.put("resolution", resolution);
    doc.put("elements", elements);
    doc.put("groups", new ArrayList<>());
    doc.put("outliner", outliner);
    doc.put("textures", textures);
    try {
      Files.createDirectories(path.toAbsolutePath().getParent());
      Files.writeString(path, JsonWriter.spaced(doc), StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return path + " " + elements.size() + " cubes";
  }

  private Map<String, Object> faces(
      final Map<String, Object> element, final Map<String, Object> slots) {
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry : Docs.map(element.get("faces")).entrySet()) {
      final Map<String, Object> face = Docs.map(entry.getValue());
      final String ref = real((String) face.get("texture"), slots);
      if (ref.startsWith("#")) {
        continue;
      }
      final Map<String, Object> staged = new LinkedHashMap<>();
      staged.put("uv", face.getOrDefault("uv", Docs.numbers(0L, 0L, 16L, 16L)));
      staged.put("texture", texture(ref));
      if (Py.truthy(face.get("rotation"))) {
        staged.put("rotation", face.get("rotation"));
      }
      faces.put(entry.getKey(), staged);
    }
    for (final String side : YTurn.FACES) {
      if (!faces.containsKey(side)) {
        final Map<String, Object> blank = new LinkedHashMap<>();
        blank.put("uv", Docs.numbers(0L, 0L, 0L, 0L));
        blank.put("texture", null);
        faces.put(side, blank);
      }
    }
    return faces;
  }

  private static String real(final String texture, final Map<String, Object> slots) {
    String ref = texture;
    for (int seen = 0; ref.startsWith("#") && seen < MAX_TEXTURE_HOPS; seen++) {
      final Object next = slots.get(ref.substring(1));
      ref = next == null ? ref : (String) next;
    }
    return ref;
  }

  private static Map<String, Object> cube(
      final Map<String, Object> element, final Map<String, Object> faces, final List<Object> at) {
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("uuid", UUID.randomUUID().toString());
    cube.put("name", "c");
    cube.put("type", "cube");
    cube.put("box_uv", false);
    cube.put("rescale", false);
    cube.put("locked", false);
    cube.put("autouv", 0L);
    cube.put("color", 0L);
    cube.put("render_order", "default");
    cube.put("from", offset(Docs.list(element.get("from")), at));
    cube.put("to", offset(Docs.list(element.get("to")), at));
    final List<Object> origin = new ArrayList<>();
    for (final Object a : at) {
      origin.add(Py.add(a, 8L));
    }
    cube.put("origin", origin);
    cube.put("faces", faces);
    if (element.containsKey("rotation")) {
      final Map<String, Object> rotation = Docs.map(element.get("rotation"));
      cube.put("origin", offset(Docs.list(rotation.get("origin")), at));
      final List<Object> angles = new ArrayList<>();
      for (final String axis : List.of("x", "y", "z")) {
        angles.add(axis.equals(rotation.get("axis")) ? rotation.get("angle") : (Object) 0L);
      }
      cube.put("rotation", angles);
    }
    return cube;
  }

  private static List<Object> offset(final List<Object> point, final List<Object> at) {
    final List<Object> moved = new ArrayList<>();
    for (int i = 0; i < Math.min(point.size(), at.size()); i++) {
      moved.add(Py.add(point.get(i), at.get(i)));
    }
    return moved;
  }
}
