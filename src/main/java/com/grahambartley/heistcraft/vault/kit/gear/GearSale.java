package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.plan.Blueprints;
import java.util.Arrays;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum GearSale {
  HEIST_MASK(1, 4, 1, false),
  CROWBAR(1, 4, 1, false),
  NOISEMAKER(1, 4, 4, false),
  WAX_TABLET(2, 6, 1, false),
  BREACHING_CHARGE(3, 6, 1, false),
  CALTROPS(3, 6, 8, false),
  WIRE_KIT(3, 6, 1, false),
  BLUEPRINT(1, 2, 1, true);

  public static final int STOCK = 4;

  private final int fenceLevel;
  private final int emeralds;
  private final int count;
  private final boolean needsVaults;

  GearSale(final int fenceLevel, final int emeralds, final int count, final boolean needsVaults) {
    this.fenceLevel = fenceLevel;
    this.emeralds = emeralds;
    this.count = count;
    this.needsVaults = needsVaults;
  }

  public int fenceLevel() {
    return fenceLevel;
  }

  public int emeralds() {
    return emeralds;
  }

  public int count() {
    return count;
  }

  public Item item() {
    return switch (this) {
      case HEIST_MASK -> HeistGear.heistMask();
      case CROWBAR -> HeistGear.crowbar();
      case NOISEMAKER -> HeistGear.noisemaker();
      case WAX_TABLET -> HeistGear.waxTablet();
      case BREACHING_CHARGE -> HeistGear.breachingCharge();
      case CALTROPS -> HeistGear.caltrops();
      case WIRE_KIT -> HeistGear.wireKit();
      case BLUEPRINT -> Blueprints.blueprint();
    };
  }

  public boolean needsVaults() {
    return needsVaults;
  }

  public ItemStack stack() {
    return new ItemStack(item(), count);
  }

  public static boolean sells(final ItemStack stack) {
    return Arrays.stream(values()).anyMatch(sale -> stack.isOf(sale.item()));
  }
}
