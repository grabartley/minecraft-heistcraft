package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class VaultItemInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";

  private VaultItemInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return List.of(
        page(
            "deed",
            VaultItems.deed(),
            Text.translatable(KEY_PREFIX + "deed.source"),
            Text.translatable(KEY_PREFIX + "deed.use"),
            Text.translatable(KEY_PREFIX + "deed.result"),
            Text.translatable(KEY_PREFIX + "deed.warning")),
        page(
            "seal",
            VaultItems.seal(),
            Text.translatable(KEY_PREFIX + "seal.source"),
            Text.translatable(KEY_PREFIX + "seal.forging", VaultConfig.DEFAULT.sealsRequired())),
        page(
            "sovereign_key",
            VaultItems.sovereignKey(),
            Text.translatable(KEY_PREFIX + "sovereign_key.door"),
            Text.translatable(KEY_PREFIX + "sovereign_key.forging")),
        page(
            "skeleton_key",
            VaultItems.skeletonKey(),
            Text.translatable(KEY_PREFIX + "skeleton_key.door"),
            Text.translatable(KEY_PREFIX + "skeleton_key.limits")),
        page(
            "staff_key",
            VaultItems.staffKey(),
            Text.translatable(KEY_PREFIX + "staff_key.source"),
            Text.translatable(KEY_PREFIX + "staff_key.use")),
        page(
            "whisper_pick",
            VaultItems.whisperPick(),
            Text.translatable(KEY_PREFIX + "whisper_pick.use"),
            Text.translatable(KEY_PREFIX + "whisper_pick.source")),
        page(
            "vault_crown",
            VaultItems.vaultCrown(),
            Text.translatable(KEY_PREFIX + "vault_crown.wear"),
            Text.translatable(KEY_PREFIX + "vault_crown.source")));
  }

  private static RecipeViewerInfo page(final String name, final Item item, final Text... lines) {
    return new RecipeViewerInfo(name, item, List.of(lines));
  }
}
