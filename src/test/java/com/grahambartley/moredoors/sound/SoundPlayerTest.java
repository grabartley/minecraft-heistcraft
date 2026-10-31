package com.grahambartley.moredoors.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SoundPlayerTest {

  private static final Vec3d DOOR = new Vec3d(0.5, 64.5, 0.5);

  @ParameterizedTest
  @CsvSource({"0,true", "15.9,true", "16,true", "16.1,false", "100,false"})
  @DisplayName("a player hears a sound when they are within its radius, edge included")
  void hearsWithinTheRadius(final double distance, final boolean hears) {
    assertEquals(hears, SoundPlayer.hears(DOOR.add(distance, 0, 0), DOOR, 16));
  }

  @ParameterizedTest
  @CsvSource({"9,12,true", "9,13,false"})
  @DisplayName("distance is measured in three dimensions, so a floor between counts")
  void measuresInThreeDimensions(final double across, final double up, final boolean hears) {
    assertEquals(hears, SoundPlayer.hears(DOOR.add(across, up, 0), DOOR, 15));
  }

  @Test
  @DisplayName("a sound sent to a player reaches that player alone")
  void aSoundForOnePlayerReachesThatPlayer() {
    final List<ServerPlayerEntity> reached = new ArrayList<>();
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    when(player.getPos()).thenReturn(DOOR);

    new SoundPlayer((listener, payload) -> reached.add(listener))
        .toPlayer(player, SoundCue.block(SoundEvents.BLOCK_DISPENSER_FAIL, 1.0f, 1.0f));

    assertEquals(List.of(player), reached);
  }
}
