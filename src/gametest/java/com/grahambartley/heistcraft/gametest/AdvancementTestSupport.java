package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class AdvancementTestSupport {

  private AdvancementTestSupport() {}

  public static AdvancementEntry entry(final TestContext context, final String path) {
    return vanillaOrModEntry(context, Identifier.of(HeistCraft.MOD_ID, path));
  }

  public static AdvancementEntry vanillaOrModEntry(final TestContext context, final Identifier id) {
    final AdvancementEntry entry = context.getWorld().getServer().getAdvancementLoader().get(id);
    if (entry == null) {
      throw new IllegalStateException("Missing advancement " + id);
    }
    return entry;
  }

  public static AdvancementProgress progress(
      final TestContext context, final ServerPlayerEntity player, final String path) {
    return player.getAdvancementTracker().getProgress(entry(context, path));
  }

  public static boolean earned(
      final TestContext context, final ServerPlayerEntity player, final String path) {
    return progress(context, player, path).isDone();
  }

  public static void earn(final ServerPlayerEntity player, final AdvancementEntry entry) {
    for (final String criterion : entry.value().criteria().keySet()) {
      player.getAdvancementTracker().grantCriterion(entry, criterion);
    }
  }

  public static ServerPlayerEntity survivorAt(final TestContext context, final BlockPos where) {
    context.setBlockState(where.down(), Blocks.STONE);
    return ConnectedTestPlayer.join(context).standingAt(context, where).inSurvival().player();
  }

  public static void leave(final TestContext context, final ServerPlayerEntity player) {
    context.getWorld().getServer().getPlayerManager().remove(player);
  }

  public static void withExperience(final AdvancementConfig advancements, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withAdvancements(advancements));
      body.run();
    } finally {
      service.update(original);
    }
  }
}
