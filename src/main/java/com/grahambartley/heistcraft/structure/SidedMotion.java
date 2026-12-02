package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.animation.DoorTravelTime;
import com.grahambartley.heistcraft.animation.MotionClip;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;

public record SidedMotion(SlideMotion motion, boolean forward) {

  public static final Codec<SidedMotion> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      SlideMotion.CODEC.fieldOf("motion").forGetter(SidedMotion::motion),
                      Codec.BOOL.fieldOf("forward").forGetter(SidedMotion::forward))
                  .apply(instance, SidedMotion::new));

  public static final SidedMotion SHUT = new SidedMotion(SlideMotion.CLOSED, true);

  public static SidedMotion readFrom(final NbtCompound nbt, final String key) {
    return CODEC.parse(NbtOps.INSTANCE, nbt.get(key)).result().orElse(SHUT);
  }

  public void writeTo(final NbtCompound nbt, final String key) {
    CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(encoded -> nbt.put(key, encoded));
  }

  public SidedMotion toward(
      final boolean open, final boolean towardForward, final long tick, final MotionClip clip) {
    return new SidedMotion(
        motion.toward(open, tick, DoorTravelTime.ticks(clip)), open ? towardForward : forward);
  }

  public double signedAmountAt(final MotionClip clip, final double tick) {
    final double shown = clip.amountAt(motion.progressAt(tick));
    return forward ? shown : -shown;
  }
}
