package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExplosiveCloudTest {

  private static final Vec3d CENTER = new Vec3d(10, 64, 10);
  private static final ExplosiveCloud SMOKE =
      ExplosiveCloud.opened(ExplosiveCloud.Kind.SMOKE, CENTER, 1000, null);
  private static final ExplosiveCloud GAS =
      ExplosiveCloud.opened(ExplosiveCloud.Kind.SLEEP_GAS, CENTER, 1000, null);

  @Test
  @DisplayName("smoke lasts 400 ticks and sleep gas 100")
  void lifetimes() {
    assertEquals(1400, SMOKE.expiresAt());
    assertEquals(1100, GAS.expiresAt());
    assertFalse(SMOKE.expired(1399));
    assertTrue(SMOKE.expired(1400));
    assertFalse(GAS.expired(1099));
    assertTrue(GAS.expired(1100));
  }

  @Test
  @DisplayName("a cloud holds every point within four blocks of its centre")
  void radiusFour() {
    assertTrue(SMOKE.holds(CENTER));
    assertTrue(SMOKE.holds(CENTER.add(4, 0, 0)));
    assertTrue(SMOKE.holds(CENTER.add(0, -4, 0)));
    assertFalse(SMOKE.holds(CENTER.add(4.01, 0, 0)));
    assertFalse(SMOKE.holds(CENTER.add(3, 3, 0)));
  }

  @Test
  @DisplayName("smoke hides a line that passes through it")
  void smokeHidesALineThroughIt() {
    assertTrue(SMOKE.hides(CENTER.add(-10, 0, 0), CENTER.add(10, 0, 0)));
    assertTrue(SMOKE.hides(CENTER.add(-10, 3, 0), CENTER.add(10, 3, 0)));
  }

  @Test
  @DisplayName("smoke hides anyone inside it and anyone looking out of it")
  void smokeHidesAnEndInside() {
    assertTrue(SMOKE.hides(CENTER.add(-20, 0, 0), CENTER.add(1, 0, 0)));
    assertTrue(SMOKE.hides(CENTER.add(1, 0, 0), CENTER.add(-20, 0, 0)));
  }

  @Test
  @DisplayName("smoke does not hide a line that passes it by")
  void smokeMissesALineBesideIt() {
    assertFalse(SMOKE.hides(CENTER.add(-10, 5, 0), CENTER.add(10, 5, 0)));
    assertFalse(SMOKE.hides(CENTER.add(5, 0, 0), CENTER.add(20, 0, 0)));
    assertFalse(SMOKE.hides(CENTER.add(6, 0, 0), CENTER.add(6, 0, 0)));
  }

  @Test
  @DisplayName("sleep gas never blocks sight")
  void gasHidesNothing() {
    assertFalse(GAS.hides(CENTER.add(-10, 0, 0), CENTER.add(10, 0, 0)));
    assertFalse(GAS.hides(CENTER, CENTER.add(1, 0, 0)));
  }

  @Test
  @DisplayName("its bounds are the cube around its radius")
  void bounds() {
    assertEquals(new Box(6, 60, 6, 14, 68, 14), SMOKE.bounds());
  }

  @Test
  @DisplayName("a cloud needs a kind and a centre")
  void needsKindAndCentre() {
    assertThrows(NullPointerException.class, () -> new ExplosiveCloud(null, CENTER, 0, null));
    assertThrows(
        NullPointerException.class,
        () -> new ExplosiveCloud(ExplosiveCloud.Kind.SMOKE, null, 0, null));
  }
}
