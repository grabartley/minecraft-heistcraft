package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.registry.ModBlockSetTypes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class VaultBlocks {

  public static final float UNBREAKABLE = -1.0f;
  public static final float BEDROCK_BLAST_RESISTANCE = 3_600_000.0f;
  public static final TagKey<Block> FIXTURES =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "vault_fixtures"));
  public static final TagKey<Block> CHAIN_LINKS =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "vault_chain_links"));
  public static final TagKey<Block> CREEP_FLOORS =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "vault_creep_floors"));

  private static final Map<String, ShellBlock> SHELLS = new LinkedHashMap<>();
  private static SealedVaultDoorBlock sealedDoor;
  private static SealedDoorSeedBlock doorSeed;
  private static SideDoorSeedBlock sideDoorSeed;
  private static VaultMarkerBlock marker;

  private VaultBlocks() {}

  public static synchronized void register() {
    if (sealedDoor != null) {
      return;
    }
    shell("stone_bricks", () -> Blocks.STONE_BRICKS, BlockSoundGroup.STONE, MapColor.STONE_GRAY);
    shell(
        "deepslate_bricks",
        () -> Blocks.DEEPSLATE_BRICKS,
        BlockSoundGroup.DEEPSLATE_BRICKS,
        MapColor.DEEPSLATE_GRAY);
    shell("quartz", () -> Blocks.QUARTZ_BRICKS, BlockSoundGroup.STONE, MapColor.OFF_WHITE);
    shell("cut_copper", () -> Blocks.CUT_COPPER, BlockSoundGroup.COPPER, MapColor.ORANGE);
    shell("iron", () -> Blocks.IRON_BLOCK, BlockSoundGroup.METAL, MapColor.IRON_GRAY);
    shell(
        "blackstone",
        () -> Blocks.POLISHED_BLACKSTONE_BRICKS,
        BlockSoundGroup.POLISHED_DEEPSLATE,
        MapColor.BLACK);
    shell(
        "sculk_deepslate",
        () -> Blocks.REINFORCED_DEEPSLATE,
        BlockSoundGroup.SCULK,
        MapColor.DEEPSLATE_GRAY);
    sealedDoor =
        Registry.register(
            Registries.BLOCK,
            id("sealed_vault_door"),
            new SealedVaultDoorBlock(
                ModBlockSetTypes.VAULT_DOOR,
                sealed(MapColor.IRON_GRAY, BlockSoundGroup.VAULT).nonOpaque()));
    doorSeed =
        Registry.register(
            Registries.BLOCK, id("sealed_door_seed"), new SealedDoorSeedBlock(worldgenOnly()));
    sideDoorSeed =
        Registry.register(
            Registries.BLOCK, id("side_door_seed"), new SideDoorSeedBlock(worldgenOnly()));
    marker =
        Registry.register(
            Registries.BLOCK, id("vault_marker"), new VaultMarkerBlock(worldgenOnly()));
  }

  public static AbstractBlock.Settings sealed(final MapColor color, final BlockSoundGroup sounds) {
    return AbstractBlock.Settings.create()
        .mapColor(color)
        .strength(UNBREAKABLE, BEDROCK_BLAST_RESISTANCE)
        .sounds(sounds)
        .dropsNothing()
        .allowsSpawning(Blocks::never)
        .pistonBehavior(PistonBehavior.BLOCK);
  }

  private static AbstractBlock.Settings worldgenOnly() {
    return sealed(MapColor.CLEAR, BlockSoundGroup.STONE).noCollision().nonOpaque();
  }

  private static void shell(
      final String name,
      final Supplier<Block> plain,
      final BlockSoundGroup sounds,
      final MapColor color) {
    final String full = "reinforced_" + name;
    SHELLS.put(
        full,
        Registry.register(
            Registries.BLOCK, id(full), new ShellBlock(sealed(color, sounds), plain)));
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  public static List<ShellBlock> shells() {
    return List.copyOf(SHELLS.values());
  }

  public static ShellBlock shell(final String name) {
    return require(SHELLS.get(name));
  }

  public static SealedVaultDoorBlock sealedDoor() {
    return require(sealedDoor);
  }

  public static SealedDoorSeedBlock doorSeed() {
    return require(doorSeed);
  }

  public static SideDoorSeedBlock sideDoorSeed() {
    return require(sideDoorSeed);
  }

  public static VaultMarkerBlock marker() {
    return require(marker);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("Vault blocks are not registered yet");
    }
    return value;
  }
}
