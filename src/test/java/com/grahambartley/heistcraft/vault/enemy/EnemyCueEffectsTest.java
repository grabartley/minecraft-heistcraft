package com.grahambartley.heistcraft.vault.enemy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class EnemyCueEffectsTest {

  @ParameterizedTest(name = "silent {0}, carried {1}")
  @CsvSource({"false, false, 1", "true, false, 0", "false, true, 0"})
  @DisplayName("a guard's keys scatter unless he is silent or in someone's arms")
  void play(final boolean silent, final boolean carried, final int heard) {
    final World world = mock(World.class);
    final CountingOrderEntity guard = mock(CountingOrderEntity.class);
    when(guard.getWorld()).thenReturn(world);
    when(guard.getRandom()).thenReturn(Random.create(1L));
    when(guard.isSilent()).thenReturn(silent);
    when(guard.isCarried()).thenReturn(carried);

    EnemyCueEffects.play(guard, EnemyCue.KEY_SCATTER);

    verify(world, times(heard))
        .playSound(
            anyDouble(),
            anyDouble(),
            anyDouble(),
            eq(SoundEvents.BLOCK_CHAIN_FALL),
            any(),
            anyFloat(),
            anyFloat(),
            anyBoolean());
  }
}
