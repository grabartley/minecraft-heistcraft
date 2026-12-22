package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class JigsawAssembler {

  private static final String NO_POOL = "minecraft:empty";
  private static final String ROLLABLE = "rollable";
  private static final int QUARTERS = 4;

  private final TemplateLibrary library;

  public JigsawAssembler(final TemplateLibrary library) {
    this.library = library;
  }

  private record Open(PlacedPiece piece, Template.Block jigsaw, int level) {}

  public Layout assemble(final StructureDef structure, final Template start, final int pick) {
    final List<PlacedPiece> pieces = new ArrayList<>();
    final List<AuditFault> problems = new ArrayList<>();
    final PlacedPiece first = new PlacedPiece(start, 0, 0, 0, 0);
    pieces.add(first);
    final Deque<Open> open = new ArrayDeque<>();
    start.jigsaws().forEach(jigsaw -> open.add(new Open(first, jigsaw, 1)));
    while (!open.isEmpty()) {
      final Open next = open.poll();
      final Template.Jigsaw jigsaw = next.jigsaw().jigsaw();
      if (!NO_POOL.equals(jigsaw.pool()) && next.level() <= structure.depth()) {
        attach(next, pieces, open, problems, pick);
      }
    }
    return new Layout(start.path() + "#" + pick, structure, List.copyOf(pieces), problems);
  }

  private void attach(
      final Open from,
      final List<PlacedPiece> pieces,
      final Deque<Open> open,
      final List<AuditFault> problems,
      final int pick) {
    final Template.Jigsaw jigsaw = from.jigsaw().jigsaw();
    final Template.Block cell = from.jigsaw();
    final int[] at = from.piece().world(cell.x(), cell.y(), cell.z());
    final String facing = Compass.turned(jigsaw.facing(), from.piece().turns());
    final int[] target = {
      at[0] + Compass.dx(facing), at[1] + Compass.dy(facing), at[2] + Compass.dz(facing)
    };
    final List<Template> pool = library.pool(jigsaw.pool());
    for (int index = 0; index < pool.size(); index++) {
      final Template candidate = pool.get((index + pick) % pool.size());
      final PlacedPiece placed = fit(candidate, jigsaw, from, facing, target, pieces);
      if (placed != null) {
        pieces.add(placed);
        placed.template().jigsaws().stream()
            .filter(other -> !opensOnto(other, placed, target))
            .forEach(other -> open.add(new Open(placed, other, from.level() + 1)));
        return;
      }
    }
    problems.add(
        new AuditFault(
            AuditRule.ASSEMBLY,
            from.piece().template().path(),
            cell.x(),
            cell.y(),
            cell.z(),
            "no piece of " + jigsaw.pool() + " fits " + jigsaw.name()));
  }

  private static boolean opensOnto(
      final Template.Block jigsaw, final PlacedPiece piece, final int[] target) {
    final int[] at = piece.world(jigsaw.x(), jigsaw.y(), jigsaw.z());
    return at[0] == target[0] && at[1] == target[1] && at[2] == target[2];
  }

  private static PlacedPiece fit(
      final Template candidate,
      final Template.Jigsaw jigsaw,
      final Open from,
      final String facing,
      final int[] target,
      final List<PlacedPiece> pieces) {
    for (final Template.Block other : candidate.jigsaws()) {
      if (!other.jigsaw().name().equals(jigsaw.target())) {
        continue;
      }
      for (int turns = 0; turns < QUARTERS; turns++) {
        if (joins(jigsaw, from.piece().turns(), facing, other.jigsaw(), turns)) {
          final PlacedPiece probe = new PlacedPiece(candidate, turns, 0, 0, 0);
          final int[] local = probe.world(other.x(), other.y(), other.z());
          final PlacedPiece placed =
              new PlacedPiece(
                  candidate,
                  turns,
                  target[0] - local[0],
                  target[1] - local[1],
                  target[2] - local[2]);
          if (pieces.stream().noneMatch(placed::overlaps)) {
            return placed;
          }
        }
      }
    }
    return null;
  }

  private static boolean joins(
      final Template.Jigsaw parent,
      final int parentTurns,
      final String facing,
      final Template.Jigsaw child,
      final int turns) {
    if (!Compass.turned(child.facing(), turns).equals(Compass.opposite(facing))) {
      return false;
    }
    if (Compass.isFlat(child.facing())) {
      return true;
    }
    return ROLLABLE.equals(parent.joint())
        || Compass.turned(child.top(), turns).equals(Compass.turned(parent.top(), parentTurns));
  }
}
