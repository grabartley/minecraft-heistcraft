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

  private void leaves(final UUID member, final int emeralds) {
    book.enter(BANK, CREW.id(), member);
    book.update(BANK, member, visit -> visit.taking(emeralds).withInside(false));
  }

  @Test
  @DisplayName("a run settles once the whole crew has been in and is out")
  void settles() {
    leaves(ADA, 5);
    leaves(BEN, 0);

    final Map<UUID, PlanVisit> settled = book.settle(BANK, CREW).orElseThrow();

    assertEquals(Set.of(ADA, BEN), settled.keySet());
    assertEquals(5, settled.get(ADA).emeralds());
    assertTrue(book.sites().isEmpty());
    assertEquals(Optional.empty(), book.settle(BANK, CREW));
  }

  @Test
  @DisplayName("a run waits for a member still inside")
  void waitsForInside() {
    leaves(ADA, 5);
    book.enter(BANK, CREW.id(), BEN);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertEquals(2, book.visitsTo(BANK).size());
  }

  @Test
  @DisplayName("a run waits for a member who has not been in")
  void waitsForTheRest() {
    leaves(ADA, 5);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertEquals(5, book.visit(BANK, ADA).orElseThrow().emeralds());
  }

  @Test
  @DisplayName("a trip that took nothing is forgotten without a verdict")
  void scoutingIsForgotten() {
    leaves(ADA, 0);

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertTrue(book.sites().isEmpty());
  }

  @Test
  @DisplayName("a visit made with another crew never counts")
  void otherCrew() {
    leaves(ADA, 5);
    book.enter(BANK, OTHERS.id(), BEN);
    book.update(BANK, BEN, visit -> visit.taking(5).withInside(false));

    assertEquals(Optional.empty(), book.settle(BANK, CREW));
    assertEquals(2, book.visitsTo(BANK).size());
  }

  @Test
  @DisplayName("going back in keeps the visit, unless the crew changed")
  void goingBackIn() {
    leaves(ADA, 5);
    book.update(BANK, ADA, visit -> visit.cameInBy(VaultWay.VENT));
    book.enter(BANK, CREW.id(), ADA);

    final PlanVisit back = book.visit(BANK, ADA).orElseThrow();
    assertTrue(back.inside());
    assertEquals(5, back.emeralds());
    assertEquals(Optional.of(VaultWay.VENT), back.wayIn());

    book.enter(BANK, OTHERS.id(), ADA);
    assertEquals(PlanVisit.begun(OTHERS.id()), book.visit(BANK, ADA).orElseThrow());
  }

  @Test
  @DisplayName("each structure keeps its own visits")
  void sitesAreApart() {
    book.enter(BANK, CREW.id(), ADA);
    book.enter(MINT, CREW.id(), ADA);

    book.forget(BANK);

    assertEquals(Set.of(MINT), book.sites());
  }

  @Test
  @DisplayName("updating a player with no visit does nothing")
  void updateWithoutAVisit() {
    book.update(BANK, ADA, visit -> visit.taking(5));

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
    book.enter(BANK, CREW.id(), ADA);
    assertTrue(book.takeChanged());

    book.enter(BANK, CREW.id(), ADA);
    book.update(BANK, ADA, visit -> visit.seeing(false, false));
    book.forget(MINT);
    book.collect(BEN);
    assertFalse(book.takeChanged());

    book.forget(BANK, ADA);
    assertTrue(book.takeChanged());
  }

  @Test
  @DisplayName("visits and debts survive a save")
  void codec() {
    leaves(ADA, 5);
    book.owe(BEN, 6);

    final PlanRunBook read =
        PlanRunBook.CODEC
            .parse(
                NbtOps.INSTANCE, PlanRunBook.CODEC.encodeStart(NbtOps.INSTANCE, book).getOrThrow())
            .getOrThrow();

    assertEquals(book.visitsTo(BANK), read.visitsTo(BANK));
    assertEquals(6, read.collect(BEN));
    read.enter(BANK, CREW.id(), BEN);
    assertEquals(2, read.visitsTo(BANK).size());
  }
}
