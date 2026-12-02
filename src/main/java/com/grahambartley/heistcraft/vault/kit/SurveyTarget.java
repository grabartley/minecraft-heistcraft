package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.deed.DeedItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.Optional;

public record SurveyTarget(Optional<VaultType> vault) {

  public static final SurveyTarget HIDEOUT = new SurveyTarget(Optional.empty());

  public static final Codec<SurveyTarget> CODEC =
      Codec.STRING.comapFlatMap(SurveyTarget::parse, SurveyTarget::id);

  private static final String HIDEOUT_ID = "hideout";
  private static final String HIDEOUT_NAME_KEY = "heistcraft.survey_map.hideout";
  private static final String NO_VAULT_KEY = "heistcraft.survey_map.none";
  private static final String NO_HIDEOUT_KEY = "heistcraft.survey_map.none_hideout";

  public static SurveyTarget of(final VaultType type) {
    return new SurveyTarget(Optional.of(type));
  }

  private static DataResult<SurveyTarget> parse(final String id) {
    if (HIDEOUT_ID.equals(id)) {
      return DataResult.success(HIDEOUT);
    }
    return Arrays.stream(VaultType.values())
        .filter(type -> type.id().equals(id))
        .findFirst()
        .map(SurveyTarget::of)
        .map(DataResult::success)
        .orElseGet(() -> DataResult.error(() -> "Unknown survey target: " + id));
  }

  public String id() {
    return vault.map(VaultType::id).orElse(HIDEOUT_ID);
  }

  public boolean isHideout() {
    return vault.isEmpty();
  }

  public String nameKey() {
    return vault.map(type -> DeedItem.STRUCTURE_KEY_PREFIX + type.id()).orElse(HIDEOUT_NAME_KEY);
  }

  public String noneKey() {
    return isHideout() ? NO_HIDEOUT_KEY : NO_VAULT_KEY;
  }
}
