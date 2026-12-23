package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.StringIdentifiable;

public final class LayoutSites {

  private static final int MARGIN = 3;
  private static final String MARKER = "heistcraft:vault_marker";
  private static final String DOOR_SEED = "heistcraft:sealed_door_seed";
  private static final String JIGSAW = "minecraft:jigsaw";
  private static final Pattern STATE = Pattern.compile("([^\\[]+)(?:\\[(.*)])?");
  private static final Map<String, VaultFixture> BLOCK_FIXTURES =
      Map.of(
          "minecraft:bell", VaultFixture.BELL,
          "heistcraft:vault_bell_pull", VaultFixture.BELL_PULL,
          "heistcraft:vault_lamp", VaultFixture.LAMP,
          "heistcraft:vault_shutter", VaultFixture.SHUTTER,
          "heistcraft:twin_keyhole", VaultFixture.TWIN_KEYHOLE,
          "minecraft:sculk_catalyst", VaultFixture.CATALYST);

  private final CellSource source;

  public LayoutSites(final CellSource source) {
    this.source = source;
  }

  public AuditSite site(final Layout layout) {
    final AuditGrid grid = emptyGrid(layout);
    final List<AuditFixture> fixtures = new ArrayList<>();
    final List<SealedOpening> sealed = new ArrayList<>();
    for (final PlacedPiece piece : layout.pieces()) {
      for (final Template.Block block : piece.template().blocks()) {
        place(piece, block, grid, fixtures, sealed);
      }
    }
    final OptionalInt ground = layout.structure().groundY();
    ground.ifPresent(height -> layGround(grid, height));
    Joins.apply(grid, source);
    final AuditSite site =
        new AuditSite(
            layout.name(),
            grid,
            layout.pieces(),
            fixtures,
            sealed,
            WaysIn.of(grid, layout),
            ground,
            layout.structure().buried(),
            source);
    layout.problems().forEach(site::add);
    return site;
  }

  public AuditSite inWorld(
      final String name,
      final AuditGrid grid,
      final List<PlacedPiece> pieces,
      final List<int[]> ring,
      final CellSource worldCells) {
    final List<AuditFixture> fixtures = new ArrayList<>();
    final List<SealedOpening> sealed = new ArrayList<>();
    for (final PlacedPiece piece : pieces) {
      for (final Template.Block block : piece.template().blocks()) {
        collect(piece, block, fixtures, sealed);
      }
    }
    return new AuditSite(
            name,
            grid,
            pieces,
            fixtures,
            sealed,
            List.of(ring),
            OptionalInt.of(grid.minY()),
            false,
            worldCells)
        .placedInWorld();
  }

  private static AuditGrid emptyGrid(final Layout layout) {
    final List<PlacedPiece> pieces = layout.pieces();
    final int ground = layout.structure().groundY().orElse(0);
    return new AuditGrid(
        pieces.stream().mapToInt(PlacedPiece::originX).min().orElseThrow() - MARGIN,
        Math.min(ground, pieces.stream().mapToInt(PlacedPiece::originY).min().orElseThrow()) - 2,
        pieces.stream().mapToInt(PlacedPiece::originZ).min().orElseThrow() - MARGIN,
        pieces.stream().mapToInt(PlacedPiece::maxX).max().orElseThrow() + MARGIN,
        Math.max(ground, pieces.stream().mapToInt(PlacedPiece::maxY).max().orElseThrow()) + MARGIN,
        pieces.stream().mapToInt(PlacedPiece::maxZ).max().orElseThrow() + MARGIN);
  }

  private static void layGround(final AuditGrid grid, final int height) {
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
        for (int y = grid.minY(); y <= height; y++) {
          if (grid.isUnset(x, y, z)) {
            grid.put(x, y, z, AuditCell.GROUND);
          }
        }
      }
    }
  }

  private void place(
      final PlacedPiece piece,
      final Template.Block block,
      final AuditGrid grid,
      final List<AuditFixture> fixtures,
      final List<SealedOpening> sealed) {
    final int[] at = piece.world(block.x(), block.y(), block.z());
    final AuditCell cell = collect(piece, block, fixtures, sealed);
    grid.put(at[0], at[1], at[2], cell.is(MARKER) ? AuditCell.AIR : cell);
  }

  private AuditCell collect(
      final PlacedPiece piece,
      final Template.Block block,
      final List<AuditFixture> fixtures,
      final List<SealedOpening> sealed) {
    final int[] at = piece.world(block.x(), block.y(), block.z());
    final AuditCell cell =
        block.name().equals(JIGSAW)
            ? parsed(block.jigsaw().finalState())
            : source.cell(block.name(), block.properties(), piece.turns());
    if (cell.is(MARKER)) {
      fixtures.add(markerFixture(cell, at));
      return cell;
    }
    if (cell.is(DOOR_SEED)) {
      final SealedOpening opening =
          new SealedOpening(
              at[0],
              at[1],
              at[2],
              cell.property("facing"),
              Integer.parseInt(cell.property("width")),
              Integer.parseInt(cell.property("height")));
      sealed.add(opening);
      fixtures.add(new AuditFixture(VaultFixture.SEALED_DOOR, at[0], at[1], at[2]));
    }
    final VaultFixture fixture = fixtureOf(cell);
    if (fixture != null) {
      fixtures.add(new AuditFixture(fixture, at[0], at[1], at[2]));
    }
    return cell;
  }

  private static VaultFixture fixtureOf(final AuditCell cell) {
    if (cell.is("heistcraft:deposit_box")) {
      return boxKindNamed(cell.property("kind")).fixture();
    }
    return BLOCK_FIXTURES.get(cell.block());
  }

  private static DepositBoxKind boxKindNamed(final String name) {
    return name.isEmpty() ? DepositBoxKind.ORDINARY : named(DepositBoxKind.values(), name);
  }

  private static AuditFixture markerFixture(final AuditCell cell, final int[] at) {
    return new AuditFixture(
        named(VaultFixture.values(), cell.property("kind")), at[0], at[1], at[2]);
  }

  private static <T extends StringIdentifiable> T named(final T[] values, final String name) {
    return Arrays.stream(values)
        .filter(value -> value.asString().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No kind named " + name));
  }

  private AuditCell parsed(final String state) {
    final Matcher matcher = STATE.matcher(state);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Bad block state " + state);
    }
    final Map<String, String> properties = new TreeMap<>();
    if (matcher.group(2) != null) {
      for (final String pair : matcher.group(2).split(",")) {
        final String[] parts = pair.split("=");
        properties.put(parts[0], parts[1]);
      }
    }
    return source.cell(matcher.group(1), properties);
  }
}
