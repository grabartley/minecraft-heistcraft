package com.grahambartley.heistcraft.gametest.skill;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.skill.TaughtSkills.teach;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.PocketHoldPayload;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.disguise.CoverLedger;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import com.grahambartley.heistcraft.vault.disguise.CoverSync;
import com.grahambartley.heistcraft.vault.disguise.Disguises;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.pocket.Pickpocketing;
import com.grahambartley.heistcraft.vault.pocket.StaffKeys;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class ConPassivesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 300;
  private static final int SOON = 200;
  private static final int QUICKEST_LIFT = 16;
  private static final int RUNS_TO_FIND_NO_KEY = 64;
  private static final int CLEAR_SUSPICION = 40;
  private static final double STRAIGHT_FACE_LEFT = 0.55;
  private static final float FACING_THE_PLAYERS = 90.0f;
  private static final float FACING_AWAY = -90.0f;
  private static final BlockPos FAR = new BlockPos(1, 1, 2);
  private static final BlockPos BEHIND = new BlockPos(6, 1, 2);
  private static final BlockPos GUARD = new BlockPos(7, 1, 2);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity player(
      final TestContext context, final String name, final BlockPos at, final String... skills) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.getInventory().clear();
    teach(context, player, skills);
    return player;
  }

  private static ServerPlayerEntity disguised(
      final TestContext context, final String name, final String... skills) {
    final ServerPlayerEntity player = player(context, name, FAR, skills);
    player.equipStack(EquipmentSlot.CHEST, new ItemStack(HeistGear.uniform()));
    return player;
  }

  private static CountingOrderEntity turnkey(
      final TestContext context, final VaultTestRig rig, final float yaw) {
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, GUARD);
    guard.setAiDisabled(true);
    guard.setYaw(yaw);
    guard.setBodyYaw(yaw);
    guard.setHeadYaw(yaw);
    guard.stationAt(rig.site(), context.getAbsolutePos(GUARD));
    return guard;
  }

  private static ServerPlayerEntity smoothTalker(final TestContext context) {
    return disguised(
        context,
        "talker",
        "con/straight_face",
        "con/smooth_talk",
        "con/give_an_order",
        "con/quick_change",
        "con/easy_stride",
        "con/belongs_here",
        "con/surprise_inspection",
        "con/nothing_to_see");
  }

  private static int suspicion(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    return CoverSync.suspicion(context.getWorld(), rig.site(), player);
  }

  private static void arm(final ServerPlayerEntity player) {
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
  }

  @GameTest(templateName = TEMPLATE, batchId = "con-straight-face", tickLimit = LIMIT)
  public void aStraightFaceDrawsLessSuspicionFromTheSameTell(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity plain = disguised(context, "plain");
    final ServerPlayerEntity skilled =
        disguised(
            context, "skilled", "con/straight_face", "con/straight_face", "con/straight_face");
    arm(plain);
    arm(skilled);
    turnkey(context, rig, FACING_THE_PLAYERS);
    when(
        context,
        SOON,
        () -> suspicion(context, rig, plain) >= CLEAR_SUSPICION,
        "A drawn sword should draw suspicion",
        () -> {
          final double expected = suspicion(context, rig, plain) * STRAIGHT_FACE_LEFT;
          context.assertTrue(
              Math.abs(suspicion(context, rig, skilled) - expected) <= 1.0,
              "The same sword should draw 45% less, not " + suspicion(context, rig, skilled));
          rig.finish(plain, skilled);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "con-staff-manners", tickLimit = LIMIT)
  public void someoneWhoBelongsCanSprintThroughTheBarracks(final TestContext context) {
    final VaultTestRig rig = rig(context).withBarracks(FAR);
    final ServerPlayerEntity plain = disguised(context, "plain");
    final ServerPlayerEntity skilled =
        disguised(
            context,
            "skilled",
            "con/straight_face",
            "con/easy_stride",
            "con/easy_stride",
            "con/belongs_here",
            "con/belongs_here");
    plain.setSprinting(true);
    skilled.setSprinting(true);
    turnkey(context, rig, FACING_THE_PLAYERS);
    when(
        context,
        SOON,
        () -> suspicion(context, rig, plain) >= CLEAR_SUSPICION,
        "Sprinting through the barracks should draw suspicion",
        () -> {
          context.assertEquals(
              suspicion(context, rig, skilled), 0, "suspicion of someone who belongs");
          rig.finish(plain, skilled);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "con-light-fingers", tickLimit = LIMIT)
  public void lightFingersLiftAStaffKeyFromATurnkeyWhoStartedWithNone(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief =
        player(
            context,
            "thief",
            BEHIND,
            "con/straight_face",
            "con/light_fingers",
            "con/light_fingers",
            "con/light_fingers");
    thief.setSneaking(true);
    final CountingOrderEntity guard = turnkey(context, rig, FACING_AWAY);
    for (int run = 0; run < RUNS_TO_FIND_NO_KEY && startsWithKey(rig, guard); run++) {
      VaultSites.of(context.getWorld()).update(rig.site().key(), VaultSite::rearmed);
    }
    context.assertFalse(startsWithKey(rig, guard), "Some run should start him without a key");
    Pickpocketing.hold(thief, new PocketHoldPayload(1, guard.getId()));
    context.assertTrue(Pickpocketing.isPicking(thief), "The hand should go into the pocket");
    when(
        context,
        QUICKEST_LIFT + 2,
        () -> !Pickpocketing.isPicking(thief),
        "The pocket should be picked in 16 ticks",
        () -> {
          context.assertEquals(thief.getInventory().count(VaultItems.staffKey()), 1, "staff keys");
          rig.finish(thief);
        });
  }

  private static boolean startsWithKey(final VaultTestRig rig, final CountingOrderEntity guard) {
    return StaffKeys.startsWithKey(rig.site().key(), rig.site().runs(), guard.getUuid());
  }

  @GameTest(templateName = TEMPLATE, batchId = "con-nothing-to-see", tickLimit = LIMIT)
  public void theFirstBlownCoverOfARunStirsAndTheSecondRaisesTheAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = smoothTalker(context);
    arm(player);
    turnkey(context, rig, FACING_THE_PLAYERS);
    when(
        context,
        SOON,
        () -> Disguises.stateOf(context.getWorld(), rig.site(), player) == CoverState.BLOWN,
        "An armed player should be found out",
        () -> {
          context.assertTrue(
              rig.site().run().band() == HeatBand.STIRRING,
              "The first should only stir the place, not " + rig.site().run().band());
          CoverLedger.of(context.getWorld()).clear(rig.site().key());
          CoverBlowing.blow(context.getWorld(), rig.site(), player);
          context.assertTrue(
              rig.site().run().band() == HeatBand.ALARM, "The second should raise the alarm");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "con-already-ringing", tickLimit = LIMIT)
  public void aSoftenedBlownCoverNeverCalmsAnAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = smoothTalker(context);
    VaultHeat.raiseToBand(
        context.getWorld(), rig.site(), HeatBand.ALARM, HeatSource.COVER_BLOWN.by(player));
    CoverBlowing.blow(context.getWorld(), rig.site(), player);
    context.assertTrue(
        rig.site().run().band() == HeatBand.ALARM,
        "The alarm should keep ringing, not " + rig.site().run().band());
    rig.finish(player);
  }
}
