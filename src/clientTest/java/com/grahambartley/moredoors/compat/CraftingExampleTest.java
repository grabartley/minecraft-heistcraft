package com.grahambartley.moredoors.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CraftingExampleTest {

  private static final Identifier ID = Identifier.of("more-doors", "/example");

  private final ItemStack stack = mock(ItemStack.class);

  @Test
  @DisplayName("an example with no id is refused, since a viewer files every recipe by id")
  void refusesAMissingId() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new CraftingExample(null, List.of(List.of(stack)), stack));
  }

  @Test
  @DisplayName("an example with no inputs is refused")
  void refusesNoInputs() {
    assertThrows(IllegalArgumentException.class, () -> new CraftingExample(ID, List.of(), stack));
  }

  @Test
  @DisplayName(
      "an example with an empty slot is refused, since the viewer would draw nothing there")
  void refusesAnEmptySlot() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new CraftingExample(ID, List.of(List.of(stack), List.of()), stack));
  }

  @Test
  @DisplayName("an example that makes nothing is refused")
  void refusesAnEmptyOutput() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new CraftingExample(ID, List.of(List.of(stack)), emptyStack()));
  }

  @Test
  @DisplayName("changing the lists it was built from later does not change the example")
  void keepsItsOwnCopyOfTheInputs() {
    final List<ItemStack> slot = new ArrayList<>(List.of(stack));
    final CraftingExample example = new CraftingExample(ID, List.of(slot), stack);

    slot.clear();

    assertEquals(1, example.inputs().get(0).size());
  }

  @Test
  @DisplayName("a synthetic id sits under the mod, starts with a slash, and joins its parts")
  void aSyntheticIdJoinsItsParts() {
    assertEquals(
        Identifier.of("more-doors", "/key_copying/more-doors/iron_key_copy"),
        CraftingExample.syntheticId("key_copying", "more-doors", "iron_key_copy"));
  }

  private static ItemStack emptyStack() {
    final ItemStack empty = mock(ItemStack.class);
    when(empty.isEmpty()).thenReturn(true);
    return empty;
  }
}
