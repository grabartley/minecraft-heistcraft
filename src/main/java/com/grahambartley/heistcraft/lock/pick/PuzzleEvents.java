package com.grahambartley.heistcraft.lock.pick;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PuzzleEvents {

  public static final Event<PickMoved> PICK_MOVED =
      EventFactory.createArrayBacked(
          PickMoved.class,
          listeners ->
              (picker, puzzle, angle) -> {
                for (final PickMoved listener : listeners) {
                  listener.onPickMoved(picker, puzzle, angle);
                }
              });

  public static final Event<Eased> DIFFICULTY =
      EventFactory.createArrayBacked(
          Eased.class,
          listeners ->
              (player, difficulty) -> {
                PuzzleDifficulty eased = difficulty;
                for (final Eased listener : listeners) {
                  eased = listener.ease(player, eased);
                }
                return eased;
              });

  public static final Event<Strained> STRAINED =
      EventFactory.createArrayBacked(
          Strained.class,
          listeners ->
              (player, attempt) -> {
                for (final Strained listener : listeners) {
                  final int easing = listener.easing(player, attempt);
                  if (easing > 0) {
                    return easing;
                  }
                }
                return 0;
              });

  private PuzzleEvents() {}

  @FunctionalInterface
  public interface PickMoved {

    void onPickMoved(ServerPlayerEntity picker, PickPuzzle puzzle, int angle);
  }

  @FunctionalInterface
  public interface Eased {
    PuzzleDifficulty ease(ServerPlayerEntity player, PuzzleDifficulty difficulty);
  }

  @FunctionalInterface
  public interface Strained {
    int easing(ServerPlayerEntity player, PuzzleAttempt attempt);
  }
}
