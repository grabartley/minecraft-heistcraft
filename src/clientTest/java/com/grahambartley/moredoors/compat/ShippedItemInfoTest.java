package com.grahambartley.moredoors.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShippedItemInfoTest {

  @Test
  @DisplayName("every group of shipped items reaches the recipe viewers once")
  void gathersEachGroupOnce() {
    final List<RecipeViewerInfo> all = ShippedItemInfo.all();

    assertEquals(all.size(), all.stream().map(RecipeViewerInfo::name).distinct().count());
  }
}
