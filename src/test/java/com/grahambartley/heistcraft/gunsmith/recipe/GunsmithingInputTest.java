package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingInputTest {

  @Test
  @DisplayName("slots outside the input read as empty rather than throwing")
  void outOfRange() {
    final ItemStack stick = new ItemStack(Items.STICK);
    final GunsmithingInput input = new GunsmithingInput(List.of(stick));
    assertSame(stick, input.getStackInSlot(0));
    assertTrue(input.getStackInSlot(-1).isEmpty());
    assertTrue(input.getStackInSlot(1).isEmpty());
  }

  @Test
  @DisplayName("later changes to the source list do not leak into the input")
  void copiesTheList() {
    final List<ItemStack> source = new ArrayList<>(List.of(new ItemStack(Items.STICK)));
    final GunsmithingInput input = new GunsmithingInput(source);
    source.clear();
    assertEquals(1, input.getSize());
  }
}
