package com.grahambartley.heistcraft.gametest.skill;

import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.CommandRun;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.vault.VaultLootSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.heistcraft.skill.NotReady;
import com.grahambartley.heistcraft.skill.PendingNotices;
import com.grahambartley.heistcraft.skill.SkillNotices;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.GetawayCelebration;
import com.grahambartley.shared.skills.api.LearnRefusal;
import com.grahambartley.shared.skills.api.PlayerPowers;
import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PoolProgress;
import com.grahambartley.shared.skills.api.PowerBar;
import com.grahambartley.shared.skills.api.Skill;
import com.grahambartley.shared.skills.api.SkillData;
import com.grahambartley.shared.skills.api.SkillKeyNames;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class SkillTreeGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "skills";
  private static final int LIMIT = 200;
  private static final int NOTICE_TICKS = 100;
  private static final int WAIT_TICKS = 60;
  private static final int RINGING = 80;
  private static final BlockPos ORDINARY = new BlockPos(6, 1, 7);
  private static final BlockPos TOP = new BlockPos(6, 2, 7);
  private static final BlockPos STANDING = new BlockPos(5, 1, 7);
  private static final BlockPos ABOVE_THE_SITE = new BlockPos(4, 8, 1);
  private static final Identifier CHIME = Identifier.of("heistcraft", "skill_point");
  private static final Identifier LIGHT_FEET = Identifier.of("heistcraft", "ghost/light_feet");
  private static final Identifier WHISTLE = Identifier.of("heistcraft", "ghost/whistle");

  private static PoolProgress progress(final ServerPlayerEntity player) {
    return PlayerSkills.progress(player, HeistSkills.POOL);
  }

  private static ConnectedTestPlayer join(final TestContext context, final GameProfile profile) {
    return ConnectedTestPlayer.join(context, profile).inSurvival().standingAt(context, STANDING);
  }

  private static GameProfile profile(final String name) {
    return new GameProfile(UUID.randomUUID(), name);
  }

  private static void loot(
      final TestContext context,
      final ServerPlayerEntity player,
      final BlockPos box,
      final DepositBoxKind kind) {
    VaultLootSupport.place(context, box, kind);
    VaultLootSupport.use(context, player, box);
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
  }

  private static void leave(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.LEFT.invoker().onPlayerAtSite(context.getWorld(), rig.site(), player);
  }

  private static ServerPlayerEntity respawned(
      final TestContext context, final ServerPlayerEntity player) {
    return context
        .getWorld()
        .getServer()
        .getPlayerManager()
        .respawnPlayer(player, false, Entity.RemovalReason.KILLED);
  }

  private static void onceInside(
      final TestContext context, final ServerPlayerEntity player, final Runnable then) {
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> VaultOccupants.siteOf(player).isPresent(),
        "The robber should be seen inside",
        then);
  }

  private static void withSkills(final SkillConfig skills, final Runnable body) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withSkills(skills));
      body.run();
    } finally {
      service.update(original);
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theShippedTreesLoadWithoutAProblem(TestContext context) {
    final SkillData data = SkillData.of(context.getWorld());
    context.assertEquals(data.problems(), List.of(), "skill tree problems");
    final long skills =
        data.skills().keySet().stream()
            .filter(id -> id.getNamespace().equals("heistcraft"))
            .count();
    context.assertEquals(skills, 30L, "skills loaded");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingPaysAQuarterAndSuccessPaysTheRest(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = join(context, profile("quarter")).player();
    loot(context, player, ORDINARY, DepositBoxKind.ORDINARY);
    onceInside(
        context,
        player,
        () -> {
          player.kill();
          context.assertEquals(progress(player).experience(), 50.0, "experience paid on death");
          final ServerPlayerEntity back = respawned(context, player);
          back.changeGameMode(GameMode.SURVIVAL);
          ConnectedTestPlayer.stand(context, back, STANDING);
          context.assertEquals(progress(back).experience(), 50.0, "experience kept through death");
          loot(context, back, TOP, DepositBoxKind.TOP);
          onceInside(
              context,
              back,
              () ->
                  getAwayWithOnePoint(
                      context,
                      back,
                      () -> {
                        context.assertEquals(
                            progress(back).experience(), 0.0, "experience past the first point");
                        rig.finish(back);
                      }));
        });
  }

  private static void getAwayWithOnePoint(
      final TestContext context, final ServerPlayerEntity player, final Runnable then) {
    player.setNoGravity(true);
    ConnectedTestPlayer.stand(context, player, ABOVE_THE_SITE);
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> progress(player).earned() == 1,
        "Getting away should pay the first point",
        then);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aNewPointWaitsForTheGetawayMessageToBeRead(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ConnectedTestPlayer connected = join(context, profile("escapee"));
    final ServerPlayerEntity player = connected.player();
    loot(context, player, TOP, DepositBoxKind.TOP);
    onceInside(
        context,
        player,
        () ->
            getAwayWithOnePoint(
                context,
                player,
                () ->
                    context.waitAndRun(
                        PendingNotices.READING_TICKS / 2,
                        () -> {
                          final List<String> keys = connected.receivedMessageKeys();
                          context.assertTrue(
                              keys.contains(GetawayCelebration.MESSAGE_KEY),
                              "The getaway should be told at once, got " + keys);
                          context.assertFalse(
                              keys.contains(SkillNotices.POINT_TEXT),
                              "The new point should wait its turn, got " + keys);
                          rig.finish(player);
                        })));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyAnOpenedDepositBoxEarnsTheQuarter(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity looker = join(context, profile("looker")).player();
    final ServerPlayerEntity guardThief = join(context, profile("guardthief")).player();
    VaultLootSupport.place(context, ORDINARY, DepositBoxKind.ORDINARY);
    VaultLootSupport.use(context, looker, ORDINARY);
    looker.closeHandledScreen();
    rig.heatTo(RINGING);
    loot(context, guardThief, TOP, DepositBoxKind.LOCKER);

    leave(context, rig, looker);
    leave(context, rig, guardThief);
    context.assertEquals(
        progress(looker).experience(), 50.0, "experience for opening a box and taking nothing");
    context.assertEquals(
        progress(guardThief).experience(), 0.0, "experience for robbing only a footlocker");
    rig.finish(looker, guardThief);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeathIsToldAfterTheRespawnAndThenTheNewPoint(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ConnectedTestPlayer connected = join(context, profile("told"));
    final ServerPlayerEntity player = connected.player();
    PlayerSkills.addExperience(player, HeistSkills.POOL, 150);
    loot(context, player, ORDINARY, DepositBoxKind.ORDINARY);
    onceInside(
        context,
        player,
        () -> {
          player.kill();
          context.waitAndRun(
              PendingNotices.RESPAWN_TICKS * 2L,
              () -> {
                context.assertFalse(
                    connected.receivedMessageKeys().contains(SkillNotices.EXPERIENCE_TEXT),
                    "Nothing should be told to a player who is still dead");
                toldInOrder(context, rig, connected, respawned(context, player));
              });
        });
  }

  private static void toldInOrder(
      final TestContext context,
      final VaultTestRig rig,
      final ConnectedTestPlayer connected,
      final ServerPlayerEntity back) {
    TestWaits.when(
        context,
        NOTICE_TICKS,
        () -> connected.receivedMessageKeys().contains(SkillKeyNames.SCREEN),
        "The new point was never told",
        () -> {
          final List<String> keys = connected.receivedMessageKeys();
          context.assertTrue(
              keys.contains(SkillNotices.EXPERIENCE_TEXT)
                  && keys.indexOf(SkillNotices.EXPERIENCE_TEXT)
                      < keys.indexOf(SkillNotices.POINT_TEXT),
              "The experience should be told before the point, got " + keys);
          context.assertTrue(
              connected
                  .receivedMessages()
                  .contains(Text.translatable(SkillNotices.EXPERIENCE_TEXT, 50)),
              "The message should give the 50 that was paid");
          context.assertEquals(
              connected.receivedSoundIds().stream().filter(CHIME::equals).count(),
              1L,
              "chimes for one point");
          rig.finish(back);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void operatorsGivePointsAndResetSkillsAndARelogKeepsThem(TestContext context) {
    final GameProfile profile = profile("student");
    final ConnectedTestPlayer first = join(context, profile);
    final String give = "heistcraft skills points student 5";
    context.assertFalse(CommandRun.execute(context, 0, give).succeeded(), "Needs level 2");
    final CommandRun given = CommandRun.execute(context, OperatorGate.OP_PERMISSION_LEVEL, give);
    context.assertTrue(given.succeeded(), given.toString());
    context.assertEquals(progress(first.player()).free(), 5, "points given");
    context.assertEquals(progress(first.player()).earned(), 0, "points earned");

    context.assertEquals(
        PlayerSkills.learn(first.player(), LIGHT_FEET), Optional.empty(), "learning Light Feet");
    context.assertEquals(
        PlayerSkills.learn(first.player(), WHISTLE), Optional.empty(), "learning Whistle");
    context.assertEquals(
        PlayerPowers.use(first.player(), WHISTLE), Optional.of(NotReady.REFUSAL), "using Whistle");
    first.close();

    final ServerPlayerEntity back = join(context, profile).player();
    context.assertTrue(progress(back).owns(WHISTLE), "A relog should keep what was learned");
    final CommandRun reset =
        CommandRun.execute(
            context, OperatorGate.OP_PERMISSION_LEVEL, "heistcraft skills reset student");
    context.assertTrue(reset.succeeded(), reset.toString());
    context.assertEquals(progress(back).free(), 5, "points after a reset");
    context.assertFalse(progress(back).owns(LIGHT_FEET), "A reset should forget every skill");
    ConnectedTestPlayer.finish(context, back);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void learnedPowersFillTheBarFromTheSecondSlotAndThenMoveAsPlaced(TestContext context) {
    final ServerPlayerEntity player = join(context, profile("juggler")).player();
    PlayerSkills.givePoints(player, HeistSkills.POOL, 30);
    learn(context, player, "ghost/light_feet", "ghost/low_profile", "con/straight_face");
    context.assertTrue(bar(player).isEmpty(), "Passives should leave the bar empty");
    learn(context, player, "ghost/whistle", "ghost/listen", "ghost/slip_away");
    learn(context, player, "con/smooth_talk", "con/give_an_order");
    assertBar(
        context,
        player,
        "con/give_an_order",
        "ghost/whistle",
        "ghost/listen",
        "ghost/slip_away",
        "con/smooth_talk");
    learn(context, player, "con/light_fingers", "con/grease_a_palm");
    context.assertTrue(
        bar(player).slotOf(skill("con/grease_a_palm")).isEmpty(), "A full bar takes no more");

    context.assertEquals(
        PlayerPowers.place(player, HeistSkills.POOL, 0, WHISTLE), Optional.empty(), "a swap");
    context.assertEquals(
        PlayerPowers.clearSlot(player, HeistSkills.POOL, 2), Optional.empty(), "a cleared slot");
    assertBar(
        context,
        player,
        "ghost/whistle",
        "con/give_an_order",
        "",
        "ghost/slip_away",
        "con/smooth_talk");
    ConnectedTestPlayer.finish(context, player);
  }

  private static PowerBar bar(final ServerPlayerEntity player) {
    return PlayerPowers.bar(player, HeistSkills.POOL);
  }

  private static Identifier skill(final String path) {
    return Identifier.of("heistcraft", path);
  }

  private static void learn(
      final TestContext context, final ServerPlayerEntity player, final String... paths) {
    for (final String path : paths) {
      context.assertEquals(
          PlayerSkills.learn(player, skill(path)), Optional.empty(), "learning " + path);
    }
  }

  private static void assertBar(
      final TestContext context, final ServerPlayerEntity player, final String... paths) {
    context.assertEquals(
        bar(player).slots(),
        Stream.of(paths)
            .map(path -> path.isEmpty() ? Optional.<Identifier>empty() : Optional.of(skill(path)))
            .toList(),
        "the power bar");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theSettingsScaleExperienceAndSwitchSkillsOff(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = join(context, profile("switched")).player();
    PlayerSkills.givePoints(player, HeistSkills.POOL, 2);
    PlayerSkills.learn(player, LIGHT_FEET);
    loot(context, player, ORDINARY, DepositBoxKind.ORDINARY);

    withSkills(
        new SkillConfig(false, 100),
        () -> {
          leave(context, rig, player);
          context.assertEquals(progress(player).experience(), 0.0, "experience while off");
          context.assertTrue(PlayerSkills.active(player).isEmpty(), "No skill should work");
          context.assertTrue(progress(player).owns(LIGHT_FEET), "What was learned is kept");
          final Optional<LearnRefusal> refusal = PlayerSkills.learn(player, LIGHT_FEET);
          context.assertTrue(refusal.isPresent(), "Nothing can be learned while off");
        });
    context.assertTrue(
        PlayerSkills.active(player, LIGHT_FEET).isPresent(), "Back on, the skill works again");

    withSkills(new SkillConfig(true, 200), () -> leave(context, rig, player));
    context.assertEquals(progress(player).experience(), 100.0, "a quarter at double pay");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void learningEarnsTheTwoSkillAdvancements(TestContext context) {
    final ServerPlayerEntity player = join(context, profile("master")).player();
    PlayerSkills.givePoints(player, HeistSkills.POOL, 30);
    final Identifier ghost = Identifier.of("heistcraft", "ghost");
    final List<Identifier> inOrder =
        SkillData.of(context.getWorld()).skills().entrySet().stream()
            .filter(entry -> entry.getValue().branch().equals(ghost))
            .flatMap(entry -> everyRank(entry.getKey(), entry.getValue()))
            .toList();
    for (final Identifier skill : inOrder) {
      context.assertFalse(
          AdvancementTestSupport.earned(context, player, "master_of_the_craft"),
          "The tree is not mastered before its last rank");
      context.assertEquals(
          PlayerSkills.learn(player, skill), Optional.empty(), "learning " + skill);
      context.assertTrue(
          AdvancementTestSupport.earned(context, player, "tricks_of_the_trade"),
          "The first skill should earn Tricks Of The Trade");
    }
    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "master_of_the_craft"),
        "The last rank should earn Master Of The Craft");
    ConnectedTestPlayer.finish(context, player);
  }

  private static Stream<Identifier> everyRank(final Identifier id, final Skill skill) {
    return Stream.generate(() -> id).limit(skill.maxRank());
  }
}
