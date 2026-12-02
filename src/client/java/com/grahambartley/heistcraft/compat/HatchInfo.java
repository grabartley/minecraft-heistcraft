package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.hatch.HatchDefinition;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.Text;

public final class HatchInfo {

  static final String KEY_PREFIX = "heistcraft.info.hatch.";
  static final String SIZING_KEY = KEY_PREFIX + "sizing";
  static final String SPLITTING_KEY = KEY_PREFIX + "splitting";
  static final String SWING_KEY = KEY_PREFIX + "swing";
  static final String SAFETY_KEY = KEY_PREFIX + "safety";
  static final String ONE_ITEM_KEY = KEY_PREFIX + "one_item";
  static final String OPENS_BY_HAND_KEY = KEY_PREFIX + "opens_by_hand";
  static final String REDSTONE_ONLY_KEY = KEY_PREFIX + "redstone_only";
  static final String TAKES_A_LOCK_KEY = KEY_PREFIX + "takes_a_lock";
  static final String HEAVY_KEY = KEY_PREFIX + "heavy";
  static final String BUILT_IN_LOCK_KEY = KEY_PREFIX + "built_in_lock";

  private HatchInfo() {}

  public static List<RecipeViewerInfo> forHatches(final List<RegisteredHatch> hatches) {
    return hatches.stream()
        .map(
            hatch ->
                new RecipeViewerInfo(
                    hatch.name(),
                    hatch.item(),
                    keysFor(hatch.definition()).stream().<Text>map(Text::translatable).toList()))
        .toList();
  }

  public static List<String> keysFor(final HatchDefinition hatch) {
    final List<String> keys = new ArrayList<>(List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY));
    keys.add(hatch.blockSetType().canOpenByHand() ? OPENS_BY_HAND_KEY : REDSTONE_ONLY_KEY);
    keys.add(SAFETY_KEY);
    if (hatch.heavy()) {
      keys.add(HEAVY_KEY);
      keys.add(BUILT_IN_LOCK_KEY);
    } else {
      keys.add(TAKES_A_LOCK_KEY);
    }
    keys.add(ONE_ITEM_KEY);
    return List.copyOf(keys);
  }
}
