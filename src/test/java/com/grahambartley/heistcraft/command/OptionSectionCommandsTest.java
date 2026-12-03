package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.CamouflageConfig;
import com.grahambartley.heistcraft.config.GateLeverConfig;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import com.grahambartley.heistcraft.config.SwitchConfig;
import com.grahambartley.heistcraft.config.option.AdvancementOptions;
import com.grahambartley.heistcraft.config.option.AlarmOptions;
import com.grahambartley.heistcraft.config.option.BuiltInLockOptions;
import com.grahambartley.heistcraft.config.option.CamouflageOptions;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.GateLeverOptions;
import com.grahambartley.heistcraft.config.option.HatchOptions;
import com.grahambartley.heistcraft.config.option.LocksmithOptions;
import com.grahambartley.heistcraft.config.option.LootOptions;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import com.grahambartley.heistcraft.config.option.SwitchOptions;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class OptionSectionCommandsTest {

  private static Stream<Arguments> sections() {
    return Stream.of(
        Arguments.of(
            LootOptions.section(),
            HeistCraftConfig.DEFAULT.withLoot(new LootConfig(false, 40, true, false)),
            new Object[] {"false", "40", "true", "false"}),
        Arguments.of(
            AdvancementOptions.section(),
            HeistCraftConfig.DEFAULT.withAdvancements(new AdvancementConfig(10, 20)),
            new Object[] {"10", "20"}),
        Arguments.of(
            CamouflageOptions.section(),
            HeistCraftConfig.DEFAULT.withCamouflage(new CamouflageConfig(false, true, false)),
            new Object[] {"false", "true", "false"}),
        Arguments.of(
            HatchOptions.section(),
            HeistCraftConfig.DEFAULT.withHatches(
                HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false)),
            new Object[] {"1", "5", "true", "false"}),
        Arguments.of(
            BuiltInLockOptions.section(),
            HeistCraftConfig.DEFAULT.withBuiltInLocks(
                new BuiltInLockConfig(
                    false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9)),
            new Object[] {"false", "gold", "copper", "diamond", "true", "9"}),
        Arguments.of(
            GateLeverOptions.section(),
            HeistCraftConfig.DEFAULT.withGateLevers(new GateLeverConfig(false, 24)),
            new Object[] {"false", "24"}),
        Arguments.of(
            SwitchOptions.section(),
            HeistCraftConfig.DEFAULT.withSwitches(new SwitchConfig(false, 40, false, false)),
            new Object[] {"false", "40", "false", "false"}),
        Arguments.of(
            AlarmOptions.section(),
            HeistCraftConfig.DEFAULT.withAlarms(new AlarmConfig(false, 12, 60, 400, 0, false)),
            new Object[] {"false", "12", "60", "400", "0", "false"}),
        Arguments.of(
            LocksmithOptions.section(),
            HeistCraftConfig.DEFAULT.withLocksmith(new LocksmithConfig(false, false, false, 4)),
            new Object[] {"false", "false", "false", "4"}));
  }

  private static List<ConfigSection<HeistCraftConfig>> everySection() {
    return ServerConfigOptions.sections();
  }

  @ParameterizedTest
  @MethodSource("everySection")
  @DisplayName("every settings section has English text for its status line")
  void everySectionHasItsStatusLine(final ConfigSection<HeistCraftConfig> section) {
    assertTrue(EnglishText.hasTextFor(OptionSectionCommands.statusKey(section)));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("the status line reports every option in the section, in option order")
  void reportsEveryOption(
      final ConfigSection<HeistCraftConfig> section,
      final HeistCraftConfig config,
      final Object[] expected) {
    final List<Text> lines = new OptionSectionCommands(null, section).statusLines(config);

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(OptionSectionCommands.statusKey(section), line.getKey());
    assertArrayEquals(expected, line.getArgs());
    assertTrue(EnglishText.hasTextFor(OptionSectionCommands.statusKey(section)));
  }
}
