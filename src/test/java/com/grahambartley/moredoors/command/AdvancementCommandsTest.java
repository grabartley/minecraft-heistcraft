package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AdvancementCommandsTest {

  @Test
  @DisplayName("the status line reports the experience in force")
  void reportsBothAmounts() {
    final List<Text> lines =
        new AdvancementCommands(null)
            .statusLines(MoreDoorsConfig.DEFAULT.withAdvancements(new AdvancementConfig(7, 13)));

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(AdvancementCommands.STATUS_KEY, line.getKey());
    assertEquals(7, line.getArgs()[0]);
    assertEquals(13, line.getArgs()[1]);
    assertTrue(EnglishText.hasTextFor(AdvancementCommands.STATUS_KEY));
  }
}
