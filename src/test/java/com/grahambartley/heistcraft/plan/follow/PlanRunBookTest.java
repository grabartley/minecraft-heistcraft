package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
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

  private void leaves(final UUID member) {
    book.update(BANK, in(CREW, member), PlanVisit::left);
  }

  private PlanVisit visitOf(final UUID member) {
    return book.visit(BANK, in(CREW, member)).orElseThrow();
  }

  @Test
  @DisplayName("a member has not been in until they walk in, and still has after they leave")
  void notBeenIn() {
    assertEquals(Set.of(ADA, BEN), book.notBeenIn(BANK, CREW));

    goesIn(ADA);
    leaves(ADA);
    enters(BEN);
    assertEquals(Set.of(BEN), book.notBeenIn(BANK, CREW));

    goesIn(BEN);
    assertEquals(Set.of(), book.notBeenIn(BANK, CREW));
  }

  @Test
  @DisplayName("only visits that went in are judged, and a passer-by is left out")
  void visitsBeenIn() {
    goesIn(ADA);
    enters(BEN);

    assertEquals(List.of(visitOf(ADA)), book.visitsBeenIn(BANK, CREW.id()));
  }

  @Test
  @DisplayName("a member who leaves the crew is judged on what they did, but not waited for")
  void departedMember() {
    goesIn(ADA);
    goesIn(BEN);
    final Crew without = CREW.without(BEN).orElseThrow();

    assertEquals(2, book.visitsBeenIn(BANK, without.id()).size());
    assertEquals(Set.of(ADA, BEN), book.visitors(BANK, without.id()));
    assertEquals(Set.of(), book.notBeenIn(BANK, without));
  }

  @Test
  @DisplayName("a member logged out inside keeps their way in")
  void loggedOutInside() {
    goesIn(BEN);
    book.update(BANK, in(CREW, BEN), PlanVisit::loggedOut);
    assertEquals(Optional.of(VaultWay.MAIN), visitOf(BEN).entry());

    book.enter(BANK, in(CREW, BEN));
    assertTrue(visitOf(BEN).present());
    assertTrue(visitOf(BEN).taking(1).cameOnlyBy(VaultWay.MAIN));
  }

  @Test
  @DisplayName("a visit that ended before the clock started is forgotten")
  void casingIsForgotten() {
    goesIn(ADA);
    leaves(ADA);
    goesIn(BEN);
    book.forgetCasing(BANK, CREW.id());

    assertEquals(Set.of(in(CREW, BEN)), book.visitsTo(BANK).keySet());
    assertTrue(visitOf(BEN).beenIn());
  }

  @Test
  @DisplayName("ways used are kept for every later trip in the run")
  void waysAreKept() {
    goesIn(ADA);
    book.update(BANK, in(CREW, ADA), visit -> visit.taking(1));
    leaves(ADA);

    enters(ADA);
    book.update(
        BANK,
        in(CREW, ADA),
        visit -> visit.walkedOn(Optional.of(VaultWay.VENT), false).taking(1).left());

    assertEquals(Set.of(VaultWay.MAIN, VaultWay.VENT), visitOf(ADA).ways());
  }

  @Test
  @DisplayName("a crew holds a take until it is paid, and a new plan gives it up")
  void holdsTake() {
    goesIn(ADA);
    assertFalse(book.holdsTake(BANK, CREW.id()));

    book.update(BANK, in(CREW, ADA), visit -> visit.taking(40));
    leaves(ADA);
    assertTrue(book.holdsTake(BANK, CREW.id()));
    assertFalse(book.holdsTake(BANK, OTHERS.id()));

    book.update(BANK, in(CREW, ADA), PlanVisit::paidOut);
    assertFalse(book.holdsTake(BANK, CREW.id()));

    book.update(BANK, in(CREW, ADA), visit -> visit.taking(40));
    book.forget(BANK, CREW.id());
    goesIn(ADA);
    assertEquals(0, visitOf(ADA).take());
  }

  @Test
  @DisplayName("a visit made with another crew never counts for this one")
  void otherCrew() {
    goesIn(ADA);
    book.enter(BANK, in(OTHERS, BEN));

    assertEquals(2, book.visitsTo(BANK).size());
    assertEquals(Set.of(BEN), book.notBeenIn(BANK, CREW));
    assertEquals(PlanVisit.begun(false), book.visit(BANK, in(OTHERS, BEN)).orElseThrow());
  }

  @Test
  @DisplayName("a visit knows whether its player was seen outside first")
  void arrivals() {
    enters(ADA);
    book.enter(BANK, in(CREW, BEN));

    assertEquals(PlanVisit.begun(true), visitOf(ADA));
    assertEquals(PlanVisit.begun(false), visitOf(BEN));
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
    book.update(BANK, in(CREW, ADA), visit -> visit.taking(1));

    assertTrue(book.sites().isEmpty());
    assertFalse(book.takeChanged());
  }

  @Test
  @DisplayName("the book asks to be saved only when something changed")
  void changed() {
    book.enter(BANK, in(CREW, ADA));
    assertTrue(book.takeChanged());

    book.enter(BANK, in(CREW, ADA));
    book.forget(MINT);
    assertFalse(book.takeChanged());

    book.forget(BANK, CREW.id());
    assertTrue(book.takeChanged());
  }

  private NbtElement saved() {
    return PlanRunBook.CODEC.encodeStart(NbtOps.INSTANCE, book).getOrThrow();
  }

  private static PlanRunBook read(final NbtElement saved) {
    return PlanRunBook.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
  }

  @Test
  @DisplayName("visits survive a save and can still be added to")
  void codec() {
    goesIn(ADA);

    final PlanRunBook read = read(saved());

    assertEquals(book.visitsTo(BANK), read.visitsTo(BANK));
    read.enter(BANK, in(CREW, BEN));
    assertEquals(2, read.visitsTo(BANK).size());
  }

  @Test
  @DisplayName("a save that still holds old debts and tallies loads its visits")
  void olderSave() {
    goesIn(ADA);
    final NbtCompound older = (NbtCompound) saved();
    older.put("owed", new NbtCompound());
    older.put("tallies", new NbtList());

    assertEquals(book.visitsTo(BANK), read(older).visitsTo(BANK));
  }
}
