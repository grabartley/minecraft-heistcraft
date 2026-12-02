package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import java.util.Map;

final class ReserveSideRoom {

  static final int W = 9;
  static final int H = 6;
  static final int D = 8;
  static final String SEALED_REASON =
      "the room is behind a side door that only grows from its seed when the structure is placed";

  private ReserveSideRoom() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/deep_reserve/side_room_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "deepslate_bricks");
    t.air(1, 2, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "polished_deepslate");
    t.air(4, 2, D - 1, 4, 3, D - 1);
    t.set(2, 2, 1, of("barrel", "facing", "south", "open", "false"), stash());
    t.fill(5, 2, 1, 6, 2, 1, "barrel");
    t.set(6, 3, 1, "barrel");
    if (variant.equals("a")) {
      recordStacks(t);
    } else {
      surveyCamp(t);
    }
    t.set(4, 4, 3, of("soul_lantern", "hanging", "true"));
    for (final int[] corner : new int[][] {{1, 1}, {7, 6}}) {
      t.exempt(corner[0], 2, corner[1], "ROOM", SEALED_REASON);
    }
    t.jigsaw(
        4,
        1,
        D - 1,
        "south",
        "reserve_side_room",
        "reserve_side",
        "minecraft:empty",
        "minecraft:polished_deepslate",
        "aligned",
        "north",
        0);
    return t;
  }

  static Map<String, Object> stash() {
    return Nbt.compound(
        "id",
        MC + "barrel",
        "Items",
        NbtList.compounds(
            List.of(
                Nbt.compound("Slot", (byte) 0, "id", MC + "white_wool", "count", 16),
                Nbt.compound("Slot", (byte) 1, "id", MC + "snowball", "count", 8))));
  }

  private static void recordStacks(final Template t) {
    for (final int x : new int[] {1, 7}) {
      t.fill(x, 2, 2, x, 4, 5, "bookshelf");
      t.fill(x, 4, 2, x, 4, 5, of("chiseled_bookshelf", "facing", x == 1 ? "east" : "west"));
    }
    t.fill(2, 3, 2, 2, 3, 5, of("chain", "axis", "z"));
    t.fill(6, 3, 2, 6, 3, 5, of("chain", "axis", "z"));
    Books.loreLectern(t, 4, 2, 1, "south", "reserve", "stacks", "Stack Register");
    t.fill(5, 1, 5, 6, 1, 6, "sculk");
    t.set(6, 2, 6, of("sculk_vein", "down", "true", "waterlogged", "false"));
  }

  private static void surveyCamp(final Template t) {
    t.fill(1, 4, 3, 2, 4, 6, "white_wool");
    t.set(1, 2, 4, of("brown_bed", "facing", "south", "part", "foot", "occupied", "false"));
    t.set(1, 2, 5, of("brown_bed", "facing", "south", "part", "head", "occupied", "false"));
    t.set(
        5,
        2,
        4,
        of(
            "campfire",
            "lit",
            "false",
            "facing",
            "north",
            "signal_fire",
            "false",
            "waterlogged",
            "false"));
    t.set(7, 2, 2, "cartography_table");
    Books.loreLectern(t, 7, 2, 3, "west", "reserve", "survey", "Survey Notes");
    t.set(7, 2, 5, "barrel");
    t.set(7, 3, 5, of("lantern", "hanging", "false"));
    t.fill(1, 1, 5, 3, 1, 6, "sculk");
    t.set(3, 2, 5, of("sculk_vein", "down", "true", "waterlogged", "false"));
  }
}
