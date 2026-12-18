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
  @DisplayName("an assemble input is tagged for the assemble tab")
  void assemble() {
    final GunsmithingInput input = GunsmithingInput.assemble(List.of(new ItemStack(Items.STICK)));
    assertEquals(GunsmithingRecipe.Kind.ASSEMBLE, input.kind());
    assertEquals(1, input.getSize());
  }

  @Test
  @DisplayName("a load input keeps the chosen mode")
  void load() {
    final GunsmithingInput input = GunsmithingInput.load(List.of(), LoadMode.RIFLE);
    assertEquals(GunsmithingRecipe.Kind.LOAD, input.kind());
    assertEquals(LoadMode.RIFLE, input.mode());
  }

  @Test
  @DisplayName("slots outside the input read as empty rather than throwing")
  void outOfRange() {
    final ItemStack stick = new ItemStack(Items.STICK);
    final GunsmithingInput input = GunsmithingInput.assemble(List.of(stick));
    assertSame(stick, input.getStackInSlot(0));
    assertTrue(input.getStackInSlot(-1).isEmpty());
    assertTrue(input.getStackInSlot(1).isEmpty());
  }

  @Test
  @DisplayName("later changes to the source list do not leak into the input")
  void copiesTheList() {
    final List<ItemStack> source = new ArrayList<>(List.of(new ItemStack(Items.STICK)));
    final GunsmithingInput input = GunsmithingInput.assemble(source);
    source.clear();
    assertEquals(1, input.getSize());
  }
}
