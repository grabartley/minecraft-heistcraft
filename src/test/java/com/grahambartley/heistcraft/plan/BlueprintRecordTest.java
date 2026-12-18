package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BlueprintRecordTest {

  private static final DimensionKey SITE = new DimensionKey(World.OVERWORLD, 7L);
  private static final BlueprintBinding BINDING = new BlueprintBinding(SITE, VaultTypes.BANK, 2);
  private static final BlueprintRecord BOUND = BlueprintRecord.BLANK.boundTo(BINDING);
  private static final UUID GUARD = UUID.fromString("00000000-0000-0000-0000-000000000001");

  private static CasedRoom room(final int index) {
    return new CasedRoom(
        index,
        "bank.hall",
        new BlockBox(0, 0, 0, 4, 3, 4),
        List.of(
            RoomMark.locked(RoomMarkKind.DOOR, new BlockPos(1, 1, 0), Optional.of(LockMetal.IRON)),
            RoomMark.of(RoomMarkKind.TRIPWIRE, new BlockPos(2, 1, 2))));
  }

  private static GuardRoute route(final BlockPos... stops) {
    return new GuardRoute(GUARD, "entity.heistcraft.turnkey", List.of(stops));
  }

  @Test
  @DisplayName("a blank blueprint is unbound and records nothing")
  void blankRecordsNothing() {
    assertFalse(BlueprintRecord.BLANK.isBound());
    assertFalse(BlueprintRecord.BLANK.records());
    assertSame(BlueprintRecord.BLANK, BlueprintRecord.BLANK.withRoom(room(0)));
    assertSame(BlueprintRecord.BLANK, BlueprintRecord.BLANK.withRoute(route(BlockPos.ORIGIN)));
  }

  @Test
  @DisplayName("a blueprint binds to the first structure only")
  void bindsOnce() {
    final BlueprintBinding other =
        new BlueprintBinding(new DimensionKey(World.OVERWORLD, 9L), VaultTypes.MINT, 0);
    assertTrue(BOUND.isBoundTo(SITE));
    assertSame(BOUND, BOUND.boundTo(other));
    assertFalse(BOUND.isBoundTo(other.site()));
  }

  @Test
  @DisplayName("rooms are recorded once and kept in structure order")
  void roomsAreRecordedOnceInOrder() {
    final BlueprintRecord cased = BOUND.withRoom(room(3)).withRoom(room(1)).withRoom(room(3));
    assertEquals(List.of(1, 3), cased.rooms().stream().map(CasedRoom::index).toList());
    assertTrue(cased.hasCased(1));
    assertFalse(cased.hasCased(2));
  }

  @Test
  @DisplayName("marking a guard again replaces his route")
  void routesReplaceTheSameGuard() {
    final BlueprintRecord marked =
        BOUND
            .withRoute(route(BlockPos.ORIGIN))
            .withRoute(route(BlockPos.ORIGIN, new BlockPos(4, 0, 0)));
    assertEquals(1, marked.routes().size());
    assertTrue(marked.routes().getFirst().patrols());
  }

  @Test
  @DisplayName("a re-armed structure puts the blueprint out of date, and it then records nothing")
  void goesOutOfDate() {
    final BlueprintRecord cased = BOUND.withRoom(room(0));
    assertSame(cased, cased.checkedAgainst(2));
    final BlueprintRecord stale = cased.checkedAgainst(3);
    assertTrue(stale.outOfDate());
    assertFalse(stale.records());
    assertEquals(cased.rooms(), stale.rooms());
    assertSame(stale, stale.withRoom(room(1)));
    assertSame(stale, stale.withRoute(route(BlockPos.ORIGIN)));
  }

  @Test
  @DisplayName("starting a new casing clears the blueprint and binds it to the current run")
  void restartClears() {
    final BlueprintRecord restarted =
        BOUND.withRoom(room(0)).withRoute(route(BlockPos.ORIGIN)).checkedAgainst(3).restartedOn(3);
    assertFalse(restarted.outOfDate());
    assertTrue(restarted.records());
    assertEquals(List.of(), restarted.rooms());
    assertEquals(List.of(), restarted.routes());
    assertEquals(3, restarted.binding().orElseThrow().run());
    assertTrue(restarted.isBoundTo(SITE));
  }

  @Test
  @DisplayName("a blueprint survives being saved and read back")
  void roundTrips() {
    final BlueprintRecord record =
        BOUND.withRoom(room(0)).withRoute(route(BlockPos.ORIGIN, new BlockPos(3, 1, 3)));
    assertEquals(
        record,
        BlueprintRecord.CODEC
            .parse(
                JsonOps.INSTANCE,
                BlueprintRecord.CODEC.encodeStart(JsonOps.INSTANCE, record).getOrThrow())
            .getOrThrow());
    assertEquals(
        BlueprintRecord.BLANK,
        BlueprintRecord.CODEC
            .parse(
                JsonOps.INSTANCE,
                BlueprintRecord.CODEC
                    .encodeStart(JsonOps.INSTANCE, BlueprintRecord.BLANK)
                    .getOrThrow())
            .getOrThrow());
  }
}
