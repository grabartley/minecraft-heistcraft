package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanRunBookTest {

  private static final DimensionKey BANK = new DimensionKey(World.OVERWORLD, 7L);
  private static final DimensionKey MINT = new DimensionKey(World.OVERWORLD, 9L);
  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final Crew CREW = Crew.founded(new UUID(9, 9), ADA).withMember(BEN);
  private static final Crew OTHERS = Crew.founded(new UUID(9, 8), BEN);

  private PlanRunBook book;

  @BeforeEach
  void setUp() {
    book = new PlanRunBook();
  }

  private static PlanVisitor in(final Crew crew, final UUID player) {
    return new PlanVisitor(crew.id(), player);
  }

  private void enters(final UUID member) {
    book.seenOutside(BANK, in(CREW, member));
    book.enter(BANK, in(CREW, member));
  }

  private void goesIn(final UUID member) {
    enters(member);
    book.update(
        BANK,
        in(CREW, member),
        visit ->
            visit.walkedOn(Optional.of(VaultWay.MAIN), false).walkedOn(Optional.empty(), false));
  }

  private void leaves(final UUID member, final int emeralds) {
    enters(member);
    book.update(BANK, in(CREW, member), visit -> visit.taking(emeralds).left());
  }

  @Test
  @DisplayName("a run settles once the whole crew has been in and is out")
  void settles() {
    leaves(ADA, 5);
    leaves(BEN, 0);

    final Map<UUID, PlanVisit> settled = book.settle(BANK, CREW).orElseThrow();

    assertEquals(Set.of(ADA, BEN), settled.keySet());
    assertEquals(5, settled.get(ADA).emeralds());
    assertFalse(book.holdsTake(BANK, CREW.id()));
    assertEquals(Optional.empty(), book.settle(BANK, CREW));
  }

  @Test
  @DisplayName("a run waits for a member still inside")
  void waitsForInside() {
    leaves(ADA, 5);
    goesIn(BEN);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));
    assertEquals(2, book.visitsTo(BANK).size());
  }

  @Test
  @DisplayName("a member waiting beside the building has not been in")
  void waitingBeside() {
    leaves(ADA, 5);
    enters(BEN);

    assertEquals(Set.of(BEN), book.newlyMissing(BANK, CREW));
    assertEquals(Optional.empty(), book.settle(BANK, CREW));

    goesIn(BEN);
    book.update(BANK, in(CREW, BEN), PlanVisit::left);
    assertEquals(Set.of(ADA, BEN), book.settle(BANK, CREW).orElseThrow().keySet());
  }

  @Test
  @DisplayName("a member who only passed by and left the crew is not judged")
  void passerBy() {
    leaves(ADA, 5);
    enters(BEN);

    assertEquals(
        Set.of(ADA), book.settle(BANK, CREW.without(BEN).orElseThrow()).orElseThrow().keySet());
  }

  @Test
  @DisplayName("a member logged out inside is not waited for and keeps their way in")
  void loggedOutInside() {
    goesIn(BEN);
    book.update(BANK, in(CREW, BEN), PlanVisit::loggedOut);
    book.settle(BANK, CREW);
    assertEquals(Optional.of(VaultWay.MAIN), book.visit(BANK, in(CREW, BEN)).orElseThrow().entry());

    leaves(ADA, 5);
    assertEquals(Set.of(ADA, BEN), book.settle(BANK, CREW).orElseThrow().keySet());

    book.enter(BANK, in(CREW, BEN));
    final PlanVisit back = book.visit(BANK, in(CREW, BEN)).orElseThrow();
    assertTrue(back.present());
    assertTrue(back.taking(2).cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("a run waits for a member who has not been in")
  void waitsForTheRest() {
    leaves(ADA, 5);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertEquals(5, book.visit(BANK, in(CREW, ADA)).orElseThrow().emeralds());
  }

  @Test
  @DisplayName("members who have not been in are named once each time the crew comes out")
  void namesTheMissing() {
    enters(ADA);
    book.update(BANK, in(CREW, ADA), visit -> visit.taking(5));
    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));

    book.update(BANK, in(CREW, ADA), PlanVisit::left);
    assertEquals(Set.of(BEN), book.newlyMissing(BANK, CREW));
    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));

    enters(ADA);
    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));
    book.update(BANK, in(CREW, ADA), PlanVisit::left);
    assertEquals(Set.of(BEN), book.newlyMissing(BANK, CREW));

    leaves(BEN, 0);
    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));
  }

  @Test
  @DisplayName("nobody is missing from a trip that took nothing")
  void nobodyMissingFromScouting() {
    leaves(ADA, 0);

    assertEquals(Set.of(), book.newlyMissing(BANK, CREW));
  }

  @Test
  @DisplayName("a visit that ended before the clock started is forgotten")
  void casingIsForgotten() {
    leaves(ADA, 0);
    goesIn(BEN);
    book.forgetCasing(BANK, CREW.id());

    assertEquals(Set.of(in(CREW, BEN)), book.visitsTo(BANK).keySet());
    assertTrue(book.visit(BANK, in(CREW, BEN)).orElseThrow().beenIn());
  }

  @Test
  @DisplayName("a take is never forgotten as casing")
  void aTakeIsNotCasing() {
    leaves(ADA, 5);
    leaves(BEN, 0);
    final Map<PlanVisitor, PlanVisit> before = book.visitsTo(BANK);
    book.forgetCasing(BANK, CREW.id());

    assertEquals(before, book.visitsTo(BANK));
  }

  @Test
  @DisplayName("ways used are kept for every later take in the run")
  void waysAreKept() {
    goesIn(ADA);
    book.update(BANK, in(CREW, ADA), visit -> visit.taking(5).left());
    leaves(BEN, 0);
    book.settle(BANK, CREW).orElseThrow();

    book.seenOutside(BANK, in(CREW, ADA));
    book.enter(BANK, in(CREW, ADA));
    book.update(
        BANK,
        in(CREW, ADA),
        visit -> visit.walkedOn(Optional.of(VaultWay.VENT), false).taking(2).left());

    final PlanVisit second = book.settle(BANK, CREW).orElseThrow().get(ADA);
    assertEquals(2, second.emeralds());
    assertEquals(Set.of(VaultWay.MAIN, VaultWay.VENT), second.ways());
  }

  @Test
  @DisplayName("a trip that took nothing settles nothing and keeps its ways")
  void nothingTaken() {
    goesIn(ADA);
    book.update(BANK, in(CREW, ADA), PlanVisit::left);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertTrue(book.visit(BANK, in(CREW, ADA)).orElseThrow().beenIn());
  }

  @Test
  @DisplayName("a visit made with another crew never counts, and never hides this crew's")
  void otherCrew() {
    leaves(ADA, 5);
    leaves(BEN, 1);
    book.enter(BANK, in(OTHERS, BEN));

    assertEquals(3, book.visitsTo(BANK).size());
    assertEquals(1, book.settle(BANK, CREW).orElseThrow().get(BEN).emeralds());
    assertEquals(PlanVisit.begun(false), book.visit(BANK, in(OTHERS, BEN)).orElseThrow());
  }

  @Test
  @DisplayName("a member who leaves the crew is judged on what they did so far, but not waited for")
  void departedMember() {
    leaves(ADA, 5);
    goesIn(BEN);
    final Crew without = CREW.without(BEN).orElseThrow();

    final Map<UUID, PlanVisit> settled = book.settle(BANK, without).orElseThrow();

    assertEquals(Set.of(ADA, BEN), settled.keySet());
    assertEquals(Set.of(in(CREW, ADA)), book.visitsTo(BANK).keySet());
  }

  @Test
  @DisplayName("going back in keeps the visit")
  void goingBackIn() {
    leaves(ADA, 5);
    enters(ADA);

    final PlanVisit back = book.visit(BANK, in(CREW, ADA)).orElseThrow();
    assertTrue(back.inside());
    assertEquals(5, back.emeralds());
  }

  @Test
  @DisplayName("a visit knows whether its player was seen outside first")
  void arrivals() {
    enters(ADA);
    book.enter(BANK, in(CREW, BEN));

    assertEquals(PlanVisit.begun(true), book.visit(BANK, in(CREW, ADA)).orElseThrow());
    assertEquals(PlanVisit.begun(false), book.visit(BANK, in(CREW, BEN)).orElseThrow());
  }

  @Test
  @DisplayName("a crew's take waits until its visits are cleared")
  void holdsTake() {
    enters(ADA);
    assertFalse(book.holdsTake(BANK, CREW.id()));

    leaves(ADA, 5);
    assertTrue(book.holdsTake(BANK, CREW.id()));
    assertFalse(book.holdsTake(BANK, OTHERS.id()));

    book.forget(BANK, CREW.id());
    assertFalse(book.holdsTake(BANK, CREW.id()));
  }

  @Test
  @DisplayName("small trips are rounded together until the vault re-arms")
  void rewards() {
    assertEquals(1, book.reward(BANK, ADA, 1, 15));
    assertEquals(0, book.reward(BANK, ADA, 1, 15));
    assertEquals(1, book.reward(MINT, ADA, 1, 15));
    assertEquals(2, book.collect(ADA));

    book.forget(BANK);
    assertEquals(1, book.reward(BANK, ADA, 1, 15));
  }

  @Test
  @DisplayName("each structure keeps its own visits")
  void sitesAreApart() {
    book.enter(BANK, in(CREW, ADA));
    book.enter(MINT, in(CREW, ADA));

    book.forget(BANK);

    assertEquals(Set.of(MINT), book.sites());
  }

  @Test
  @DisplayName("updating a player with no visit does nothing")
  void updateWithoutAVisit() {
    book.update(BANK, in(CREW, ADA), visit -> visit.taking(5));

    assertTrue(book.sites().isEmpty());
    assertFalse(book.takeChanged());
  }

  @Test
  @DisplayName("what is owed adds up and is paid once")
  void owed() {
    book.owe(ADA, 3);
    book.owe(ADA, 4);
    book.owe(BEN, 0);

    assertEquals(7, book.collect(ADA));
    assertEquals(0, book.collect(ADA));
    assertEquals(0, book.collect(BEN));
  }

  @Test
  @DisplayName("the book asks to be saved only when something changed")
  void changed() {
    book.enter(BANK, in(CREW, ADA));
    assertTrue(book.takeChanged());

    book.enter(BANK, in(CREW, ADA));
    book.update(BANK, in(CREW, ADA), visit -> visit.lostTake());
    book.forget(MINT);
    book.collect(BEN);
    assertFalse(book.takeChanged());

    book.forget(BANK, CREW.id());
    assertTrue(book.takeChanged());
  }

  @Test
  @DisplayName("visits and debts survive a save")
  void codec() {
    leaves(ADA, 5);
    book.owe(BEN, 6);
    book.reward(MINT, ADA, 1, 15);

    final PlanRunBook read =
        PlanRunBook.CODEC
            .parse(
                NbtOps.INSTANCE, PlanRunBook.CODEC.encodeStart(NbtOps.INSTANCE, book).getOrThrow())
            .getOrThrow();

    assertEquals(book.visitsTo(BANK), read.visitsTo(BANK));
    assertEquals(6, read.collect(BEN));
    read.enter(BANK, in(CREW, BEN));
    assertEquals(2, read.visitsTo(BANK).size());
  }
}
