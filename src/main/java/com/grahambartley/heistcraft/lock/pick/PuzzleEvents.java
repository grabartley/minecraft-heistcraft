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

  private PuzzleEvents() {}

  @FunctionalInterface
  public interface PickMoved {

    void onPickMoved(ServerPlayerEntity picker, PickPuzzle puzzle, int angle);
  }
}
