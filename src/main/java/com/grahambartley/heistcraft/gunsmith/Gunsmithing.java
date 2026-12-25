package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.shared.guns.api.GunItem;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class Gunsmithing {

  public static final String BENCH_NAME = "gunsmith_bench";
  public static final Identifier BENCH_ID = id(BENCH_NAME);
  public static final Identifier RECIPE_ID = id("gunsmithing");
  public static final String SPEEDLOADER_NAME = "speedloader";
  public static final String GUN_OIL_NAME = "gun_oil";
  public static final float STRENGTH = 2.5f;
  public static final int ROUND_STACK = 64;
  public static final int SPEEDLOADER_STACK = 16;
  public static final int GUN_OIL_USES = 16;

  private static volatile GunsmithBenchBlock bench;
  private static volatile Item benchItem;
  private static volatile Item speedloader;
  private static volatile Item gunOil;
  private static volatile RecipeType<GunsmithingRecipe> recipeType;
  private static volatile RecipeSerializer<GunsmithingRecipe> recipeSerializer;
  private static final Map<GunPart, Item> PARTS = new EnumMap<>(GunPart.class);
  private static final Map<Firearm, Item> GUNS = new EnumMap<>(Firearm.class);
  private static final Map<Round, Item> ROUNDS = new EnumMap<>(Round.class);
  private static final Map<GunMod, Item> MODS = new EnumMap<>(GunMod.class);

  private static volatile Set<Item> forGuns;

  private Gunsmithing() {}

  public static synchronized void register() {
    if (bench != null) {
      return;
    }
    bench = Registry.register(Registries.BLOCK, BENCH_ID, new GunsmithBenchBlock(settings()));
    benchItem =
        Registry.register(Registries.ITEM, BENCH_ID, new BlockItem(bench, new Item.Settings()));
    for (final GunPart part : GunPart.values()) {
      PARTS.put(part, item(part.id(), new Item(new Item.Settings())));
    }
    for (final Firearm gun : Firearm.values()) {
      GUNS.put(gun, item(gun.id(), new GunItem(id(gun.id()), gun.settings())));
    }
    speedloader = item(SPEEDLOADER_NAME, new Item(new Item.Settings().maxCount(SPEEDLOADER_STACK)));
    gunOil = item(GUN_OIL_NAME, new Item(new Item.Settings().maxDamage(GUN_OIL_USES)));
    for (final Round round : Round.values()) {
      ROUNDS.put(round, item(round.id(), new Item(new Item.Settings().maxCount(ROUND_STACK))));
    }
    for (final GunMod mod : GunMod.values()) {
      MODS.put(mod, item(mod.id(), new Item(mod.settings())));
    }
    recipeType =
        Registry.register(
            Registries.RECIPE_TYPE,
            RECIPE_ID,
            new RecipeType<GunsmithingRecipe>() {
              @Override
              public String toString() {
                return RECIPE_ID.toString();
              }
            });
    recipeSerializer =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            RECIPE_ID,
            new RecipeSerializer<GunsmithingRecipe>() {
              @Override
              public MapCodec<GunsmithingRecipe> codec() {
                return GunsmithingRecipe.CODEC;
              }

              @Override
              public PacketCodec<RegistryByteBuf, GunsmithingRecipe> packetCodec() {
                return GunsmithingRecipe.PACKET_CODEC;
              }
            });
    final Set<Item> items = new HashSet<>(all());
    items.remove(benchItem);
    forGuns = Set.copyOf(items);
  }

  public static AbstractBlock.Settings settings() {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.IRON_GRAY)
        .instrument(NoteBlockInstrument.BASS)
        .strength(STRENGTH)
        .sounds(BlockSoundGroup.WOOD)
        .nonOpaque();
  }

  public static List<Item> all() {
    final List<Item> items = new ArrayList<>();
    items.add(benchItem());
    items.addAll(require(PARTS).values());
    items.addAll(require(GUNS).values());
    items.add(speedloader());
    items.add(gunOil());
    items.addAll(require(ROUNDS).values());
    items.addAll(require(MODS).values());
    return List.copyOf(items);
  }

  public static Set<Item> forGuns() {
    return require(forGuns);
  }

  public static boolean isForGuns(final Item item) {
    return forGuns().contains(item);
  }

  public static GunsmithBenchBlock bench() {
    return require(bench);
  }

  public static Item benchItem() {
    return require(benchItem);
  }

  public static Item part(final GunPart part) {
    return require(PARTS.get(part));
  }

  public static Item gun(final Firearm gun) {
    return require(GUNS.get(gun));
  }

  public static Item speedloader() {
    return require(speedloader);
  }

  public static Item gunOil() {
    return require(gunOil);
  }

  public static Item round(final Round round) {
    return require(ROUNDS.get(round));
  }

  public static Item mod(final GunMod mod) {
    return require(MODS.get(mod));
  }

  public static Optional<Firearm> firearmOf(final Item item) {
    return keyOf(GUNS, item);
  }

  public static Optional<Round> roundOf(final Item item) {
    return keyOf(ROUNDS, item);
  }

  private static <K> Optional<K> keyOf(final Map<K, Item> items, final Item item) {
    return items.entrySet().stream()
        .filter(entry -> entry.getValue() == item)
        .map(Map.Entry::getKey)
        .findFirst();
  }

  public static RecipeType<GunsmithingRecipe> recipeType() {
    return require(recipeType);
  }

  public static RecipeSerializer<GunsmithingRecipe> recipeSerializer() {
    return require(recipeSerializer);
  }

  public static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  private static <T extends Item> T item(final String name, final T item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The gunsmith's bench is not registered yet");
    }
    return value;
  }

  private static <K, V> Map<K, V> require(final Map<K, V> values) {
    require(bench);
    return values;
  }
}
