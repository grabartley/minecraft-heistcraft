package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.KnownFaces;
import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;

public final class VaultGarrison {

  public static final String CALLED_OUT = "heistcraft.vault_called_out";
  private static final Map<VaultFixture, EntityType<? extends CountingOrderEntity>> POSTS =
      Map.of(
          VaultFixture.TURNKEY_POST, VaultEnemies.TURNKEY,
          VaultFixture.BELLRINGER_POST, VaultEnemies.BELLRINGER,
          VaultFixture.CLERK_POST, VaultEnemies.CLERK,
          VaultFixture.BAILIFF_POST, VaultEnemies.BAILIFF,
          VaultFixture.BOSS_POST, VaultEnemies.AUDITOR);

  private VaultGarrison() {}

  public static void register() {
    VaultEvents.ENTERED.register(VaultGarrison::onEntered);
    VaultEvents.FIXTURE_FOUND.register(VaultGarrison::onFixtureFound);
    VaultEvents.BAND_CHANGED.register(VaultGarrison::onBandChanged);
    VaultEvents.ARMED.register((world, site) -> dismiss(world, site, guard -> true));
    VaultEvents.RETIRED.register((world, site) -> dismiss(world, site, guard -> true));
    VaultNoise.register();
    ShiftChanges.register();
  }

  public static boolean bellringerRunning(final ServerWorld world, final VaultSite site) {
    return !world
        .getEntitiesByClass(
            BellringerEntity.class,
            Box.from(site.bounds()),
            bellringer -> bellringer.isAlive() && bellringer.isRunning())
        .isEmpty();
  }

  public static List<CountingOrderEntity> enemies(final ServerWorld world, final VaultSite site) {
    return world.getEntitiesByClass(
        CountingOrderEntity.class,
        Box.from(site.bounds()),
        guard -> guard.site().filter(home -> home.key() == site.key()).isPresent());
  }

  static List<BlockPos> guardPosts(final VaultSite site) {
    return POSTS.keySet().stream()
        .filter(fixture -> fixture != VaultFixture.BOSS_POST)
        .flatMap(fixture -> site.fixtures(fixture).stream())
        .toList();
  }

  private static void onEntered(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    garrison(world, site.key());
  }

  private static void onFixtureFound(
      final ServerWorld world,
      final VaultSite site,
      final VaultFixture fixture,
      final BlockPos pos) {
    if (POSTS.containsKey(fixture) && site.run().garrisoned() && site.active()) {
      station(world, site, POSTS.get(fixture), pos);
    }
  }

  private static void garrison(final ServerWorld world, final long key) {
    final VaultSites sites = VaultSites.of(world);
    final VaultSite site = sites.activeByKey(key).orElse(null);
    if (site == null || site.run().garrisoned()) {
      return;
    }
    POSTS.forEach(
        (fixture, type) -> {
          for (final BlockPos post : site.fixtures(fixture)) {
            station(world, site, type, post);
          }
        });
    VaultDrowned.patrol(world, site);
    sites.updateRun(key, run -> run.withGarrisoned(true));
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    if (to == HeatBand.QUIET) {
      dismiss(
          world, site, guard -> !guard.isLying() && guard.getCommandTags().contains(CALLED_OUT));
    }
    if (!to.atLeast(HeatBand.ALARM) || from.atLeast(HeatBand.ALARM)) {
      return;
    }
    garrison(world, site.key());
    final int size =
        SquadSize.of(playersNearby(world, site), scale(), raisedByNotorious(world, site));
    for (final BlockPos barracks : site.fixtures(VaultFixture.BARRACKS)) {
      for (int member = 0; member < size; member++) {
        calledOut(station(world, site, VaultEnemies.TURNKEY, barracks));
      }
    }
  }

  private static boolean raisedByNotorious(final ServerWorld world, final VaultSite site) {
    return site.run()
        .heatRaisedBy()
        .filter(player -> KnownFaces.isNotorious(world.getServer(), player))
        .isPresent();
  }

  private static int scale() {
    return WorldConfig.current().vaults().enemyScale();
  }

  private static int playersNearby(final ServerWorld world, final VaultSite site) {
    return (int)
        VaultAudience.of(world, site).stream().filter(p -> !VaultWards.isExempt(p)).count();
  }

  private static void calledOut(final CountingOrderEntity guard) {
    if (guard != null) {
      guard.callOut();
    }
  }

  private static <T extends CountingOrderEntity> T station(
      final ServerWorld world,
      final VaultSite site,
      final EntityType<T> type,
      final BlockPos post) {
    world.getChunk(
        ChunkSectionPos.getSectionCoord(post.getX()), ChunkSectionPos.getSectionCoord(post.getZ()));
    final T guard = type.create(world);
    if (guard == null) {
      return null;
    }
    guard.refreshPositionAndAngles(post, world.random.nextFloat() * 360.0f, 0.0f);
    guard.initialize(world, world.getLocalDifficulty(post), SpawnReason.STRUCTURE, null);
    guard.stationAt(site, post);
    world.spawnEntity(guard);
    return guard;
  }

  private static void dismiss(
      final ServerWorld world, final VaultSite site, final Predicate<CountingOrderEntity> who) {
    enemies(world, site).stream().filter(who).forEach(CountingOrderEntity::discard);
  }
}
