package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.unique.VaultUniques;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PrizeRollTest {

  private static final BlockPos BOX = new BlockPos(1, 64, 9);
  private static final int PRIZES = 20_000;
  private static final int PLAYERS = 5;
  private static final double ONE_POINT = 1.0;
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

  @Test
  @DisplayName("an empty stack in a prize is dropped, so the prize can be saved and read back")
  void emptyStacks() {
    final PrizeRoll roll =
        new PrizeRoll(
            List.of(ItemStack.EMPTY, new ItemStack(Items.EMERALD, 5)),
            Optional.of(ItemStack.EMPTY));
    final var ops = BuiltinRegistries.createWrapperLookup().getOps(JsonOps.INSTANCE);
    final PrizeRoll read =
        PrizeRoll.CODEC
            .parse(ops, PrizeRoll.CODEC.encodeStart(ops, roll).getOrThrow())
            .getOrThrow();
    assertEquals(1, read.stacks().size());
    assertTrue(read.stacks().get(0).isOf(Items.EMERALD));
  }

  @ParameterizedTest
  @CsvSource({
    "waystation, 20",
    "customs_house, 20",
    "mint, 20",
    "bank, 25",
    "deep_reserve, 30",
    "black_treasury, 50"
  })
  @DisplayName("the seeds of 20,000 prizes give each vault its chance and the 60, 30 and 10 split")
  void seedsAreFair(final String vault, final int chance) {
    final VaultUniques uniques =
        ShippedVaultTypes.of(VaultTypes.key(vault)).uniques().orElseThrow();
    assertEquals(chance, percentFound(uniques), ONE_POINT);
    final Map<Identifier, Integer> split = found(new VaultUniques(100, uniques.finds()));
    for (final VaultUniques.Find find : uniques.finds()) {
      assertEquals(
          List.of(60, 30, 10).get(find.rarity().ordinal()),
          100.0 * split.get(find.item()) / PRIZES,
          ONE_POINT);
    }
  }

  private static double percentFound(final VaultUniques uniques) {
    return 100.0 * found(uniques).values().stream().mapToInt(Integer::intValue).sum() / PRIZES;
  }

  private static Map<Identifier, Integer> found(final VaultUniques uniques) {
    final Map<Identifier, Integer> found = new HashMap<>();
    for (int prize = 0; prize < PRIZES; prize++) {
      final long run = prize / PLAYERS;
      final UUID owner = new UUID(415L, prize % PLAYERS);
      uniques
          .roll(
              Random.create(PrizeRoll.uniqueSeed(run, BOX, owner)),
              0,
              VaultConfig.DEFAULT,
              item -> true)
          .ifPresent(item -> found.merge(item, 1, Integer::sum));
    }
    return found;
  }
}
