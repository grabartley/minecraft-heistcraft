package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.List;
import java.util.Map;

public interface LeafPart {

  List<Map<String, Object>> cubes(Map<String, Object> spec, LeafLayout layout);

  default boolean stretches() {
    return true;
  }
}
