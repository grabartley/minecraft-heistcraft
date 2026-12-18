package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class SightLine {

  public static final TagKey<Block> SEE_THROUGH =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "see_through"));

  private SightLine() {}

  public static boolean clear(final World world, final Vec3d from, final Vec3d to) {
    return cast(world, from, to).getType() == HitResult.Type.MISS
        && !ExplosiveClouds.hides(world, from, to);
  }

  public static BlockHitResult cast(final BlockView world, final Vec3d from, final Vec3d to) {
    return BlockView.raycast(
        from,
        to,
        world,
        (view, pos) -> {
          final BlockState state = view.getBlockState(pos);
          if (state.isIn(SEE_THROUGH)) {
            return null;
          }
          return view.raycastBlock(
              from,
              to,
              pos,
              state.getCameraCollisionShape(view, pos, ShapeContext.absent()),
              state);
        },
        view -> {
          final Vec3d back = from.subtract(to);
          return BlockHitResult.createMissed(
              to, Direction.getFacing(back.x, back.y, back.z), BlockPos.ofFloored(to));
        });
  }
}
