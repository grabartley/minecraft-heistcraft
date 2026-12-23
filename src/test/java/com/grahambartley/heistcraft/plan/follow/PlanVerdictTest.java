package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class PlanVerdictTest {

  private static final PlanVisit BY_VENT = inBy(VaultWay.VENT).taking(10);

  private static PlanVisit inBy(final VaultWay way) {
    return PlanVisit.begun(true).walkedOn(Optional.of(way), false);
  }

  private static PlanChoices plan(final Approach approach) {
    return new PlanChoices(approach, VaultWay.VENT, VaultWay.MAIN, Map.of(), List.of());
  }

  @ParameterizedTest
  @CsvSource({
    "GHOST, false, false, FOLLOWED",
    "GHOST, true, false, ALARM_RAISED",
    "GHOST, false, true, FOLLOWED",
    "CON, false, false, FOLLOWED",
    "CON, true, false, FOLLOWED",
    "CON, false, true, COVER_BLOWN",
    "LOUD, true, true, FOLLOWED"
  })
  @DisplayName("each approach is judged only by its own rule")
  void judged(
      final Approach approach,
      final boolean alarm,
      final boolean blown,
      final PlanVerdict expected) {
    assertEquals(expected, PlanVerdict.of(plan(approach), List.of(BY_VENT, BY_VENT), alarm, blown));
  }

  @ParameterizedTest
  @EnumSource(Approach.class)
  @DisplayName("one member through another way breaks any plan")
  void wrongWay(final Approach approach) {
    final PlanVisit byDoor = inBy(VaultWay.MAIN);

    assertEquals(
        PlanVerdict.WRONG_WAY,
        PlanVerdict.of(plan(approach), List.of(BY_VENT, byDoor), false, false));
  }

  @Test
  @DisplayName("a member never seen at any way in breaks the plan")
  void unseen() {
    assertEquals(
        PlanVerdict.WRONG_WAY,
        PlanVerdict.of(plan(Approach.LOUD), List.of(PlanVisit.begun(true)), false, false));
  }
}
