package com.grahambartley.heistcraft.gametest.audit;

import java.util.Map;

public interface CellSource {

  AuditCell cell(String block, Map<String, String> properties, int quarterTurns);

  default AuditCell cell(final String block, final Map<String, String> properties) {
    return cell(block, properties, 0);
  }
}
