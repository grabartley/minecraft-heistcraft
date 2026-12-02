package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class FoundryWorkshop {

  private static final int[][] CASTING_MOULDS = {
    {26, 16}, {26, 17}, {26, 19}, {26, 20}, {27, 16}, {27, 18}, {27, 20}
  };

  private FoundryWorkshop() {}

  static void trapdoorMould(
      final Template t, final int x, final int y, final int z, final String facing) {
    t.set(x, y, z, of("iron_trapdoor", "facing", facing, "half", "bottom", "open", "false"));
  }

  static void crucible(final Template t, final int x, final int z) {
    t.fill(x, 2, z, x + 2, 3, z + 2, "cobbled_deepslate");
    t.set(x + 1, 2, z, of("blast_furnace", "facing", "north", "lit", "true"));
    t.set(x + 1, 3, z + 1, "magma_block");
    t.set(x + 1, 4, z + 1, "lava_cauldron");
    for (final int[] corner : new int[][] {{0, 0}, {2, 0}, {0, 2}, {2, 2}}) {
      t.set(x + corner[0], 4, z + corner[1], "iron_bars");
    }
  }

  static void castingTable(final Template t) {
    t.fill(26, 2, 16, 27, 2, 20, of("smooth_stone_slab", "type", "top"));
    t.set(26, 3, 18, of("anvil", "facing", "north"));
    for (final int[] mould : CASTING_MOULDS) {
      trapdoorMould(t, mould[0], 3, mould[1], "west");
    }
    t.set(25, 2, 19, of("spruce_stairs", "facing", "west", "half", "bottom"));
  }

  static void mouldBench(
      final Template t, final int x0, final int x1, final int z, final String facing) {
    t.fill(x0, 2, z, x1, 2, z, of("smooth_stone_slab", "type", "top"));
    for (int x = x0; x <= x1; x++) {
      if (x % 3 != 0) {
        trapdoorMould(t, x, 3, z, facing);
      }
    }
  }

  static void assayBench(final Template t) {
    t.fill(7, 2, 3, 11, 2, 3, of("spruce_slab", "type", "top"));
    t.set(7, 3, 3, of("lantern", "hanging", "false"));
    t.set(8, 3, 3, "brewing_stand");
    t.set(9, 3, 3, "light_weighted_pressure_plate");
    t.set(10, 3, 3, "heavy_weighted_pressure_plate");
    Furnishing.decor(t, 11, 3, 3, "coin_tray", "south");
    t.set(9, 2, 4, of("spruce_stairs", "facing", "south", "half", "bottom"));
    Books.loreLectern(t, 12, 2, 3, "south", "mint", "assay", "Assay Notes");
  }

  static void fuelStore(final Template t, final String variant) {
    for (int x = 23; x < 28; x++) {
      t.set(x, 2, 2, "coal_block");
      t.set(x, 2, 3, x % 2 != 0 ? "coal_block" : "barrel");
    }
    t.set(variant.equals("a") ? 25 : 24, 3, 2, "coal_block");
  }
}
