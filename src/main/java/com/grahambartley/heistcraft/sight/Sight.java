package com.grahambartley.heistcraft.sight;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Sight {

  public static final TagKey<Block> SEE_THROUGH =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "see_through"));

  private Sight() {}

  public static boolean lost(final LivingEntity looker, final Vec3d target) {
    return Stuns.seesNothing(looker) || smoky(looker.getWorld(), looker.getEyePos(), target);
  }

  public static boolean clear(final World world, final Vec3d from, final Vec3d to) {
    return HeistWatchers.CHANNEL.clearLine(world, from, to);
  }

  public static BlockHitResult cast(final World world, final Vec3d from, final Vec3d to) {
    return HeistWatchers.CHANNEL.castLine(world, from, to);
  }

  public static boolean smoky(final World world, final Vec3d from, final Vec3d to) {
    return ExplosiveClouds.hides(world, from, to);
  }
}
