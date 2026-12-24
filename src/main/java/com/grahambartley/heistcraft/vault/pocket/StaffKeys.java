package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.vault.loot.ShareSeed;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.SiteRecord;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class StaffKeys {

  private static final long CARRIED_SALT = 0x6B657973L;

  private StaffKeys() {}

  public static UUID lockId(final World world, final VaultSite site) {
    return lockId(world.getRegistryKey().getValue(), site.key(), site.runs());
  }

  static UUID lockId(final Identifier dimension, final long site, final int run) {
    return UUID.nameUUIDFromBytes(
        ("staff_doors/" + dimension + "/" + site + "/" + run).getBytes(StandardCharsets.UTF_8));
  }

  public static boolean startsWithKey(final long site, final int run, final UUID turnkey) {
    return ShareSeed.of(site, run, CARRIED_SALT, turnkey) < 0;
  }

  public static ItemStack cut(final World world, final VaultSite site) {
    final ItemStack key = new ItemStack(VaultItems.staffKey());
    LockIdentity.stamp(key, lockId(world, site));
    key.set(VaultItems.siteRecord(), SiteRecord.of(world, site));
    return key;
  }
}
