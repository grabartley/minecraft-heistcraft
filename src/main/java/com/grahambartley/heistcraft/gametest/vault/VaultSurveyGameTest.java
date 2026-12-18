package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.SurveyTarget;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultSurveyGameTest implements FabricGameTest {

  private static final String BATCH = "vault-survey";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int NEAR_CHUNKS = 2;
  private static final int FAR_CHUNKS = 6;
  private static final int SETTLE_TICKS = 3;
  private static final BlockPos STAND = new BlockPos(4, 1, 4);
  private static final int ONE_SITE_Y = 200;

  private static VaultSite siteAt(final ChunkPos start, final RegistryKey<VaultType> type) {
    final BlockPos corner = new BlockPos(start.getStartX(), ONE_SITE_Y, start.getStartZ());
    final BlockBox bounds = BlockBox.create(corner, corner.add(1, 1, 1));
    return VaultSite.fresh(start, type, bounds, List.of(bounds), corner);
  }

  private static ChunkPos chunksAway(final TestContext context, final int chunks) {
    final ChunkPos here = new ChunkPos(context.getAbsolutePos(STAND));
    return new ChunkPos(here.x + chunks, here.z);
  }

  private static ServerPlayerEntity holder(
      final TestContext context, final RegistryKey<VaultType> type) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND).player();
    final ItemStack map = new ItemStack(VaultKit.surveyMap());
    map.set(VaultKit.surveyTarget(), SurveyTarget.of(type));
    player.setStackInHand(Hand.MAIN_HAND, map);
    return player;
  }

  private static void read(final TestContext context, final ServerPlayerEntity player) {
    player.getMainHandStack().use(context.getWorld(), player, Hand.MAIN_HAND);
  }

  private static ItemStack chartOf(final ServerPlayerEntity player) {
    return player.getInventory().main.stream()
        .filter(stack -> stack.isOf(Items.FILLED_MAP))
        .findFirst()
        .orElse(ItemStack.EMPTY);
  }

  private static boolean marks(final ItemStack chart, final ChunkPos target) {
    final BlockPos centre = target.getCenterAtY(0);
    final var decorations = chart.get(DataComponentTypes.MAP_DECORATIONS);
    return decorations != null
        && decorations.decorations().values().stream()
            .anyMatch(
                mark ->
                    mark.type().equals(MapDecorationTypes.RED_X)
                        && mark.x() == centre.getX()
                        && mark.z() == centre.getZ());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSurveyMarksTheNearestVaultItsHolderHasNotRobbed(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSites sites = VaultSites.of(world);
    final ChunkPos near = chunksAway(context, NEAR_CHUNKS);
    final ChunkPos far = chunksAway(context, FAR_CHUNKS);
    final ServerPlayerEntity robbed = holder(context, VaultTypes.MINT);
    final ServerPlayerEntity fresh = holder(context, VaultTypes.MINT);
    final VaultSite nearSite = siteAt(near, VaultTypes.MINT);
    sites.put(nearSite.withRun(nearSite.run().withShare(robbed.getUuid())));
    sites.put(siteAt(far, VaultTypes.MINT));

    read(context, robbed);
    read(context, fresh);

    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(marks(chartOf(robbed), far), "A robbed vault should be skipped");
          context.assertTrue(marks(chartOf(fresh), near), "A fresh holder gets the nearest");
          context.assertTrue(
              robbed.getInventory().count(VaultKit.surveyMap()) == 0, "The survey is spent");
          context.assertTrue(
              fresh.getInventory().count(VaultKit.surveyMap()) == 0, "One survey for one chart");
          sites.remove(near.toLong());
          sites.remove(far.toLong());
          ConnectedTestPlayer.leaveWithoutFinishing(context, robbed);
          ConnectedTestPlayer.finish(context, fresh);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMapReadsOnlyItsOwnKindAndAFailedSurveyIsKept(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSites sites = VaultSites.of(world);
    final ChunkPos near = chunksAway(context, NEAR_CHUNKS);
    final ServerPlayerEntity player = holder(context, VaultTypes.CUSTOMS_HOUSE);
    sites.put(siteAt(near, VaultTypes.BANK));

    read(context, player);

    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(chartOf(player).isEmpty(), "Another kind of vault is no answer");
          context.assertTrue(
              player.getMainHandStack().isOf(VaultKit.surveyMap()), "A failed survey is kept");
          sites.remove(near.toLong());
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSurveyDroppedMidReadGivesNoChart(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSites sites = VaultSites.of(world);
    final ChunkPos near = chunksAway(context, NEAR_CHUNKS);
    final ServerPlayerEntity player = holder(context, VaultTypes.WAYSTATION);
    sites.put(siteAt(near, VaultTypes.WAYSTATION));

    read(context, player);
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);

    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(chartOf(player).isEmpty(), "Conservation: no survey, no chart");
          sites.remove(near.toLong());
          ConnectedTestPlayer.finish(context, player);
        });
  }
}
