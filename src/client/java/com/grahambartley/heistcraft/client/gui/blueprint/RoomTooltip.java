package com.grahambartley.heistcraft.client.gui.blueprint;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.plan.BlueprintText;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import com.grahambartley.heistcraft.plan.RoomMark;
import com.grahambartley.heistcraft.plan.RoomMarkKind;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.text.Text;

public final class RoomTooltip {

  private static final List<RoomMarkKind> LOCKED = List.of(RoomMarkKind.DOOR, RoomMarkKind.BOX);

  private RoomTooltip() {}

  public static List<Text> of(final CasedRoom room) {
    final List<Text> lines = new ArrayList<>();
    lines.add(BlueprintText.room(room.name()));
    for (final RoomMarkKind kind : RoomMarkKind.values()) {
      final long count = room.count(kind);
      if (count == 0) {
        continue;
      }
      lines.add(Text.translatable(BlueprintText.key("screen." + countKey(kind)), count));
      if (LOCKED.contains(kind)) {
        lines.addAll(locks(room.marks(kind)));
      }
    }
    return lines;
  }

  public static Text guard(final GuardRoute route) {
    return Text.translatable(
        BlueprintText.key(route.patrols() ? "screen.patrol" : "screen.post"),
        Text.translatable(route.name()));
  }

  private static String countKey(final RoomMarkKind kind) {
    return switch (kind) {
      case DOOR -> "doors";
      case BOX -> "boxes";
      case GUARD_POST -> "posts";
      case BELL_PULL -> "bell_pulls";
      case TRIPWIRE -> "tripwires";
    };
  }

  private static List<Text> locks(final List<RoomMark> marks) {
    final Map<Optional<LockMetal>, Long> counts =
        marks.stream()
            .collect(
                Collectors.groupingBy(RoomMark::metal, LinkedHashMap::new, Collectors.counting()));
    final List<Text> lines = new ArrayList<>();
    counts.forEach(
        (metal, count) ->
            lines.add(
                Text.translatable(BlueprintText.key("screen.lock_count"), lockName(metal), count)));
    return lines;
  }

  private static Text lockName(final Optional<LockMetal> metal) {
    return metal
        .<Text>map(found -> Text.translatable("item.heistcraft." + found.lockName()))
        .orElseGet(() -> Text.translatable(BlueprintText.key("screen.no_lock")));
  }
}
