package com.grahambartley.heistcraft.lock;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockUseEvents {

  public static final Event<BeforeUse> BEFORE_USE =
      EventFactory.createArrayBacked(
          BeforeUse.class,
          listeners ->
              (world, anchor, state, player) -> {
                for (final BeforeUse listener : listeners) {
                  if (listener.handles(world, anchor, state, player)) {
                    return true;
                  }
                }
                return false;
              });

  public static final Event<Scraped> SCRAPED =
      EventFactory.createArrayBacked(
          Scraped.class,
          listeners ->
              (world, pos, picker) -> {
                for (final Scraped listener : listeners) {
                  listener.onScraped(world, pos, picker);
                }
              });

  public static final Event<Opened> OPENED =
      EventFactory.createArrayBacked(
          Opened.class,
          listeners ->
              (world, pos, opener) -> {
                for (final Opened listener : listeners) {
                  listener.onOpened(world, pos, opener);
                }
              });

  public static final Event<Opened> FORCED =
      EventFactory.createArrayBacked(
          Opened.class,
          listeners ->
              (world, pos, intruder) -> {
                for (final Opened listener : listeners) {
                  listener.onOpened(world, pos, intruder);
                }
              });

  private LockUseEvents() {}

  @FunctionalInterface
  public interface BeforeUse {
    boolean handles(ServerWorld world, BlockPos anchor, BlockState state, PlayerEntity player);
  }

  @FunctionalInterface
  public interface Opened {
    void onOpened(ServerWorld world, BlockPos pos, PlayerEntity opener);
  }

  @FunctionalInterface
  public interface Scraped {
    void onScraped(ServerWorld world, BlockPos pos, PlayerEntity picker);
  }
}
