package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LootCommandsTest {

  @Test
  @DisplayName("the status line reports every loot option in force")
  void reportsEveryOption() {
    final List<Text> lines =
        new LootCommands(null)
            .statusLines(MoreDoorsConfig.DEFAULT.withLoot(new LootConfig(false, 40, true, false)));

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(LootCommands.STATUS_KEY, line.getKey());
    assertArrayEquals(new Object[] {"false", 40, "true", "false"}, line.getArgs());
    assertTrue(EnglishText.hasTextFor(LootCommands.STATUS_KEY));
  }
}
