package com.grahambartley.heistcraft.vault.roll;

import java.util.Map;
import net.minecraft.util.math.BlockPos;

public record SpotBlock(BlockPos pos, String block, Map<String, String> properties) {

  public SpotBlock {
    pos = pos.toImmutable();
    properties = Map.copyOf(properties);
  }

  public String property(final String name) {
    return properties.getOrDefault(name, "");
  }
}
