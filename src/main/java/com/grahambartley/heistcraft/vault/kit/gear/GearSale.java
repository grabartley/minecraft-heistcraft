package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import java.util.Arrays;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum GearSale {
  HEIST_MASK(1, 4, 1, Needs.NOTHING),
  CROWBAR(1, 4, 1, Needs.NOTHING),
  NOISEMAKER(1, 4, 4, Needs.NOTHING),
  COSH(1, 4, 1, Needs.NOTHING),
  WAX_TABLET(2, 6, 1, Needs.NOTHING),
  THROWING_KNIFE(2, 6, 8, Needs.NOTHING),
  TRANQUILLISER_PISTOL(2, 10, 1, Needs.GUNS),
  BREACHING_CHARGE(3, 6, 1, Needs.NOTHING),
  CALTROPS(3, 6, 8, Needs.NOTHING),
  WIRE_KIT(3, 6, 1, Needs.NOTHING),
  FIBRE_WIRE(3, 14, 1, Needs.NOTHING),
  FLARE_GUN(1, 4, 1, Needs.GUNS),
  PAINT_MARKER(2, 6, 1, Needs.GUNS),
  REDSTONE_JAMMER(3, 14, 1, Needs.GUNS),
  NET_LAUNCHER(4, 18, 1, Needs.GUNS),
  HARPOON_GUN(4, 18, 1, Needs.GUNS),
  GAS_LAUNCHER(4, 18, 1, Needs.GUNS),
  BLUEPRINT(1, 2, 1, Needs.VAULTS);

  private enum Needs {
    NOTHING,
    VAULTS,
    GUNS
  }

  public static final int STOCK = 4;

  private final int fenceLevel;
  private final int emeralds;
  private final int count;
  private final Needs needs;

  GearSale(final int fenceLevel, final int emeralds, final int count, final Needs needs) {
    this.fenceLevel = fenceLevel;
    this.emeralds = emeralds;
    this.count = count;
    this.needs = needs;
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
      case COSH -> StealthWeapons.cosh();
      case THROWING_KNIFE -> StealthWeapons.throwingKnife();
      case TRANQUILLISER_PISTOL -> StealthWeapons.tranquilliserPistol();
      case FIBRE_WIRE -> StealthWeapons.fibreWire();
      case FLARE_GUN -> Gunsmithing.gun(Firearm.FLARE_GUN);
      case PAINT_MARKER -> Gunsmithing.gun(Firearm.PAINT_MARKER);
      case REDSTONE_JAMMER -> Gunsmithing.gun(Firearm.REDSTONE_JAMMER);
      case NET_LAUNCHER -> Gunsmithing.gun(Firearm.NET_LAUNCHER);
      case HARPOON_GUN -> Gunsmithing.gun(Firearm.HARPOON_GUN);
      case GAS_LAUNCHER -> Gunsmithing.gun(Firearm.GAS_LAUNCHER);
      case WAX_TABLET -> HeistGear.waxTablet();
      case BREACHING_CHARGE -> HeistGear.breachingCharge();
      case CALTROPS -> HeistGear.caltrops();
      case WIRE_KIT -> HeistGear.wireKit();
      case BLUEPRINT -> Blueprints.blueprint();
    };
  }

  public boolean isSold(final VaultConfig vaults, final GunConfig guns) {
    return switch (needs) {
      case NOTHING -> true;
      case VAULTS -> vaults.vaultsEnabled();
      case GUNS -> guns.gunsEnabled();
    };
  }

  public ItemStack stack() {
    return new ItemStack(item(), count);
  }

  public static boolean sells(final ItemStack stack) {
    return Arrays.stream(values()).anyMatch(sale -> stack.isOf(sale.item()));
  }
}
