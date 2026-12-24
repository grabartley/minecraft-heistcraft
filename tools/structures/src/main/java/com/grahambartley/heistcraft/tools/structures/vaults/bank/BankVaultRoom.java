package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class BankVaultRoom {

  static final String SHELL = NAMESPACE + "reinforced_quartz";
  static final int W = 23;
  static final int H = 10;
  static final int D = 19;
  static final Map<String, String> FLOORS =
      Map.of("gold", "smooth_quartz", "iron", "polished_andesite", "diamond", "polished_deepslate");

  private BankVaultRoom() {}

  static Template build(final String metal, final String variant, final int w, final int h) {
    final Template t = new Template("vault/bank/vault_room_" + metal + "_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, FLOORS.get(metal));
    t.fill(10, 1, 1, 12, 1, D - 2, metal.equals("gold") ? "chiseled_quartz_block" : "smooth_stone");
    doorway(t, metal, w, h);
    for (final int x : new int[] {4, 18}) {
      for (final int z : new int[] {4, 9, 14}) {
        t.fill(
            x, 2, z, x, H - 2, z, metal.equals("diamond") ? "polished_deepslate" : "quartz_pillar");
      }
    }
    for (final int[] lantern : new int[][] {{7, 6}, {15, 6}, {7, 13}, {15, 13}}) {
      t.set(lantern[0], H - 2, lantern[1], of("lantern", "hanging", "true"));
    }
    VaultFixtures.highLamp(t, 11, H - 2, 9);
    for (final int z : new int[] {6, 11}) {
      VaultFixtures.box(t, 2, 2, z, "east");
      VaultFixtures.box(t, 20, 2, z, "west");
    }
    switch (metal) {
      case "gold" -> {
        VaultFixtures.box(t, 2, 2, 15, "east");
        VaultFixtures.box(t, 20, 2, 15, "west", "bonus");
      }
      case "iron" -> {
        VaultFixtures.box(t, 2, 2, 15, "east");
        VaultFixtures.box(t, 20, 2, 15, "west");
      }
      default -> innerVault(t);
    }
    Furnishing.lockers(t, 1, 3, 2, 1, 7, D - 3, "east");
    Furnishing.lockers(t, W - 2, 3, 2, W - 2, 7, D - 3, "west");
    Furnishing.lockers(t, 3, 2, D - 2, W - 4, 6, D - 2, "north");
    if (metal.equals("diamond")) {
      t.set(11, 3, 17, AIR);
    }
    t.jigsaw(
        11,
        1,
        0,
        "north",
        "bank_" + metal + "_room",
        "bank_" + metal + "_door",
        "minecraft:empty",
        SHELL,
        "aligned",
        "north",
        0);
    return t;
  }

  static int seedX(final int w) {
    return w % 2 == 0 ? 11 + w / 2 : 11 + (w - 1) / 2;
  }

  private static void doorway(final Template t, final String metal, final int w, final int h) {
    final int s = seedX(w);
    VaultFixtures.seed(t, s, 2, 0, "south", metal, w, h);
    for (int x = s - w + 1; x <= s; x++) {
      for (int y = 2; y < 2 + h; y++) {
        if (x != s || y != 2) {
          t.set(x, y, 0, AIR);
        }
      }
    }
    t.air(s - w + 2, 2, 1, s, 1 + h, 1);
  }

  private static void innerVault(final Template t) {
    t.fill(6, 2, 15, 9, 4, 15, "iron_bars");
    t.fill(13, 2, 15, 16, 4, 15, "iron_bars");
    t.fill(9, 1, 16, 13, 1, 17, "chiseled_deepslate");
    VaultFixtures.box(t, 11, 2, 17, "north", "top");
    VaultFixtures.crewBox(t, 5, 2, 1, "south");
    for (final int[] post : new int[][] {{8, 12}, {14, 12}}) {
      t.fill(post[0], 2, post[1], post[0], 7, post[1], "polished_deepslate");
    }
    for (final int[] source : new int[][] {{3, 16}, {19, 16}, {6, 17}, {16, 17}}) {
      t.set(source[0], 1, source[1], "waxed_copper_grate");
      VaultFixtures.marker(t, source[0], 2, source[1], "fluid_source");
    }
    t.jigsaw(
        11,
        0,
        9,
        "down",
        "bank_room_floor",
        "bank_cistern_top",
        NAMESPACE + "vault/bank/cistern",
        SHELL,
        "aligned",
        "north",
        0);
  }
}
