package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.config.ConfigPaths;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.option.ConfigChange;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

class ConfigCommandExecutorTest {

  private static final HeistCraftConfig CHANGED =
      HeistCraftConfig.DEFAULT.withLocks(HeistCraftConfig.DEFAULT.locks().withLocksEnabled(false));

  @TempDir Path worldDirectory;

  private final ServerCommandSource source = mock(ServerCommandSource.class);

  private ServerConfigService service() {
    return new ServerConfigService(new ConfigPaths(worldDirectory), config -> {});
  }

  private String error() {
    final ArgumentCaptor<Text> error = ArgumentCaptor.forClass(Text.class);
    verify(source).sendError(error.capture());
    return assertInstanceOf(TranslatableTextContent.class, error.getValue().getContent()).getKey();
  }

  @Test
  @DisplayName("with no config loaded a change is refused and the operator is told why")
  void aChangeWithNoConfigLoadedIsRefused() {
    final int result =
        new ConfigCommandExecutor(Optional::empty)
            .change(source, "option", "7", config -> ConfigChange.accepted(CHANGED));

    assertEquals(0, result);
    assertEquals(ConfigCommandExecutor.UNAVAILABLE_KEY, error());
  }

  @Test
  @DisplayName("with no config loaded there are no values to report, so none are made up")
  void aReadWithNoConfigLoadedIsRefused() {
    final List<HeistCraftConfig> read = new ArrayList<>();

    assertEquals(0, new ConfigCommandExecutor(Optional::empty).read(source, read::add));

    assertEquals(List.of(), read);
    assertEquals(ConfigCommandExecutor.UNAVAILABLE_KEY, error());
  }

  @Test
  @DisplayName("a change that cannot be written is refused and never adopted")
  void aChangeThatCannotBeWrittenIsRefused() throws IOException {
    Files.createFile(new ConfigPaths(worldDirectory).getModDirectory());
    final ServerConfigService service = service();

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source, "option", "7", config -> ConfigChange.accepted(CHANGED));

    assertEquals(0, result);
    assertEquals(ConfigCommandExecutor.NOT_SAVED_KEY, error());
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
  }

  @Test
  @DisplayName("a written change is adopted and confirmed with the option and its value")
  void aWrittenChangeIsConfirmed() {
    final ServerConfigService service = service();

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source, "option", "7", config -> ConfigChange.accepted(CHANGED));

    assertEquals(1, result);
    assertEquals(CHANGED, service.get());
    @SuppressWarnings("unchecked")
    final ArgumentCaptor<Supplier<Text>> feedback = ArgumentCaptor.forClass(Supplier.class);
    verify(source).sendFeedback(feedback.capture(), anyBoolean());
    final TranslatableTextContent said =
        assertInstanceOf(TranslatableTextContent.class, feedback.getValue().get().getContent());
    assertEquals(ConfigCommandExecutor.SET_KEY, said.getKey());
    assertEquals(List.of("option", "7"), List.of(said.getArgs()));
  }

  @Test
  @DisplayName("a rejected change sends its own reason and touches nothing")
  void aRejectedChangeSendsItsReason() {
    final ServerConfigService service = service();
    final Text reason = Text.literal("because the bounds would cross");

    final int result =
        new ConfigCommandExecutor(() -> Optional.of(service))
            .change(source, "option", "7", config -> ConfigChange.rejected(reason));

    assertEquals(0, result);
    verify(source).sendError(reason);
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        ConfigCommandExecutor.UNAVAILABLE_KEY,
        ConfigCommandExecutor.NOT_SAVED_KEY,
        ConfigCommandExecutor.SET_KEY
      })
  @DisplayName("every answer a command gives an operator has English text to give them")
  void everyOutcomeHasEnglishText(final String translationKey) {
    assertTrue(EnglishText.hasTextFor(translationKey), "No shipped text for " + translationKey);
  }
}
