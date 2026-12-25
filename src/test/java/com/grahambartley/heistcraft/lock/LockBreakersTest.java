package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockBreakersTest {

  private final ServerWorld world = in(mock(ServerWorld.class));
  private final PlayerEntity player = mock(PlayerEntity.class);

  private static ServerWorld in(final ServerWorld world) {
    when(world.getRegistryKey()).thenReturn(World.OVERWORLD);
    return world;
  }

  @AfterEach
  void forget() {
    LockBreakers.forgetAll();
  }

  @Test
  @DisplayName("whoever set off a blast is both the breaker and the blaster until it ends")
  void blast() {
    LockBreakers.blastStarts(world, player);
    assertEquals(Optional.of(player), LockBreakers.breakerIn(world));
    assertEquals(Optional.of(player), LockBreakers.blasterIn(world));
    LockBreakers.blastFinishes();
    assertEquals(Optional.empty(), LockBreakers.blasterIn(world));
  }

  @Test
  @DisplayName("breaking a door by hand has a breaker and no blaster")
  void byHand() {
    when(world.getBlockState(BlockPos.ORIGIN)).thenReturn(Blocks.STONE.getDefaultState());
    LockBreakers.starts(world, player, BlockPos.ORIGIN);
    assertEquals(Optional.of(player), LockBreakers.breakerIn(world));
    assertEquals(Optional.empty(), LockBreakers.blasterIn(world));
  }

  @Test
  @DisplayName("a blast nobody set off has no blaster")
  void nobody() {
    LockBreakers.blastStarts(world, null);
    assertEquals(Optional.empty(), LockBreakers.blasterIn(world));
  }
}
