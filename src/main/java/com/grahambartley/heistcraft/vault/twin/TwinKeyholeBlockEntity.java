package com.grahambartley.heistcraft.vault.twin;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickTarget;
import com.grahambartley.heistcraft.vault.loot.BoxPicking;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class TwinKeyholeBlockEntity extends BlockEntity implements PickTarget {

  public static final int PICKS_ALONE = 2;
  private static final long LOCK_ID_HIGH_BITS = 0x7477696e4b657973L;

  private TwinTurn turn;

  public TwinKeyholeBlockEntity(final BlockPos pos, final BlockState state) {
    super(TwinKeyholes.blockEntity(), pos, state);
  }

  Optional<TwinTurn> turnAt(final long now) {
    return Optional.ofNullable(turn).filter(made -> made.isRecent(now));
  }

  void turned(final TwinTurn made) {
    turn = made;
  }

  @Override
  public Optional<DoorLock> asLock() {
    return world instanceof ServerWorld server && TwinKeyholeUse.lockedBox(server, pos).isPresent()
        ? Optional.of(
            new DoorLock(new UUID(LOCK_ID_HIGH_BITS, pos.asLong()), LockMetal.DIAMOND, true))
        : Optional.empty();
  }

  @Override
  public boolean isPickable() {
    return BoxPicking.locksApply();
  }

  @Override
  public int picksNeeded() {
    return PICKS_ALONE;
  }

  @Override
  public void spring(final ServerPlayerEntity picker) {
    if (world instanceof ServerWorld server) {
      TwinKeyholeUse.open(server, pos, Set.of(picker.getUuid()));
    }
  }
}
