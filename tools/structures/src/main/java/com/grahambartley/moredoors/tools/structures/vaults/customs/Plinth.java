package com.grahambartley.moredoors.tools.structures.vaults.customs;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.AIR;
import static com.grahambartley.moredoors.tools.structures.template.BlockState.MD;
import static com.grahambartley.moredoors.tools.structures.template.BlockState.of;
import static com.grahambartley.moredoors.tools.structures.vaults.customs.Stairwell.PLINTH;
import static com.grahambartley.moredoors.tools.structures.vaults.customs.Stairwell.STAIR_ROWS;

import com.grahambartley.moredoors.tools.structures.nbt.NbtList;
import com.grahambartley.moredoors.tools.structures.template.Fixture;
import com.grahambartley.moredoors.tools.structures.template.Jigsaw;
import com.grahambartley.moredoors.tools.structures.template.Pos;
import com.grahambartley.moredoors.tools.structures.template.Template;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class Plinth {

  static final int APPROACH = 6;
  static final int LOW_TIDE_STEPS = 5;

  private Plinth() {}

  static Template raise(final Template hall, final CustomsPalette p) {
    final String base = of(p.base());
    final Template n =
        new Template(hall.path(), hall.sizeX(), hall.sizeY() + PLINTH, hall.sizeZ() + APPROACH - 1);
    lift(hall, n);
    fillPlinth(n, base);
    spliceStairwell(n, base);
    for (int step = 1; step <= LOW_TIDE_STEPS; step++) {
      for (int x = 13; x < 19; x++) {
        n.set(
            x,
            PLINTH + 1 - step,
            20 + step,
            of(p.baseStairs(), "facing", "north", "half", "bottom"));
        n.fill(x, 0, 20 + step, x, PLINTH - step, 20 + step, p.base());
      }
    }
    final int doorRow = PLINTH + 3;
    for (int z = 18; z < 20 + APPROACH; z++) {
      final int floor = doorRow + Math.max(0, z - 19);
      for (int x = 12; x < 19; x++) {
        for (int y = floor; y < doorRow + 12; y++) {
          n.cells().putIfAbsent(new Pos(x, y, z), AIR);
        }
      }
    }
    n.jigsaw(
        23,
        0,
        10,
        "down",
        "customs_stairs",
        "customs_stair_top",
        MD + "vault/customs_house/stairwell",
        p.base(),
        "aligned",
        "north",
        0);
    n.clearFrom(doorRow);
    return n;
  }

  private static void lift(final Template hall, final Template n) {
    hall.cells().forEach((pos, state) -> n.cells().put(pos.offset(0, PLINTH, 0), state));
    hall.blockData().forEach((pos, data) -> n.blockData().put(pos.offset(0, PLINTH, 0), data));
    for (final Fixture fixture : hall.fixtures()) {
      n.fixtures().add(fixture.moved(fixture.pos().offset(0, PLINTH, 0)));
    }
    hall.exemptions().forEach(e -> n.exemptions().add(e.moved(0, PLINTH, 0)));
    for (final Map<String, Object> entity : hall.entities()) {
      final List<Object> at = ((NbtList) entity.get("blockPos")).items();
      @SuppressWarnings("unchecked")
      final Map<String, Object> data = (Map<String, Object>) entity.get("nbt");
      n.entity((Integer) at.get(0), (Integer) at.get(1) + PLINTH, (Integer) at.get(2), data);
    }
    for (final Jigsaw jigsaw : hall.jigsaws()) {
      n.jigsaws().add(jigsaw.moved(jigsaw.pos().offset(0, PLINTH, 0), jigsaw.finalState()));
    }
    n.loreKeys().addAll(hall.loreKeys());
  }

  private static void fillPlinth(final Template n, final String base) {
    final List<int[]> columns = new ArrayList<>();
    for (int x = 2; x < 29; x++) {
      columns.add(new int[] {x, 2, 18});
    }
    for (int x = 12; x < 19; x++) {
      columns.add(new int[] {x, 19, 19});
    }
    for (int x = 12; x < 19; x++) {
      columns.add(new int[] {x, 0, 1});
    }
    for (final int[] column : columns) {
      for (int z = column[1]; z <= column[2]; z++) {
        for (int y = 0; y <= PLINTH; y++) {
          n.cells().putIfAbsent(new Pos(column[0], y, z), base);
        }
      }
    }
  }

  private static void spliceStairwell(final Template n, final String base) {
    final Template shaft = Stairwell.build("a", STAIR_ROWS).template();
    final String plain = of("stone_bricks");
    shaft
        .cells()
        .forEach(
            (pos, state) -> {
              final int row = pos.y() - (STAIR_ROWS - PLINTH);
              if (row >= 0) {
                n.cells()
                    .put(
                        new Pos(pos.x() + 19, row, pos.z() + 6),
                        state.equals(plain) ? base : state);
              }
            });
  }
}
