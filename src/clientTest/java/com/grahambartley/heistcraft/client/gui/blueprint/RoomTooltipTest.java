package com.grahambartley.heistcraft.client.gui.blueprint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import com.grahambartley.heistcraft.plan.RoomMark;
import com.grahambartley.heistcraft.plan.RoomMarkKind;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoomTooltipTest {

  private static String key(final Text text) {
    return text.getContent() instanceof TranslatableTextContent content
        ? content.getKey()
        : text.getSiblings().stream()
            .filter(sibling -> sibling.getContent() instanceof TranslatableTextContent)
            .map(RoomTooltipTest::key)
            .toList()
            .toString();
  }

  @Test
  @DisplayName("a room's tooltip names it and counts each thing found, with lock metals")
  void roomLines() {
    final CasedRoom room =
        new CasedRoom(
            0,
            "bank.hall",
            new BlockBox(0, 0, 0, 4, 4, 4),
            List.of(
                RoomMark.locked(RoomMarkKind.DOOR, BlockPos.ORIGIN, Optional.of(LockMetal.IRON)),
                RoomMark.locked(RoomMarkKind.DOOR, new BlockPos(1, 0, 0), Optional.empty()),
                RoomMark.of(RoomMarkKind.GUARD_POST, new BlockPos(2, 0, 0)),
                RoomMark.of(RoomMarkKind.TRIPWIRE, new BlockPos(3, 0, 0))));
    final List<Text> lines = RoomTooltip.of(room);
    assertEquals(
        List.of(
            "heistcraft.room.bank.hall",
            "heistcraft.blueprint.screen.doors",
            "[item.heistcraft.iron_lock, heistcraft.blueprint.screen.no_lock]",
            "heistcraft.blueprint.screen.posts",
            "heistcraft.blueprint.screen.tripwires"),
        lines.stream().map(RoomTooltipTest::key).toList());
    assertEquals(2L, ((TranslatableTextContent) lines.get(1).getContent()).getArgs()[0]);
  }

  @Test
  @DisplayName("a deposit box line lists its lock too")
  void boxLines() {
    final CasedRoom room =
        new CasedRoom(
            0,
            "bank.vault_room_gold",
            new BlockBox(0, 0, 0, 4, 4, 4),
            List.of(
                RoomMark.locked(RoomMarkKind.BOX, BlockPos.ORIGIN, Optional.of(LockMetal.GOLD))));
    assertEquals(
        List.of(
            "heistcraft.room.bank.vault_room_gold",
            "heistcraft.blueprint.screen.boxes",
            "[item.heistcraft.gold_lock]"),
        RoomTooltip.of(room).stream().map(RoomTooltipTest::key).toList());
  }

  @Test
  @DisplayName("a guard reads as a patrol when he walks and a post when he stands")
  void guardLine() {
    final UUID guard = UUID.randomUUID();
    assertEquals(
        "heistcraft.blueprint.screen.patrol",
        key(
            RoomTooltip.guard(
                new GuardRoute(
                    guard,
                    "entity.heistcraft.turnkey",
                    List.of(BlockPos.ORIGIN, new BlockPos(3, 0, 0))))));
    assertEquals(
        "heistcraft.blueprint.screen.post",
        key(
            RoomTooltip.guard(
                new GuardRoute(guard, "entity.heistcraft.clerk", List.of(BlockPos.ORIGIN)))));
  }
}
