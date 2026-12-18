package com.grahambartley.heistcraft.tools.structures.vaults.hideout;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.Roofs;
import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.template.TemplateSaver;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Hideouts {

  static final int W = 9;
  static final int H = 17;
  static final int D = 9;
  static final int FLOOR = 8;

  record Palette(
      String wall,
      String frame,
      String base,
      String floor,
      String roof,
      String door,
      String lower) {}

  static final Map<String, Palette> BIOMES = biomes();

  private Hideouts() {}

  private static Map<String, Palette> biomes() {
    final Map<String, Palette> biomes = new LinkedHashMap<>();
    biomes.put(
        "plains",
        new Palette(
            "oak_planks", "oak_log", "cobblestone", "oak_planks", "oak", "oak", "stone_bricks"));
    biomes.put(
        "desert",
        new Palette(
            "smooth_sandstone",
            "cut_sandstone",
            "sandstone",
            "jungle_planks",
            null,
            "jungle",
            "sandstone"));
    biomes.put(
        "savanna",
        new Palette(
            "acacia_planks",
            "acacia_log",
            "terracotta",
            "acacia_planks",
            "acacia",
            "acacia",
            "stone_bricks"));
    biomes.put(
        "snowy",
        new Palette(
            "snow_block",
            "stripped_spruce_log",
            "packed_ice",
            "spruce_planks",
            "spruce",
            "spruce",
            "stone_bricks"));
    biomes.put(
        "taiga",
        new Palette(
            "spruce_planks",
            "spruce_log",
            "cobblestone",
            "spruce_planks",
            "spruce",
            "spruce",
            "stone_bricks"));
    return Collections.unmodifiableMap(biomes);
  }

  public static void write(final OutputTree out, final Set<String> loreKeys) {
    for (final Map.Entry<String, Palette> biome : BIOMES.entrySet()) {
      final Template t = build(biome.getKey(), biome.getValue());
      TemplateSaver.save(t, out);
      loreKeys.addAll(t.loreKeys());
    }
  }

  static Template build(final String biome, final Palette p) {
    final Template t = new Template("village/" + biome + "/hideout", W, H, D);
    foundation(t, p);
    walls(t, p);
    roof(t, p);
    upstairs(t);
    den(t);
    hiddenWay(t, p);
    clue(t, p);
    t.set(
        0,
        FLOOR,
        4,
        of("jigsaw", "orientation", "west_up"),
        Nbt.compound(
            "id", MC + "jigsaw",
            "name", MC + "building_entrance",
            "target", MC + "building_entrance",
            "pool", MC + "empty",
            "joint", "aligned",
            "final_state", MC + "cobblestone"));
    return t;
  }

  private static void foundation(final Template t, final Palette p) {
    t.fill(1, 0, 0, 8, FLOOR, 8, of(p.lower()));
    t.fill(1, FLOOR, 0, 8, FLOOR, 8, of(p.base()));
    t.fill(2, FLOOR, 1, 7, FLOOR, 7, of(p.floor()));
    t.fill(0, FLOOR, 3, 0, FLOOR, 5, of("cobblestone"));
  }

  private static void walls(final Template t, final Palette p) {
    t.fill(1, FLOOR + 1, 0, 8, FLOOR + 3, 8, of(p.wall()));
    t.air(2, FLOOR + 1, 1, 7, FLOOR + 3, 7);
    for (final int[] corner : new int[][] {{1, 0}, {8, 0}, {1, 8}, {8, 8}}) {
      t.fill(corner[0], FLOOR + 1, corner[1], corner[0], FLOOR + 3, corner[1], of(p.frame()));
    }
    for (final int[] window : new int[][] {{8, 4}, {4, 0}, {4, 8}}) {
      t.set(window[0], FLOOR + 2, window[1], "glass_pane");
    }
    Doors.door(t, 1, FLOOR + 1, 4, p.door() + "_door", "east");
  }

  private static void roof(final Template t, final Palette p) {
    final int y = FLOOR + 4;
    if (p.roof() == null) {
      t.fill(1, y, 0, 8, y, 8, of(p.frame()));
      t.air(2, y, 1, 7, y, 7);
      t.fill(2, y, 1, 7, y, 7, of("smooth_sandstone_slab", "type", "bottom"));
      return;
    }
    Roofs.gableX(t, 1, 8, 0, 8, y, p.roof() + "_stairs", p.roof() + "_slab", of(p.wall()), null, 0);
  }

  private static void upstairs(final Template t) {
    final int y = FLOOR + 1;
    t.set(7, y, 7, "crafting_table");
    t.set(7, y, 1, "barrel");
    t.set(6, y, 1, "composter");
    t.set(7, y, 3, of("red_bed", "facing", "east", "part", "head", "occupied", "false"));
    t.set(6, y, 3, of("red_bed", "facing", "east", "part", "foot", "occupied", "false"));
  }

  private static void clue(final Template t, final Palette p) {
    t.set(0, FLOOR + 1, 5, of(p.frame()));
    t.set(0, FLOOR + 2, 5, of("soul_lantern", "hanging", "false"));
    t.set(3, FLOOR + 1, 1, of("soul_lantern", "hanging", "false"));
  }

  private static void hiddenWay(final Template t, final Palette p) {
    t.set(
        2,
        FLOOR,
        1,
        of(
            p.door() + "_trapdoor",
            "facing",
            "south",
            "half",
            "top",
            "open",
            "false",
            "powered",
            "false",
            "waterlogged",
            "false"));
    for (final int y : new int[] {5, 6, 7}) {
      t.set(2, y, 1, of("ladder", "facing", "south", "waterlogged", "false"));
    }
    t.air(2, 5, 2, 2, 7, 2);
    Stairs.flight(t, 2, 4, 3, 0, 1, 4, "stone_brick_stairs");
    t.air(2, 1, 7, 2, 3, 7);
    t.air(3, 1, 7, 3, 2, 7);
    t.set(
        3,
        1,
        7,
        of(
            p.door() + "_fence_gate",
            "facing",
            "east",
            "open",
            "false",
            "in_wall",
            "false",
            "powered",
            "false"));
  }

  private static void den(final Template t) {
    t.air(4, 1, 1, 7, 4, 7);
    t.set(5, 1, 1, NAMESPACE + "fence_ledger");
    t.set(4, 1, 1, of("red_bed", "facing", "north", "part", "head", "occupied", "false"));
    t.set(4, 1, 2, of("red_bed", "facing", "north", "part", "foot", "occupied", "false"));
    Furnishing.crate(t, 7, 1, 1, "barrel", "barrel");
    Furnishing.crate(t, 6, 1, 1);
    t.set(7, 1, 7, "decorated_pot");
    t.set(6, 1, 7, "gold_block");
    Books.loreLectern(t, 7, 1, 6, "west", "hideout", "informant", "Informant's Report");
    Furnishing.banner(
        t, 7, 3, 4, "west", "black", List.of(new Furnishing.Pattern("skull", "white")));
    t.fill(5, 1, 3, 6, 1, 5, of("black_carpet"));
    t.set(5, 4, 4, of("lantern", "hanging", "true"));
    t.set(6, 4, 2, of("soul_lantern", "hanging", "true"));
    final String shelf = of("dark_oak_slab", "type", "top");
    t.fill(5, 3, 1, 7, 3, 1, shelf);
    t.fill(6, 3, 6, 7, 3, 7, shelf);
    t.fill(5, 4, 1, 7, 4, 1, "bookshelf");
    t.fill(6, 4, 6, 7, 4, 7, "bookshelf");
  }
}
