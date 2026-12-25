package com.grahambartley.heistcraft.hearing;

import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class RainCover {

  private static final double HEARD_IN_RAIN = 0.75;

  private RainCover() {}

  public static void register() {
    GunEvents.STATS.register(RainCover::over);
  }

  public static double heardAt(final World world, final BlockPos madeAt, final double range) {
    return covers(world, madeAt) ? range * HEARD_IN_RAIN : range;
  }

  static GunStats over(final LivingEntity holder, final ItemStack gun, final GunStats stats) {
    return stats.with(
        GunStat.HEARD_AT,
        heardAt(
            holder.getWorld(),
            BlockPos.ofFloored(holder.getEyePos()),
            stats.get(GunStat.HEARD_AT)));
  }

  private static boolean covers(final World world, final BlockPos madeAt) {
    return world.isRaining()
        && world.isSkyVisible(madeAt)
        && world.getBiome(madeAt).value().getPrecipitation(madeAt) == Biome.Precipitation.RAIN;
  }
}
