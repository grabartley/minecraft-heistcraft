package com.grahambartley.heistcraft.gametest.audit;

public record AuditFault(AuditRule rule, String template, int x, int y, int z, String note) {

  public static String key(
      final AuditRule rule, final String template, final int x, final int y, final int z) {
    return rule + " " + template + " " + x + "," + y + "," + z;
  }

  public String key() {
    return key(rule, template, x, y, z);
  }

  public String line() {
    return key() + " | " + note;
  }
}
