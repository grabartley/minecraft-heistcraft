package com.grahambartley.moredoors.network;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.structure.DoorSwing;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorSwingBroadcasterTest {

  @Test
  @DisplayName("a swing with nothing to move is never sent")
  @SuppressWarnings("unchecked")
  void anEmptySwingIsNotSent() {
    final BiConsumer<ServerPlayerEntity, DoorSwingPayload> sender = mock(BiConsumer.class);
    final ServerWorld world = mock(ServerWorld.class);

    new DoorSwingBroadcaster(sender).swung(world, new DoorSwing(BlockPos.ORIGIN, 0L, List.of()));

    verifyNoInteractions(sender, world);
  }
}
