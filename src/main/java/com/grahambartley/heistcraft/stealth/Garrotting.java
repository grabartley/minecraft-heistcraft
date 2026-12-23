package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class Garrotting {

  public static final float PLAYER_DAMAGE = 20.0f;
  public static final String AWARE_KEY = "heistcraft.fibre_wire.aware";
  private static final int HEARD_WITHIN = 6;
  private static final Identifier HELD = Identifier.of(HeistCraft.MOD_ID, "held_still");
  private static final EntityAttributeModifier STILL =
      new EntityAttributeModifier(HELD, 0.0, EntityAttributeModifier.Operation.ADD_VALUE);
  private static final Map<UUID, Struggle> STRUGGLES = new HashMap<>();

  private Garrotting() {}

  static void register() {
    UseEntityCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, StealthWeapons.AFTER_PROTECTION);
    UseEntityCallback.EVENT.register(
        StealthWeapons.AFTER_PROTECTION,
        (player, world, hand, entity, hit) ->
            player.getStackInHand(hand).getItem() instanceof FibreWireItem
                    && !player.isSpectator()
                    && StealthTargets.creature(entity)
                ? use(player, hand, entity)
                : ActionResult.PASS);
    ServerTickEvents.END_SERVER_TICK.register(
        server -> List.copyOf(STRUGGLES.values()).forEach(Garrotting::carryOn));
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> leave(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPING.register(
        server -> List.copyOf(STRUGGLES.values()).forEach(Garrotting::end));
  }

  public static boolean isHeldStill(final PlayerEntity player) {
    return SpeedModifiers.has(player, HELD);
  }

  public static boolean grips(final Entity victim) {
    return !STRUGGLES.isEmpty()
        && STRUGGLES.values().stream().anyMatch(struggle -> struggle.victim() == victim);
  }

  private static ActionResult use(final PlayerEntity player, final Hand hand, final Entity entity) {
    if (player instanceof ServerPlayerEntity attacker && !STRUGGLES.containsKey(player.getUuid())) {
      begin(attacker, hand, (LivingEntity) entity);
    }
    return ActionResult.SUCCESS;
  }

  public static boolean begin(
      final ServerPlayerEntity attacker, final Hand hand, final LivingEntity victim) {
    if (!inReach(attacker, victim)
        || !StealthTargets.maySubdue(attacker, victim)
        || grips(victim)
        || grips(attacker)) {
      return false;
    }
    if (!Unaware.of(victim, attacker, attacker.getEyePos())) {
      attacker.sendMessage(Text.translatable(AWARE_KEY), true);
      return false;
    }
    if (victim instanceof ServerPlayerEntity caught) {
      letGo(caught);
    }
    final Struggle struggle = new Struggle(attacker, victim, hand);
    STRUGGLES.put(attacker.getUuid(), struggle);
    Hush.still(attacker);
    Hush.mute(victim);
    attacker.setCurrentHand(hand);
    holdStill(attacker);
    holdStill(victim);
    Provocations.struck(attacker, victim);
    SoundPlayer.shared()
        .toPlayerFrom(
            attacker,
            victim.getEyePos(),
            SoundCue.player(StealthSoundEvents.FIBRE_WIRE_TIGHTEN, 0.6f, 1.0f)
                .reaching(HEARD_WITHIN));
    return true;
  }

  private static boolean inReach(final ServerPlayerEntity attacker, final LivingEntity victim) {
    return !attacker.hasVehicle()
        && !victim.hasVehicle()
        && Struggle.gap(attacker.getBoundingBox(), victim.getBoundingBox()) <= Struggle.REACH;
  }

  private static void carryOn(final Struggle struggle) {
    if (!struggle.goesOn()) {
      breakOff(struggle);
      return;
    }
    if (struggle.victim() instanceof MobEntity mob) {
      Stuns.hold(mob);
    }
    if (struggle.finishes()) {
      finish(struggle);
    }
  }

  static void letGo(final ServerPlayerEntity attacker) {
    final Struggle struggle = STRUGGLES.get(attacker.getUuid());
    if (struggle != null) {
      breakOff(struggle);
    }
  }

  private static void leave(final ServerPlayerEntity player) {
    letGo(player);
    List.copyOf(STRUGGLES.values()).stream()
        .filter(struggle -> struggle.victim() == player)
        .forEach(Garrotting::end);
  }

  private static void finish(final Struggle struggle) {
    final ServerPlayerEntity attacker = struggle.attacker();
    final LivingEntity victim = struggle.victim();
    STRUGGLES.remove(attacker.getUuid());
    Hush.quietly(victim, () -> choke(struggle));
    breakOff(struggle);
  }

  private static void choke(final Struggle struggle) {
    final ServerPlayerEntity attacker = struggle.attacker();
    final LivingEntity victim = struggle.victim();
    final ItemStack wire = attacker.getStackInHand(struggle.hand());
    final boolean choked =
        victim.damage(
            attacker.getServerWorld().getDamageSources().create(StealthWeapons.GARROTTED, attacker),
            victim instanceof PlayerEntity
                ? PLAYER_DAMAGE
                : victim.getHealth() + victim.getAbsorptionAmount());
    if (choked) {
      wire.damage(1, attacker, LivingEntity.getSlotForHand(struggle.hand()));
    }
  }

  private static void breakOff(final Struggle struggle) {
    final LivingEntity victim = struggle.victim();
    final ServerPlayerEntity attacker = struggle.attacker();
    end(struggle);
    if (!victim.isAlive() || !attacker.isAlive() || Stuns.isOut(victim)) {
      return;
    }
    victim.setAttacker(attacker);
    Unaware.noticed(victim, attacker);
    if (HeistWatchers.isWatcher(victim) && HeistWatchers.notices(victim, attacker)) {
      HeistWatchers.alert(victim, attacker);
    }
  }

  private static void end(final Struggle struggle) {
    final ServerPlayerEntity attacker = struggle.attacker();
    STRUGGLES.remove(attacker.getUuid());
    if (attacker.isUsingItem() && attacker.getActiveHand() == struggle.hand()) {
      attacker.clearActiveItem();
    }
    release(attacker);
    release(struggle.victim());
  }

  private static void holdStill(final LivingEntity entity) {
    entity.setVelocity(0.0, Math.min(0.0, entity.getVelocity().y), 0.0);
    entity.setSprinting(false);
    if (entity instanceof ServerPlayerEntity player) {
      player.velocityModified = true;
      speed(player).removeModifier(HELD);
      speed(player).addTemporaryModifier(STILL);
    }
  }

  private static void release(final LivingEntity entity) {
    Hush.lift(entity);
    if (entity instanceof ServerPlayerEntity player) {
      speed(player).removeModifier(HELD);
    }
  }

  private static EntityAttributeInstance speed(final ServerPlayerEntity player) {
    return player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
  }
}
