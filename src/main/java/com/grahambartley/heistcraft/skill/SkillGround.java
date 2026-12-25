package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SkillGround {

  private SkillGround() {}

  public static boolean allows(final ServerPlayerEntity player) {
    return onAJob(player)
        || WantedRecords.of(player.getServer()).isHuntedByAParty(player.getUuid());
  }

  public static boolean onAJob(final ServerPlayerEntity player) {
    return VaultSites.of(player.getServerWorld()).warded(player.getBlockPos());
  }

  public static boolean betweenPlayers(final Entity attacker, final Entity target) {
    return attacker instanceof PlayerEntity
        && target instanceof PlayerEntity
        && !attacker.equals(target);
  }
}
