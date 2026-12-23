package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanVisitTest {

  private static final PlanVisit BEGUN = PlanVisit.begun(new UUID(4, 4));

  @Test
  @DisplayName("a visit begins inside with nothing seen and nothing taken")
  void begun() {
    assertEquals(new PlanVisit(new UUID(4, 4), Optional.empty(), 0, false, false, true), BEGUN);
  }

  @Test
  @DisplayName("only the first way in counts")
  void firstWayStays() {
    assertEquals(
        Optional.of(VaultWay.VENT), BEGUN.cameInBy(VaultWay.VENT).cameInBy(VaultWay.MAIN).wayIn());
  }

  @Test
  @DisplayName("an alarm or blown cover is never forgotten")
  void seenStaysSeen() {
    final PlanVisit seen = BEGUN.seeing(true, false).seeing(false, true).seeing(false, false);

    assertTrue(seen.alarmed());
    assertTrue(seen.coverBlown());
    assertFalse(BEGUN.seeing(false, false).alarmed());
  }

  @Test
  @DisplayName("the take adds up until a death loses it")
  void take() {
    final PlanVisit taken = BEGUN.taking(5).taking(7);

    assertEquals(12, taken.emeralds());
    assertEquals(0, taken.withoutTake().emeralds());
  }

  @Test
  @DisplayName("a visit survives a save")
  void codec() {
    final PlanVisit visit =
        BEGUN.cameInBy(VaultWay.SEA_DOOR).taking(9).seeing(true, true).withInside(false);

    assertEquals(
        visit,
        PlanVisit.CODEC
            .parse(
                NbtOps.INSTANCE, PlanVisit.CODEC.encodeStart(NbtOps.INSTANCE, visit).getOrThrow())
            .getOrThrow());
  }
}
