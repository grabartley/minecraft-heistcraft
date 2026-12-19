package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.world.RoomSocket;

final class VaultHall {

  static final RoomSocket END = new RoomSocket("waystation", "end");
  static final RoomSocket SIDE = new RoomSocket("waystation", "side");
  static final int W = 16;
  static final int H = 7;
  static final int D = 5;
  static final int FLOOR = 1;
  static final int SIDE_DOOR_X = 6;

  private VaultHall() {}

  static Template build(final String variant) {
    final boolean light = variant.equals("a");
    final Template t = new Template("vault/waystation/vault_hall_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "stone_bricks");
    t.air(1, FLOOR + 1, 1, W - 2, H - 2, D - 2);
    t.fill(0, FLOOR, 1, W - 1, FLOOR, D - 2, light ? "polished_andesite" : "polished_deepslate");
    t.fill(1, FLOOR, 2, W - 2, FLOOR, 2, "smooth_stone");
    t.air(0, FLOOR + 1, 2, 0, FLOOR + 3, 3);
    t.air(W - 1, FLOOR + 1, 2, W - 1, FLOOR + 3, 3);
    t.air(SIDE_DOOR_X, FLOOR + 1, 0, SIDE_DOOR_X + 1, FLOOR + 3, 0);
    for (final int x : new int[] {3, 11}) {
      t.fill(x, FLOOR + 1, 3, x, FLOOR + 4, 3, light ? "stone_bricks" : "deepslate_bricks");
      Furnishing.hangingLantern(t, x, H - 2, 1, false, 0);
    }
    t.set(13, FLOOR + 1, 3, "barrel");
    t.set(13, FLOOR + 2, 3, of("candle", "candles", 1, "lit", "false"));
    t.set(1, FLOOR + 1, 1, "barrel");
    VaultFixtures.lamp(t, 8, H - 2, 2);
    t.jigsaw(
        0,
        FLOOR,
        2,
        "west",
        "waystation_hall",
        "waystation_hall_door",
        Template.EMPTY_POOL,
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        FLOOR,
        2,
        "east",
        "waystation_room_door",
        "waystation_room",
        END.pool(),
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    t.jigsaw(
        SIDE_DOOR_X,
        FLOOR,
        0,
        "north",
        "waystation_room_door",
        "waystation_room",
        SIDE.pool(),
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    return t;
  }
}
