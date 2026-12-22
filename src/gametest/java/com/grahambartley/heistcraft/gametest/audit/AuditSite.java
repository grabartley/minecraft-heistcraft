package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

public final class AuditSite {

  private final String name;
  private final AuditGrid grid;
  private final List<PlacedPiece> pieces;
  private final List<AuditFixture> fixtures;
  private final List<SealedOpening> sealed;
  private final List<List<int[]>> waysIn;
  private final OptionalInt groundY;
  private final boolean buried;
  private final CellSource cells;
  private final BitSet insidePieces;
  private static final Set<String> GROWTH =
      Set.of(
          "minecraft:glow_lichen",
          "minecraft:snow",
          "minecraft:short_grass",
          "minecraft:tall_grass",
          "minecraft:fern",
          "minecraft:large_fern",
          "minecraft:moss_carpet");
  private final BitSet built;
  private final BitSet builtEmpty;
  private boolean placedInWorld;
  private AuditGrid openScene;
  private List<WalkMap> waysWalked;
  private final Set<String> faultKeys = new LinkedHashSet<>();
  private final List<AuditFault> faults = new ArrayList<>();
  private final Set<String> excused = new LinkedHashSet<>();

  public AuditSite(
      final String name,
      final AuditGrid grid,
      final List<PlacedPiece> pieces,
      final List<AuditFixture> fixtures,
      final List<SealedOpening> sealed,
      final List<List<int[]>> waysIn,
      final OptionalInt groundY,
      final boolean buried,
      final CellSource cells) {
    this.name = name;
    this.grid = grid;
    this.pieces = pieces;
    this.fixtures = fixtures;
    this.sealed = sealed;
    this.waysIn = waysIn;
    this.groundY = groundY;
    this.buried = buried;
    this.cells = cells;
    insidePieces = new BitSet(grid.volume());
    built = new BitSet(grid.volume());
    builtEmpty = new BitSet(grid.volume());
    for (final PlacedPiece piece : pieces) {
      for (int x = piece.originX(); x <= piece.maxX(); x++) {
        for (int z = piece.originZ(); z <= piece.maxZ(); z++) {
          for (int y = piece.originY(); y <= piece.maxY(); y++) {
            insidePieces.set(grid.index(x, y, z));
          }
        }
      }
      for (final Template.Block block : piece.template().blocks()) {
        final int[] at = piece.world(block.x(), block.y(), block.z());
        if (grid.contains(at[0], at[1], at[2])) {
          built.set(grid.index(at[0], at[1], at[2]));
          builtEmpty.set(
              grid.index(at[0], at[1], at[2]), block.name().equals(AuditCell.AIR.block()));
        }
      }
    }
  }

  public boolean inWorld() {
    return placedInWorld;
  }

  public AuditSite placedInWorld() {
    placedInWorld = true;
    return this;
  }

  public AuditGrid openScene() {
    if (openScene == null) {
      openScene = SiteScenes.open(this);
    }
    return openScene;
  }

  public List<WalkMap> waysWalked() {
    if (waysWalked == null) {
      final Walker walker = new Walker(openScene(), Body.PLAYER, Stride.WALK);
      waysWalked = waysIn.stream().map(walker::from).toList();
    }
    return waysWalked;
  }

  public String name() {
    return name;
  }

  public AuditGrid grid() {
    return grid;
  }

  public List<PlacedPiece> pieces() {
    return pieces;
  }

  public List<AuditFixture> fixtures() {
    return fixtures;
  }

  public List<AuditFixture> fixtures(final VaultFixture kind) {
    return fixtures.stream().filter(fixture -> fixture.kind() == kind).toList();
  }

  public List<SealedOpening> sealed() {
    return sealed;
  }

  public List<List<int[]>> waysIn() {
    return waysIn;
  }

  public OptionalInt groundY() {
    return groundY;
  }

  public boolean buried() {
    return buried;
  }

  public CellSource cells() {
    return cells;
  }

  public boolean inPiece(final int x, final int y, final int z) {
    return grid.contains(x, y, z) && insidePieces.get(grid.index(x, y, z));
  }

  public boolean isTerrain(final int x, final int y, final int z) {
    return grid.contains(x, y, z) && !built.get(grid.index(x, y, z));
  }

  public boolean grewIn(final int x, final int y, final int z) {
    return placedInWorld
        && grid.contains(x, y, z)
        && builtEmpty.get(grid.index(x, y, z))
        && grows(grid.at(x, y, z));
  }

  private static boolean grows(final AuditCell cell) {
    return cell.named("_leaves")
        || cell.named("vine")
        || cell.named("vines")
        || GROWTH.contains(cell.block());
  }

  private boolean isNaturalBlock(final int x, final int y, final int z) {
    return placedInWorld && isTerrain(x, y, z) && !grid.at(x, y, z).isAir();
  }

  public void markBuilt(final int x, final int y, final int z) {
    if (grid.contains(x, y, z)) {
      built.set(grid.index(x, y, z));
    }
  }

  public boolean holdsBuilt(final LongSet cells) {
    return !placedInWorld
        || cells
            .longStream()
            .anyMatch(
                cell ->
                    !isTerrain(WalkMap.keyX(cell), WalkMap.keyY(cell), WalkMap.keyZ(cell))
                        || !isTerrain(
                            WalkMap.keyX(cell), WalkMap.keyY(cell) - 1, WalkMap.keyZ(cell)));
  }

  public boolean builtNear(final int x, final int y, final int z, final int reach) {
    for (int dx = -reach; dx <= reach; dx++) {
      for (int dz = -reach; dz <= reach; dz++) {
        for (int dy = -2; dy <= 1; dy++) {
          if (grid.contains(x + dx, y + dy, z + dz) && !isTerrain(x + dx, y + dy, z + dz)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  public void report(
      final AuditRule rule, final int x, final int y, final int z, final String note) {
    final PlacedPiece owner = ownerOf(x, y, z);
    if (owner == null || isNaturalBlock(x, y, z) || grewIn(x, y, z)) {
      return;
    }
    final int[] local = owner.local(x, y, z);
    final Template template = owner.template();
    final AuditFault fault =
        new AuditFault(rule, template.path(), local[0], local[1], local[2], note);
    final boolean exempt =
        template.exemptions().stream()
            .anyMatch(
                exemption ->
                    exemption.rule() == rule
                        && exemption.x() == local[0]
                        && exemption.y() == local[1]
                        && exemption.z() == local[2]);
    if (exempt) {
      excused.add(fault.key());
    } else {
      add(fault);
    }
  }

  public boolean excusesAnyOf(final AuditRule rule, final LongSet cells) {
    for (final long cell : cells) {
      final int x = WalkMap.keyX(cell);
      final int y = WalkMap.keyY(cell);
      final int z = WalkMap.keyZ(cell);
      final PlacedPiece owner = ownerOf(x, y, z);
      if (owner == null) {
        continue;
      }
      final int[] local = owner.local(x, y, z);
      for (final Template.Exemption exemption : owner.template().exemptions()) {
        if (exemption.rule() == rule
            && exemption.x() == local[0]
            && exemption.y() == local[1]
            && exemption.z() == local[2]) {
          excused.add(
              new AuditFault(rule, owner.template().path(), local[0], local[1], local[2], "")
                  .key());
          return true;
        }
      }
    }
    return false;
  }

  public void reportOne(final AuditRule rule, final List<int[]> cells, final String note) {
    cells.stream()
        .filter(cell -> ownerOf(cell[0], cell[1], cell[2]) != null)
        .min(
            Comparator.comparing(
                    (int[] cell) -> ownerOf(cell[0], cell[1], cell[2]).template().path())
                .thenComparing(this::localOrder))
        .ifPresent(cell -> report(rule, cell[0], cell[1], cell[2], note));
  }

  private String localOrder(final int[] cell) {
    final int[] local = ownerOf(cell[0], cell[1], cell[2]).local(cell[0], cell[1], cell[2]);
    return String.format("%05d %05d %05d", local[1], local[0], local[2]);
  }

  private PlacedPiece ownerOf(final int x, final int y, final int z) {
    return pieces.stream().filter(piece -> piece.contains(x, y, z)).findFirst().orElse(null);
  }

  public void add(final AuditFault fault) {
    if (faultKeys.add(fault.key())) {
      faults.add(fault);
    }
  }

  public List<AuditFault> faults() {
    return List.copyOf(faults);
  }

  public Set<String> excused() {
    return Set.copyOf(excused);
  }
}
