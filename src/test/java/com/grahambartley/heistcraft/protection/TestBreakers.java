package com.grahambartley.heistcraft.protection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class TestBreakers {

  private TestBreakers() {}

  public static ServerPlayerEntity playing(final GameMode mode) {
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    final ServerPlayerInteractionManager interactions = mock(ServerPlayerInteractionManager.class);
    when(interactions.getGameMode()).thenReturn(mode);
    doReturn(mode.isBlockBreakingRestricted())
        .when(player)
        .isBlockBreakingRestricted(any(), any(), any());
    try {
      final Field field = ServerPlayerEntity.class.getField("interactionManager");
      field.setAccessible(true);
      field.set(player, interactions);
    } catch (final ReflectiveOperationException exception) {
      throw new IllegalStateException(exception);
    }
    return player;
  }

  public static ServerWorld worldLetting(
      final ServerPlayerEntity player, final BlockPos... changeable) {
    final ServerWorld world = mock(ServerWorld.class);
    for (final BlockPos pos : changeable) {
      when(world.canPlayerModifyAt(player, pos)).thenReturn(true);
    }
    return world;
  }
}
