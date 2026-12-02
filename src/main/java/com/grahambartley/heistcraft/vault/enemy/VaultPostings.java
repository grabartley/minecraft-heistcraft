package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.site.VaultPosting;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class VaultPostings {

  private static final int TICKS_PER_SECOND = 20;
  private static AttachmentType<VaultPosting> posting;

  private VaultPostings() {}

  public static void register() {
    posting =
        AttachmentRegistry.createPersistent(
            Identifier.of(HeistCraft.MOD_ID, "vault_posting"), VaultPosting.CODEC);
  }

  public static void post(final MobEntity mob, final VaultPosting stamp) {
    mob.setAttached(posting, stamp);
  }

  public static VaultPosting of(final MobEntity mob) {
    return mob.getAttached(posting);
  }

  public static void standDownIfStale(final MobEntity mob) {
    if (mob.age % TICKS_PER_SECOND == 0
        && mob.hasAttached(posting)
        && mob.getWorld() instanceof ServerWorld world) {
      final VaultPosting stamp = mob.getAttached(posting);
      if (stamp.standsDown(VaultSites.of(world).byKey(stamp.site()))) {
        mob.discard();
      }
    }
  }
}
