package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.vault.kit.SurveyJobs;
import com.grahambartley.heistcraft.vault.kit.SurveyTarget;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class HideoutSurveyGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LONG = 200_000;
  private static final BlockPos STAND = new BlockPos(4, 1, 4);

  @GameTest(templateName = TEMPLATE, batchId = "hideout-survey", tickLimit = LONG)
  public void aHideoutSurveySkipsVillagesWithoutAHideoutAndIsKept(TestContext context) {
    final TestSettings.Restore settings =
        TestSettings.of(VaultConfig.VAULTS_ENABLED, true)
            .and(FenceConfig.FENCE_ENABLED, true)
            .and(FenceConfig.HIDEOUT_CHANCE, 0)
            .apply(context.getWorld());
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND).player();
    final ItemStack map = new ItemStack(VaultKit.surveyMap());
    map.set(VaultKit.surveyTarget(), SurveyTarget.HIDEOUT);
    player.setStackInHand(Hand.MAIN_HAND, map);
    player.getMainHandStack().use(context.getWorld(), player, Hand.MAIN_HAND);

    context.runAtEveryTick(
        () -> {
          if (!SurveyJobs.isReading(player)) {
            context.assertTrue(
                player.getInventory().main.stream().noneMatch(s -> s.isOf(Items.FILLED_MAP)),
                "No hideout means no chart");
            context.assertTrue(
                player.getMainHandStack().isOf(VaultKit.surveyMap()), "A failed survey is kept");
            settings.close();
            ConnectedTestPlayer.finish(context, player);
          }
        });
  }
}
