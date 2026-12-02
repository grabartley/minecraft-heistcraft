package com.grahambartley.heistcraft.client.render.siren;

import com.grahambartley.heistcraft.vault.alarm.VaultLampBlock;
import com.grahambartley.heistcraft.vault.alarm.VaultLampBlockEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Matrix4f;

public final class VaultLampRenderer implements BlockEntityRenderer<VaultLampBlockEntity> {

  private static final double REACH = 14.0;
  private static final double LEAVES_THE_LAMP_AT = 0.9;
  private static final double TILT_DEGREES = 12.0;
  private static final float SPREAD = 0.24f;
  private static final float NECK = 0.08f;
  private static final float PATCH = 1.3f;
  private static final float PATCH_LIFT = 0.02f;
  private static final float REFLECTOR_REACH = 0.62f;
  private static final float REFLECTOR_WIDTH = 0.1f;
  private static final float REFLECTOR_HEIGHT = 0.53f;
  private static final int SIDES = 10;
  private static final float RED = 1.0f;
  private static final float GREEN = 0.09f;
  private static final float BLUE = 0.05f;
  private static final float BEAM_ALPHA = 0.5f;
  private static final float PATCH_ALPHA = 0.55f;

  public VaultLampRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final VaultLampBlockEntity lamp,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider vertices,
      final int light,
      final int overlay) {
    final World world = lamp.getWorld();
    if (world == null || !VaultLampBlock.sirens(lamp.getCachedState()) || !VaultSiren.lightsOn()) {
      return;
    }
    final double degrees = SirenTiming.beamDegrees(world.getTime() + (double) tickDelta);
    final Matrix4f matrix = matrices.peek().getPositionMatrix();
    final VertexConsumer buffer = vertices.getBuffer(RenderLayer.getLightning());
    final Vec3d centre = Vec3d.ofCenter(lamp.getPos());
    final Vec3d offset = centre.subtract(Vec3d.of(lamp.getPos()));
    for (final double turn : new double[] {degrees, degrees + 180.0}) {
      final Vec3d along = direction(turn);
      drawBeam(buffer, matrix, world, centre, offset, along);
      drawReflector(buffer, matrix, offset, along);
    }
  }

  @Override
  public boolean rendersOutsideBoundingBox(final VaultLampBlockEntity lamp) {
    return true;
  }

  private static Vec3d direction(final double degrees) {
    final double yaw = Math.toRadians(degrees);
    final double tilt = Math.toRadians(TILT_DEGREES);
    return new Vec3d(
        Math.cos(yaw) * Math.cos(tilt), -Math.sin(tilt), Math.sin(yaw) * Math.cos(tilt));
  }

  private static void drawBeam(
      final VertexConsumer buffer,
      final Matrix4f matrix,
      final World world,
      final Vec3d centre,
      final Vec3d offset,
      final Vec3d along) {
    final Vec3d from = centre.add(along.multiply(LEAVES_THE_LAMP_AT));
    final BlockHitResult hit =
        world.raycast(
            new RaycastContext(
                from,
                from.add(along.multiply(REACH)),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                ShapeContext.absent()));
    final double length = hit.getPos().distanceTo(from);
    if (length < 0.05) {
      return;
    }
    final Vec3d near = offset.add(along.multiply(LEAVES_THE_LAMP_AT));
    final Vec3d far = near.add(along.multiply(length));
    final Vec3d side = along.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
    final Vec3d up = side.crossProduct(along).normalize();
    final float wide = (float) (NECK + SPREAD * length);
    final float fade = (float) (BEAM_ALPHA * (1.0 - 0.7 * length / REACH));
    for (int part = 0; part < SIDES; part++) {
      final double a = 2.0 * Math.PI * part / SIDES;
      final double b = 2.0 * Math.PI * (part + 1) / SIDES;
      final Vec3d nearA = ring(near, side, up, a, NECK);
      final Vec3d nearB = ring(near, side, up, b, NECK);
      final Vec3d farA = ring(far, side, up, a, wide);
      final Vec3d farB = ring(far, side, up, b, wide);
      quad(buffer, matrix, nearA, nearB, BEAM_ALPHA, farB, farA, fade * 0.15f);
    }
    if (hit.getType() == HitResult.Type.BLOCK) {
      drawPatch(buffer, matrix, far, hit, wide);
    }
  }

  private static void drawPatch(
      final VertexConsumer buffer,
      final Matrix4f matrix,
      final Vec3d at,
      final BlockHitResult hit,
      final float wide) {
    final Vec3d normal = Vec3d.of(hit.getSide().getVector());
    final Vec3d middle = at.add(normal.multiply(PATCH_LIFT));
    final Vec3d helper = Math.abs(normal.y) > 0.5 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
    final Vec3d side = normal.crossProduct(helper).normalize();
    final Vec3d up = side.crossProduct(normal).normalize();
    final float radius = wide * PATCH;
    for (int part = 0; part < SIDES; part++) {
      final double a = 2.0 * Math.PI * part / SIDES;
      final double b = 2.0 * Math.PI * (part + 1) / SIDES;
      quad(
          buffer,
          matrix,
          middle,
          middle,
          PATCH_ALPHA,
          ring(middle, side, up, b, radius),
          ring(middle, side, up, a, radius),
          0.0f);
    }
  }

  private static void drawReflector(
      final VertexConsumer buffer, final Matrix4f matrix, final Vec3d offset, final Vec3d along) {
    final Vec3d flat = new Vec3d(along.x, 0.0, along.z).normalize();
    final Vec3d side = new Vec3d(-flat.z, 0.0, flat.x).multiply(REFLECTOR_WIDTH);
    for (final float height : new float[] {REFLECTOR_HEIGHT, -REFLECTOR_HEIGHT}) {
      final Vec3d base = offset.add(0.0, height, 0.0);
      final Vec3d tip = base.add(flat.multiply(REFLECTOR_REACH));
      quad(buffer, matrix, base.add(side), base.subtract(side), 0.9f, tip, tip, 0.2f);
    }
  }

  private static Vec3d ring(
      final Vec3d middle,
      final Vec3d side,
      final Vec3d up,
      final double angle,
      final double radius) {
    return middle
        .add(side.multiply(Math.cos(angle) * radius))
        .add(up.multiply(Math.sin(angle) * radius));
  }

  private static void quad(
      final VertexConsumer buffer,
      final Matrix4f matrix,
      final Vec3d a,
      final Vec3d b,
      final float nearAlpha,
      final Vec3d c,
      final Vec3d d,
      final float farAlpha) {
    vertex(buffer, matrix, a, nearAlpha);
    vertex(buffer, matrix, b, nearAlpha);
    vertex(buffer, matrix, c, farAlpha);
    vertex(buffer, matrix, d, farAlpha);
    vertex(buffer, matrix, d, farAlpha);
    vertex(buffer, matrix, c, farAlpha);
    vertex(buffer, matrix, b, nearAlpha);
    vertex(buffer, matrix, a, nearAlpha);
  }

  private static void vertex(
      final VertexConsumer buffer, final Matrix4f matrix, final Vec3d at, final float alpha) {
    buffer.vertex(matrix, (float) at.x, (float) at.y, (float) at.z).color(RED, GREEN, BLUE, alpha);
  }
}
