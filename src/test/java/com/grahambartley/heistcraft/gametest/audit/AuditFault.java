package com.grahambartley.heistcraft.gametest.audit;

public record AuditFault(AuditRule rule, String template, int x, int y, int z, String note) {

  public String key() {
    return rule + " " + template + " " + x + "," + y + "," + z;
  }

  public String line() {
    return key() + " | " + note;
  }
}
