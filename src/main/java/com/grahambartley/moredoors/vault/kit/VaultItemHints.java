package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.MoreDoors;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.Identifier;

public final class VaultItemHints {

  private static final String KEY_PREFIX = "more-doors.hint.";
  private static final Set<String> HINTED =
      Set.of(
          "survey_map",
          "stethoscope",
          "rope_cutters",
          "thermal_drill",
          "skeleton_key",
          "sovereign_key",
          "whisper_pick",
          "seal");

  private VaultItemHints() {}

  public static Optional<String> keyFor(final Identifier item) {
    return item.getNamespace().equals(MoreDoors.MOD_ID) && HINTED.contains(item.getPath())
        ? Optional.of(KEY_PREFIX + item.getPath())
        : Optional.empty();
  }
}
