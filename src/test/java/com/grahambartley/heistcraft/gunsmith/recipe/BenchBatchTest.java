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
class BenchBatchTest {

  @Test
  @DisplayName("a batch cannot be changed from outside")
  void defensiveCopies() {
    final List<Integer> taken = new ArrayList<>(List.of(1, 2));
    final ItemStack output = new ItemStack(Items.ARROW, 6);
    final BenchBatch batch = new BenchBatch(taken, output);
    taken.clear();
    output.setCount(1);
    batch.output().setCount(2);
    assertEquals(List.of(1, 2), batch.taken());
    assertEquals(6, batch.output().getCount());
  }
}
