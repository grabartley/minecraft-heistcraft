package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.client.render.SlidingPanelOffsets;
import com.grahambartley.moredoors.client.render.VaultLeafSwing;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockFace;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockLeaf;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockPlacement;
import com.grahambartley.moredoors.lock.LockSwing;
import com.grahambartley.moredoors.lock.LockableDoors;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class DoorLockRenderer {

  public static final double VISIBLE_RANGE = 32.0;
  public static final float SCALE = 0.22f;

  private static final Map<LockMetal, ItemStack> DRAWN = new EnumMap<>(LockMetal.class);

  private DoorLockRenderer() {}

  public static void register() {
    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> {
          final ClientWorld world = context.world();
          if (world != null
              && context.matrixStack() != null
              && context.consumers() != null
              && MoreDoorsClient.serverConfig().get().locks().locksEnabled()) {
            renderAll(
                world,
                context.matrixStack(),
                context.consumers(),
                context.camera().getPos(),
                world.getTime() + context.tickCounter().getTickDelta(false));
          }
        });
  }

  private static void renderAll(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick) {
    for (final Map.Entry<BlockPos, DoorLock> entry :
        MoreDoorsClient.doorLocks().drawable().entrySet()) {
      if (isInRange(entry.getKey(), camera)) {
        renderOne(world, matrices, consumers, camera, tick, entry.getKey(), entry.getValue());
      }
    }
  }

  private static boolean isInRange(final BlockPos pos, final Vec3d camera) {
    return pos.getSquaredDistance(camera) <= VISIBLE_RANGE * VISIBLE_RANGE;
  }

  private static ItemStack drawnFor(final LockMetal metal) {
    return DRAWN.computeIfAbsent(metal, absent -> new ItemStack(LockItems.lock(absent)));
  }

  private static void renderOne(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick,
      final BlockPos pos,
      final DoorLock lock) {
    final BlockState state = world.getBlockState(pos);
    if (!LockableDoors.isLockable(state)) {
      return;
    }
    for (final LockFace face : LockFace.values()) {
      renderFace(world, matrices, consumers, camera, tick, pos, lock, state, face);
    }
  }

  private static void renderFace(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick,
      final BlockPos pos,
      final DoorLock lock,
      final BlockState state,
      final LockFace face) {
    final Direction facing = state.get(DoorBlock.FACING);
    final Optional<VaultLeafSwing> vault = VaultLeafSwing.firstLeafAt(world, pos);
    final boolean slides = state.getBlock() instanceof SlidingDoorBlock;
    final boolean swings = state.get(DoorBlock.OPEN) && !slides && vault.isEmpty();
    final int leafWidth =
        vault.map(VaultLeafSwing::width).orElseGet(() -> LockLeaf.widthAt(world, pos));
    final Vec3d offset =
        LockPlacement.offsetFor(state.with(DoorBlock.OPEN, false), leafWidth, face);
    final double progress = VaultLeafSwing.progressAt(world, pos, tick);
    final Vec3d swung =
        swings
            ? LockSwing.swing(offset, facing, state.get(DoorBlock.HINGE))
            : vault
                .map(leaf -> leaf.swing(offset, progress))
                .orElseGet(() -> offset.add(SlidingPanelOffsets.at(world, pos, tick)));
    matrices.push();
    matrices.translate(
        pos.getX() + swung.getX() - camera.getX(),
        pos.getY() + swung.getY() - camera.getY(),
        pos.getZ() + swung.getZ() - camera.getZ());
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(
            -facing.asRotation()
                + face.turnDegrees()
                + LockSwing.turnDegrees(swings, facing, state.get(DoorBlock.HINGE))
                + vault.map(leaf -> leaf.degreesAt(progress)).orElse(0.0f)));
    matrices.scale(SCALE, SCALE, SCALE);
    MinecraftClient.getInstance()
        .getItemRenderer()
        .renderItem(
            drawnFor(lock.metal()),
            ModelTransformationMode.NONE,
            WorldRenderer.getLightmapCoordinates(world, pos.offset(face.litFrom(facing))),
            OverlayTexture.DEFAULT_UV,
            matrices,
            consumers,
            world,
            0);
    matrices.pop();
  }
}
