package com.grahambartley.moredoors.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ClientLockUseTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos ANCHOR = new BlockPos(5, 64, 5);
  private static final BlockPos FAR_CELL = ANCHOR.east(2).up(2);

  enum Clicked {
    LOWER_HALF(ANCHOR),
    UPPER_HALF(ANCHOR.up()),
    WIDE_DOOR_CELL(FAR_CELL),
    BESIDE_THE_DOOR(ANCHOR.west());

    final BlockPos pos;

    Clicked(final BlockPos pos) {
      this.pos = pos;
    }
  }

  @ParameterizedTest(
      name = "{0}, locked {1}, door {2}, client {3}, {4} hand, sneaking {5}, key {6}, locks {7}")
  @CsvSource({
    "LOWER_HALF,true,true,true,MAIN_HAND,false,false,true,SUCCESS",
    "UPPER_HALF,true,true,true,MAIN_HAND,false,false,true,SUCCESS",
    "WIDE_DOOR_CELL,true,true,true,MAIN_HAND,false,false,true,SUCCESS",
    "LOWER_HALF,true,true,true,MAIN_HAND,false,true,true,SUCCESS",
    "LOWER_HALF,false,true,true,MAIN_HAND,true,true,true,SUCCESS",
    "LOWER_HALF,false,true,true,MAIN_HAND,false,false,true,PASS",
    "BESIDE_THE_DOOR,true,true,true,MAIN_HAND,false,false,true,PASS",
    "LOWER_HALF,true,false,true,MAIN_HAND,false,false,true,PASS",
    "LOWER_HALF,true,true,false,MAIN_HAND,false,false,true,PASS",
    "LOWER_HALF,true,true,true,OFF_HAND,false,false,true,PASS",
    "LOWER_HALF,true,true,true,MAIN_HAND,false,false,false,PASS"
  })
  @DisplayName("the client withholds its guess exactly where the server would refuse or act")
  void theClientUseTable(
      final Clicked clicked,
      final boolean locked,
      final boolean isDoor,
      final boolean isClient,
      final Hand hand,
      final boolean sneaking,
      final boolean hasKey,
      final boolean locksEnabled,
      final ActionResult expected) {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(
        true,
        List.of(
            DoorLockEntry.fitted(
                ANCHOR,
                new DoorLock(ID, LockMetal.IRON, locked),
                List.of(ANCHOR, ANCHOR.up(), FAR_CELL))));
    final ClientLockUse use =
        new ClientLockUse(
            locks,
            () -> LockConfig.DEFAULT.withLocksEnabled(locksEnabled),
            (player, lockId) -> hasKey && lockId.equals(ID));

    assertEquals(
        expected,
        use.interact(
            player(sneaking),
            world(clicked.pos, isDoor, isClient),
            hand,
            new BlockHitResult(Vec3d.ofCenter(clicked.pos), Direction.NORTH, clicked.pos, false)));
  }

  private static PlayerEntity player(final boolean sneaking) {
    final PlayerEntity player = mock(PlayerEntity.class);
    when(player.getStackInHand(Hand.MAIN_HAND)).thenReturn(ItemStack.EMPTY);
    when(player.isSneaking()).thenReturn(sneaking);
    return player;
  }

  private static World world(final BlockPos pos, final boolean isDoor, final boolean isClient) {
    final World world = mock(World.class);
    final BlockState state = mock(BlockState.class);
    final Block block = isDoor ? mock(DoorBlock.class) : mock(Block.class);
    when(state.getBlock()).thenReturn(block);
    when(world.getBlockState(pos)).thenReturn(state);
    when(world.isClient()).thenReturn(isClient);
    return world;
  }
}
