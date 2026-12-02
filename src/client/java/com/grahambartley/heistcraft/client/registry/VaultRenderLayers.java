package com.grahambartley.heistcraft.client.registry;

import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;

public final class VaultRenderLayers {

  private VaultRenderLayers() {}

  public static void register() {
    final BlockRenderLayerMap layers = BlockRenderLayerMap.INSTANCE;
    final RenderLayer cutout = RenderLayer.getCutout();
    VaultBlocks.shells().forEach(shell -> layers.putBlock(shell, cutout));
    layers.putBlock(VaultBlocks.sealedDoor(), cutout);
    layers.putBlock(VaultAlarmBlocks.lamp(), cutout);
    layers.putBlock(VaultAlarmBlocks.shutter(), cutout);
    layers.putBlock(VaultAlarmBlocks.cage(), cutout);
  }
}
