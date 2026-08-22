package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** Captures what cleanup did to an attachment type so a gametest can assert on it. */
public final class RecordedRemovals implements DoorAttachmentListener<String> {

  private final Map<BlockPos, DoorRemovalCause> causes = new LinkedHashMap<>();

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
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
