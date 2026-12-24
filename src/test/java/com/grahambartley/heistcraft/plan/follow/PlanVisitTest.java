package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanVisitTest {

  private static final Optional<VaultWay> NOWHERE = Optional.empty();
  private static final PlanVisit WALKED_IN = PlanVisit.begun(true);

  private static PlanVisit passing(final PlanVisit visit, final VaultWay way) {
    return visit.walkedOn(Optional.of(way), false);
  }

  @Test
  @DisplayName("a visit begins inside with nothing seen")
  void begun() {
    assertEquals(new PlanVisit(true, true, NOWHERE, NOWHERE, Set.of(), false, 0), WALKED_IN);
    assertFalse(WALKED_IN.beenIn());
  }

  @Test
  @DisplayName("the first marker passed under cover is the way in, whatever is passed after it")
  void firstMarkerInside() {
    final PlanVisit visit = passing(passing(WALKED_IN, VaultWay.VENT), VaultWay.MAIN);

    assertTrue(visit.cameOnlyBy(VaultWay.VENT));
    assertFalse(visit.cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("looking in at one way and then coming in by another counts the other")
  void peeking() {
    final PlanVisit underTheSky =
        passing(WALKED_IN, VaultWay.MAIN).walkedOn(NOWHERE, true).walkedOn(NOWHERE, false);
    assertTrue(passing(underTheSky, VaultWay.ROOF_HATCH).cameOnlyBy(VaultWay.ROOF_HATCH));

    final PlanVisit pastTheEdge = passing(WALKED_IN, VaultWay.MAIN).left().cameBack();
    assertTrue(passing(pastTheEdge, VaultWay.VENT).cameOnlyBy(VaultWay.VENT));
  }

  @Test
  @DisplayName("a marker under open sky counts until another is passed")
  void markerInTheOpen() {
    final PlanVisit atTheGate = WALKED_IN.walkedOn(Optional.of(VaultWay.MAIN), true);

    assertTrue(atTheGate.cameOnlyBy(VaultWay.MAIN));
    assertTrue(passing(atTheGate, VaultWay.VENT).cameOnlyBy(VaultWay.VENT));
  }

  @Test
  @DisplayName("every way used to reach the vault room counts")
  void everyTripCounts() {
    final PlanVisit once = passing(WALKED_IN, VaultWay.MAIN).reachedTheVault();
    final PlanVisit lookedElsewhere = passing(once.left().cameBack(), VaultWay.VENT);
    assertTrue(lookedElsewhere.cameOnlyBy(VaultWay.MAIN));

    final PlanVisit twice = lookedElsewhere.reachedTheVault();
    assertFalse(twice.cameOnlyBy(VaultWay.MAIN));
    assertFalse(twice.cameOnlyBy(VaultWay.VENT));
  }

  @Test
  @DisplayName("loot taken on a later trip counts the way that trip came in by")
  void laterTripByAnotherWay() {
    final PlanVisit back =
        passing(WALKED_IN, VaultWay.MAIN).reachedTheVault().taking(1).left().cameBack();
    final PlanVisit looted = passing(back, VaultWay.ROOF_HATCH).taking(1);

    assertFalse(looted.cameOnlyBy(VaultWay.MAIN));
    assertTrue(passing(back, VaultWay.MAIN).taking(1).cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("a player who was never seen outside came in by no way at all")
  void startedInside() {
    final PlanVisit visit = passing(PlanVisit.begun(false), VaultWay.MAIN);
    assertFalse(visit.cameOnlyBy(VaultWay.MAIN));

    final PlanVisit later = passing(visit.reachedTheVault().left().cameBack(), VaultWay.MAIN);
    assertFalse(later.reachedTheVault().cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("loot paid on the way out never changes the way in")
  void paidOnTheWayOut() {
    final PlanVisit out =
        passing(WALKED_IN, VaultWay.MAIN)
            .reachedTheVault()
            .walkedOn(Optional.of(VaultWay.ROOF_HATCH), true)
            .left()
            .taking(1);

    assertTrue(out.cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("a player has been in once they walk on indoors past a way in")
  void beenIn() {
    final PlanVisit atTheDoor = passing(WALKED_IN, VaultWay.MAIN);
    assertFalse(atTheDoor.beenIn());
    assertFalse(atTheDoor.walkedOn(NOWHERE, true).beenIn());
    assertFalse(atTheDoor.walkedOn(NOWHERE, true).walkedOn(NOWHERE, false).beenIn());
    assertFalse(WALKED_IN.walkedOn(NOWHERE, false).beenIn());

    assertTrue(atTheDoor.walkedOn(NOWHERE, false).beenIn());
    assertTrue(WALKED_IN.taking(1).beenIn());
  }

  @Test
  @DisplayName("a lookout who never reached the vault keeps the way they went in by")
  void lookout() {
    final PlanVisit out = passing(WALKED_IN, VaultWay.MAIN).walkedOn(NOWHERE, false).left();
    final PlanVisit lookedElsewhere = passing(out.cameBack(), VaultWay.VENT);

    assertTrue(lookedElsewhere.cameOnlyBy(VaultWay.MAIN));
    assertTrue(lookedElsewhere.walkedOn(NOWHERE, false).cameOnlyBy(VaultWay.VENT));
  }

  @Test
  @DisplayName("coming back without walking out keeps the way in as it was")
  void neverLeft() {
    final PlanVisit robbing = passing(WALKED_IN, VaultWay.ROOF_HATCH).taking(1);

    final PlanVisit back = passing(robbing.cameBack(), VaultWay.MAIN).reachedTheVault();
    assertTrue(back.inside());
    assertTrue(back.cameOnlyBy(VaultWay.ROOF_HATCH));
  }

  @Test
  @DisplayName("before the clock starts, coming back out of doors forgets the ways used so far")
  void onlyCased() {
    final PlanVisit cased = passing(WALKED_IN, VaultWay.MAIN).walkedOn(NOWHERE, false);
    assertEquals(cased.reachedTheVault(), cased.reachedTheVault().onlyCasedSoFar());

    final PlanVisit inTheYard = cased.reachedTheVault().walkedOn(NOWHERE, true).onlyCasedSoFar();
    assertTrue(inTheYard.inside());
    assertFalse(inTheYard.beenIn());
    assertTrue(
        passing(inTheYard, VaultWay.VENT).reachedTheVault().taking(1).cameOnlyBy(VaultWay.VENT));
  }

  @Test
  @DisplayName("what a player takes adds up over every trip until they are paid for it")
  void take() {
    final PlanVisit twice = WALKED_IN.taking(30).left().taking(12).cameBack().taking(5);

    assertEquals(47, twice.take());
    assertEquals(47, twice.walkedOn(NOWHERE, false).reachedTheVault().take());
    assertEquals(0, twice.paidOut().take());
    assertEquals(twice.ways(), twice.paidOut().ways());
  }

  @Test
  @DisplayName("a visit survives a save")
  void codec() {
    final PlanVisit visit =
        passing(WALKED_IN, VaultWay.SEA_DOOR).taking(1).left().cameBack().taking(1);

    assertEquals(
        visit,
        PlanVisit.CODEC
            .parse(
                NbtOps.INSTANCE, PlanVisit.CODEC.encodeStart(NbtOps.INSTANCE, visit).getOrThrow())
            .getOrThrow());
  }

  @Test
  @DisplayName("a visit saved with whether the player was logged out still loads")
  void olderSave() {
    final PlanVisit visit = passing(WALKED_IN, VaultWay.VENT).reachedTheVault();
    final NbtCompound older =
        (NbtCompound) PlanVisit.CODEC.encodeStart(NbtOps.INSTANCE, visit).getOrThrow();
    older.putBoolean("away", true);
    older.remove("take");

    assertEquals(visit, PlanVisit.CODEC.parse(NbtOps.INSTANCE, older).getOrThrow());
  }
}
