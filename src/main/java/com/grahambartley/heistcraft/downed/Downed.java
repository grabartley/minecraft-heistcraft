package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.CrewRoles;
import com.grahambartley.heistcraft.crew.CrewSync;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.network.DownedPayload;
import com.grahambartley.heistcraft.protection.AfterProtection;
import com.grahambartley.heistcraft.sound.DownedSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.gore.api.Wounds;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class Downed {

  public static final float HEALTH = 6.0f;
  public static final double SPEED_LOST = -0.7;
  public static final RegistryKey<DamageType> BLED_OUT =
      RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(HeistCraft.MOD_ID, "bled_out"));

  private static final Identifier CRAWLING = Identifier.of(HeistCraft.MOD_ID, "downed");
  private static final Identifier PINNED_BY_NIGHTBORN = Identifier.of("nightborn", "downed_pinned");
  private static final int TICKS_PER_SECOND = 20;
  private static final AttachmentType<BleedOut> BLEEDING =
      AttachmentRegistry.create(CRAWLING, builder -> builder.persistent(BleedOut.CODEC));

  private Downed() {}

  public static void register() {
    DownedLimits.register();
    Reviving.register();
    AfterProtection.onDamage((victim, source, amount) -> !spares(victim, source));
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof ServerPlayerEntity player && bleeding(player).isPresent()) {
            stand(player);
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(Downed::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> CrawlClips.forget(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> CrawlClips.clear());
  }

  public static boolean isDown(final LivingEntity entity) {
    return entity instanceof PlayerEntity && SpeedModifiers.has(entity, CRAWLING);
  }

  public static double slowed(final LivingEntity entity, final double push) {
    return isDown(entity) ? push * (1.0 + SPEED_LOST) : push;
  }

  public static Optional<BleedOut> bleeding(final ServerPlayerEntity player) {
    return Optional.ofNullable(player.getAttached(BLEEDING));
  }

  public static boolean takes(final LivingEntity victim, final DamageSource source) {
    if (!(victim instanceof ServerPlayerEntity player)
        || !ServerConfigHolder.current().heists().downedEnabled()
        || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
        || bleeding(player).isPresent()
        || isDownAsAVampire(player)
        || !hasCrewmateInWard(player)) {
      return false;
    }
    goDown(player, source.getAttacker());
    return true;
  }

  private static boolean isDownAsAVampire(final ServerPlayerEntity player) {
    return SpeedModifiers.has(player, PINNED_BY_NIGHTBORN);
  }

  private static boolean spares(final LivingEntity victim, final DamageSource source) {
    return victim instanceof ServerPlayerEntity player
        && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
        && bleeding(player).filter(BleedOut::settling).isPresent();
  }

  private static boolean hasCrewmateInWard(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    final VaultSites sites = VaultSites.of(world);
    final Optional<VaultSite> site = sites.wardAt(player.getBlockPos());
    return site.isPresent()
        && Crews.of(world.getServer()).roster().membersWith(player.getUuid()).stream()
            .filter(member -> !member.equals(player.getUuid()))
            .map(world::getPlayerByUuid)
            .anyMatch(
                mate ->
                    mate instanceof ServerPlayerEntity beside
                        && beside.isAlive()
                        && !VaultWards.isExempt(beside)
                        && sites
                            .wardAt(beside.getBlockPos())
                            .filter(ward -> ward.key() == site.get().key())
                            .isPresent());
  }

  private static void goDown(final ServerPlayerEntity player, final Entity attacker) {
    BodyCarrying.putDown(player);
    Garrotting.leave(player);
    Reviving.stop(player);
    GunShooting.stopReloading(player);
    player.clearActiveItem();
    player.closeHandledScreen();
    player.stopRiding();
    player.stopFallFlying();
    player.extinguish();
    Wounds.close(player);
    player.setHealth(HEALTH);
    player.setAttached(
        BLEEDING,
        BleedOut.start(
            CrewRoles.perkApplies(player, Role.MUSCLE),
            Optional.ofNullable(attacker).map(Entity::getUuid)));
    lieDown(player);
    SoundPlayer.shared()
        .at(
            player.getWorld(),
            player.getPos(),
            SoundCue.player(DownedSoundEvents.DOWNED, 0.9f, 1.0f));
  }

  private static void lieDown(final ServerPlayerEntity player) {
    SpeedModifiers.scale(player, CRAWLING, SPEED_LOST);
    CrawlClips.start(player);
    show(player);
    CrewSync.refresh(player.getServer());
  }

  static void revive(final ServerPlayerEntity player) {
    player.setHealth(HEALTH);
    stand(player);
    SoundPlayer.shared()
        .at(
            player.getWorld(),
            player.getPos(),
            SoundCue.player(DownedSoundEvents.REVIVED, 0.8f, 1.0f));
  }

  private static void stand(final ServerPlayerEntity player) {
    player.removeAttached(BLEEDING);
    SpeedModifiers.clear(player, CRAWLING);
    CrawlClips.stop(player);
    Reviving.stopAllOn(player);
    show(player);
    CrewSync.refresh(player.getServer());
  }

  private static void tick(final MinecraftServer server) {
    for (final ServerPlayerEntity player : List.copyOf(server.getPlayerManager().getPlayerList())) {
      bleeding(player).ifPresent(bleed -> carryOn(player, bleed));
    }
  }

  private static void carryOn(final ServerPlayerEntity player, final BleedOut bleed) {
    if (VaultWards.isExempt(player) || isDownAsAVampire(player)) {
      stand(player);
      return;
    }
    if (!isDown(player)) {
      lieDown(player);
    }
    final BleedOut next = bleed.next();
    player.setAttached(BLEEDING, next);
    if (next.over()) {
      bleedOut(player, next);
      return;
    }
    CrawlClips.tick(player, next.left());
    if (next.left() % TICKS_PER_SECOND == 0) {
      show(player);
    }
  }

  private static void bleedOut(final ServerPlayerEntity player, final BleedOut bleed) {
    final ServerWorld world = player.getServerWorld();
    final Entity attacker = bleed.attacker().map(world::getEntity).orElse(null);
    player.setAttacker(attacker instanceof LivingEntity living ? living : null);
    player.setAttacking(attacker instanceof PlayerEntity killer ? killer : null);
    player.damage(world.getDamageSources().create(BLED_OUT), Float.MAX_VALUE);
    if (bleeding(player).isPresent()) {
      stand(player);
    }
  }

  static void show(final ServerPlayerEntity player) {
    if (ServerPlayNetworking.canSend(player, DownedPayload.ID)) {
      ServerPlayNetworking.send(player, Reviving.view(player));
    }
  }
}
