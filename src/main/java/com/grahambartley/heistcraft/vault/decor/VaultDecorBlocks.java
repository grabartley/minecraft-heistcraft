package com.grahambartley.heistcraft.vault.decor;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class VaultDecorBlocks {

  public static final String LEDGER_STACK = "ledger_stack";
  public static final String COIN_TRAY = "coin_tray";
  public static final String KEY_RACK = "key_rack";
  public static final String TELLER_GRILLE = "teller_grille";

  private static final double[] LEDGER_BOX = {2, 0, 3, 14, 7, 13};
  private static final double[] TRAY_BOX = {1, 0, 2, 15, 5, 14};
  private static final double[] RACK_BOX = {1, 3, 14, 15, 14, 16};
  private static final double[] GRILLE_BOX = {0, 0, 7, 16, 16, 9};

  private static final List<Block> BLOCKS = new ArrayList<>();
  private static final List<Item> ITEMS = new ArrayList<>();

  private VaultDecorBlocks() {}

  public static synchronized void register() {
    if (!BLOCKS.isEmpty()) {
      return;
    }
    add(LEDGER_STACK, LEDGER_BOX, MapColor.OAK_TAN, BlockSoundGroup.WOOD);
    add(COIN_TRAY, TRAY_BOX, MapColor.GOLD, BlockSoundGroup.METAL);
    add(KEY_RACK, RACK_BOX, MapColor.OAK_TAN, BlockSoundGroup.WOOD);
    add(TELLER_GRILLE, GRILLE_BOX, MapColor.GOLD, BlockSoundGroup.METAL);
  }

  private static void add(
      final String name, final double[] box, final MapColor color, final BlockSoundGroup sounds) {
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, name);
    final Block block =
        Registry.register(
            Registries.BLOCK,
            id,
            new VaultDecorBlock(
                AbstractBlock.Settings.create()
                    .mapColor(color)
                    .strength(1.0f)
                    .sounds(sounds)
                    .nonOpaque()
                    .dropsNothing(),
                box));
    BLOCKS.add(block);
    ITEMS.add(Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings())));
  }

  public static List<Block> blocks() {
    return List.copyOf(BLOCKS);
  }

  public static List<Item> items() {
    return List.copyOf(ITEMS);
  }
}
