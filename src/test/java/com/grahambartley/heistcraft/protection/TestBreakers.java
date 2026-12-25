package com.grahambartley.heistcraft.protection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class TestBreakers {

  public static final String ASKED = "asked";
  public static final String NOT_BROKEN = "not broken";

  private static final Set<BlockPos> CLAIMED = new HashSet<>();
  private static final List<String> HEARD = new ArrayList<>();

  static {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> {
          HEARD.add(ASKED);
          return !CLAIMED.contains(pos);
        });
    PlayerBlockBreakEvents.CANCELED.register(
        (world, player, pos, state, blockEntity) -> HEARD.add(NOT_BROKEN));
  }

  private TestBreakers() {}

  public static void claim(final BlockPos pos) {
    CLAIMED.add(pos);
  }

  public static List<String> heardByOtherMods() {
    return List.copyOf(HEARD);
  }

  public static void reset() {
    CLAIMED.clear();
    HEARD.clear();
  }

  public static ServerPlayerEntity playing(final GameMode mode) {
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    final ServerPlayerInteractionManager interactions = mock(ServerPlayerInteractionManager.class);
    when(interactions.getGameMode()).thenReturn(mode);
    doAnswer(call -> call.getArgument(2, GameMode.class).isBlockBreakingRestricted())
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
