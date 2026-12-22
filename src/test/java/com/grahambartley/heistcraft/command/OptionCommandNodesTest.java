package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.ConfigPaths;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.option.LockOptions;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import com.grahambartley.heistcraft.config.option.SizeOptions;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class OptionCommandNodesTest {

  @TempDir Path worldDirectory;

  private final CommandDispatcher<ServerCommandSource> dispatcher = new CommandDispatcher<>();

  private ServerConfigService service;
  private ServerCommandSource operator;

  private static Stream<Arguments> settings() {
    return Stream.of(
        Arguments.of("size minDoorHeight 3", "size.minDoorHeight", "3"),
        Arguments.of("size maxDoorHeight 9", "size.maxDoorHeight", "9"),
        Arguments.of("size minDoorWidth 2", "size.minDoorWidth", "2"),
        Arguments.of("size maxDoorWidth 7", "size.maxDoorWidth", "7"),
        Arguments.of(
            "size splitWideDoorsIntoDoubleDoors false",
            "size.splitWideDoorsIntoDoubleDoors",
            "false"),
        Arguments.of("locks locksEnabled false", "locks.locksEnabled", "false"),
        Arguments.of("locks lockpickingEnabled false", "locks.lockpickingEnabled", "false"),
        Arguments.of("locks keyringCapacity 20", "locks.keyringCapacity", "20"),
        Arguments.of("locks dropLockOnBreak false", "locks.dropLockOnBreak", "false"),
        Arguments.of("locks pickDuration gold 10", "locks.pickDuration.gold", "10"),
        Arguments.of("locks pickDuration copper 70", "locks.pickDuration.copper", "70"),
        Arguments.of("locks pickDuration iron 120", "locks.pickDuration.iron", "120"),
        Arguments.of("locks pickDuration diamond 200", "locks.pickDuration.diamond", "200"),
        Arguments.of("locks minigameEnabled false", "locks.minigameEnabled", "false"),
        Arguments.of("knocking knockingEnabled false", "knocking.knockingEnabled", "false"),
        Arguments.of("knocking knockRadius 9", "knocking.knockRadius", "9"),
        Arguments.of("knocking knockVolume 30", "knocking.knockVolume", "30"),
        Arguments.of("knocking doorbellsEnabled false", "knocking.doorbellsEnabled", "false"),
        Arguments.of("knocking doorbellRadius 40", "knocking.doorbellRadius", "40"),
        Arguments.of("knocking doorbellVolume 55", "knocking.doorbellVolume", "55"),
        Arguments.of("knocking doorbellCooldown 100", "knocking.doorbellCooldown", "100"),
        Arguments.of("sliding slidingDoorsEnabled false", "sliding.slidingDoorsEnabled", "false"));
  }

  @BeforeEach
  void setUp() {
    service = new ServerConfigService(new ConfigPaths(worldDirectory), config -> {});
    final OptionCommandNodes nodes =
        new OptionCommandNodes(new ConfigCommandExecutor(() -> Optional.of(service)));
    for (final var section : ServerConfigOptions.sections()) {
      dispatcher.register(nodes.section(section));
    }
    operator = sourceAt(true);
  }

  private static ServerCommandSource sourceAt(final boolean operator) {
    final ServerCommandSource source = mock(ServerCommandSource.class);
    when(source.hasPermissionLevel(OperatorGate.OP_PERMISSION_LEVEL)).thenReturn(operator);
    return source;
  }

  @ParameterizedTest
  @MethodSource("settings")
  @DisplayName("an operator can set every option through its command")
  void anOperatorSetsEveryOption(final String command, final String id, final String value)
      throws CommandSyntaxException {
    assertEquals(1, dispatcher.execute(command, operator));
    assertEquals(value, ServerConfigOptions.named(id).orElseThrow().displayValue(service.get()));
  }

  @ParameterizedTest
  @MethodSource("settings")
  @DisplayName("somebody without operator permission cannot reach any option's command")
  void aNonOperatorReachesNothing(final String command, final String id, final String value) {
    assertThrows(CommandSyntaxException.class, () -> dispatcher.execute(command, sourceAt(false)));
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
  }

  @Test
  @DisplayName("a value that breaks a rule of the config is refused and never adopted")
  void aRuleBreakingValueIsRefused() throws CommandSyntaxException {
    assertEquals(0, dispatcher.execute("size minDoorHeight 6", operator));

    assertEquals(HeistCraftConfig.DEFAULT, service.get());
    verify(operator).sendError(any(Text.class));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "locks keyringCapacity 65",
        "locks keyringCapacity 0",
        "size minDoorHeight 1",
        "locks pickDuration gold 0",
        "locks locksEnabled maybe",
        "knocking knockRadius 65"
      })
  @DisplayName("a value outside what an option accepts is refused by the argument itself")
  void anOutOfRangeValueIsRefusedByTheArgument(final String command) {
    assertThrows(CommandSyntaxException.class, () -> dispatcher.execute(command, operator));
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
  }

  @Test
  @DisplayName("an option lives only under its own section's node")
  void anOptionLivesOnlyInItsSection() {
    assertThrows(
        CommandSyntaxException.class,
        () -> dispatcher.execute("size keyringCapacity 20", operator));
  }

  @Test
  @DisplayName("an option's command name is its id without the section, spaced")
  void namesTheCommandAfterTheId() {
    assertEquals(
        "pickDuration gold",
        OptionCommandNodes.commandName(
            LockOptions.section(),
            LockOptions.section().option("locks.pickDuration.gold").orElseThrow()));
    assertEquals(
        "minDoorHeight",
        OptionCommandNodes.commandName(
            SizeOptions.section(),
            SizeOptions.section().option("size.minDoorHeight").orElseThrow()));
  }
}
