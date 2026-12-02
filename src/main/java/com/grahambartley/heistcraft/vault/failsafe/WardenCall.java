package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.enemy.VaultPostings;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultPosting;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class WardenCall {

  public static final String TAG = "heistcraft.vault_warden";
  private static final int SHRIEK_REACH = 48;

  private WardenCall() {}

  public static void call(final ServerWorld world, final VaultSite site) {
    if (!called(world, site).isEmpty()) {
      return;
    }
    for (final BlockPos post : site.fixtures(VaultFixture.WARDEN_POST)) {
      final WardenEntity warden = EntityType.WARDEN.spawn(world, post, SpawnReason.TRIGGERED);
      if (warden != null) {
        warden.addCommandTag(TAG);
        VaultPostings.post(warden, VaultPosting.calledOutAt(site));
        SoundPlayer.shared()
            .atBlock(
                world,
                post,
                SoundCue.block(SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.0f, 1.0f)
                    .reaching(SHRIEK_REACH));
        VaultAudience.of(world, site).stream()
            .filter(player -> !VaultWards.isExempt(player))
            .forEach(warden::increaseAngerAt);
      }
    }
  }

  public static void dismiss(final ServerWorld world, final VaultSite site) {
    called(world, site).forEach(WardenEntity::discard);
  }

  private static List<WardenEntity> called(final ServerWorld world, final VaultSite site) {
    return world.getEntitiesByClass(
        WardenEntity.class,
        Box.from(site.bounds()),
        warden -> warden.getCommandTags().contains(TAG));
  }
}
