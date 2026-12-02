package com.grahambartley.heistcraft.tools.structures.decor;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Furnishing {

  public record Pattern(String pattern, String color) {}

  private Furnishing() {}

  public static void decor(
      final Template t, final int x, final int y, final int z, final String name) {
    decor(t, x, y, z, name, "north");
  }

  public static void decor(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String name,
      final String facing) {
    t.set(x, y, z, BlockState.of(NAMESPACE + name, "facing", facing));
  }

  public static void hangingLantern(final Template t, final int x, final int y, final int z) {
    hangingLantern(t, x, y, z, false, 1);
  }

  public static void hangingLantern(
      final Template t,
      final int x,
      final int y,
      final int z,
      final boolean soul,
      final int chain) {
    t.set(x, y, z, BlockState.of(soul ? "soul_lantern" : "lantern", "hanging", "true"));
    for (int k = 0; k < chain; k++) {
      t.set(x, y + 1 + k, z, BlockState.of("chain", "axis", "y"));
    }
  }

  public static void coatStand(final Template t, final int x, final int y, final int z) {
    final List<Map<String, Object>> worn =
        List.of(
            Nbt.compound(),
            Nbt.compound(),
            Nbt.compound("id", MC + "leather_chestplate", "count", 1),
            Nbt.compound("id", MC + "leather_helmet", "count", 1));
    t.entity(
        x,
        y,
        z,
        Nbt.compound(
            "id", MC + "armor_stand",
            "ArmorItems", NbtList.compounds(worn),
            "HandItems", NbtList.compounds(List.of(Nbt.compound(), Nbt.compound()))));
  }

  public static void banner(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String base,
      final List<Pattern> patterns) {
    final List<Map<String, Object>> tags = new ArrayList<>();
    for (final Pattern pattern : patterns) {
      tags.add(Nbt.compound("pattern", MC + pattern.pattern(), "color", pattern.color()));
    }
    t.set(
        x,
        y,
        z,
        BlockState.of(base + "_wall_banner", "facing", facing),
        Nbt.compound("id", MC + "banner", "patterns", NbtList.compounds(tags)));
  }

  public static void oreCart(
      final Template t, final int x, final int y, final int z, final String ore) {
    t.entity(
        x,
        y,
        z,
        Nbt.compound(
            "id",
            MC + "minecart",
            "CustomDisplayTile",
            (byte) 1,
            "DisplayState",
            Nbt.compound("Name", MC + ore),
            "DisplayOffset",
            6));
  }

  public static void wallRack(
      final Template t,
      final int a0,
      final int a1,
      final int y,
      final int fixed,
      final String facing,
      final List<String> wares) {
    wallRack(t, a0, a1, y, fixed, facing, wares, "polished_basalt", "polished_blackstone_slab");
  }

  public static void wallRack(
      final Template t,
      final int a0,
      final int a1,
      final int y,
      final int fixed,
      final String facing,
      final List<String> wares,
      final String post,
      final String shelf) {
    final boolean alongX = facing.equals("north") || facing.equals("south");
    for (final int a : new int[] {a0, a1}) {
      final int x = alongX ? a : fixed;
      final int z = alongX ? fixed : a;
      t.fill(x, y, z, x, y + 3, z, BlockState.of(post, "axis", "y"));
    }
    for (final int level : new int[] {1, 3}) {
      for (int a = a0 + 1; a < a1; a++) {
        t.set(
            alongX ? a : fixed, y + level, alongX ? fixed : a, BlockState.of(shelf, "type", "top"));
      }
    }
    for (int i = 0, a = a0 + 1; a < a1; i++, a++) {
      final int x = alongX ? a : fixed;
      final int z = alongX ? fixed : a;
      final int[] levels = {0, 2};
      for (int row = 0; row < levels.length; row++) {
        final String ware = wares.get((i + row) % wares.size());
        if ("barrel".equals(ware) || "decorated_pot".equals(ware)) {
          t.set(x, y + levels[row], z, ware);
        } else if (ware != null && !ware.isEmpty()) {
          Furnishing.decor(t, x, y + levels[row], z, ware, facing);
        }
      }
    }
  }

  public static void rail(
      final Template t,
      final int x0,
      final int y,
      final int z0,
      final int x1,
      final int z1,
      final String block) {
    t.fill(x0, y, z0, x1, y, z1, block);
  }

  public static void crate(final Template t, final int x, final int y, final int z) {
    crate(t, x, y, z, "barrel", null);
  }

  public static void crate(
      final Template t, final int x, final int y, final int z, final String a, final String b) {
    t.set(x, y, z, a);
    if (b != null && !b.isEmpty()) {
      t.set(x, y + 1, z, b);
    }
  }

  public static void lockers(
      final Template t,
      final int x0,
      final int y0,
      final int z0,
      final int x1,
      final int y1,
      final int z1,
      final String out) {
    onlyAir(
        t,
        x0,
        y0,
        z0,
        x1,
        y1,
        z1,
        BlockState.of(
            "iron_trapdoor",
            "facing",
            out,
            "half",
            "bottom",
            "open",
            "true",
            "powered",
            "false",
            "waterlogged",
            "false"));
  }

  public static void onlyAir(
      final Template t,
      final int x0,
      final int y0,
      final int z0,
      final int x1,
      final int y1,
      final int z1,
      final String state) {
    for (int x = x0; x <= x1; x++) {
      for (int y = y0; y <= y1; y++) {
        for (int z = z0; z <= z1; z++) {
          if (AIR.equals(t.get(x, y, z))) {
            t.set(x, y, z, state);
          }
        }
      }
    }
  }

  public static void heap(
      final Template t,
      final int x,
      final int y,
      final int z,
      final int r,
      final String block,
      final String top) {
    for (int dx = -r; dx <= r; dx++) {
      for (int dz = -r; dz <= r; dz++) {
        final int d = Math.abs(dx) + Math.abs(dz);
        if (d <= r) {
          t.set(x + dx, y, z + dz, block);
          if (d <= r - 2) {
            t.set(x + dx, y + 1, z + dz, top);
          }
        }
      }
    }
  }
}
