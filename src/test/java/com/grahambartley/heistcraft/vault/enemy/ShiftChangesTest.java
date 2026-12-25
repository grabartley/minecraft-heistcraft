package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShiftChangesTest {

  @ParameterizedTest(name = "at {0} the next is at {1}")
  @CsvSource({"6000, 13000", "18000, 24000", "30000, 37000"})
  @DisplayName("a world tells when its guards next change shift")
  void nextAt(final long timeOfDay, final long expected) {
    final World world = mock(World.class);
    when(world.getTimeOfDay()).thenReturn(timeOfDay);
    assertEquals(expected, ShiftChanges.nextAt(world));
  }
}
