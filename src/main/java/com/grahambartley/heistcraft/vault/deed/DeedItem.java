package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.relic.SealedDoorTool;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class DeedItem extends Item implements SealedDoorTool {

  public static final String STRUCTURE_KEY_PREFIX = "heistcraft.deed.structure.";
  private static final String TOOLTIP_KEY = "heistcraft.deed.tooltip";
  private static final String BLANK_KEY = "heistcraft.deed.tooltip.blank";
  private static final DeedConfirmations CONFIRMATIONS = new DeedConfirmations();

  public DeedItem(final Settings settings) {
    super(settings);
  }

  public static void forgetConfirmations() {
    CONFIRMATIONS.clear();
  }

  @Override
  public ActionResult useOnSealedDoor(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockHitResult hit) {
    final Optional<VaultSite> site = VaultSites.of(world).at(anchor);
    final boolean ownVault =
        site.isPresent()
            && Optional.ofNullable(held.get(VaultItems.deedRecord()))
                .filter(
                    deed ->
                        deed.site() == site.get().key()
                            && deed.dimension().equals(world.getRegistryKey().getValue()))
                .isPresent();
    final long now = world.getTime();
    final DeedRules.Verdict verdict =
        DeedRules.judge(
            ServerConfigHolder.current().vaults().deedsEnabled(),
            ownVault,
            site.filter(found -> found.run().band() == HeatBand.QUIET).isPresent(),
            site.filter(found -> CONFIRMATIONS.isConfirming(player.getUuid(), found.key(), now))
                .isPresent());
    player.sendMessage(Text.translatable(verdict.messageKey()), false);
    if (verdict == DeedRules.Verdict.ASK_TO_CONFIRM) {
      CONFIRMATIONS.ask(player.getUuid(), site.orElseThrow().key(), now);
    }
    if (verdict == DeedRules.Verdict.RETIRE) {
      CONFIRMATIONS.forget(player.getUuid());
      held.decrementUnlessCreative(1, player);
      VaultRetirement.retire(world, site.orElseThrow(), player);
      VaultEvents.DEED_USED
          .invoker()
          .onPlayerAtSite(
              world, VaultSites.of(world).byKey(site.get().key()).orElseThrow(), player);
    }
    return ActionResult.SUCCESS;
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    final DeedRecord deed = stack.get(VaultItems.deedRecord());
    lines.add(
        (deed == null
                ? Text.translatable(BLANK_KEY)
                : Text.translatable(
                    TOOLTIP_KEY,
                    Text.translatable(STRUCTURE_KEY_PREFIX + VaultTypes.name(deed.type())),
                    deed.entrance().getX(),
                    deed.entrance().getZ()))
            .formatted(Formatting.GRAY));
  }
}
