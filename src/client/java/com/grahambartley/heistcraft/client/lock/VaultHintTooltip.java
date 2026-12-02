package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.vault.kit.VaultItemHints;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class VaultHintTooltip {

  private VaultHintTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) ->
            VaultItemHints.keyFor(Registries.ITEM.getId(stack.getItem()))
                .ifPresent(key -> lines.add(Text.translatable(key).formatted(Formatting.GRAY))));
  }
}
