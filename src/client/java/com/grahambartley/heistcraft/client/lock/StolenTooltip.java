package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class StolenTooltip {

  private static final String STOLEN_KEY = "heistcraft.loot.stolen";

  private StolenTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) -> {
          if (StolenStamp.isStolen(stack)) {
            lines.add(Text.translatable(STOLEN_KEY).formatted(Formatting.RED));
          }
        });
  }
}
