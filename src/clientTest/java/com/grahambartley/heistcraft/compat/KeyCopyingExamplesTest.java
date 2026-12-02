package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyCopyingExamplesTest {

  private static final Identifier RECIPE_ID = Identifier.of("heistcraft", "gold_key_copy");

  private static KeyCopyingRecipe goldCopying;

  private final RecordingExampleStacks stacks = new RecordingExampleStacks();

  @BeforeAll
  static void buildTheRecipe() {
    TestLocks.registerUnbound();
    goldCopying = TestLocks.copying(LockMetal.GOLD);
  }

  @Test
  @DisplayName("any metal of key can be the original, and every one shown is cut to the same lock")
  void everyOriginalKeyIsCutToTheSameLock() {
    final CraftingExample example = KeyCopyingExamples.forRecipe(RECIPE_ID, goldCopying, stacks);

    assertEquals(
        Arrays.stream(LockMetal.values())
            .map(metal -> stacks.cut(metal, KeyCopyingExamples.EXAMPLE_LOCK))
            .collect(Collectors.toSet()),
        Set.copyOf(example.inputs().get(0)));
  }

  @Test
  @DisplayName("the second slot shows whatever metal the recipe asks for")
  void theSecondSlotIsTheRecipesMetal() {
    final CraftingExample example = KeyCopyingExamples.forRecipe(RECIPE_ID, goldCopying, stacks);

    assertEquals(stacks.matching(goldCopying.metal()), example.inputs().get(1));
  }

  @Test
  @DisplayName("the copy is a key of the recipe's metal, cut to the same lock as the original")
  void theCopyOpensTheSameLock() {
    final CraftingExample example = KeyCopyingExamples.forRecipe(RECIPE_ID, goldCopying, stacks);

    assertSame(stacks.cut(LockMetal.GOLD, KeyCopyingExamples.EXAMPLE_LOCK), example.output());
  }

  @Test
  @DisplayName("each copying recipe gets its own synthetic id, named after the recipe")
  void eachRecipeGetsItsOwnId() {
    final CraftingExample gold = KeyCopyingExamples.forRecipe(RECIPE_ID, goldCopying, stacks);
    final CraftingExample iron =
        KeyCopyingExamples.forRecipe(
            Identifier.of("heistcraft", "iron_key_copy"),
            TestLocks.copying(LockMetal.IRON),
            stacks);

    assertEquals(Identifier.of("heistcraft", "/key_copying/heistcraft/gold_key_copy"), gold.id());
    assertNotEquals(gold.id(), iron.id());
  }
}
