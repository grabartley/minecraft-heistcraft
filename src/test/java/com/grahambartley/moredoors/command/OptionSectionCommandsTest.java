package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.config.BuiltInLockConfig;
import com.grahambartley.moredoors.config.CamouflageConfig;
import com.grahambartley.moredoors.config.GateLeverConfig;
import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.LocksmithConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SwitchConfig;
import com.grahambartley.moredoors.config.option.AdvancementOptions;
import com.grahambartley.moredoors.config.option.AlarmOptions;
import com.grahambartley.moredoors.config.option.BuiltInLockOptions;
import com.grahambartley.moredoors.config.option.CamouflageOptions;
import com.grahambartley.moredoors.config.option.ConfigSection;
import com.grahambartley.moredoors.config.option.GateLeverOptions;
import com.grahambartley.moredoors.config.option.HatchOptions;
import com.grahambartley.moredoors.config.option.LocksmithOptions;
import com.grahambartley.moredoors.config.option.LootOptions;
import com.grahambartley.moredoors.config.option.SwitchOptions;
import com.grahambartley.moredoors.lock.LockMetal;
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
            MoreDoorsConfig.DEFAULT.withLoot(new LootConfig(false, 40, true, false)),
            new Object[] {"false", "40", "true", "false"}),
        Arguments.of(
            AdvancementOptions.section(),
            MoreDoorsConfig.DEFAULT.withAdvancements(new AdvancementConfig(10, 20)),
            new Object[] {"10", "20"}),
        Arguments.of(
            CamouflageOptions.section(),
            MoreDoorsConfig.DEFAULT.withCamouflage(new CamouflageConfig(false, true, false)),
            new Object[] {"false", "true", "false"}),
        Arguments.of(
            HatchOptions.section(),
            MoreDoorsConfig.DEFAULT.withHatches(
                HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false)),
            new Object[] {"1", "5", "true", "false"}),
        Arguments.of(
            BuiltInLockOptions.section(),
            MoreDoorsConfig.DEFAULT.withBuiltInLocks(
                new BuiltInLockConfig(
                    false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9)),
            new Object[] {"false", "gold", "copper", "diamond", "true", "9"}),
        Arguments.of(
            GateLeverOptions.section(),
            MoreDoorsConfig.DEFAULT.withGateLevers(new GateLeverConfig(false, 24)),
            new Object[] {"false", "24"}),
        Arguments.of(
            SwitchOptions.section(),
            MoreDoorsConfig.DEFAULT.withSwitches(new SwitchConfig(false, 40, false, false)),
            new Object[] {"false", "40", "false", "false"}),
        Arguments.of(
            AlarmOptions.section(),
            MoreDoorsConfig.DEFAULT.withAlarms(new AlarmConfig(false, 12, 60, 400, 0, false)),
            new Object[] {"false", "12", "60", "400", "0", "false"}),
        Arguments.of(
            LocksmithOptions.section(),
            MoreDoorsConfig.DEFAULT.withLocksmith(new LocksmithConfig(false, false, false, 4)),
            new Object[] {"false", "false", "false", "4"}));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("the status line reports every option in the section, in option order")
  void reportsEveryOption(
      final ConfigSection<MoreDoorsConfig> section,
      final MoreDoorsConfig config,
      final Object[] expected) {
    final List<Text> lines = new OptionSectionCommands(null, section).statusLines(config);

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(OptionSectionCommands.statusKey(section), line.getKey());
    assertArrayEquals(expected, line.getArgs());
    assertTrue(EnglishText.hasTextFor(OptionSectionCommands.statusKey(section)));
  }
}
