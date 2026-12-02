package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Slots {

  private final Map<String, String> byTexture = new LinkedHashMap<>();

  public String slot(final String texture) {
    return byTexture.computeIfAbsent(texture, t -> "t" + byTexture.size());
  }

  public String slotOr(final String texture, final String name) {
    return byTexture.computeIfAbsent(texture, t -> name);
  }

  public void put(final String texture, final String name) {
    byTexture.put(texture, name);
  }

  public String remove(final String texture) {
    return byTexture.remove(texture);
  }

  public Map<String, String> byTexture() {
    return Collections.unmodifiableMap(byTexture);
  }
}
