package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.explosive.GrenadeEntity;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

public final class GadgetLaunches {

  private GadgetLaunches() {}

  static void register() {
    GunEvents.LAUNCH.register(GadgetLaunches::launched);
  }

  private static Optional<ProjectileEntity> launched(final GunEvents.Launch launch) {
    return launch.shooter().getWorld() instanceof ServerWorld world
        ? Gunsmithing.firearmOf(launch.gun().getItem())
            .flatMap(
                gun -> projectile(gun, world, launch.shooter(), launch.round().copyWithCount(1)))
        : Optional.empty();
  }

  static Optional<ProjectileEntity> projectile(
      final Firearm gun, final ServerWorld world, final LivingEntity shooter, final ItemStack one) {
    return switch (gun) {
      case REDSTONE_JAMMER -> Optional.of(JammerDartEntity.fired(world, shooter, one));
      case NET_LAUNCHER -> Optional.of(NetEntity.fired(world, shooter, one));
      case HARPOON_GUN -> Optional.of(HarpoonEntity.fired(world, shooter, one));
      case FLARE_GUN -> Optional.of(FlareEntity.fired(world, shooter, one));
      case GAS_LAUNCHER ->
          Explosives.grenadeOf(one.getItem()).map(kind -> gas(world, shooter, one, kind));
      default -> Optional.empty();
    };
  }

  private static GrenadeEntity gas(
      final ServerWorld world,
      final LivingEntity shooter,
      final ItemStack one,
      final Grenade kind) {
    return GrenadeEntity.thrown(world, shooter, one, kind.fuseLeft(0));
  }
}
