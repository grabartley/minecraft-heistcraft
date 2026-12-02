package com.grahambartley.heistcraft.client.camouflage;

import com.grahambartley.heistcraft.camouflage.LeafSide;
import com.grahambartley.heistcraft.client.render.QuadClip;
import java.util.Optional;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;

public final class LeafShaper {

  private static final float CENTRE = 0.5f;
  private static final float FLAT = 1.0e-4f;

  private final DoorHinge hinge;
  private final Direction hingeSide;
  private final Direction.Axis across;
  private final float thickness;
  private final float low;
  private final float high;

  public LeafShaper(final Direction facing, final DoorHinge hinge, final float thickness) {
    this.hinge = hinge;
    this.hingeSide = LeafSide.ofHinge(facing, hinge);
    this.across = hingeSide.getAxis();
    this.thickness = thickness;
    final boolean atFarEnd = hingeSide.getDirection() == Direction.AxisDirection.POSITIVE;
    this.low = atFarEnd ? 1.0f - thickness : 0.0f;
    this.high = atFarEnd ? 1.0f : thickness;
  }

  public record Shaped(int[] vertexData, Direction cullFace) {}

  public Direction turned(final Direction side) {
    if (side.getAxis() == Direction.Axis.Y) {
      return side;
    }
    return hinge == DoorHinge.RIGHT ? side.rotateYClockwise() : side.rotateYCounterclockwise();
  }

  public Optional<Shaped> shape(final int[] vertexData, final Direction cullFace) {
    final int[] swung = turnedAboutCentre(vertexData);
    final Direction swungCull = cullFace == null ? null : turned(cullFace);
    final int stride = swung.length / QuadClip.VERTICES;
    final int element = elementAcross();
    float least = Float.POSITIVE_INFINITY;
    float most = Float.NEGATIVE_INFINITY;
    for (int vertex = 0; vertex < QuadClip.VERTICES; vertex++) {
      final float at = Float.intBitsToFloat(swung[vertex * stride + element]);
      least = Math.min(least, at);
      most = Math.max(most, at);
    }
    if (most - least < FLAT) {
      return Optional.of(
          new Shaped(
              QuadClip.movedTo(swung, across, squeezed(least)), culledOnlyAtHinge(swungCull)));
    }
    return QuadClip.clip(swung, across, low, high).map(data -> new Shaped(data, swungCull));
  }

  private Direction culledOnlyAtHinge(final Direction cullFace) {
    return cullFace == hingeSide.getOpposite() ? null : cullFace;
  }

  private float squeezed(final float at) {
    final float fromHinge =
        hingeSide.getDirection() == Direction.AxisDirection.POSITIVE ? 1.0f - at : at;
    final float kept = fromHinge * thickness;
    return hingeSide.getDirection() == Direction.AxisDirection.POSITIVE ? 1.0f - kept : kept;
  }

  private int elementAcross() {
    return across == Direction.Axis.X ? QuadClip.X : QuadClip.Z;
  }

  private int[] turnedAboutCentre(final int[] vertexData) {
    final int[] swung = vertexData.clone();
    final int stride = swung.length / QuadClip.VERTICES;
    for (int vertex = 0; vertex < QuadClip.VERTICES; vertex++) {
      final int at = vertex * stride;
      final float alongX = Float.intBitsToFloat(vertexData[at + QuadClip.X]) - CENTRE;
      final float alongZ = Float.intBitsToFloat(vertexData[at + QuadClip.Z]) - CENTRE;
      final boolean clockwise = hinge == DoorHinge.RIGHT;
      swung[at + QuadClip.X] = Float.floatToRawIntBits(CENTRE + (clockwise ? -alongZ : alongZ));
      swung[at + QuadClip.Z] = Float.floatToRawIntBits(CENTRE + (clockwise ? alongX : -alongX));
    }
    return swung;
  }
}
