package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorSwingBroadcasterTest {

  private static final BlockPos DOOR = new BlockPos(7, 64, -2);

  private final ServerWorld world = mock(ServerWorld.class);
  private final ServerPlayerEntity near = mock(ServerPlayerEntity.class);
  private final ServerPlayerEntity alsoNear = mock(ServerPlayerEntity.class);
  private final List<BlockPos> lookedUp = new ArrayList<>();
  private final List<ServerPlayerEntity> sentTo = new ArrayList<>();
  private final List<DoorSwingPayload> sent = new ArrayList<>();
  private final DoorSwingBroadcaster broadcaster =
      new DoorSwingBroadcaster(
          (where, pos) -> {
            lookedUp.add(pos);
            return List.of(near, alsoNear);
          },
          (player, payload) -> {
            sentTo.add(player);
            sent.add(payload);
          });

  private static DoorSwing swing() {
    return new DoorSwing(
        DOOR, List.of(new SwingLeaf(Hinge.at(Direction.Axis.Y), 0.0f, 90.0f, 7, List.of())));
  }

  @Test
  @DisplayName("a swing goes to every player watching the door, and to nobody else")
  void aSwingGoesToEveryPlayerWatchingTheDoor() {
    broadcaster.swung(world, swing());

    assertEquals(List.of(DOOR), lookedUp);
    assertEquals(List.of(near, alsoNear), sentTo);
    assertEquals(List.of(new DoorSwingPayload(swing()), new DoorSwingPayload(swing())), sent);
  }

  @Test
  @DisplayName("a swing with nothing to move is never sent or heard")
  void anEmptySwingIsNotSent() {
    final List<DoorSwing> heard = new ArrayList<>();
    try (DoorSwingBroadcaster.Listening listening = broadcaster.listen(heard::add)) {
      broadcaster.swung(world, new DoorSwing(DOOR, List.of()));
    }

    assertEquals(List.of(), lookedUp);
    assertEquals(List.of(), heard);
  }

  @Test
  @DisplayName("a listener hears each swing until it stops listening")
  void aListenerHearsSwingsUntilItStops() {
    final List<DoorSwing> heard = new ArrayList<>();
    try (DoorSwingBroadcaster.Listening listening = broadcaster.listen(heard::add)) {
      broadcaster.swung(world, swing());
    }
    broadcaster.swung(world, swing());

    assertEquals(List.of(swing()), heard);
  }
}
