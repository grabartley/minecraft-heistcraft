package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.hold.TargetHolds;
import com.grahambartley.heistcraft.network.PocketHoldPayload;
import com.grahambartley.heistcraft.network.PocketProgressPayload;
import com.grahambartley.heistcraft.passive.ConPassives;
import com.grahambartley.heistcraft.sound.PocketSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.site.PickedPocket;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class Pickpocketing {

  public static final String ALREADY_KEY = "heistcraft.pickpocket.already";
  public static final String NOTHING_KEY = "heistcraft.pickpocket.nothing";
  public static final String NOTICED_KEY = "heistcraft.pickpocket.noticed";
  public static final String TOOK_KEY = "heistcraft.pickpocket.took";
  public static final String WAX_TABLET_KEY = "heistcraft.pickpocket.wax_tablet";

  private static final int HEARD_WITHIN = 6;
  private static final TargetHolds<UUID> HOLDS = new TargetHolds<>();
  private static final Map<UUID, Integer> PRESSES = new HashMap<>();

  private Pickpocketing() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        PocketHoldPayload.ID, (payload, context) -> hold(context.player(), payload));
    UseEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            PocketReach.mayStart(player, entity) ? ActionResult.SUCCESS : ActionResult.PASS);
    ServerTickEvents.END_SERVER_TICK.register(Pickpocketing::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> {
          HOLDS.stop(handler.getPlayer().getUuid());
          PRESSES.remove(handler.getPlayer().getUuid());
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          HOLDS.clear();
          PRESSES.clear();
        });
  }

  public static boolean isPicking(final ServerPlayerEntity player) {
    return HOLDS.by(player.getUuid()).isPresent();
  }

  public static void hold(final ServerPlayerEntity thief, final PocketHoldPayload payload) {
    letGo(thief);
    PRESSES.put(thief.getUuid(), payload.press());
    if (payload.target() != PocketHoldPayload.NOBODY
        && !(thief.getServerWorld().getEntityById(payload.target())
                instanceof CountingOrderEntity guard
            && begin(thief, guard))) {
      sayOver(thief);
    }
  }

  private static void sayOver(final ServerPlayerEntity thief) {
    ServerPlayNetworking.send(
        thief, PocketProgressPayload.ended(PRESSES.getOrDefault(thief.getUuid(), 0)));
  }

  private static boolean begin(final ServerPlayerEntity thief, final CountingOrderEntity guard) {
    if (!PocketReach.mayStart(thief, guard) || Garrotting.grips(guard) || !thief.canSee(guard)) {
      return false;
    }
    if (noticed(guard, thief)) {
      thief.sendMessage(Text.translatable(NOTICED_KEY), true);
      return false;
    }
    final Optional<VaultSite> site = guard.site().filter(VaultSite::active);
    if (site.isEmpty()) {
      sayNothingLeft(thief, guard, NOTHING_KEY);
      return false;
    }
    if (site.get().run().pocketOf(guard.getUuid()).robbedBy(thief.getUuid())) {
      sayNothingLeft(thief, guard, ALREADY_KEY);
      return false;
    }
    final int ticks = ticksFor(thief);
    HOLDS.start(thief.getUuid(), guard.getUuid(), ticks);
    HeistWatchers.committed(thief, site.get(), Crime.PICKPOCKETING);
    PlayerClips.start(thief, PocketClips.reaching(thief.getMainHandStack().isEmpty()));
    play(guard, PocketSoundEvents.REACH);
    ServerPlayNetworking.send(
        thief, new PocketProgressPayload(PRESSES.get(thief.getUuid()), ticks));
    if (guard.isLying()) {
      BodyCarrying.teachPickUp(thief);
    }
    return true;
  }

  private static void sayNothingLeft(
      final ServerPlayerEntity thief, final CountingOrderEntity guard, final String why) {
    if (guard.isLying()) {
      BodyCarrying.teachPickUp(thief);
    } else {
      thief.sendMessage(Text.translatable(why), true);
    }
  }

  private static void tick(final MinecraftServer server) {
    for (final TargetHolds.Hold<UUID> hold : HOLDS.all()) {
      final ServerPlayerEntity thief = server.getPlayerManager().getPlayer(hold.holder());
      if (thief == null) {
        HOLDS.stop(hold.holder());
      } else {
        carryOn(thief, hold);
      }
    }
  }

  private static void carryOn(final ServerPlayerEntity thief, final TargetHolds.Hold<UUID> hold) {
    if (!(thief.getServerWorld().getEntity(hold.target()) instanceof CountingOrderEntity guard)
        || !PocketReach.mayGoOn(thief, guard)
        || hold.needed() != ticksFor(thief)
        || Garrotting.grips(guard)
        || !thief.canSee(guard)) {
      stop(thief);
      return;
    }
    final Optional<VaultSite> site = guard.site().filter(VaultSite::active);
    if (site.isEmpty()) {
      stop(thief);
      return;
    }
    if (noticed(guard, thief)) {
      stop(thief);
      thief.sendMessage(Text.translatable(NOTICED_KEY), true);
      return;
    }
    HeistWatchers.committed(thief, site.get(), Crime.PICKPOCKETING);
    if (HOLDS.advance(hold).done()) {
      stop(thief);
      take(thief, guard, site.get());
    }
  }

  private static void stop(final ServerPlayerEntity thief) {
    if (letGo(thief)) {
      sayOver(thief);
    }
  }

  private static boolean letGo(final ServerPlayerEntity thief) {
    if (HOLDS.stop(thief.getUuid()).isEmpty()) {
      return false;
    }
    PlayerClips.playing(thief, ClipChannel.POSE)
        .filter(play -> PocketClips.isOne(play.clip()))
        .ifPresent(play -> PlayerClips.stop(thief, ClipChannel.POSE));
    return true;
  }

  private static void take(
      final ServerPlayerEntity thief, final CountingOrderEntity guard, final VaultSite site) {
    final PocketFind find = PocketFind.of(holdsWaxTablet(thief), hasKey(thief, guard, site));
    if (find == PocketFind.IMPRESSION) {
      thief.sendMessage(Text.translatable(WAX_TABLET_KEY), true);
      return;
    }
    final boolean key = find == PocketFind.STAFF_KEY;
    VaultSites.of(thief.getServerWorld())
        .updateRun(site.key(), run -> run.withPocketPicked(guard.getUuid(), thief.getUuid(), key));
    final List<ItemStack> taken =
        key
            ? List.of(StaffKeys.cut(thief.getServerWorld(), site))
            : PocketLoot.roll(thief, PocketLoot.seed(site, guard, thief.getUuid()));
    play(guard, PocketSoundEvents.LIFT);
    guard.feelPocketPicked();
    for (final ItemStack stack : taken) {
      thief.sendMessage(Text.translatable(TOOK_KEY, stack.getCount(), stack.getName()), true);
      thief.getInventory().offerOrDrop(stack);
    }
  }

  private static int ticksFor(final ServerPlayerEntity thief) {
    return holdsWaxTablet(thief)
        ? ConPassives.keyImpressionTicks(thief, PocketRules.IMPRESSION_TICKS)
        : ConPassives.pickpocketTicks(thief, PocketRules.TICKS);
  }

  private static boolean holdsWaxTablet(final ServerPlayerEntity thief) {
    return thief.getOffHandStack().isOf(HeistGear.waxTablet());
  }

  public static boolean hasKey(
      final ServerPlayerEntity thief, final CountingOrderEntity guard, final VaultSite site) {
    final UUID id = guard.getUuid();
    final PickedPocket pocket = site.run().pocketOf(id);
    return guard instanceof TurnkeyEntity
        && !pocket.keyGone()
        && (ConPassives.alwaysFindsStaffKey(thief)
            || StaffKeys.startsWithKey(site.key(), site.runs(), id));
  }

  private static boolean noticed(final CountingOrderEntity guard, final ServerPlayerEntity thief) {
    return !guard.isLying() && HeistWatchers.CHANNEL.value(Watcher.of(guard), thief) > 0.0;
  }

  private static void play(final CountingOrderEntity guard, final SoundEvent sound) {
    SoundPlayer.shared()
        .at(
            guard.getWorld(),
            guard.getPos().add(0.0, guard.getHeight() / 2.0, 0.0),
            SoundCue.player(sound, 0.6f, 1.0f).reaching(HEARD_WITHIN));
  }
}
