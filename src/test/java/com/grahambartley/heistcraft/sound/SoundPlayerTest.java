package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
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

  @ParameterizedTest
  @CsvSource({"20,1", "32,1", "33,0"})
  @DisplayName("a stop also reaches a player just out of earshot, who could walk back into it")
  void aStopReachesPastTheRadius(final double distance, final int stops) {
    final List<StopSoundS2CPacket> sent = new ArrayList<>();
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    when(player.getEyePos()).thenReturn(DOOR.add(distance, 0, 0));
    final ServerWorld world = mock(ServerWorld.class);
    doReturn(List.of(player)).when(world).getPlayers();

    new SoundPlayer((listener, payload) -> {}, (listener, packet) -> sent.add(packet))
        .stopAtBlock(
            world,
            BlockPos.ofFloored(DOOR),
            SoundCue.block(SoundEvents.BLOCK_DISPENSER_FAIL, 1.0f, 1.0f));

    assertEquals(stops, sent.size());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "16,1", "16.5,0"})
  @DisplayName("a sound at a point reaches every player within its radius of that point")
  void aSoundAtAPointReachesPlayersInRange(final double distance, final int reached) {
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    when(player.getEyePos()).thenReturn(DOOR.add(distance, 0, 0));
    final ServerWorld world = mock(ServerWorld.class);
    doReturn(List.of(player)).when(world).getPlayers();

    final int sent =
        new SoundPlayer((listener, payload) -> {})
            .at(world, DOOR, SoundCue.block(SoundEvents.BLOCK_DISPENSER_FAIL, 1.0f, 1.0f));

    assertEquals(reached, sent);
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
