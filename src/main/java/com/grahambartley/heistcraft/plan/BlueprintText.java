package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.world.RoomNames;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class BlueprintText {

  private static final String PREFIX = "heistcraft.blueprint.";

  private BlueprintText() {}

  public static Text structure(final BlueprintBinding binding) {
    return Text.translatable(VaultTypes.nameKey(binding.type()));
  }

  public static Text room(final String name) {
    return Text.translatable(RoomNames.translationKey(name));
  }

  public static Text bound(final BlueprintBinding binding) {
    return Text.translatable(PREFIX + "bound", structure(binding));
  }

  public static Text cased(final String room) {
    return Text.translatable(PREFIX + "cased", room(room));
  }

  public static Text marked(final Text guard) {
    return Text.translatable(PREFIX + "marked", guard);
  }

  public static Text outOfDate() {
    return Text.translatable(PREFIX + "out_of_date").formatted(Formatting.RED);
  }

  public static Text restarted() {
    return Text.translatable(PREFIX + "restarted");
  }

  public static Text unbound() {
    return Text.translatable(PREFIX + "unbound");
  }

  public static Text roomsCased(final int rooms) {
    return Text.translatable(PREFIX + "rooms", rooms);
  }

  public static Text guardsMarked(final int guards) {
    return Text.translatable(PREFIX + "guards", guards);
  }

  public static String key(final String suffix) {
    return PREFIX + suffix;
  }
}
