package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.attachment.DoorAttachmentListener;
import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class RecordedRemovals implements DoorAttachmentListener<String> {

  private final Map<BlockPos, DoorRemovalCause> causes = new LinkedHashMap<>();

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final String attachment,
      final DoorRemovalCause cause) {
    causes.put(pos, cause);
  }

  public Optional<DoorRemovalCause> causeAt(final BlockPos pos) {
    return Optional.ofNullable(causes.get(pos));
  }

  public boolean isEmpty() {
    return causes.isEmpty();
  }
}
