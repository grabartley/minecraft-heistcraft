package com.grahambartley.heistcraft.locksmith;

import com.google.common.collect.ImmutableSet;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.poi.PointOfInterestType;

public final class Locksmiths {

  public static final String BENCH_NAME = "locksmith_bench";
  public static final String PROFESSION_NAME = "locksmith";
  public static final Identifier BENCH_ID = Identifier.of(HeistCraft.MOD_ID, BENCH_NAME);
  public static final Identifier PROFESSION_ID = Identifier.of(HeistCraft.MOD_ID, PROFESSION_NAME);
  public static final RegistryKey<PointOfInterestType> JOB_SITE =
      RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, BENCH_ID);
  public static final float STRENGTH = 2.5f;

  private static final int JOB_SITE_TICKETS = 1;
  private static final int JOB_SITE_REACH = 1;

  private static volatile LocksmithBenchBlock bench;
  private static volatile Item benchItem;
  private static volatile VillagerProfession profession;

  private Locksmiths() {}

  public static synchronized void register() {
    if (bench != null) {
      return;
    }
    bench = Registry.register(Registries.BLOCK, BENCH_ID, new LocksmithBenchBlock(settings()));
    benchItem =
        Registry.register(Registries.ITEM, BENCH_ID, new BlockItem(bench, new Item.Settings()));
    PointOfInterestHelper.register(BENCH_ID, JOB_SITE_TICKETS, JOB_SITE_REACH, bench);
    profession =
        Registry.register(
            Registries.VILLAGER_PROFESSION,
            PROFESSION_ID,
            new VillagerProfession(
                PROFESSION_ID.toString(),
                entry -> entry.matchesKey(JOB_SITE),
                entry -> entry.matchesKey(JOB_SITE),
                ImmutableSet.of(),
                ImmutableSet.of(),
                DoorSoundEvents.LOCKSMITH_WORK));
  }

  public static AbstractBlock.Settings settings() {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.SPRUCE_BROWN)
        .instrument(NoteBlockInstrument.BASS)
        .strength(STRENGTH)
        .sounds(BlockSoundGroup.WOOD)
        .nonOpaque();
  }

  public static LocksmithBenchBlock bench() {
    return require(bench);
  }

  public static Item benchItem() {
    return require(benchItem);
  }

  public static VillagerProfession profession() {
    return require(profession);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The locksmith is not registered yet");
    }
    return value;
  }
}
