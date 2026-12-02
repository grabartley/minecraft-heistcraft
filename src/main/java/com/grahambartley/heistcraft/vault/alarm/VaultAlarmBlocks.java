package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class VaultAlarmBlocks {

  private static final float LAMP_HARDNESS = 2.0f;
  private static VaultLampBlock lamp;
  private static BlockEntityType<VaultLampBlockEntity> lampEntity;
  private static BellPullBlock bellPull;
  private static BellRopeBlock bellRope;
  private static VaultShutterBlock shutter;
  private static VaultCageBlock cage;

  private VaultAlarmBlocks() {}

  public static synchronized void register() {
    if (lamp != null) {
      return;
    }
    lamp =
        Registry.register(
            Registries.BLOCK,
            id("vault_lamp"),
            new VaultLampBlock(
                AbstractBlock.Settings.create()
                    .mapColor(MapColor.IRON_GRAY)
                    .strength(LAMP_HARDNESS)
                    .sounds(BlockSoundGroup.LANTERN)
                    .luminance(VaultLampBlock::lightOf)
                    .dropsNothing()
                    .pistonBehavior(PistonBehavior.BLOCK)));
    lampEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            id("vault_lamp"),
            BlockEntityType.Builder.create(VaultLampBlockEntity::new, lamp).build(null));
    bellPull =
        Registry.register(
            Registries.BLOCK,
            id("vault_bell_pull"),
            new BellPullBlock(
                VaultBlocks.sealed(MapColor.OAK_TAN, BlockSoundGroup.WOOD)
                    .nonOpaque()
                    .noCollision()));
    bellRope =
        Registry.register(
            Registries.BLOCK,
            id("vault_bell_rope"),
            new BellRopeBlock(
                VaultBlocks.sealed(MapColor.OAK_TAN, BlockSoundGroup.WOOL)
                    .nonOpaque()
                    .noCollision()));
    shutter =
        Registry.register(
            Registries.BLOCK,
            id("vault_shutter"),
            new VaultShutterBlock(
                VaultBlocks.sealed(MapColor.IRON_GRAY, BlockSoundGroup.METAL).nonOpaque().solid()));
    cage =
        Registry.register(
            Registries.BLOCK,
            id("vault_cage"),
            new VaultCageBlock(
                VaultBlocks.sealed(MapColor.IRON_GRAY, BlockSoundGroup.CHAIN).nonOpaque()));
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  public static VaultLampBlock lamp() {
    return require(lamp);
  }

  public static BlockEntityType<VaultLampBlockEntity> lampEntity() {
    return require(lampEntity);
  }

  public static BellPullBlock bellPull() {
    return require(bellPull);
  }

  public static BellRopeBlock bellRope() {
    return require(bellRope);
  }

  public static VaultShutterBlock shutter() {
    return require(shutter);
  }

  public static VaultCageBlock cage() {
    return require(cage);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("Vault alarm blocks are not registered yet");
    }
    return value;
  }
}
