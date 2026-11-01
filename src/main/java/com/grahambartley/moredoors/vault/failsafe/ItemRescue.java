package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

@FunctionalInterface
public interface ItemRescue {

  void deposit(ServerWorld world, VaultSite site, UUID owner, ItemStack stack);
}
