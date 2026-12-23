package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class BoxRollsNumberTest {

  private static final BoxRollsNumber ROLLS =
      new BoxRollsNumber(ConstantLootNumberProvider.create(5.0f));

  private final LootContext context = mock(LootContext.class);

  @Test
  @DisplayName("a vault that sets no rolls keeps the table's own")
  void keepsTheTablesRolls() {
    assertEquals(5.0f, ROLLS.nextFloat(context));
  }

  @Test
  @DisplayName("a vault that sets its rolls gets every count in its range and no other")
  void usesTheVaultsRolls() {
    when(context.get(VaultLootContexts.BOX_ROLLS)).thenReturn(new VaultType.BoxRolls(8, 11));
    when(context.getRandom()).thenReturn(Random.create(410L));
    final Set<Float> seen = new TreeSet<>();
    for (int roll = 0; roll < 200; roll++) {
      seen.add(ROLLS.nextFloat(context));
    }
    assertEquals(Set.of(8.0f, 9.0f, 10.0f, 11.0f), seen);
  }
}
