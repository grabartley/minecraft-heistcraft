package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultPosting;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultDrowned {

  public static final String TAG = "heistcraft.vault_drowned";
  private static final int SEARCH_DOWN = 16;

  private VaultDrowned() {}

  public static void register() {
    VaultEvents.FIXTURE_FOUND.register(VaultDrowned::onFixtureFound);
    VaultEvents.ARMED.register(VaultDrowned::dismiss);
    VaultEvents.RETIRED.register(VaultDrowned::dismiss);
  }

  public static void riseWithTheTide(final ServerWorld world, final VaultSite site) {
    site.fixtures(VaultFixture.FLUID_SOURCE)
        .forEach(source -> spawn(world, source, VaultPosting.calledOutAt(site)));
  }

  static void patrol(final ServerWorld world, final VaultSite site) {
    if (site.type() == VaultType.CUSTOMS_HOUSE) {
      site.fixtures(VaultFixture.DROWNED_POST).forEach(post -> stand(world, site, post));
    }
  }

  private static void onFixtureFound(
      final ServerWorld world,
      final VaultSite site,
      final VaultFixture fixture,
      final BlockPos pos) {
    if (fixture == VaultFixture.DROWNED_POST && site.run().garrisoned() && !site.run().retired()) {
      stand(world, site, pos);
    }
  }

  private static void stand(final ServerWorld world, final VaultSite site, final BlockPos post) {
    waterBelow(world, post).ifPresent(pos -> spawn(world, pos, VaultPosting.at(site)));
  }

  private static Optional<BlockPos> waterBelow(final ServerWorld world, final BlockPos post) {
    for (int down = 0; down < SEARCH_DOWN; down++) {
      final BlockPos pos = post.down(down);
      if (world.getFluidState(pos).isIn(FluidTags.WATER)) {
        return Optional.of(pos);
      }
    }
    return Optional.empty();
  }

  private static void spawn(
      final ServerWorld world, final BlockPos pos, final VaultPosting posting) {
    final DrownedEntity drowned = EntityType.DROWNED.spawn(world, pos, SpawnReason.STRUCTURE);
    if (drowned != null) {
      drowned.addCommandTag(TAG);
      drowned.setPersistent();
      VaultPostings.post(drowned, posting);
    }
  }

  private static void dismiss(final ServerWorld world, final VaultSite site) {
    presentAt(world, site).forEach(DrownedEntity::discard);
  }

  public static void dismissCalledOut(final ServerWorld world, final VaultSite site) {
    presentAt(world, site).stream()
        .filter(VaultDrowned::isCalledOut)
        .forEach(DrownedEntity::discard);
  }

  private static boolean isCalledOut(final DrownedEntity drowned) {
    final VaultPosting posting = VaultPostings.of(drowned);
    return posting != null && posting.calledOut();
  }

  public static List<DrownedEntity> presentAt(final ServerWorld world, final VaultSite site) {
    return world.getEntitiesByClass(
        DrownedEntity.class,
        Box.from(site.bounds()),
        drowned -> drowned.getCommandTags().contains(TAG));
  }
}
