package com.grahambartley.heistcraft.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLockEntry;
import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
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

  enum Held {
    NOTHING,
    LOCK,
    PICK,
    KEY
  }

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
      name = "{0} at {1}, locked {2}, door {3}, client {4}, {5}, key fits {6}, locks {7}")
  @CsvSource({
    "NOTHING,LOWER_HALF,true,true,true,MAIN_HAND,false,true,SUCCESS",
    "NOTHING,UPPER_HALF,true,true,true,MAIN_HAND,false,true,SUCCESS",
    "NOTHING,WIDE_DOOR_CELL,true,true,true,MAIN_HAND,false,true,SUCCESS",
    "NOTHING,LOWER_HALF,true,true,true,MAIN_HAND,true,true,SUCCESS",
    "KEY,LOWER_HALF,false,true,true,MAIN_HAND,true,true,SUCCESS",
    "KEY,LOWER_HALF,true,true,true,MAIN_HAND,true,true,SUCCESS",
    "KEY,LOWER_HALF,false,true,true,MAIN_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,false,true,true,MAIN_HAND,false,true,PASS",
    "NOTHING,BESIDE_THE_DOOR,true,true,true,MAIN_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,true,false,true,MAIN_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,true,true,false,MAIN_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,true,true,true,OFF_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,true,true,true,MAIN_HAND,false,false,PASS",
    "LOCK,BESIDE_THE_DOOR,true,true,true,MAIN_HAND,false,true,SUCCESS",
    "LOCK,LOWER_HALF,false,true,true,MAIN_HAND,false,true,SUCCESS",
    "PICK,UPPER_HALF,true,true,true,MAIN_HAND,false,true,SUCCESS",
    "PICK,LOWER_HALF,false,true,true,MAIN_HAND,false,true,PASS",
    "NOTHING,LOWER_HALF,false,true,true,MAIN_HAND,true,true,PASS"
  })
  @DisplayName("the client withholds its guess exactly where the server would refuse or act")
  void theClientUseTable(
      final Held held,
      final Clicked clicked,
      final boolean locked,
      final boolean isDoor,
      final boolean isClient,
      final Hand hand,
      final boolean keyFits,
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
            () ->
                HeistCraftConfig.DEFAULT.withLocks(
                    LockConfig.DEFAULT.withLocksEnabled(locksEnabled)),
            (stack, lockId) -> keyFits && lockId.equals(ID));

    assertEquals(
        expected,
        use.interact(
            player(held),
            world(clicked.pos, isDoor, isClient),
            hand,
            new BlockHitResult(Vec3d.ofCenter(clicked.pos), Direction.NORTH, clicked.pos, false)));
  }

  private static PlayerEntity player(final Held held) {
    final ItemStack stack = stackOf(held);
    final PlayerEntity player = mock(PlayerEntity.class);
    when(player.getStackInHand(Hand.MAIN_HAND)).thenReturn(stack);
    return player;
  }

  private static ItemStack stackOf(final Held held) {
    if (held == Held.NOTHING) {
      return ItemStack.EMPTY;
    }
    final Item item =
        switch (held) {
          case LOCK -> mock(LockItem.class);
          case KEY -> mock(KeyItem.class);
          default -> mock(LockpickItem.class);
        };
    final ItemStack stack = mock(ItemStack.class);
    when(stack.getItem()).thenReturn(item);
    return stack;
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
