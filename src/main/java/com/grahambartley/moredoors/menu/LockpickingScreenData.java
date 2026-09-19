package com.grahambartley.moredoors.menu;

import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record LockpickingScreenData(LockMetal metal, int pins, int tolerance) {

  public static final PacketCodec<RegistryByteBuf, LockpickingScreenData> CODEC =
      PacketCodec.tuple(
          LockMetal.PACKET_CODEC,
          LockpickingScreenData::metal,
          PacketCodecs.VAR_INT,
          LockpickingScreenData::pins,
          PacketCodecs.VAR_INT,
          LockpickingScreenData::tolerance,
          LockpickingScreenData::new);

  public LockpickingScreenData {
    if (metal == null) {
      throw new IllegalArgumentException("A lockpicking screen belongs to a metal");
    }
    pins = Math.clamp((long) pins, PuzzleDifficulty.FEWEST_PINS, PuzzleDifficulty.MOST_PINS);
    tolerance =
        Math.clamp(
            (long) tolerance, PuzzleDifficulty.TIGHTEST_TOLERANCE, PuzzleDifficulty.TRACK_LENGTH);
  }

  public static LockpickingScreenData of(final LockMetal metal, final PuzzleDifficulty difficulty) {
    return new LockpickingScreenData(metal, difficulty.pins(), difficulty.tolerance());
  }
}
