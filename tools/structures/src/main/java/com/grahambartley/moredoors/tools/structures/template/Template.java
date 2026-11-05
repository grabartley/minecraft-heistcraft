package com.grahambartley.moredoors.tools.structures.template;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.AIR;
import static com.grahambartley.moredoors.tools.structures.template.BlockState.MC;
import static com.grahambartley.moredoors.tools.structures.template.BlockState.MD;

import com.grahambartley.moredoors.tools.structures.nbt.Nbt;
import com.grahambartley.moredoors.tools.structures.nbt.NbtList;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Template {

  public static final String EMPTY_POOL = MC + "empty";
  public static final String HIGH_LAMP_REASON =
      "an alarm lamp hangs from the ceiling out of hand reach so its beams clear heads, and no"
          + " player action touches it";

  private final String path;
  private int sizeX;
  private int sizeY;
  private int sizeZ;
  private final Map<Pos, String> cells = new LinkedHashMap<>();
  private final Map<Pos, Map<String, Object>> blockData = new LinkedHashMap<>();
  private final List<Jigsaw> jigsaws = new ArrayList<>();
  private final List<Fixture> fixtures = new ArrayList<>();
  private final List<Exemption> exemptions = new ArrayList<>();
  private final List<Map<String, Object>> entities = new ArrayList<>();
  private final Set<String> loreKeys = new LinkedHashSet<>();
  private String processors = EMPTY_POOL;
  private String projection = "rigid";

  public Template(final String path, final int sizeX, final int sizeY, final int sizeZ) {
    this.path = path;
    this.sizeX = sizeX;
    this.sizeY = sizeY;
    this.sizeZ = sizeZ;
  }

  public String path() {
    return path;
  }

  public int sizeX() {
    return sizeX;
  }

  public int sizeY() {
    return sizeY;
  }

  public int sizeZ() {
    return sizeZ;
  }

  public Map<Pos, String> cells() {
    return cells;
  }

  public Map<Pos, Map<String, Object>> blockData() {
    return blockData;
  }

  public List<Jigsaw> jigsaws() {
    return jigsaws;
  }

  public List<Fixture> fixtures() {
    return fixtures;
  }

  public List<Exemption> exemptions() {
    return exemptions;
  }

  public List<Map<String, Object>> entities() {
    return entities;
  }

  public Set<String> loreKeys() {
    return loreKeys;
  }

  public String processors() {
    return processors;
  }

  public void processors(final String value) {
    processors = value;
  }

  public String projection() {
    return projection;
  }

  public void projection(final String value) {
    projection = value;
  }

  public void resize(final int x, final int y, final int z) {
    sizeX = x;
    sizeY = y;
    sizeZ = z;
  }

  public boolean inside(final int x, final int y, final int z) {
    return 0 <= x && x < sizeX && 0 <= y && y < sizeY && 0 <= z && z < sizeZ;
  }

  public void set(final int x, final int y, final int z, final String state) {
    set(x, y, z, state, null);
  }

  public void set(
      final int x, final int y, final int z, final String state, final Map<String, Object> data) {
    if (!inside(x, y, z)) {
      throw new IllegalArgumentException(
          path
              + ": "
              + x
              + ","
              + y
              + ","
              + z
              + " outside ("
              + sizeX
              + ", "
              + sizeY
              + ", "
              + sizeZ
              + ")");
    }
    final Pos pos = new Pos(x, y, z);
    cells.put(pos, BlockState.full(state));
    if (data != null && !data.isEmpty()) {
      blockData.put(pos, data);
    } else {
      blockData.remove(pos);
    }
  }

  public String get(final int x, final int y, final int z) {
    return cells.get(new Pos(x, y, z));
  }

  public void fill(
      final int x0,
      final int y0,
      final int z0,
      final int x1,
      final int y1,
      final int z1,
      final String state) {
    for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
      for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
        for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
          set(x, y, z, state);
        }
      }
    }
  }

  public void replace(
      final int x0,
      final int y0,
      final int z0,
      final int x1,
      final int y1,
      final int z1,
      final String old,
      final String state) {
    for (int x = x0; x <= x1; x++) {
      for (int y = y0; y <= y1; y++) {
        for (int z = z0; z <= z1; z++) {
          if (old.equals(get(x, y, z))) {
            set(x, y, z, state);
          }
        }
      }
    }
  }

  public void air(
      final int x0, final int y0, final int z0, final int x1, final int y1, final int z1) {
    fill(x0, y0, z0, x1, y1, z1, AIR);
  }

  public void clearFrom(final int y0) {
    for (int x = 0; x < sizeX; x++) {
      for (int z = 0; z < sizeZ; z++) {
        int top = 0;
        for (int y = 0; y < sizeY; y++) {
          if (!AIR.equals(cells.getOrDefault(new Pos(x, y, z), AIR))) {
            top = y;
          }
        }
        for (int y = Math.max(y0, top + 1); y < sizeY; y++) {
          cells.putIfAbsent(new Pos(x, y, z), AIR);
        }
      }
    }
  }

  public void shell(
      final int x0,
      final int y0,
      final int z0,
      final int x1,
      final int y1,
      final int z1,
      final String wall,
      final String floor,
      final String ceiling,
      final boolean hollow) {
    fill(x0, y0, z0, x1, y1, z1, wall);
    if (hollow) {
      air(x0 + 1, y0 + 1, z0 + 1, x1 - 1, y1 - 1, z1 - 1);
    }
    if (floor != null) {
      fill(x0 + 1, y0, z0 + 1, x1 - 1, y0, z1 - 1, floor);
    }
    if (ceiling != null) {
      fill(x0 + 1, y1, z0 + 1, x1 - 1, y1, z1 - 1, ceiling);
    }
  }

  public void jigsaw(
      final int x,
      final int y,
      final int z,
      final String facing,
      final String name,
      final String target) {
    jigsaw(x, y, z, facing, name, target, EMPTY_POOL, AIR, "aligned", "north", 0);
  }

  public void jigsaw(
      final int x,
      final int y,
      final int z,
      final String facing,
      final String name,
      final String target,
      final String pool,
      final String finalState,
      final String joint,
      final String top,
      final int priority) {
    final String orientation =
        facing.equals("up") || facing.equals("down") ? facing + "_" + top : facing + "_up";
    set(
        x,
        y,
        z,
        BlockState.of("jigsaw", "orientation", orientation),
        Nbt.compound(
            "id", MC + "jigsaw",
            "name", MD + name,
            "target", MD + target,
            "pool", pool,
            "joint", joint,
            "final_state", finalState,
            "placement_priority", priority,
            "selection_priority", priority));
    jigsaws.add(new Jigsaw(new Pos(x, y, z), facing, name, target, pool, finalState));
  }

  public void entity(final int x, final int y, final int z, final Map<String, Object> data) {
    entities.add(
        Nbt.compound(
            "pos", NbtList.doubles(x + 0.5, y, z + 0.5),
            "blockPos", NbtList.ints(x, y, z),
            "nbt", data));
  }

  public void exempt(
      final int x, final int y, final int z, final String rule, final String reason) {
    exemptions.add(new Exemption(new Pos(x, y, z), rule, reason));
  }

  public void marker(final int x, final int y, final int z, final String kind) {
    set(x, y, z, BlockState.of(MD + "vault_marker", "kind", kind));
    fixtures.add(Fixture.at(kind, new Pos(x, y, z)));
  }

  public void seed(
      final int x,
      final int y,
      final int z,
      final String facing,
      final String metal,
      final int width,
      final int height) {
    set(
        x,
        y,
        z,
        BlockState.of(
            MD + "sealed_door_seed",
            "facing",
            facing,
            "metal",
            metal,
            "width",
            width,
            "height",
            height));
    fixtures.add(new Fixture("door_seed", new Pos(x, y, z), facing, metal, width, height));
  }

  public void sideDoor(final int x, final int y, final int z, final String facing) {
    set(x, y, z, BlockState.of(MD + "side_door_seed", "facing", facing));
    fixtures.add(new Fixture("side_door", new Pos(x, y, z), facing, null, 0, 0));
  }

  public void box(final int x, final int y, final int z, final String facing) {
    box(x, y, z, facing, "ordinary");
  }

  public void box(final int x, final int y, final int z, final String facing, final String kind) {
    set(x, y, z, BlockState.of(MD + "deposit_box", "facing", facing, "kind", kind));
    fixtures.add(Fixture.at("box_" + kind, new Pos(x, y, z)));
  }

  public void bell(final int x, final int y, final int z) {
    bell(x, y, z, "north", "ceiling");
  }

  public void bell(
      final int x, final int y, final int z, final String facing, final String attachment) {
    set(x, y, z, BlockState.of("bell", "facing", facing, "attachment", attachment));
    fixtures.add(Fixture.at("bell", new Pos(x, y, z)));
  }

  public void lamp(final int x, final int y, final int z) {
    lamp(x, y, z, false);
  }

  public void lamp(final int x, final int y, final int z, final boolean high) {
    set(x, y, z, MD + "vault_lamp");
    fixtures.add(Fixture.at("lamp", new Pos(x, y, z)));
    if (high) {
      exempt(x, y, z, "REACH", HIGH_LAMP_REASON);
    }
  }

  public void decor(final int x, final int y, final int z, final String name) {
    decor(x, y, z, name, "north");
  }

  public void decor(final int x, final int y, final int z, final String name, final String facing) {
    set(x, y, z, BlockState.of(MD + name, "facing", facing));
  }

  public void bellPull(
      final Pos bell, final int px, final int py, final int pz, final String side) {
    bellPull(bell, px, py, pz, side, null);
  }

  public void bellPull(
      final Pos bell,
      final int px,
      final int py,
      final int pz,
      final String side,
      final Integer top) {
    set(px, py, pz, BlockState.of(MD + "vault_bell_pull", "facing", side, "cut", "false"));
    fixtures.add(Fixture.at("bell_pull", new Pos(px, py, pz)));
    final int ropeTop = top == null ? bell.y() + 1 : top;
    for (int y = py + 1; y < ropeTop; y++) {
      set(px, y, pz, BlockState.of(MD + "vault_bell_rope", "facing", side));
    }
    if (pz == bell.z()) {
      final int step = bell.x() > px ? 1 : -1;
      for (int x = px; step > 0 ? x < bell.x() : x > bell.x(); x += step) {
        set(x, ropeTop, pz, BlockState.of("chain", "axis", "x"));
      }
    } else {
      final int step = bell.z() > pz ? 1 : -1;
      for (int z = pz; step > 0 ? z < bell.z() : z > bell.z(); z += step) {
        set(px, ropeTop, z, BlockState.of("chain", "axis", "z"));
      }
    }
  }

  public void shutter(final int x, final int y, final int z, final String facing) {
    set(x, y, z, BlockState.of(MD + "vault_shutter", "facing", facing));
    fixtures.add(Fixture.at("shutter", new Pos(x, y, z)));
  }
}
