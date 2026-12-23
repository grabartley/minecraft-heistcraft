package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.VaultType;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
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
  @DisplayName("a vault that sets its rolls spreads them as a table's own uniform rolls are")
  void usesTheVaultsRolls() {
    when(context.get(VaultLootContexts.BOX_ROLLS)).thenReturn(new VaultType.BoxRolls(8, 11));
    for (long seed = 0; seed < 50; seed++) {
      when(context.getRandom()).thenReturn(Random.create(seed));
      final float rolled = ROLLS.nextFloat(context);
      when(context.getRandom()).thenReturn(Random.create(seed));
      assertEquals(UniformLootNumberProvider.create(8.0f, 11.0f).nextFloat(context), rolled);
      assertTrue(rolled >= 8.0f && rolled <= 11.0f);
    }
  }
}
