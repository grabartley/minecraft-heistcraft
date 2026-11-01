package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.gametest.audit.AuditRule;
import com.grahambartley.moredoors.gametest.audit.AuditSite;
import com.grahambartley.moredoors.vault.enemy.CountingOrderEntity;
import com.grahambartley.moredoors.vault.enemy.VaultEnemies;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class VaultMobPaths {

  private static final double FOLLOW_RANGE = 128.0;
  private static final int NEAR_ENOUGH = 1;
  private static final int PULL_REACH = 2;

  private VaultMobPaths() {}

  static void check(final ServerWorld world, final VaultSite vault, final AuditSite site) {
    final List<BlockPos> routes = vault.fixtures(VaultFixture.ROUTE);
    for (final BlockPos post : vault.fixtures(VaultFixture.TURNKEY_POST)) {
      paths(world, site, VaultEnemies.TURNKEY, post, routes, NEAR_ENOUGH, "route");
      paths(
          world,
          site,
          VaultEnemies.TURNKEY,
          post,
          List.of(vault.entrance()),
          NEAR_ENOUGH,
          "entrance");
    }
    for (final BlockPos post : vault.fixtures(VaultFixture.BELLRINGER_POST)) {
      final List<BlockPos> pulls = vault.fixtures(VaultFixture.BELL_PULL);
      paths(world, site, VaultEnemies.BELLRINGER, post, pulls, PULL_REACH, "bell pull");
    }
    for (final BlockPos post : vault.fixtures(VaultFixture.BAILIFF_POST)) {
      paths(
          world,
          site,
          VaultEnemies.BAILIFF,
          post,
          List.of(vault.entrance()),
          NEAR_ENOUGH,
          "entrance");
    }
    for (final BlockPos post : vault.fixtures(VaultFixture.CLERK_POST)) {
      paths(
          world,
          site,
          VaultEnemies.CLERK,
          post,
          List.of(vault.entrance()),
          NEAR_ENOUGH,
          "entrance");
    }
  }

  private static void paths(
      final ServerWorld world,
      final AuditSite site,
      final EntityType<? extends CountingOrderEntity> type,
      final BlockPos post,
      final List<BlockPos> targets,
      final int reach,
      final String kind) {
    for (final BlockPos target : targets) {
      final CountingOrderEntity mob = type.create(world);
      mob.refreshPositionAndAngles(post, 0.0f, 0.0f);
      mob.setOnGround(true);
      mob.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(FOLLOW_RANGE);
      final Path path = mob.getNavigation().findPathTo(target, reach);
      if (path == null || !path.reachesTarget()) {
        site.report(
            AuditRule.SITE_MOB_PATH,
            post.getX(),
            post.getY(),
            post.getZ(),
            mob.getType().getUntranslatedName()
                + " finds no path to the "
                + kind
                + " at "
                + target.toShortString());
      }
    }
  }
}
