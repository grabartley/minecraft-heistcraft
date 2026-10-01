package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import net.minecraft.registry.RegistryKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModBlockTagsTest {

  @Test
  @DisplayName("silent doors is a block tag under this mod's namespace")
  void silentDoorsIsAModBlockTag() {
    assertEquals(RegistryKeys.BLOCK, ModBlockTags.SILENT_DOORS.registry());
    assertEquals("more-doors:silent_doors", ModBlockTags.SILENT_DOORS.id().toString());
  }
}
