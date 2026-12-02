package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigDraftTest {

  private static final HeistCraftConfig TALL =
      HeistCraftConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(3, 9, 1, 5, false));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return ServerConfigOptions.named(id).orElseThrow();
  }

  @Test
  @DisplayName("a fresh draft holds the original, shows its values, and is clean")
  void startsClean() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(TALL);

    assertSame(TALL, draft.original());
    assertEquals(TALL, draft.current());
    assertEquals("9", draft.valueOf(option("size.maxDoorHeight")));
    assertFalse(draft.isDirty());
    assertEquals(Optional.empty(), draft.firstProblem());
  }

  @Test
  @DisplayName("a good edit lands in the current value and is reported as a change")
  void aGoodEditLands() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    draft.set(option("locks.keyringCapacity"), "20");

    assertEquals(20, draft.current().locks().keyringCapacity());
    assertEquals("20", draft.valueOf(option("locks.keyringCapacity")));
    assertEquals(Map.of("locks.keyringCapacity", "20"), draft.changes());
    assertTrue(draft.isDirty());
  }

  @Test
  @DisplayName(
      "a rejected edit keeps what was typed, names the problem, and leaves the value alone")
  void aRejectedEditIsHeld() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    draft.set(option("size.minDoorHeight"), "6");

    assertEquals("6", draft.valueOf(option("size.minDoorHeight")));
    assertTrue(draft.problemWith(option("size.minDoorHeight")).isPresent());
    assertEquals(draft.problemWith(option("size.minDoorHeight")), draft.firstProblem());
    assertEquals(HeistCraftConfig.DEFAULT, draft.current());
  }

  @Test
  @DisplayName("a held edit lands as soon as a later edit makes room for it")
  void aHeldEditLandsLater() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    draft.set(option("size.minDoorHeight"), "6");
    draft.set(option("size.maxDoorHeight"), "8");

    assertEquals(Optional.empty(), draft.firstProblem());
    assertEquals(6, draft.current().multiBlock().minDoorHeight());
    assertEquals(8, draft.current().multiBlock().maxDoorHeight());
  }

  @Test
  @DisplayName("typing a value back to the original is not a change")
  void anUndoneEditIsNotAChange() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    draft.set(option("locks.keyringCapacity"), "20");
    draft.set(
        option("locks.keyringCapacity"),
        option("locks.keyringCapacity").displayValue(HeistCraftConfig.DEFAULT));

    assertFalse(draft.isDirty());
  }

  @Test
  @DisplayName("resetting puts every given option back to its default")
  void resetsToDefaults() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(TALL);

    draft.reset(HeistCraftConfig.DEFAULT, ServerConfigOptions.all());

    assertEquals(HeistCraftConfig.DEFAULT, draft.current());
    assertTrue(draft.isDirty());
  }

  @Test
  @DisplayName("reverting throws away every edit, held or landed")
  void revertsEverything() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);
    draft.set(option("locks.keyringCapacity"), "20");
    draft.set(option("size.minDoorHeight"), "9");

    draft.revert();

    assertEquals(HeistCraftConfig.DEFAULT, draft.current());
    assertEquals(Optional.empty(), draft.firstProblem());
    assertFalse(draft.isDirty());
  }

  @Test
  @DisplayName("a clean draft is stale once the server's values move away from it")
  void aCleanDraftGoesStale() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    assertFalse(draft.isStaleAgainst(HeistCraftConfig.DEFAULT));
    assertTrue(draft.isStaleAgainst(TALL));
  }

  @Test
  @DisplayName("a draft holding edits is never stale, so a sync never throws away typing")
  void anEditedDraftIsNeverStale() {
    final ConfigDraft<HeistCraftConfig> draft = new ConfigDraft<>(HeistCraftConfig.DEFAULT);

    draft.set(option("locks.keyringCapacity"), "20");

    assertFalse(draft.isStaleAgainst(TALL));
  }

  @Test
  @DisplayName("a draft of nothing cannot be built")
  void refusesANullOriginal() {
    assertThrows(NullPointerException.class, () -> new ConfigDraft<HeistCraftConfig>(null));
  }
}
