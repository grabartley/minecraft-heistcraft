package com.grahambartley.moredoors.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LockpickItemTest {

  @ParameterizedTest
  @EnumSource(
      value = PickTier.class,
      names = {"COPPER", "IRON", "DIAMOND"})
  @DisplayName("every rating a pick can carry has tooltip text")
  void everyRatingHasTooltipText(final PickTier rating) {
    final String key = LockpickItem.ratingKeyOf(rating);

    assertEquals(LockpickItem.RATING_KEY_PREFIX + rating.optionName(), key);
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + rating);
  }
}
