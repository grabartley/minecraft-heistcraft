package com.grahambartley.heistcraft.client.gui.blueprint;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.plan.BlueprintText;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import com.grahambartley.heistcraft.plan.RoomMark;
import com.grahambartley.heistcraft.plan.RoomMarkKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class RoomTooltip {

  private static final List<RoomMarkKind> LOCKED = List.of(RoomMarkKind.DOOR, RoomMarkKind.BOX);

  private RoomTooltip() {}

  public static List<Text> of(final CasedRoom room) {
    final List<Text> lines = new ArrayList<>();
    lines.add(BlueprintText.room(room.name()).copy().formatted(Formatting.GOLD));
    for (final RoomMarkKind kind : RoomMarkKind.values()) {
      final long count = room.count(kind);
      if (count == 0) {
        continue;
      }
      lines.add(
          Text.translatable(BlueprintText.key("screen." + countKey(kind)), count)
              .formatted(Formatting.GRAY));
      if (LOCKED.contains(kind)) {
        lines.add(locks(room.marks(kind)));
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

  private static Text locks(final List<RoomMark> marks) {
    final MutableText line = Text.literal("  ").formatted(Formatting.DARK_GRAY);
    for (int index = 0; index < marks.size(); index++) {
      if (index > 0) {
        line.append(", ");
      }
      line.append(lockName(marks.get(index).metal()));
    }
    return line;
  }

  private static Text lockName(final Optional<LockMetal> metal) {
    return metal
        .<Text>map(found -> Text.translatable("item.heistcraft." + found.lockName()))
        .orElseGet(() -> Text.translatable(BlueprintText.key("screen.no_lock")));
  }
}
