package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.deed.DeedItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import net.minecraft.registry.RegistryKey;

public record SurveyTarget(Optional<RegistryKey<VaultType>> vault) {

  public static final SurveyTarget HIDEOUT = new SurveyTarget(Optional.empty());

  private static final String HIDEOUT_ID = "hideout";

  public static final Codec<SurveyTarget> CODEC =
      Codec.STRING.comapFlatMap(SurveyTarget::parse, SurveyTarget::id);

  private static final String HIDEOUT_NAME_KEY = "heistcraft.survey_map.hideout";
  private static final String NO_VAULT_KEY = "heistcraft.survey_map.none";
  private static final String NO_HIDEOUT_KEY = "heistcraft.survey_map.none_hideout";

  public static SurveyTarget of(final RegistryKey<VaultType> type) {
    return new SurveyTarget(Optional.of(type));
  }

  private static DataResult<SurveyTarget> parse(final String id) {
    return HIDEOUT_ID.equals(id)
        ? DataResult.success(HIDEOUT)
        : VaultTypes.keyOf(id).map(SurveyTarget::of);
  }

  public String id() {
    return vault.map(key -> key.getValue().toString()).orElse(HIDEOUT_ID);
  }

  public boolean isHideout() {
    return vault.isEmpty();
  }

  public String nameKey() {
    return vault
        .map(key -> DeedItem.STRUCTURE_KEY_PREFIX + VaultTypes.name(key))
        .orElse(HIDEOUT_NAME_KEY);
  }

  public String noneKey() {
    return isHideout() ? NO_HIDEOUT_KEY : NO_VAULT_KEY;
  }
}
