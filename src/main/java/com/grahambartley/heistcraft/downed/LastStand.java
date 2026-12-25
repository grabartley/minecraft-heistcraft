package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.heistcraft.protection.AfterProtection;
import com.grahambartley.heistcraft.skill.SkillGround;
import com.grahambartley.heistcraft.sound.DownedSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class LastStand {

  public static final String STANDING_KEY = "heistcraft.last_stand";
  private static final AttachmentType<Long> SAFE_UNTIL =
      AttachmentRegistry.create(Identifier.of(HeistCraft.MOD_ID, "last_stand"));

  private LastStand() {}

  static void register() {
    AfterProtection.onDamage((victim, source, amount) -> !spares(victim, source));
  }

  public static boolean takes(final LivingEntity victim, final DamageSource source) {
    if (!(victim instanceof ServerPlayerEntity player)
        || !stops(player, source)
        || Downed.bleeding(player).isPresent()) {
      return false;
    }
    final float health = LoudPassives.lastStandHealth(player);
    final VaultSites sites = VaultSites.of(player.getServerWorld());
    final Optional<VaultSite> site =
        sites
            .wardAt(player.getBlockPos())
            .filter(ward -> !ward.run().deedsOf(player.getUuid()).lastStood());
    if (health <= 0.0f || site.isEmpty()) {
      return false;
    }
    sites.updateRun(
        site.get().key(), run -> run.withDeeds(player.getUuid(), HeistDeeds::withLastStand));
    player.setHealth(health);
    player.setAttached(
        SAFE_UNTIL, player.getWorld().getTime() + LoudPassives.lastStandSafeTicks(player));
    player.sendMessage(Text.translatable(STANDING_KEY), true);
    SoundPlayer.shared()
        .at(
            player.getWorld(),
            player.getPos(),
            SoundCue.player(DownedSoundEvents.LAST_STAND, 1.0f, 1.0f));
    return true;
  }

  static boolean spares(final LivingEntity victim, final DamageSource source) {
    return victim instanceof ServerPlayerEntity player
        && player.getAttachedOrElse(SAFE_UNTIL, 0L) > player.getWorld().getTime()
        && stops(player, source);
  }

  private static boolean stops(final ServerPlayerEntity player, final DamageSource source) {
    return !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
        && !SkillGround.betweenPlayers(source.getAttacker(), player);
  }
}
