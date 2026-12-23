package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class StealthWeapons {

  public static final int COSH_DURABILITY = 200;
  public static final int KNIFE_STACK = 8;
  public static final int WIRE_USES = 32;
  public static final String COSH_NAME = "cosh";
  public static final String KNIFE_NAME = "throwing_knife";
  public static final String WIRE_NAME = "fibre_wire";
  public static final RegistryKey<DamageType> THROWN_KNIFE = damage("thrown_knife");
  public static final RegistryKey<DamageType> GARROTTED = damage("garrotted");
  private static final int TRACKING_RANGE = 8;

  private static volatile Item cosh;
  private static volatile Item throwingKnife;
  private static volatile Item fibreWire;
  private static volatile EntityType<ThrowingKnifeEntity> throwingKnifeEntity;

  private StealthWeapons() {}

  public static synchronized void register() {
    if (cosh != null) {
      return;
    }
    throwingKnifeEntity =
        Registry.register(
            Registries.ENTITY_TYPE,
            id(KNIFE_NAME),
            EntityType.Builder.<ThrowingKnifeEntity>create(
                    ThrowingKnifeEntity::new, SpawnGroup.MISC)
                .dimensions(0.25f, 0.25f)
                .maxTrackingRange(TRACKING_RANGE)
                .trackingTickInterval(1)
                .build(KNIFE_NAME));
    throwingKnife =
        item(KNIFE_NAME, new ThrowingKnifeItem(new Item.Settings().maxCount(KNIFE_STACK)));
    fibreWire = item(WIRE_NAME, new FibreWireItem(new Item.Settings().maxDamage(WIRE_USES)));
    cosh = item(COSH_NAME, new CoshItem(new Item.Settings().maxDamage(COSH_DURABILITY)));
  }

  public static void registerBehaviour() {
    Unaware.register();
    SleepDarts.register();
    CoshItem.register();
    Garrotting.register();
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> Hush.clear());
  }

  public static List<Item> all() {
    return List.of(cosh(), throwingKnife(), fibreWire());
  }

  public static Item cosh() {
    return require(cosh);
  }

  public static Item throwingKnife() {
    return require(throwingKnife);
  }

  public static Item fibreWire() {
    return require(fibreWire);
  }

  public static Item tranquilliserPistol() {
    return Gunsmithing.gun(Firearm.TRANQUILLISER_PISTOL);
  }

  public static EntityType<ThrowingKnifeEntity> throwingKnifeEntity() {
    return require(throwingKnifeEntity);
  }

  static boolean needsUnawareTarget(final ItemStack stack) {
    return stack.isOf(cosh()) || stack.isOf(throwingKnife()) || stack.isOf(fibreWire());
  }

  private static RegistryKey<DamageType> damage(final String name) {
    return RegistryKey.of(RegistryKeys.DAMAGE_TYPE, id(name));
  }

  private static Item item(final String name, final Item item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The stealth weapons are not registered yet");
    }
    return value;
  }
}
