package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.vault.kit.VaultItemHints;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextHandler;
import net.minecraft.registry.Registries;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class VaultHintTooltip {

  static final int WIDTH = 200;

  private VaultHintTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) ->
            VaultItemHints.keyFor(Registries.ITEM.getId(stack.getItem()))
                .map(key -> Text.translatable(key).formatted(Formatting.GRAY))
                .ifPresent(
                    hint -> {
                      if (RenderSystem.isOnRenderThread()) {
                        lines.addAll(
                            rows(
                                MinecraftClient.getInstance().textRenderer.getTextHandler(), hint));
                      } else {
                        lines.add(hint);
                      }
                    }));
  }

  static List<Text> rows(final TextHandler font, final Text hint) {
    return font.wrapLines(hint, WIDTH, Style.EMPTY).stream()
        .<Text>map(row -> Text.literal(row.getString()).setStyle(hint.getStyle()))
        .toList();
  }
}
