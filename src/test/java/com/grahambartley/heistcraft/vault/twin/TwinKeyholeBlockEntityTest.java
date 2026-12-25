package com.grahambartley.heistcraft.vault.twin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TwinKeyholeBlockEntityTest {

  private static final UUID PICKER = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos KEYHOLE = new BlockPos(4, 64, 9);

  @BeforeAll
  static void registerTheKeyhole() {
    TwinKeyholes.register();
  }

  @ParameterizedTest
  @CsvSource({"50, 100", "200, 400"})
  @DisplayName("a player alone picks a twin lock in the time of two diamond picks")
  void aPlayerAloneNeedsTwoPicks(final int diamondTicks, final int ticks) {
    final TwinKeyholeBlockEntity keyhole =
        new TwinKeyholeBlockEntity(KEYHOLE, TwinKeyholes.block().getDefaultState());
    final ServerWorld world = mock(ServerWorld.class);
    when(world.getRegistryKey()).thenReturn(World.OVERWORLD);
    when(world.getBlockEntity(KEYHOLE)).thenReturn(keyhole);
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    when(player.getUuid()).thenReturn(PICKER);
    when(player.getWorld()).thenReturn(world);
    when(player.getPos()).thenReturn(Vec3d.ofCenter(KEYHOLE));
    final PickAttempts attempts = new PickAttempts();
    final DoorLock lock = new DoorLock(UUID.randomUUID(), LockMetal.DIAMOND, true);

    assertTrue(attempts.start(player, KEYHOLE, lock, new PickDurations(20, 30, 40, diamondTicks)));
    assertEquals(ticks, attempts.of(PICKER).orElseThrow().totalTicks());
  }
}
