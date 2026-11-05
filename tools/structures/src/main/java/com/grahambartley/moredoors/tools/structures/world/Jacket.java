package com.grahambartley.moredoors.tools.structures.world;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.AIR;

import com.grahambartley.moredoors.tools.structures.template.Facing;
import com.grahambartley.moredoors.tools.structures.template.Fixture;
import com.grahambartley.moredoors.tools.structures.template.Jigsaw;
import com.grahambartley.moredoors.tools.structures.template.Pos;
import com.grahambartley.moredoors.tools.structures.template.Template;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Jacket {

  private Jacket() {}

  public static Template wrap(final Template inner, final String block) {
    return wrap(inner, ShellBlock.of(block));
  }

  public static Template wrap(final Template inner, final ShellBlock block) {
    final int sx = inner.sizeX();
    final int sy = inner.sizeY();
    final int sz = inner.sizeZ();
    final Template outer = new Template(inner.path(), sx + 2, sy + 2, sz + 2);
    outer.processors(inner.processors());
    outer.projection(inner.projection());
    inner.exemptions().forEach(e -> outer.exemptions().add(e.moved(1, 1, 1)));
    outer.loreKeys().addAll(inner.loreKeys());
    inner.cells().forEach((pos, state) -> outer.cells().put(pos.offset(1, 1, 1), state));
    inner.blockData().forEach((pos, data) -> outer.blockData().put(pos.offset(1, 1, 1), data));
    inner.fixtures().forEach(f -> outer.fixtures().add(f.moved(f.pos().offset(1, 1, 1))));
    for (int x = 0; x < sx + 2; x++) {
      for (int y = 0; y < sy + 2; y++) {
        for (int z = 0; z < sz + 2; z++) {
          if (x == 0 || x == sx + 1 || y == 0 || y == sy + 1 || z == 0 || z == sz + 1) {
            outer.cells().put(new Pos(x, y, z), block.at(x, y, z));
          }
        }
      }
    }
    for (final Fixture fixture : outer.fixtures()) {
      if (fixture.kind().equals("door_seed")) {
        openDoorway(outer, fixture);
      }
    }
    for (final Jigsaw jigsaw : inner.jigsaws()) {
      moveJigsaw(inner, outer, jigsaw, block);
    }
    return outer;
  }

  private static void openDoorway(final Template outer, final Fixture seed) {
    final Pos span = Facing.STEP.get(Facing.CLOCKWISE.get(seed.facing()));
    final Pos out = Facing.STEP.get(Facing.OPPOSITE.get(seed.facing()));
    final Pos pos = seed.pos();
    for (int c = 0; c < seed.width(); c++) {
      for (int r = 0; r < seed.height(); r++) {
        outer
            .cells()
            .put(
                new Pos(
                    pos.x() + span.x() * c + out.x(),
                    pos.y() + r,
                    pos.z() + span.z() * c + out.z()),
                AIR);
      }
    }
  }

  private static void moveJigsaw(
      final Template inner, final Template outer, final Jigsaw jigsaw, final ShellBlock block) {
    final Pos step = Facing.STEP.get(jigsaw.facing());
    final Pos shifted = jigsaw.pos().offset(1, 1, 1);
    final Pos to = shifted.offset(step);
    final Map<String, Object> data = new LinkedHashMap<>(inner.blockData().get(jigsaw.pos()));
    outer.set(to.x(), to.y(), to.z(), inner.cells().get(jigsaw.pos()), data);
    outer.cells().put(shifted, jigsaw.finalState());
    outer.blockData().remove(shifted);
    outer.jigsaws().add(jigsaw.moved(to, block.at(to.x(), to.y(), to.z())));
  }
}
