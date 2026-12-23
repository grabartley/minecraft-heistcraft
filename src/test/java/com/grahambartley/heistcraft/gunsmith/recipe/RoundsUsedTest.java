package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RoundsUsedTest {

  private static RoundsUsed arrows(final Integer count) {
    return new RoundsUsed(Ingredient.ofItems(Items.ARROW), Optional.ofNullable(count));
  }

  @ParameterizedTest(name = "{0} wanted, {1} present: {2} used, {3} made")
  @CsvSource({
    ", 0, 0, 0",
    ", 7, 7, 7",
    ", 40, 24, 24",
    "12, 11, 0, 24",
    "12, 12, 12, 24",
    "12, 40, 12, 24"
  })
  @DisplayName("without a count rounds go one for one, with one they go as a whole batch")
  void amounts(final Integer count, final int present, final int used, final int made) {
    final RoundsUsed rounds = arrows(count);
    assertEquals(used, rounds.taken(present, 24));
    assertEquals(made, rounds.made(used, 24));
  }

  @Test
  @DisplayName("only the named round is accepted, and never an empty slot")
  void accepts() {
    assertTrue(arrows(null).accepts(new ItemStack(Items.ARROW)));
    assertFalse(arrows(null).accepts(new ItemStack(Items.STICK)));
    assertFalse(arrows(null).accepts(ItemStack.EMPTY));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 0, 65})
  @DisplayName("a count outside 1 to 64 is refused")
  void badCounts(final int count) {
    assertThrows(IllegalArgumentException.class, () -> arrows(count));
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 64})
  @DisplayName("counts from 1 to 64 are fine")
  void goodCounts(final int count) {
    assertDoesNotThrow(() -> arrows(count));
  }
}
