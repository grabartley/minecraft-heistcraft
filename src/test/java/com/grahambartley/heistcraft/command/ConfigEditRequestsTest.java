package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.BoundsViolation;
import com.grahambartley.heistcraft.config.ConfigPaths;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigService;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MinecraftBootstrapExtension.class)
class ConfigEditRequestsTest {

  @TempDir Path worldDirectory;

  private final List<HeistCraftConfig> broadcasts = new ArrayList<>();

  private ServerConfigService service;
  private ConfigEditRequests requests;

  @BeforeEach
  void setUp() {
    service = new ServerConfigService(new ConfigPaths(worldDirectory), broadcasts::add);
    requests = new ConfigEditRequests(new ConfigCommandExecutor(() -> Optional.of(service)));
  }

  private static ServerCommandSource source(final boolean operator) {
    final ServerCommandSource source = mock(ServerCommandSource.class);
    when(source.hasPermissionLevel(OperatorGate.OP_PERMISSION_LEVEL)).thenReturn(operator);
    return source;
  }

  private static String errorKey(final ServerCommandSource source) {
    final ArgumentCaptor<Text> error = ArgumentCaptor.forClass(Text.class);
    verify(source).sendError(error.capture());
    return assertInstanceOf(TranslatableTextContent.class, error.getValue().getContent()).getKey();
  }

  @Test
  @DisplayName("an operator's edit is saved and announced to every connected player at once")
  void anOperatorsEditIsSavedAndAnnounced() {
    final ServerCommandSource operator = source(true);

    final int result =
        requests.apply(
            operator,
            Map.of(
                "locks.keyringCapacity", "20",
                "locks.locksEnabled", "false"));

    assertEquals(1, result);
    assertEquals(20, service.get().locks().keyringCapacity());
    assertEquals(false, service.get().locks().locksEnabled());
    assertEquals(List.of(service.get()), broadcasts);
  }

  @Test
  @DisplayName("an operator is told which settings changed, and other operators hear it too")
  void theAnnouncementNamesTheChanges() {
    final ServerCommandSource operator = source(true);
    final Map<String, String> changes = new LinkedHashMap<>();
    changes.put("locks.locksEnabled", "false");
    changes.put("locks.keyringCapacity", "20");

    requests.apply(operator, changes);

    @SuppressWarnings("unchecked")
    final ArgumentCaptor<Supplier<Text>> feedback = ArgumentCaptor.forClass(Supplier.class);
    verify(operator).sendFeedback(feedback.capture(), org.mockito.ArgumentMatchers.eq(true));
    final TranslatableTextContent content =
        assertInstanceOf(TranslatableTextContent.class, feedback.getValue().get().getContent());
    assertEquals(ConfigEditRequests.EDITED_KEY, content.getKey());
    assertEquals("locksEnabled false, keyringCapacity 20", content.getArgs()[0]);
  }

  @Test
  @DisplayName("bounds edited together are judged together, so raising both at once is allowed")
  void boundsEditedTogetherAreJudgedTogether() {
    requests.apply(source(true), Map.of("size.minDoorHeight", "6", "size.maxDoorHeight", "8"));

    assertEquals(6, service.get().multiBlock().minDoorHeight());
    assertEquals(8, service.get().multiBlock().maxDoorHeight());
  }

  @Test
  @DisplayName("a non-operator is refused, told why, and nothing changes for anybody")
  void aNonOperatorIsRefused() {
    final ServerCommandSource player = source(false);

    final int result = requests.apply(player, Map.of("locks.locksEnabled", "false"));

    assertEquals(0, result);
    assertEquals(ConfigEditRequests.NOT_OPERATOR_KEY, errorKey(player));
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
    assertTrue(broadcasts.isEmpty());
  }

  @Test
  @DisplayName("an edit naming a setting that does not exist is refused whole")
  void anUnknownSettingIsRefused() {
    final ServerCommandSource operator = source(true);

    final int result =
        requests.apply(operator, Map.of("locks.keyringCapacity", "20", "sliding.slideSpeed", "3"));

    assertEquals(0, result);
    assertEquals(ConfigEditRequests.UNKNOWN_OPTION_KEY, errorKey(operator));
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
  }

  @Test
  @DisplayName("an edit that breaks a rule is refused with that rule, and nothing is adopted")
  void aRuleBreakingEditIsRefused() {
    final ServerCommandSource operator = source(true);

    final int result = requests.apply(operator, Map.of("size.minDoorHeight", "9"));

    assertEquals(0, result);
    assertEquals(BoundsViolation.MIN_HEIGHT_ABOVE_MAX_HEIGHT.translationKey(), errorKey(operator));
    assertEquals(HeistCraftConfig.DEFAULT, service.get());
    assertTrue(broadcasts.isEmpty());
  }

  @Test
  @DisplayName("an empty edit changes nothing and says nothing")
  void anEmptyEditIsQuiet() {
    final ServerCommandSource operator = source(true);

    assertEquals(1, requests.apply(operator, Map.of()));

    verify(operator, never()).sendError(any());
    verify(operator, never()).sendFeedback(any(), anyBoolean());
    assertTrue(broadcasts.isEmpty());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        ConfigEditRequests.NOT_OPERATOR_KEY,
        ConfigEditRequests.UNKNOWN_OPTION_KEY,
        ConfigEditRequests.EDITED_KEY
      })
  @DisplayName("every answer a settings edit gets has English text to give it with")
  void everyAnswerHasEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }
}
