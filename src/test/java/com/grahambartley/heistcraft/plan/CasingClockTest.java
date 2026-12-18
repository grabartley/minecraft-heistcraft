package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.List;
import java.util.Set;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CasingClockTest {

  private static final DimensionKey FIVE = new DimensionKey(World.OVERWORLD, 5L);
  private static final DimensionKey ZERO = new DimensionKey(World.OVERWORLD, 0L);

  private static List<Integer> watch(
      final CasingClock clock, final Set<Integer> rooms, final int ticks) {
    List<Integer> last = List.of();
    for (int tick = 0; tick < ticks; tick++) {
      last = clock.advance(rooms);
    }
    return last;
  }

  @Test
  @DisplayName("a room is cased after exactly two seconds in sight")
  void casesAfterTwoSeconds() {
    final CasingClock clock = new CasingClock(FIVE);
    assertEquals(List.of(), watch(clock, Set.of(1), CasingClock.CASE_TICKS - 1));
    assertEquals(List.of(1), clock.advance(Set.of(1)));
    assertEquals(List.of(), clock.advance(Set.of(1)));
    assertEquals(FIVE, clock.site());
  }

  @Test
  @DisplayName("looking away resets the room's clock")
  void lookingAwayResets() {
    final CasingClock clock = new CasingClock(ZERO);
    watch(clock, Set.of(1), CasingClock.CASE_TICKS - 1);
    clock.advance(Set.of());
    assertEquals(List.of(), watch(clock, Set.of(1), CasingClock.CASE_TICKS - 1));
    assertEquals(List.of(1), clock.advance(Set.of(1)));
  }

  @Test
  @DisplayName("rooms seen together are cased together, in order")
  void roomsTogether() {
    final CasingClock clock = new CasingClock(ZERO);
    assertEquals(List.of(2, 4), watch(clock, Set.of(4, 2), CasingClock.CASE_TICKS));
  }
}
