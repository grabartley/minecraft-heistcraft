package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

@FunctionalInterface
public interface ItemRescue {

  void deposit(ServerWorld world, VaultSite site, UUID owner, ItemStack stack);
}
