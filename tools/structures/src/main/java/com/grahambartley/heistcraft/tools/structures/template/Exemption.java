package com.grahambartley.heistcraft.tools.structures.template;

public record Exemption(Pos pos, String rule, String reason) {

  public Exemption moved(final int dx, final int dy, final int dz) {
    return new Exemption(pos.offset(dx, dy, dz), rule, reason);
  }
}
