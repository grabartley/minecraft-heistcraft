package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.AdvancementConfig;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Identifier;

public final class AdvancementExperienceGameTest implements FabricGameTest {

  private static final String BATCH = "advancement-experience";
  private static final int TICK_LIMIT = 20;
  private static final AdvancementConfig CUSTOM = new AdvancementConfig(7, 13);

  private record Earning(String path, AdvancementConfig config, int experience) {}

  private static List<Earning> earnings() {
    return List.of(
        new Earning("go_big_or_go_home", AdvancementConfig.DEFAULT, 50),
        new Earning("nerves_of_steel", AdvancementConfig.DEFAULT, 100),
        new Earning("it_fits", AdvancementConfig.DEFAULT, 0),
        new Earning("go_big_or_go_home", CUSTOM, 7),
        new Earning("nerves_of_steel", CUSTOM, 13),
        new Earning("go_big_or_go_home", new AdvancementConfig(0, 0), 0),
        new Earning("nerves_of_steel", new AdvancementConfig(0, 0), 0));
  }

  @CustomTestProvider
  public Collection<TestFunction> earningPaysWhatTheSettingsSay() {
    return earnings().stream()
        .map(
            earning ->
                new TestFunction(
                    BATCH,
                    "advancementexperiencegametest."
                        + earning.path()
                        + "."
                        + earning.config().goalXp()
                        + "."
                        + earning.experience(),
                    FabricGameTest.EMPTY_STRUCTURE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> earningPays(context, earning)))
        .toList();
  }

  private void earningPays(final TestContext context, final Earning earning) {
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).player();
    final int before = player.totalExperience;

    AdvancementTestSupport.withExperience(
        earning.config(),
        () ->
            AdvancementTestSupport.earn(
                player, AdvancementTestSupport.entry(context, earning.path())));

    context.assertEquals(
        before + earning.experience(), player.totalExperience, "Experience paid for " + earning);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void earningTwiceNeverPaysTwice(TestContext context) {
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).player();
    final AdvancementEntry goal = AdvancementTestSupport.entry(context, "heavy_metal");
    final int before = player.totalExperience;

    AdvancementTestSupport.earn(player, goal);
    AdvancementTestSupport.earn(player, goal);

    context.assertEquals(
        before + AdvancementConfig.DEFAULT_GOAL_XP,
        player.totalExperience,
        "A goal should pay once");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anotherModsGoalPaysNothingFromTheseSettings(TestContext context) {
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).player();
    final int before = player.totalExperience;

    AdvancementTestSupport.earn(
        player,
        AdvancementTestSupport.vanillaOrModEntry(
            context, Identifier.ofVanilla("end/respawn_dragon")));

    context.assertEquals(
        before, player.totalExperience, "The listener should only pay for this mod's advancements");
    ConnectedTestPlayer.finish(context, player);
  }
}
