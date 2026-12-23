package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GetawayRollsNumberTest {

  private static final GetawayRollsNumber ROLLS =
      new GetawayRollsNumber(ConstantLootNumberProvider.create(2.0f));

  private final LootContext context = mock(LootContext.class);

  @Test
  @DisplayName("a getaway with nothing extra rolls what its table says")
  void rollsWhatTheTableSays() {
    assertEquals(2, ROLLS.nextInt(context));
    assertEquals(2.0f, ROLLS.nextFloat(context));
  }

  @Test
  @DisplayName("an extra getaway roll is added on top")
  void addsTheExtraRoll() {
    when(context.get(VaultLootContexts.EXTRA_GETAWAY_ROLLS)).thenReturn(1);
    assertEquals(3, ROLLS.nextInt(context));
    assertEquals(3.0f, ROLLS.nextFloat(context));
  }
}
