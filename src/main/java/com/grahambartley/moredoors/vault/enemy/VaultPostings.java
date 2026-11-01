package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.vault.site.VaultPosting;
import com.grahambartley.moredoors.vault.site.VaultSites;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class VaultPostings {

  private static final int TICKS_PER_SECOND = 20;
  private static final AttachmentType<VaultPosting> POSTING =
      AttachmentRegistry.createPersistent(
          Identifier.of(MoreDoors.MOD_ID, "vault_posting"), VaultPosting.CODEC);

  private VaultPostings() {}

  public static void register() {
    MoreDoors.LOGGER.debug("Vault postings registered as {}", POSTING.identifier());
  }

  public static void post(final MobEntity mob, final VaultPosting posting) {
    mob.setAttached(POSTING, posting);
  }

  public static VaultPosting of(final MobEntity mob) {
    return mob.getAttached(POSTING);
  }

  public static void standDownIfStale(final MobEntity mob) {
    if (mob.age % TICKS_PER_SECOND == 0
        && mob.hasAttached(POSTING)
        && mob.getWorld() instanceof ServerWorld world) {
      final VaultPosting posting = mob.getAttached(POSTING);
      if (posting.standsDown(VaultSites.of(world).byKey(posting.site()))) {
        mob.discard();
      }
    }
  }
}
