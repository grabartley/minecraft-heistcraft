package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class HeistGear {

  public static final int UNIFORM_ARMOUR = 3;
  public static final int UNIFORM_DURABILITY = 120;
  public static final int MASK_ARMOUR = 1;
  public static final int MASK_DURABILITY = 55;
  public static final int CROWBAR_DURABILITY = 250;
  public static final int GRAPPLING_HOOK_USES = 64;
  public static final int WIRE_KIT_USES = 64;
  private static final int CLOTH_ENCHANTABILITY = 15;
  private static final int THROWN_TRACKING_RANGE = 4;
  private static final int THROWN_UPDATE_RATE = 10;

  private static RegistryEntry<ArmorMaterial> uniformMaterial;
  private static RegistryEntry<ArmorMaterial> maskMaterial;
  private static Item noisemaker;
  private static Item uniform;
  private static Item heistMask;
  private static Item crowbar;
  private static Item grapplingHook;
  private static Item breachingCharge;
  private static Item caltrops;
  private static Item chestRig;
  private static Item saddlebags;
  private static Item waxTablet;
  private static Item wireKit;
  private static EntityType<NoisemakerEntity> noisemakerEntity;
  private static EntityType<ThrownCaltropsEntity> thrownCaltropsEntity;
  private static EntityType<CaltropsEntity> caltropsEntity;
  private static EntityType<GrappleHookEntity> grappleHookEntity;
  private static EntityType<BreachingChargeEntity> breachingChargeEntity;
  private static SpecialRecipeSerializer<HeistMaskRecipe> heistMaskRecipe;

  private HeistGear() {}

  public static synchronized void register() {
    if (noisemaker != null) {
      return;
    }
    uniformMaterial =
        material("counting_order_uniform", ArmorItem.Type.CHESTPLATE, UNIFORM_ARMOUR, false);
    maskMaterial = material("heist_mask", ArmorItem.Type.HELMET, MASK_ARMOUR, true);
    noisemakerEntity = thrown("noisemaker", NoisemakerEntity::new);
    thrownCaltropsEntity = thrown("thrown_caltrops", ThrownCaltropsEntity::new);
    caltropsEntity =
        entity(
            "caltrops",
            EntityType.Builder.<CaltropsEntity>create(CaltropsEntity::new, SpawnGroup.MISC)
                .dimensions(0.5f, 0.15f)
                .maxTrackingRange(8)
                .trackingTickInterval(20));
    grappleHookEntity =
        entity(
            "grapple_hook",
            EntityType.Builder.<GrappleHookEntity>create(GrappleHookEntity::new, SpawnGroup.MISC)
                .dimensions(0.25f, 0.25f)
                .disableSaving()
                .maxTrackingRange(8)
                .trackingTickInterval(1));
    breachingChargeEntity =
        entity(
            "breaching_charge",
            EntityType.Builder.<BreachingChargeEntity>create(
                    BreachingChargeEntity::new, SpawnGroup.MISC)
                .dimensions(0.5f, 0.5f)
                .makeFireImmune()
                .maxTrackingRange(10)
                .trackingTickInterval(10));
    noisemaker =
        item(
            "noisemaker",
            new ThrownGearItem(new Item.Settings().maxCount(16), NoisemakerEntity::new));
    uniform =
        item(
            "counting_order_uniform",
            new ArmorItem(
                uniformMaterial,
                ArmorItem.Type.CHESTPLATE,
                new Item.Settings().maxDamage(UNIFORM_DURABILITY).rarity(Rarity.UNCOMMON)));
    heistMask =
        item(
            "heist_mask",
            new ArmorItem(
                maskMaterial,
                ArmorItem.Type.HELMET,
                new Item.Settings().maxDamage(MASK_DURABILITY)));
    crowbar =
        item(
            "crowbar",
            new CrowbarItem(
                new Item.Settings()
                    .maxDamage(CROWBAR_DURABILITY)
                    .attributeModifiers(CrowbarItem.strikes())));
    grapplingHook =
        item(
            "grappling_hook",
            new GrapplingHookItem(new Item.Settings().maxDamage(GRAPPLING_HOOK_USES)));
    breachingCharge =
        item("breaching_charge", new BreachingChargeItem(new Item.Settings().maxCount(16)));
    caltrops = item("caltrops", new ThrownGearItem(new Item.Settings(), ThrownCaltropsEntity::new));
    chestRig = item("chest_rig", new ChestRigItem(new Item.Settings().maxCount(1)));
    saddlebags = item("saddlebags", new Item(new Item.Settings().maxCount(1)));
    waxTablet = item("wax_tablet", new Item(new Item.Settings().maxCount(16)));
    wireKit = item("wire_kit", new Item(new Item.Settings().maxDamage(WIRE_KIT_USES)));
    heistMaskRecipe =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            id("heist_mask"),
            new SpecialRecipeSerializer<>(HeistMaskRecipe::new));
  }

  public static void registerBehaviour() {
    CrowbarItem.register();
    Saddlebags.register();
  }

  public static List<Item> all() {
    return List.of(
        noisemaker(),
        uniform(),
        heistMask(),
        crowbar(),
        grapplingHook(),
        breachingCharge(),
        caltrops(),
        chestRig(),
        saddlebags(),
        waxTablet(),
        wireKit());
  }

  private static RegistryEntry<ArmorMaterial> material(
      final String name, final ArmorItem.Type slot, final int armour, final boolean dyeable) {
    final Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
    for (final ArmorItem.Type type : ArmorItem.Type.values()) {
      defense.put(type, type == slot ? armour : 0);
    }
    return Registry.registerReference(
        Registries.ARMOR_MATERIAL,
        id(name),
        new ArmorMaterial(
            defense,
            CLOTH_ENCHANTABILITY,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            () -> Ingredient.EMPTY,
            dyeable
                ? List.of(
                    new ArmorMaterial.Layer(id(name), "", true),
                    new ArmorMaterial.Layer(id(name), "_overlay", false))
                : List.of(new ArmorMaterial.Layer(id(name))),
            0.0f,
            0.0f));
  }

  private static <T extends Entity> EntityType<T> thrown(
      final String name, final EntityType.EntityFactory<T> factory) {
    return entity(
        name,
        EntityType.Builder.create(factory, SpawnGroup.MISC)
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(THROWN_TRACKING_RANGE)
            .trackingTickInterval(THROWN_UPDATE_RATE));
  }

  private static <T extends Entity> EntityType<T> entity(
      final String name, final EntityType.Builder<T> builder) {
    return Registry.register(Registries.ENTITY_TYPE, id(name), builder.build(name));
  }

  private static <T extends Item> T item(final String name, final T item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  public static Item noisemaker() {
    return require(noisemaker);
  }

  public static Item uniform() {
    return require(uniform);
  }

  public static Item heistMask() {
    return require(heistMask);
  }

  public static Item crowbar() {
    return require(crowbar);
  }

  public static Item grapplingHook() {
    return require(grapplingHook);
  }

  public static Item breachingCharge() {
    return require(breachingCharge);
  }

  public static Item caltrops() {
    return require(caltrops);
  }

  public static Item chestRig() {
    return require(chestRig);
  }

  public static Item saddlebags() {
    return require(saddlebags);
  }

  public static Item waxTablet() {
    return require(waxTablet);
  }

  public static Item wireKit() {
    return require(wireKit);
  }

  public static EntityType<NoisemakerEntity> noisemakerEntity() {
    return require(noisemakerEntity);
  }

  public static EntityType<ThrownCaltropsEntity> thrownCaltropsEntity() {
    return require(thrownCaltropsEntity);
  }

  public static EntityType<CaltropsEntity> caltropsEntity() {
    return require(caltropsEntity);
  }

  public static EntityType<GrappleHookEntity> grappleHookEntity() {
    return require(grappleHookEntity);
  }

  public static EntityType<BreachingChargeEntity> breachingChargeEntity() {
    return require(breachingChargeEntity);
  }

  public static SpecialRecipeSerializer<HeistMaskRecipe> heistMaskRecipe() {
    return require(heistMaskRecipe);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The heist gear is not registered yet");
    }
    return value;
  }
}
