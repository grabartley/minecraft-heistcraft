package com.grahambartley.heistcraft.tools.structures.decor;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Connections;
import com.grahambartley.heistcraft.tools.structures.template.Facing;
import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;

public final class VaultFixtures {

  public static final String HIGH_LAMP_REASON =
      "an alarm lamp hangs from the ceiling out of hand reach so its beams clear heads, and no"
          + " player action touches it";

  private static final int KEYHOLE_FROM_CREW_BOX = 3;

  private VaultFixtures() {}

  public static void marker(
      final Template t, final int x, final int y, final int z, final String kind) {
    t.set(x, y, z, BlockState.of(NAMESPACE + "vault_marker", "kind", kind));
    t.addFixture(Fixture.at(kind, new Pos(x, y, z)));
  }

  public static void route(
      final Template t, final int x, final int y, final int z, final int patrol, final int route) {
    t.set(
        x,
        y,
        z,
        BlockState.of(
            NAMESPACE + "vault_marker", "kind", "route", "patrol", patrol, "route", route));
    t.addFixture(Fixture.at("route", new Pos(x, y, z)));
  }

  public static void seed(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String metal,
      final int width,
      final int height) {
    t.set(
        x,
        y,
        z,
        BlockState.of(
            NAMESPACE + "sealed_door_seed",
            "facing",
            facing,
            "metal",
            metal,
            "width",
            width,
            "height",
            height));
    t.addFixture(new Fixture("door_seed", new Pos(x, y, z), facing, metal, width, height));
  }

  public static void sideDoor(
      final Template t, final int x, final int y, final int z, final String facing) {
    t.set(x, y, z, BlockState.of(NAMESPACE + "side_door_seed", "facing", facing));
    t.addFixture(new Fixture("side_door", new Pos(x, y, z), facing, null, 0, 0));
  }

  public static void box(
      final Template t, final int x, final int y, final int z, final String facing) {
    box(t, x, y, z, facing, "ordinary");
  }

  public static void box(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String kind) {
    t.set(x, y, z, BlockState.of(NAMESPACE + "deposit_box", "facing", facing, "kind", kind));
    t.addFixture(Fixture.at("box_" + kind, new Pos(x, y, z)));
  }

  public static void crewBox(
      final Template t, final int x, final int y, final int z, final String facing) {
    claim(t, x, y, z);
    t.set(
        x,
        y,
        z,
        BlockState.of(NAMESPACE + "deposit_box", "facing", facing, "kind", "crew", "lock", "twin"));
    t.addFixture(Fixture.at("crew_box", new Pos(x, y, z)));
    final Pos front = Facing.STEP.get(facing);
    for (final int side : new int[] {-KEYHOLE_FROM_CREW_BOX, KEYHOLE_FROM_CREW_BOX}) {
      final int keyX = x + front.z() * side;
      final int keyZ = z + front.x() * side;
      claim(t, keyX, y + 1, keyZ);
      if (!Connections.solidFull(t.get(keyX - front.x(), y + 1, keyZ - front.z()))) {
        throw new IllegalStateException(
            t.path() + ": no wall behind the keyhole at " + new Pos(keyX, y + 1, keyZ));
      }
      t.set(keyX, y + 1, keyZ, BlockState.of(NAMESPACE + "twin_keyhole", "facing", facing));
      t.addFixture(Fixture.at("twin_keyhole", new Pos(keyX, y + 1, keyZ)));
    }
  }

  private static void claim(final Template t, final int x, final int y, final int z) {
    final String cell = t.get(x, y, z);
    if (!AIR.equals(cell)) {
      throw new IllegalStateException(
          t.path() + ": " + new Pos(x, y, z) + " already holds " + cell);
    }
  }

  public static void bell(final Template t, final int x, final int y, final int z) {
    bell(t, x, y, z, "north", "ceiling");
  }

  public static void bell(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String attachment) {
    t.set(x, y, z, BlockState.of("bell", "facing", facing, "attachment", attachment));
    t.addFixture(Fixture.at("bell", new Pos(x, y, z)));
  }

  public static void lamp(final Template t, final int x, final int y, final int z) {
    t.set(x, y, z, NAMESPACE + "vault_lamp");
    t.addFixture(Fixture.at("lamp", new Pos(x, y, z)));
  }

  public static void highLamp(final Template t, final int x, final int y, final int z) {
    lamp(t, x, y, z);
    t.exempt(x, y, z, "REACH", HIGH_LAMP_REASON);
  }

  public static void bellPull(
      final Template t,
      final Pos bell,
      final int px,
      final int py,
      final int pz,
      final String side) {
    bellPull(t, bell, px, py, pz, side, bell.y() + 1);
  }

  public static void bellPull(
      final Template t,
      final Pos bell,
      final int px,
      final int py,
      final int pz,
      final String side,
      final int ropeTop) {
    t.set(px, py, pz, BlockState.of(NAMESPACE + "vault_bell_pull", "facing", side, "cut", "false"));
    t.addFixture(Fixture.at("bell_pull", new Pos(px, py, pz)));
    for (int y = py + 1; y < ropeTop; y++) {
      t.set(px, y, pz, BlockState.of(NAMESPACE + "vault_bell_rope", "facing", side));
    }
    if (pz == bell.z()) {
      final int step = bell.x() > px ? 1 : -1;
      for (int x = px; step > 0 ? x < bell.x() : x > bell.x(); x += step) {
        t.set(x, ropeTop, pz, BlockState.of("chain", "axis", "x"));
      }
    } else {
      final int step = bell.z() > pz ? 1 : -1;
      for (int z = pz; step > 0 ? z < bell.z() : z > bell.z(); z += step) {
        t.set(px, ropeTop, z, BlockState.of("chain", "axis", "z"));
      }
    }
  }

  public static void shutter(
      final Template t, final int x, final int y, final int z, final String facing) {
    t.set(x, y, z, BlockState.of(NAMESPACE + "vault_shutter", "facing", facing));
    t.addFixture(Fixture.at("shutter", new Pos(x, y, z)));
  }
}
