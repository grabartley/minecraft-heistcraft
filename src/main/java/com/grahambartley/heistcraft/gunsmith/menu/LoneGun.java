package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunItem;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public record LoneGun(ItemStack gun) {

  public static Optional<LoneGun> in(final List<ItemStack> grid) {
    final List<ItemStack> filled = grid.stream().filter(stack -> !stack.isEmpty()).toList();
    return filled.size() == 1 && filled.getFirst().getItem() instanceof GunItem
        ? Optional.of(new LoneGun(filled.getFirst()))
        : Optional.empty();
  }

  public List<BenchChoice> mods(final World world) {
    final Map<String, ItemStack> fitted = FittedMods.list(gun);
    if (fitted.isEmpty()) {
      return List.of();
    }
    return choices(slots(world, fitted), fitted);
  }

  public ItemStack takeOff(final PlayerEntity player, final int button) {
    final List<String> slots = slots(player.getWorld(), FittedMods.list(gun));
    return button >= 0 && button < slots.size()
        ? FittedMods.takeOff(player, gun, slots.get(button))
        : ItemStack.EMPTY;
  }

  static List<BenchChoice> choices(final List<String> slots, final Map<String, ItemStack> fitted) {
    return fitted.entrySet().stream()
        .map(mod -> new BenchChoice(slots.indexOf(mod.getKey()), mod.getValue()))
        .toList();
  }

  private List<String> slots(final World world, final Map<String, ItemStack> fitted) {
    final Set<String> slots = new TreeSet<>(fitted.keySet());
    GunInfo.of(world, gun).map(GunInfo::modSlots).ifPresent(slots::addAll);
    return List.copyOf(slots);
  }
}
