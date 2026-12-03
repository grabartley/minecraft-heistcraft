package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.Map;

final class Recipes {

  private Recipes() {}

  @SuppressWarnings("unchecked")
  static Map<String, Object> of(final String json) {
    return (Map<String, Object>) JsonReader.parse(json.replace('\'', '"'));
  }

  static LeafLayout plain(final int width, final int height) {
    return LeafLayout.of(Map.of(), new LeafSize(width, height));
  }

  static LeafLayout framed(final int width, final int height) {
    return LeafLayout.of(of("{'stile':2,'topRail':2,'bottomRail':4}"), new LeafSize(width, height));
  }
}
