package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import java.util.List;
import java.util.Map;

public record Template(
    String path, int sizeX, int sizeY, int sizeZ, List<Block> blocks, List<Exemption> exemptions) {

  public record Block(
      int x, int y, int z, String name, Map<String, String> properties, Jigsaw jigsaw) {}

  public record Jigsaw(
      String name,
      String target,
      String pool,
      String finalState,
      String joint,
      String facing,
      String top) {}

  public record Exemption(AuditRule rule, int x, int y, int z, String reason) {

    public String excuses(final String template) {
      return AuditFault.key(rule, template, x, y, z);
    }
  }

  public boolean isVaultRoom() {
    return InteriorPlans.isVaultRoom(path);
  }

  public List<Block> jigsaws() {
    return blocks.stream().filter(block -> block.jigsaw() != null).toList();
  }
}
