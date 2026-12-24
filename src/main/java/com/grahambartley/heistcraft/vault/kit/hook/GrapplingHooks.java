package com.grahambartley.heistcraft.vault.kit.hook;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.bag.BagBurden;
import com.grahambartley.heistcraft.vault.bag.Burden;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.grapple.api.GrappleEnding;
import com.grahambartley.shared.grapple.api.GrappleEvents;
import com.grahambartley.shared.grapple.api.GrappleLedge;
import com.grahambartley.shared.grapple.api.GrapplePull;
import com.grahambartley.shared.grapple.api.Grapples;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class GrapplingHooks {

  public static final Identifier PULL = Identifier.of(HeistCraft.MOD_ID, "grappling_hook");
  private static final SoundCue SHOT = cue(SoundCue.player(KitSoundEvents.HOOK_SHOT, 0.8f, 1.0f));
  private static final SoundCue REEL = cue(SoundCue.player(KitSoundEvents.HOOK_REEL, 0.6f, 1.0f));
  private static final SoundCue CATCH = cue(SoundCue.block(KitSoundEvents.HOOK_CATCH, 0.8f, 1.0f));
  private static final SoundCue CLANK = cue(SoundCue.player(KitSoundEvents.HOOK_CLANK, 0.5f, 1.0f));
  private static final Map<UUID, Fired> FIRED = new HashMap<>();
  private static final Map<UUID, Integer> LAST_CLANK = new HashMap<>();

  private GrapplingHooks() {}

  public static void register() {
    GrappleEvents.ENDED.register(GrapplingHooks::ended);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> LAST_CLANK.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          FIRED.clear();
          LAST_CLANK.clear();
        });
  }

  static boolean fire(
      final ServerPlayerEntity player,
      final Hand hand,
      final ItemStack stack,
      final GrappleLedge ledge,
      final double range) {
    final Burden burden = BagBurden.of(player);
    final GrapplePull pull =
        GrapplePull.onto(
                PULL,
                ledge,
                GrapplingHookRules.topSpeed(burden),
                GrapplingHookRules.acceleration(burden),
                range)
            .sparingFall();
    if (!Grapples.start(player, pull)) {
      return false;
    }
    FIRED.put(player.getUuid(), new Fired(stack, hand));
    player.getItemCooldownManager().set(stack.getItem(), GrapplingHookRules.COOLDOWN_TICKS);
    player.incrementStat(Stats.USED.getOrCreateStat(stack.getItem()));
    PlayerClips.start(player, GrapplingHookClips.riding(hand));
    PlayerClips.start(player, GrapplingHookClips.firing(hand));
    final ServerWorld world = player.getServerWorld();
    SoundPlayer.shared().at(world, player.getPos(), SHOT);
    SoundPlayer.shared().at(world, player.getPos(), REEL);
    SoundPlayer.shared().at(world, ledge.edge(), CATCH);
    return true;
  }

  static void clank(final ServerPlayerEntity player) {
    final int tick = player.getServer().getTicks();
    final Integer last = LAST_CLANK.get(player.getUuid());
    if (last == null || GrapplingHookRules.clanksAgain(last, tick)) {
      LAST_CLANK.put(player.getUuid(), tick);
      SoundPlayer.shared().at(player.getServerWorld(), player.getPos(), CLANK);
    }
  }

  private static void ended(
      final ServerPlayerEntity player, final GrapplePull pull, final GrappleEnding ending) {
    if (!pull.id().equals(PULL)) {
      return;
    }
    PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().equals(GrapplingHookClips.RIDE))
        .ifPresent(play -> PlayerClips.stop(player, ClipChannel.POSE));
    final Fired fired = FIRED.remove(player.getUuid());
    if (fired == null) {
      return;
    }
    if (GrapplingHookRules.costsAUse(ending)) {
      fired.stack().damage(1, player, LivingEntity.getSlotForHand(fired.hand()));
    } else {
      player.getItemCooldownManager().remove(fired.stack().getItem());
    }
  }

  private static SoundCue cue(final SoundCue cue) {
    return cue.in(SoundCategory.PLAYERS);
  }

  private record Fired(ItemStack stack, Hand hand) {}
}
