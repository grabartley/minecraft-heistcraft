package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.animation.MotionClip;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

class SidedMotionTest {

  private static final MotionClip QUARTER_TURN =
      new MotionClip(
          0.1f,
          List.of(
              new MotionClip.Key(0.0f, Vec3d.ZERO, false),
              new MotionClip.Key(0.1f, new Vec3d(0.0, 0.0, 45.0), false)));
  private static final double CLOSE = 1.0e-6;

  @Test
  void opensTowardTheSideItWasPushed() {
    final SidedMotion back = SidedMotion.SHUT.toward(true, false, 0L, QUARTER_TURN);

    assertFalse(back.forward());
    assertEquals(-45.0, back.signedAmountAt(QUARTER_TURN, 100.0), CLOSE);
  }

  @Test
  void closesOnTheSideItOpened() {
    final SidedMotion closing =
        SidedMotion.SHUT
            .toward(true, false, 0L, QUARTER_TURN)
            .toward(false, true, 10L, QUARTER_TURN);

    assertFalse(closing.forward());
    assertEquals(0.0, closing.signedAmountAt(QUARTER_TURN, 100.0), CLOSE);
  }

  @Test
  void isHalfWayHalfWayThroughALinearClip() {
    final SidedMotion forward = SidedMotion.SHUT.toward(true, true, 0L, QUARTER_TURN);

    assertTrue(forward.forward());
    assertEquals(22.5, forward.signedAmountAt(QUARTER_TURN, 1.0), CLOSE);
  }

  @Test
  void survivesASaveAndLoad() {
    final SidedMotion swung = SidedMotion.SHUT.toward(true, false, 7L, QUARTER_TURN);
    final NbtCompound nbt = new NbtCompound();

    swung.writeTo(nbt, "flap");

    assertEquals(swung, SidedMotion.readFrom(nbt, "flap"));
    assertEquals(SidedMotion.SHUT, SidedMotion.readFrom(new NbtCompound(), "flap"));
  }
}
