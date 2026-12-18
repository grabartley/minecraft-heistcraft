package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.vault.site.VaultRoom;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class RoomSight {

  public static final double CASING_REACH = 12.0;
  public static final double FACING_COSINE = Math.cos(Math.toRadians(45.0));

  private static final int FOCUS_SEARCH = 4;
  private static final Map<FocusKey, BlockPos> FOCI = new HashMap<>();

  private RoomSight() {}

  public static void forget() {
    FOCI.clear();
  }

  public static boolean sees(
      final ServerWorld world,
      final PlayerEntity player,
      final long site,
      final int index,
      final VaultRoom room) {
    if (!world.isChunkLoaded(room.box().getCenter())) {
      return false;
    }
    final BlockPos focus =
        FOCI.computeIfAbsent(new FocusKey(site, index), key -> focusOf(world, room.box()));
    final Vec3d eye = player.getEyePos();
    final Vec3d target = focus.toCenterPos();
    if (eye.squaredDistanceTo(target) > CASING_REACH * CASING_REACH
        || !faces(player.getRotationVec(1.0f), target.subtract(eye))) {
      return false;
    }
    final BlockHitResult hit =
        world.raycast(
            new RaycastContext(
                eye,
                target,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player));
    return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(focus);
  }

  static boolean faces(final Vec3d look, final Vec3d toTarget) {
    final double length = toTarget.length();
    return length < 1.0 || look.dotProduct(toTarget) / length >= FACING_COSINE;
  }

  static BlockPos focusOf(final ServerWorld world, final BlockBox box) {
    final BlockPos centre = box.getCenter();
    for (final BlockPos cell :
        BlockPos.iterateOutwards(centre, FOCUS_SEARCH, FOCUS_SEARCH, FOCUS_SEARCH)) {
      if (box.contains(cell)
          && world.isChunkLoaded(cell)
          && world.getBlockState(cell).getCollisionShape(world, cell).isEmpty()) {
        return cell.toImmutable();
      }
    }
    return centre;
  }

  private record FocusKey(long site, int index) {}
}
