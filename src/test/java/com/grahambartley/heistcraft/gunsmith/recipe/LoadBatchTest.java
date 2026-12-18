package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LoadBatchTest {

  @Test
  @DisplayName("the output and counts cannot be changed from outside")
  void defensiveCopies() {
    final List<Integer> taken = new ArrayList<>(List.of(1, 1, 2, 0));
    final ItemStack output = new ItemStack(Items.ARROW, 12);
    final LoadBatch batch = new LoadBatch(taken, output);
    taken.set(0, 9);
    output.setCount(1);
    batch.output().setCount(3);
    assertEquals(List.of(1, 1, 2, 0), batch.taken());
    assertEquals(12, batch.output().getCount());
  }
}
