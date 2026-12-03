package com.grahambartley.heistcraft.fence;

import com.google.common.collect.ImmutableSet;
import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerProfession;

public final class Fences {

  private static final float LEDGER_STRENGTH = 2.5f;
  private static final int KEEPS_HIS_JOB_EXPERIENCE = 1;
  private static final int LEATHER_DURABILITY = 5;

  private static Block ledger;
  private static Item ledgerItem;
  private static VillagerProfession profession;
  private static Item lockOil;
  private static Item softBoots;
  private static Item manacles;
  private static Item signet;

  private Fences() {}

  public static synchronized void register() {
    if (ledger != null) {
      return;
    }
    ledger =
        Registry.register(
            Registries.BLOCK,
            id("fence_ledger"),
            new FenceLedgerBlock(
                AbstractBlock.Settings.create()
                    .mapColor(MapColor.SPRUCE_BROWN)
                    .strength(LEDGER_STRENGTH)
                    .sounds(BlockSoundGroup.WOOD)
                    .dropsNothing()
                    .nonOpaque()));
    ledgerItem =
        Registry.register(
            Registries.ITEM, id("fence_ledger"), new BlockItem(ledger, new Item.Settings()));
    profession =
        Registry.register(
            Registries.VILLAGER_PROFESSION,
            id("fence"),
            new VillagerProfession(
                id("fence").toString(),
                entry -> false,
                entry -> false,
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.ENTITY_VILLAGER_WORK_CARTOGRAPHER));
    lockOil = item("lock_oil", new Item(new Item.Settings().maxCount(4).rarity(Rarity.UNCOMMON)));
    softBoots =
        item(
            "soft_boots",
            new ArmorItem(
                ArmorMaterials.LEATHER,
                ArmorItem.Type.BOOTS,
                new Item.Settings()
                    .maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(LEATHER_DURABILITY))
                    .rarity(Rarity.UNCOMMON)));
    manacles = item("manacles", new ManaclesItem(new Item.Settings().maxCount(4)));
    signet = item("fence_signet", new Item(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));
  }

  public static VillagerEntity spawnAt(final ServerWorld world, final BlockPos pos) {
    final VillagerEntity fence = EntityType.VILLAGER.create(world);
    if (fence == null) {
      throw new IllegalStateException("A villager should always be creatable");
    }
    fence.refreshPositionAndAngles(pos, 0.0f, 0.0f);
    fence.initialize(world, world.getLocalDifficulty(pos), SpawnReason.STRUCTURE, null);
    fence.setVillagerData(fence.getVillagerData().withProfession(profession()));
    fence.setExperience(KEEPS_HIS_JOB_EXPERIENCE);
    fence.setPersistent();
    world.spawnEntityAndPassengers(fence);
    return fence;
  }

  public static List<Item> items() {
    return List.of(ledgerItem(), lockOil(), softBoots(), manacles(), signet());
  }

  public static boolean isFence(final VillagerEntity villager) {
    return villager.getVillagerData().getProfession() == profession();
  }

  public static Block ledger() {
    return require(ledger);
  }

  public static Item ledgerItem() {
    return require(ledgerItem);
  }

  public static VillagerProfession profession() {
    return require(profession);
  }

  public static Item lockOil() {
    return require(lockOil);
  }

  public static Item softBoots() {
    return require(softBoots);
  }

  public static Item manacles() {
    return require(manacles);
  }

  public static Item signet() {
    return require(signet);
  }

  private static Item item(final String name, final Item item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The Fence is not registered yet");
    }
    return value;
  }
}
