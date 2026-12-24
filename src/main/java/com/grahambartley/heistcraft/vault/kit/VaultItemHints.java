package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.Identifier;

public final class VaultItemHints {

  private static final String KEY_PREFIX = "heistcraft.hint.";
  private static final Set<String> HINTED =
      Set.of(
          "survey_map",
          "stethoscope",
          "rope_cutters",
          "thermal_drill",
          "skeleton_key",
          "sovereign_key",
          "whisper_pick",
          "seal",
          "noisemaker",
          "heist_mask",
          "reserve_mask",
          "gilding_kit",
          "crowbar",
          "glass_cutter",
          "grappling_hook",
          "breaching_charge",
          "caltrops",
          "loot_bag",
          "cosh",
          "throwing_knife",
          "fibre_wire",
          "tranquilliser_pistol",
          "redstone_jammer",
          "net_launcher",
          "harpoon_gun",
          "paint_marker",
          "flare_gun",
          "gas_launcher",
          "ledger_gun");

  private VaultItemHints() {}

  public static Optional<String> keyFor(final Identifier item) {
    return item.getNamespace().equals(HeistCraft.MOD_ID)
            && (HINTED.contains(item.getPath()) || GunMod.isId(item.getPath()))
        ? Optional.of(KEY_PREFIX + item.getPath())
        : Optional.empty();
  }
}
