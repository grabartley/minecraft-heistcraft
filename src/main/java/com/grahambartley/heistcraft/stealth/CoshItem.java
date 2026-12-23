package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.item.ClubItem;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class CoshItem extends ClubItem {

  public static final double STRIKE_DAMAGE = 3.0;
  public static final double ATTACK_SPEED = 1.6;
  private static final int HEARD_WITHIN = 8;

  public CoshItem(final Settings settings) {
    super(settings, STRIKE_DAMAGE, ATTACK_SPEED);
  }

  static void register() {
    AttackEntityCallback.EVENT.addPhaseOrdering(
        Event.DEFAULT_PHASE, StealthWeapons.AFTER_PROTECTION);
    AttackEntityCallback.EVENT.register(
        StealthWeapons.AFTER_PROTECTION,
        (player, world, hand, entity, hit) ->
            player instanceof ServerPlayerEntity attacker
                    && hand == Hand.MAIN_HAND
                    && attacker.getMainHandStack().getItem() instanceof CoshItem
                    && knocksOut(attacker, entity)
                ? ActionResult.SUCCESS
                : ActionResult.PASS);
  }

  private static boolean knocksOut(final ServerPlayerEntity attacker, final Entity entity) {
    if (!StealthTargets.maySubdue(attacker, entity)
        || !(entity instanceof LivingEntity target)
        || !Unaware.of(target, attacker, attacker.getEyePos())) {
      return false;
    }
    Provocations.struck(attacker, target);
    Stuns.knockOut(target);
    final ItemStack cosh = attacker.getMainHandStack();
    SoundPlayer.shared()
        .at(
            attacker.getWorld(),
            target.getEyePos(),
            SoundCue.player(StealthSoundEvents.COSH_KNOCK_OUT, 0.7f, 1.0f).reaching(HEARD_WITHIN));
    cosh.damage(1, attacker, EquipmentSlot.MAINHAND);
    return true;
  }
}
