package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Slots {

  private final Map<String, String> byTexture = new LinkedHashMap<>();

  public String slot(final String texture) {
    return byTexture.computeIfAbsent(texture, t -> "t" + byTexture.size());
  }

  public Map<String, String> byTexture() {
    return Collections.unmodifiableMap(byTexture);
  }
}
