package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.pick.PickCondition;
import com.grahambartley.heistcraft.lock.pick.PickControl;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import com.grahambartley.heistcraft.lock.pick.PickPuzzles;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempt;
import com.grahambartley.heistcraft.lock.pick.PuzzleDifficulty;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

final class SimulatedPicker {

  private static final int FASTEST_RELEASE_TICKS = 4;
  private static final int SLOWEST_RELEASE_TICKS = 8;
  private static final double READING_ERROR = 0.3;
  private static final double STRIDE_OF_HINT_WINDOW = 1.5;
  private static final int MOST_PRESSES = 500;

  private final PuzzleDifficulty difficulty;
  private final int durability;
  private final Random random;

  private PuzzleAttempt attempt;
  private int wear;

  SimulatedPicker(
      final PickTier lock, final PickTier rating, final int durability, final Random random) {
    this(PuzzleDifficulty.of(lock, rating), rating, durability, random);
  }

  SimulatedPicker(
      final PuzzleDifficulty difficulty,
      final PickTier rating,
      final int durability,
      final Random random) {
    this.difficulty = difficulty;
    this.durability = durability;
    this.random = random;
    this.attempt =
        PuzzleAttempt.starting(
            UUID.randomUUID(),
            World.OVERWORLD,
            BlockPos.ORIGIN,
            Vec3d.ZERO,
            PickPuzzles.generate(difficulty, random),
            rating,
            new PickCondition(durability, durability),
            1);
  }

  record Result(boolean opened, int wear) {}

  Result play() {
    int angle = random.nextBoolean() ? 0 : PickControl.ANGLE_TOP;
    final int heading = angle == 0 ? 1 : -1;
    final int stride = stride();
    int presses = 0;
    while (presses++ < MOST_PRESSES) {
      final int felt = press(angle);
      if (finished()) {
        return result();
      }
      if (felt > PickPuzzle.STUCK_TURN) {
        return home(angle, felt, presses);
      }
      angle = PickControl.clampAngle(angle + heading * stride);
      if (angle == 0 || angle == PickControl.ANGLE_TOP) {
        angle = PickControl.clampAngle(random.nextInt(stride) + PickPuzzles.EDGE_MARGIN);
      }
    }
    return result();
  }

  private Result home(final int foundAt, final int firstFeel, final int pressesSoFar) {
    int best = foundAt;
    int bestFeel = firstFeel;
    int heading = random.nextBoolean() ? 1 : -1;
    int presses = pressesSoFar;
    while (presses++ < MOST_PRESSES) {
      final int candidate = PickControl.clampAngle(best + heading * guessedDistance(bestFeel));
      final int felt = press(aimed(candidate));
      if (finished()) {
        return result();
      }
      if (felt > bestFeel) {
        best = candidate;
        bestFeel = felt;
      } else {
        heading = -heading;
      }
    }
    return result();
  }

  private int stride() {
    final int window = difficulty.reach() + difficulty.sweetSpread();
    return Math.max((int) Math.round(window * STRIDE_OF_HINT_WINDOW), 1);
  }

  private int guessedDistance(final int felt) {
    final float nearness =
        (float) (felt - PickPuzzle.STUCK_TURN)
            / (PickPuzzle.NEAREST_MISS_TURN - PickPuzzle.STUCK_TURN);
    final double reading = 1.0 + READING_ERROR * (random.nextDouble() * 2.0 - 1.0);
    final double distance = (1.0f - nearness) * difficulty.reach() * reading;
    return Math.max((int) Math.round(distance + difficulty.sweetSpread()), 1);
  }

  private int aimed(final int angle) {
    final int error = random.nextInt(4);
    return switch (error) {
      case 0 -> PickControl.clampAngle(angle - 1);
      case 1 -> PickControl.clampAngle(angle + 1);
      default -> angle;
    };
  }

  private int press(final int angle) {
    settle(angle);
    int reactionLeft =
        FASTEST_RELEASE_TICKS + random.nextInt(SLOWEST_RELEASE_TICKS - FASTEST_RELEASE_TICKS + 1);
    attempt = attempt.steer(new PickControl(angle, true));
    int felt = 0;
    while (reactionLeft > 0 && !finished()) {
      final int before = attempt.turn();
      attempt = attempt.worked();
      if (attempt.hasSnapped()) {
        wear = durability;
        return felt;
      }
      felt = Math.max(felt, attempt.turn());
      if (attempt.turn() == before) {
        reactionLeft--;
      }
    }
    return felt;
  }

  private void settle(final int angle) {
    attempt = attempt.steer(new PickControl(angle, false));
    while (attempt.turn() > 0) {
      attempt = attempt.worked();
    }
    attempt = attempt.worked();
  }

  private boolean finished() {
    return attempt.isSolved() || wear >= durability;
  }

  private Result result() {
    if (attempt.isSolved() && wear < durability) {
      return new Result(true, wear + attempt.leftoverWear());
    }
    return new Result(false, wear);
  }
}
