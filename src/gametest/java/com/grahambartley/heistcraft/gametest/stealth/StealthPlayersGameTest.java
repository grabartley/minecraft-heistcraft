package com.grahambartley.heistcraft.gametest.stealth;

import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.BACK_TURNED;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.ROOMY_HEALTH;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.STRUGGLE_TICKS;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.VICTIM;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.attacker;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.pullWire;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.turn;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.stealth.Hush;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;

public final class StealthPlayersGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String PVP_ON_BATCH = "stealth-pvp-on";
  private static final String PVP_OFF_BATCH = "stealth-pvp-off";
  private static final int JOIN_PROTECTION_TICKS = 60;
  private static final int READY = JOIN_PROTECTION_TICKS + 2;
  private static final int TICK_LIMIT = 160;

  @BeforeBatch(batchId = PVP_ON_BATCH)
  public void pvpOn(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
    FirearmTestSupport.setPvp(world, true);
  }

  @AfterBatch(batchId = PVP_ON_BATCH)
  public void pvpOnDone(final ServerWorld world) {
    FirearmTestSupport.restorePvp(world);
    FirearmTestSupport.letGo();
  }

  @BeforeBatch(batchId = PVP_OFF_BATCH)
  public void pvpOff(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
    FirearmTestSupport.setPvp(world, false);
  }

  @AfterBatch(batchId = PVP_OFF_BATCH)
  public void pvpOffDone(final ServerWorld world) {
    FirearmTestSupport.restorePvp(world);
    FirearmTestSupport.letGo();
  }

  private static ServerPlayerEntity victim(final TestContext context) {
    final ServerPlayerEntity victim =
        ConnectedTestPlayer.join(context, "stealth-victim")
            .inSurvival()
            .standingAt(context, VICTIM)
            .player();
    victim.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(ROOMY_HEALTH);
    victim.setHealth(ROOMY_HEALTH);
    turn(victim, BACK_TURNED);
    context.runAtEveryTick(
        () -> {
          if (!victim.isRemoved()) {
            victim.playerTick();
          }
        });
    return victim;
  }

  private static int lasts(
      final ServerPlayerEntity player, final RegistryEntry<StatusEffect> effect) {
    final StatusEffectInstance active = player.getStatusEffect(effect);
    return active == null ? 0 : active.getDuration();
  }

  private static void finish(
      final TestContext context,
      final ServerPlayerEntity attacker,
      final ServerPlayerEntity victim) {
    ConnectedTestPlayer.leaveWithoutFinishing(context, victim);
    ConnectedTestPlayer.finish(context, attacker);
  }

  private static void hold(final ServerPlayerEntity attacker, final Item weapon) {
    attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(weapon));
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aCoshBlacksAPlayerOutForTwoMinutes(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () -> {
          attacker.attack(victim);
          context.assertEquals(
              lasts(victim, StatusEffects.BLINDNESS), 2400, "ticks the player's screen is black");
          context.assertEquals(victim.getHealth(), ROOMY_HEALTH, "the player's health");
          finish(context, attacker, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aSleepDartBlindsAndSlowsAPlayerForFiveSeconds(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.tranquilliserPistol());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () ->
            FirearmTestSupport.fireAt(
                context,
                attacker,
                FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
                victim,
                FirearmTestSupport.BODY));
    context.runAtTick(
        READY + FirearmTestSupport.FLIGHT_TICKS,
        () -> {
          final int flightAtMost = FirearmTestSupport.FLIGHT_TICKS;
          context.assertTrue(
              lasts(victim, StatusEffects.BLINDNESS) >= 100 - flightAtMost
                  && lasts(victim, StatusEffects.BLINDNESS) <= 100,
              "Blindness should last 100 ticks");
          context.expectEntityHasEffect(victim, StatusEffects.SLOWNESS, 3);
          context.assertEquals(victim.getHealth(), ROOMY_HEALTH, "the player's health");
          finish(context, attacker, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aFibreWireDealsTwentyToAPlayer(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(READY, () -> pullWire(attacker, victim));
    context.runAtTick(
        READY + STRUGGLE_TICKS + 2,
        () -> {
          context.assertEquals(victim.getHealth(), ROOMY_HEALTH - 20.0f, "the player's health");
          finish(context, attacker, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerCaughtWhileWiringSomeoneLosesTheirOwnVictim(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity caught = victim(context);
    final CowEntity cow = context.spawnEntity(EntityType.COW, VICTIM.south(2));
    cow.setAiDisabled(true);
    turn(cow, BACK_TURNED);
    hold(caught, StealthWeapons.fibreWire());
    context.runAtTick(
        READY,
        () -> {
          pullWire(caught, cow);
          context.assertTrue(Garrotting.grips(cow), "The cow is caught");
          pullWire(attacker, caught);
          context.assertFalse(Garrotting.grips(cow), "The cow goes free");
          context.assertTrue(Garrotting.grips(caught), "Its attacker is the one caught");
        });
    context.runAtTick(
        READY + STRUGGLE_TICKS / 2,
        () -> {
          context.assertTrue(Garrotting.isHeldStill(caught), "The caught player stays held");
          context.assertTrue(Hush.mutes(caught), "The caught player stays silent");
        });
    context.runAtTick(
        READY + STRUGGLE_TICKS + 2,
        () -> {
          context.assertEquals(caught.getHealth(), ROOMY_HEALTH - 20.0f, "the player's health");
          context.assertTrue(cow.isAlive(), "The cow is unhurt");
          assertFree(context, attacker);
          assertFree(context, caught);
          pullWire(attacker, caught);
          context.assertFalse(Garrotting.grips(caught), "A survivor is not caught again at once");
          finish(context, attacker, caught);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aVictimGoesFreeWhenTheAttackerLeaves(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () -> {
          pullWire(attacker, victim);
          context.assertTrue(Garrotting.isHeldStill(victim), "The victim is held");
          ConnectedTestPlayer.leaveWithoutFinishing(context, attacker);
        });
    context.runAtTick(
        READY + 2,
        () -> {
          assertFree(context, victim);
          context.assertEquals(victim.getHealth(), ROOMY_HEALTH, "the player's health");
          ConnectedTestPlayer.finish(context, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aVictimPulledOutOfReachGoesFree(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () -> {
          pullWire(attacker, victim);
          victim.requestTeleport(victim.getX(), victim.getY(), victim.getZ() + 4.0);
        });
    context.runAtTick(
        READY + 2,
        () -> {
          assertFree(context, victim);
          assertFree(context, attacker);
          context.assertEquals(attacker.getMainHandStack().getDamage(), 0, "wear on the wire");
          finish(context, attacker, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void anAttackerGoesFreeWhenTheVictimLeaves(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () -> {
          pullWire(attacker, victim);
          context.assertTrue(Garrotting.isHeldStill(attacker), "The attacker is held");
          ServerPlayConnectionEvents.DISCONNECT
              .invoker()
              .onPlayDisconnect(victim.networkHandler, victim.getServer());
          assertFree(context, attacker);
          finish(context, attacker, victim);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void anAttackerGoesFreeWhenTheVictimDies(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    dieInTheStruggle(context, attacker, victim, victim, attacker);
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = TICK_LIMIT)
  public void aVictimGoesFreeWhenTheAttackerDies(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final ServerPlayerEntity victim = victim(context);
    dieInTheStruggle(context, attacker, victim, attacker, victim);
  }

  private static void dieInTheStruggle(
      final TestContext context,
      final ServerPlayerEntity attacker,
      final ServerPlayerEntity victim,
      final ServerPlayerEntity dying,
      final ServerPlayerEntity survivor) {
    context.runAtTick(
        READY,
        () -> {
          pullWire(attacker, victim);
          context.assertTrue(Garrotting.isHeldStill(survivor), "The survivor is held");
          dying.kill();
          context.assertFalse(dying.isAlive(), "One of them dies");
        });
    context.runAtTick(
        READY + 2,
        () -> {
          assertFree(context, survivor);
          finish(context, attacker, victim);
        });
  }

  private static void assertFree(final TestContext context, final ServerPlayerEntity player) {
    context.assertFalse(Garrotting.isHeldStill(player), "The player can walk again");
    context.assertFalse(Hush.shakesNothing(player), "The player can be heard again");
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_OFF_BATCH, tickLimit = TICK_LIMIT)
  public void withPvpOffNoStealthWeaponTouchesAPlayer(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final ServerPlayerEntity victim = victim(context);
    context.runAtTick(
        READY,
        () -> {
          attacker.attack(victim);
          hold(attacker, StealthWeapons.fibreWire());
          pullWire(attacker, victim);
          context.assertFalse(attacker.isUsingItem(), "The wire never closes with PvP off");
          FirearmTestSupport.fireAt(
              context,
              attacker,
              FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
              victim,
              FirearmTestSupport.BODY);
        });
    context.runAtTick(
        READY + 10,
        () -> {
          hold(attacker, StealthWeapons.throwingKnife());
          FirearmTestSupport.lookAt(attacker, victim, FirearmTestSupport.BODY);
          attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
        });
    context.runAtTick(
        READY + 20,
        () -> {
          context.assertEquals(victim.getHealth(), ROOMY_HEALTH, "the player's health");
          context.assertTrue(victim.getStatusEffects().isEmpty(), "The player feels nothing");
          finish(context, attacker, victim);
        });
  }
}
