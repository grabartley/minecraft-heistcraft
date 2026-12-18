package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.UUID;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GuardMarkBookTest {

  private static final UUID ME = UUID.fromString("00000000-0000-0000-0000-00000000000a");
  private static final UUID MATE = UUID.fromString("00000000-0000-0000-0000-00000000000b");
  private static final UUID STRANGER = UUID.fromString("00000000-0000-0000-0000-00000000000c");
  private static final UUID GUARD = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID SECOND = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @Test
  @DisplayName("a mark is seen by the marker's crew in the same dimension only")
  void seenByTheCrew() {
    final GuardMarkBook book = new GuardMarkBook();
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, MATE, 100));
    assertEquals(Set.of(11), book.seenBy(World.OVERWORLD, Set.of(ME, MATE)));
    assertEquals(Set.of(), book.seenBy(World.OVERWORLD, Set.of(STRANGER)));
    assertEquals(Set.of(), book.seenBy(World.NETHER, Set.of(ME, MATE)));
  }

  @Test
  @DisplayName("marks expire on time and when their guard is gone")
  void prunes() {
    final GuardMarkBook book = new GuardMarkBook();
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, ME, 100));
    book.mark(SECOND, new GuardMark(12, World.OVERWORLD, ME, 200));
    book.prune(99, mark -> true);
    assertEquals(Set.of(11, 12), book.seenBy(World.OVERWORLD, Set.of(ME)));
    book.prune(100, mark -> true);
    assertEquals(Set.of(12), book.seenBy(World.OVERWORLD, Set.of(ME)));
    book.prune(150, mark -> mark.entityId() != 12);
    assertEquals(Set.of(), book.seenBy(World.OVERWORLD, Set.of(ME)));
  }

  @Test
  @DisplayName("marking the same guard again renews the mark")
  void remarkRenews() {
    final GuardMarkBook book = new GuardMarkBook();
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, ME, 100));
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, ME, 300));
    book.prune(200, mark -> true);
    assertEquals(Set.of(11), book.seenBy(World.OVERWORLD, Set.of(ME)));
    book.clear();
    assertEquals(Set.of(), book.seenBy(World.OVERWORLD, Set.of(ME)));
  }

  @Test
  @DisplayName("two crews marking the same guard each keep their own mark")
  void crewsKeepTheirOwnMarks() {
    final GuardMarkBook book = new GuardMarkBook();
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, ME, 100));
    book.mark(GUARD, new GuardMark(11, World.OVERWORLD, STRANGER, 300));
    assertEquals(Set.of(11), book.seenBy(World.OVERWORLD, Set.of(ME, MATE)));
    assertEquals(Set.of(11), book.seenBy(World.OVERWORLD, Set.of(STRANGER)));
    book.prune(100, mark -> true);
    assertEquals(Set.of(), book.seenBy(World.OVERWORLD, Set.of(ME, MATE)));
    assertEquals(Set.of(11), book.seenBy(World.OVERWORLD, Set.of(STRANGER)));
  }
}
