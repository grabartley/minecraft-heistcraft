package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PrizeRollTest {

  private static final BlockPos BOX = new BlockPos(1, 64, 9);
  private static final UUID ONE = new UUID(1, 1);
  private static final UUID TWO = new UUID(2, 2);

  @Test
  @DisplayName("a player's prize has the same seed each time for the same run and box")
  void seedRepeats() {
    assertEquals(PrizeRoll.ordinarySeed(7L, BOX, ONE), PrizeRoll.ordinarySeed(7L, BOX, ONE));
    assertEquals(PrizeRoll.uniqueSeed(7L, BOX, ONE), PrizeRoll.uniqueSeed(7L, BOX, ONE));
  }

  @Test
  @DisplayName("each player, box and run has its own seed")
  void seedDiffers() {
    final long base = PrizeRoll.uniqueSeed(7L, BOX, ONE);
    assertNotEquals(base, PrizeRoll.uniqueSeed(7L, BOX, TWO));
    assertNotEquals(base, PrizeRoll.uniqueSeed(7L, BOX.down(8), ONE));
    assertNotEquals(base, PrizeRoll.uniqueSeed(8L, BOX, ONE));
    assertNotEquals(PrizeRoll.ordinarySeed(7L, BOX, ONE), PrizeRoll.ordinarySeed(7L, BOX, TWO));
  }

  @Test
  @DisplayName("the unique does not follow from the ordinary prize")
  void uniqueHasItsOwnSeed() {
    assertNotEquals(PrizeRoll.ordinarySeed(7L, BOX, ONE), PrizeRoll.uniqueSeed(7L, BOX, ONE));
  }

  @Test
  @DisplayName("the unique comes on top of the ordinary prize, as copies")
  void stacks() {
    final PrizeRoll roll =
        new PrizeRoll(
            List.of(new ItemStack(Items.EMERALD, 5)), Optional.of(new ItemStack(Items.GOLD_INGOT)));
    final List<ItemStack> stacks = roll.stacks();
    assertEquals(2, stacks.size());
    assertTrue(stacks.get(0).isOf(Items.EMERALD));
    assertTrue(stacks.get(1).isOf(Items.GOLD_INGOT));
    stacks.get(0).decrement(5);
    assertEquals(5, roll.stacks().get(0).getCount());
  }
}
