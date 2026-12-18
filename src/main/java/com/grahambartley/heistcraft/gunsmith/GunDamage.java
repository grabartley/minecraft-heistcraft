package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.item.GunItem;
import net.minecraft.item.ItemStack;

public final class GunDamage {

  private GunDamage() {}

  public static void register() {
    GunEvents.HIT.register(
        (hit, damage) -> scaled(hit.gun(), damage, ServerConfigHolder.current().guns()));
  }

  public static double scaled(final ItemStack gun, final double damage, final GunConfig config) {
    return ours(gun) ? config.scaled(damage) : damage;
  }

  public static boolean ours(final ItemStack gun) {
    return gun.getItem() instanceof GunItem item
        && HeistCraft.MOD_ID.equals(item.gun().getNamespace());
  }
}
