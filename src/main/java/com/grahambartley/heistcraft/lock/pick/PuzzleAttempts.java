package com.grahambartley.heistcraft.lock.pick;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.math.BlockPos;

public final class PuzzleAttempts {

  private static final PuzzleAttempts SHARED = new PuzzleAttempts();

  private final Map<UUID, PuzzleAttempt> attempts = new ConcurrentHashMap<>();

  public static PuzzleAttempts shared() {
    return SHARED;
  }

  public Optional<PuzzleAttempt> of(final UUID playerId) {
    return playerId == null ? Optional.empty() : Optional.ofNullable(attempts.get(playerId));
  }

  public boolean open(final UUID playerId, final PuzzleAttempt attempt) {
    if (playerId == null || attempt == null || attempts.containsKey(playerId)) {
      return false;
    }
    attempts.put(playerId, attempt);
    return true;
  }

  public void replace(final UUID playerId, final PuzzleAttempt attempt) {
    if (playerId != null && attempt != null && attempts.containsKey(playerId)) {
      attempts.put(playerId, attempt);
    }
  }

  public void close(final UUID playerId) {
    if (playerId != null) {
      attempts.remove(playerId);
    }
  }

  public boolean isPickingAt(final UUID playerId, final BlockPos anchor) {
    return of(playerId).filter(attempt -> attempt.anchor().equals(anchor)).isPresent();
  }

  public Set<UUID> pickers() {
    return Set.copyOf(attempts.keySet());
  }

  public void clear() {
    attempts.clear();
  }
}
