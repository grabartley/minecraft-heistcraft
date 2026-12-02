package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

final class Sketch {

  static final ShapeBook BOOK = new ShapeBook();
  private static final int SIZE = 16;

  private final AuditGrid grid = new AuditGrid(-2, -8, -2, SIZE + 2, SIZE + 2, SIZE + 2);
  private final Map<Character, AuditCell> key = new HashMap<>();
  private final List<AuditFixture> fixtures = new ArrayList<>();
  private final List<SealedOpening> sealed = new ArrayList<>();
  private final List<List<int[]>> ways = new ArrayList<>();
  private OptionalInt ground = OptionalInt.empty();

  Sketch() {
    key.put('#', cell("minecraft:stone"));
    key.put('.', AuditCell.AIR);
    key.put('_', cell("minecraft:stone_slab", "type", "bottom"));
    key.put('^', cell("minecraft:stone_slab", "type", "top"));
    key.put('n', cell("minecraft:stone_stairs", "facing", "north", "half", "bottom"));
    key.put('e', cell("minecraft:stone_stairs", "facing", "east", "half", "bottom"));
    key.put('f', cell("minecraft:oak_fence"));
    key.put('H', cell("minecraft:ladder", "facing", "south"));
    key.put('~', cell("minecraft:water"));
    key.put('L', cell("minecraft:lava"));
    key.put('b', cell("minecraft:iron_bars", "east", "true", "west", "true"));
  }

  static AuditCell cell(final String block, final String... properties) {
    final Map<String, String> found = new HashMap<>();
    for (int index = 0; index < properties.length; index += 2) {
      found.put(properties[index], properties[index + 1]);
    }
    return BOOK.cell(block, found);
  }

  Sketch use(final char symbol, final AuditCell cell) {
    key.put(symbol, cell);
    return this;
  }

  Sketch layer(final int y, final String... rows) {
    for (int z = 0; z < rows.length; z++) {
      for (int x = 0; x < rows[z].length(); x++) {
        final char symbol = rows[z].charAt(x);
        if (symbol != ' ') {
          grid.put(x, y, z, key.get(symbol));
        }
      }
    }
    return this;
  }

  Sketch fixture(final VaultFixture kind, final int x, final int y, final int z) {
    fixtures.add(new AuditFixture(kind, x, y, z));
    return this;
  }

  Sketch sealed(final SealedOpening opening) {
    sealed.add(opening);
    return this;
  }

  Sketch way(final int x, final int y, final int z) {
    ways.add(List.of(new int[] {x, y, z}));
    return this;
  }

  Sketch ground(final int y) {
    ground = OptionalInt.of(y);
    return this;
  }

  AuditGrid grid() {
    return grid;
  }

  AuditSite site() {
    return site(List.of());
  }

  AuditSite site(final List<Template.Exemption> exemptions) {
    final Template template = new Template("sketch", SIZE, SIZE, SIZE, List.of(), exemptions);
    return new AuditSite(
        "sketch",
        grid,
        List.of(new PlacedPiece(template, 0, 0, 0, 0)),
        fixtures,
        sealed,
        ways,
        ground,
        false,
        BOOK);
  }

  static List<AuditRule> rules(final AuditSite site) {
    return site.faults().stream().map(AuditFault::rule).distinct().toList();
  }
}
