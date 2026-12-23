package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.stream.Stream;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class HeavyLoot {

  public static final String NEEDS_BAG_KEY = "heistcraft.loot_bag.needed";
  public static final String BAG_FULL_KEY = "heistcraft.loot_bag.full";

  private HeavyLoot() {}

  public static boolean needsBagAt(
      final BlockPos place, final PlayerEntity player, final ItemStack stack) {
    return player.getWorld() instanceof ServerWorld world
        && !player.isInCreativeMode()
        && !stack.isEmpty()
        && BagLoad.isHeavy(LootWeights.each(world.getRegistryManager(), stack))
        && VaultSites.of(world).activeAt(place).isPresent();
  }

  static boolean needsBagHere(final PlayerEntity player, final ItemStack stack) {
    return needsBagAt(player.getBlockPos(), player, stack);
  }

  static boolean keepsIn(final ItemStack bag, final PlayerEntity player) {
    final boolean keeps =
        ItemStore.contents(bag).stream()
            .findFirst()
            .filter(next -> needsBagHere(player, next))
            .isPresent();
    if (keeps) {
      player.sendMessage(Text.translatable(NEEDS_BAG_KEY), true);
    }
    return keeps;
  }

  public static int stow(final PlayerEntity player, final ItemStack cursor, final ItemStack stack) {
    final int before = stack.getCount();
    final ItemStore store = LootBags.store(player.getWorld().getRegistryManager());
    bags(player, cursor).forEach(bag -> store.put(bag, stack));
    return before - stack.getCount();
  }

  public static void explain(final PlayerEntity player, final ItemStack cursor) {
    player.sendMessage(
        Text.translatable(
            bags(player, cursor).findAny().isPresent() ? BAG_FULL_KEY : NEEDS_BAG_KEY),
        true);
  }

  private static Stream<ItemStack> bags(final PlayerEntity player, final ItemStack cursor) {
    return Stream.concat(Stream.of(cursor).filter(LootBags::isBag), LootBags.carriedBy(player));
  }
}
