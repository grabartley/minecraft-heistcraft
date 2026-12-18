package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class BlueprintItem extends Item {

  private static final int CHECK_EVERY_TICKS = 20;

  public BlueprintItem(final Settings settings) {
    super(settings);
  }

  public static BlueprintRecord recordOf(final ItemStack stack) {
    return stack.getOrDefault(Blueprints.record(), BlueprintRecord.BLANK);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity player, final Hand hand) {
    final ItemStack stack = player.getStackInHand(hand);
    if (world instanceof ServerWorld server) {
      refresh(server.getServer(), stack);
      if (restart(server.getServer(), stack)) {
        player.sendMessage(BlueprintText.restarted(), true);
      }
    } else if (!recordOf(stack).outOfDate()) {
      BlueprintViewer.installed().open(hand);
    }
    return TypedActionResult.success(stack, world.isClient);
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    if (world instanceof ServerWorld server && server.getTime() % CHECK_EVERY_TICKS == 0) {
      refresh(server.getServer(), stack);
    }
  }

  public static void refresh(final MinecraftServer server, final ItemStack stack) {
    final BlueprintRecord record = recordOf(stack);
    siteOf(server, record)
        .map(site -> record.checkedAgainst(site.runs()))
        .filter(checked -> !checked.equals(record))
        .ifPresent(checked -> stack.set(Blueprints.record(), checked));
  }

  private static boolean restart(final MinecraftServer server, final ItemStack stack) {
    final BlueprintRecord record = recordOf(stack);
    if (!record.outOfDate()) {
      return false;
    }
    final Optional<VaultSite> site = siteOf(server, record);
    site.ifPresent(found -> stack.set(Blueprints.record(), record.restartedOn(found.runs())));
    return site.isPresent();
  }

  static Optional<VaultSite> siteOf(final MinecraftServer server, final BlueprintRecord record) {
    return record
        .binding()
        .flatMap(
            binding ->
                Optional.ofNullable(server.getWorld(binding.site().dimension()))
                    .flatMap(world -> VaultSites.of(world).byKey(binding.site().key())));
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    final BlueprintRecord record = recordOf(stack);
    if (record.binding().isEmpty()) {
      tooltip.add(BlueprintText.unbound().copy().formatted(Formatting.GRAY));
      return;
    }
    tooltip.add(BlueprintText.structure(record.binding().get()).copy().formatted(Formatting.GOLD));
    if (record.outOfDate()) {
      tooltip.add(BlueprintText.outOfDate());
    }
    tooltip.add(BlueprintText.roomsCased(record.rooms().size()).copy().formatted(Formatting.GRAY));
    if (!record.routes().isEmpty()) {
      tooltip.add(
          BlueprintText.guardsMarked(record.routes().size()).copy().formatted(Formatting.GRAY));
    }
  }
}
