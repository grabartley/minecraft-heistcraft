package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.advancement.VaultAdvancements;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.ComponentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class VaultKit {

  private static final int ROPE_CUTTER_USES = 24;
  private static final float DRILL_HARDNESS = 3.0f;
  private static final float DRILL_RESISTANCE = 6.0f;

  private static ComponentType<SurveyTarget> surveyTarget;
  private static SurveyMapItem surveyMap;
  private static Item stethoscope;
  private static Item ropeCutters;
  private static ThermalDrillItem thermalDrill;
  private static ThermalDrillBlock drillBlock;
  private static BlockEntityType<ThermalDrillBlockEntity> drillBlockEntity;

  private VaultKit() {}

  public static synchronized void register() {
    if (surveyMap != null) {
      return;
    }
    surveyTarget =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("survey_target"),
            ComponentType.<SurveyTarget>builder()
                .codec(SurveyTarget.CODEC)
                .packetCodec(PacketCodecs.codec(SurveyTarget.CODEC))
                .build());
    surveyMap =
        item(
            "survey_map",
            new SurveyMapItem(
                new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.UNCOMMON)
                    .component(surveyTarget, SurveyTarget.of(VaultTypes.WAYSTATION))));
    stethoscope = item("stethoscope", new Item(new Item.Settings().maxCount(1)));
    ropeCutters = item("rope_cutters", new Item(new Item.Settings().maxDamage(ROPE_CUTTER_USES)));
    thermalDrill =
        item(
            "thermal_drill",
            new ThermalDrillItem(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)));
    drillBlock =
        Registry.register(
            Registries.BLOCK,
            id("thermal_drill"),
            new ThermalDrillBlock(
                AbstractBlock.Settings.create()
                    .mapColor(MapColor.IRON_GRAY)
                    .strength(DRILL_HARDNESS, DRILL_RESISTANCE)
                    .requiresTool()
                    .sounds(BlockSoundGroup.METAL)
                    .nonOpaque()
                    .pistonBehavior(PistonBehavior.BLOCK)));
    drillBlockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            id("thermal_drill"),
            BlockEntityType.Builder.create(ThermalDrillBlockEntity::new, drillBlock).build());
  }

  public static void registerBehaviour() {
    Stethoscope.register();
    RopeCutting.register();
    SurveyJobs.register();
    VaultAdvancements.register();
  }

  private static <T extends Item> T item(final String name, final T item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  public static ComponentType<SurveyTarget> surveyTarget() {
    return require(surveyTarget);
  }

  public static SurveyMapItem surveyMap() {
    return require(surveyMap);
  }

  public static Item stethoscope() {
    return require(stethoscope);
  }

  public static Item ropeCutters() {
    return require(ropeCutters);
  }

  public static ThermalDrillItem thermalDrill() {
    return require(thermalDrill);
  }

  public static ThermalDrillBlock drillBlock() {
    return require(drillBlock);
  }

  public static BlockEntityType<ThermalDrillBlockEntity> drillBlockEntity() {
    return require(drillBlockEntity);
  }

  public static Item item(final KitItem kind) {
    return switch (kind) {
      case SURVEY_MAP -> surveyMap();
      case STETHOSCOPE -> stethoscope();
      case ROPE_CUTTERS -> ropeCutters();
      case THERMAL_DRILL -> thermalDrill();
      case STEEL_PICK -> LockItems.steelPick();
      case MASTER_PICK -> LockItems.masterPick();
      case HEIST_GEAR ->
          throw new IllegalArgumentException("Heist gear is several items: read GearSale instead");
    };
  }

  public static List<Item> all() {
    return List.of(surveyMap(), stethoscope(), ropeCutters(), thermalDrill());
  }

  public static boolean isKit(final ItemStack stack) {
    return GearSale.sells(stack)
        || Arrays.stream(KitItem.values())
            .filter(kind -> kind != KitItem.HEIST_GEAR)
            .anyMatch(kind -> stack.isOf(item(kind)));
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The heist kit is not registered yet");
    }
    return value;
  }
}
