package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.lock.BuiltInLockSlot;
import java.util.Optional;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorDefinitionTest {

  private static DoorDefinition named(final String name) {
    return DoorDefinition.of(name, BlockSetType.OAK, AbstractBlock.Settings::create);
  }

  @Test
  @DisplayName("a definition is identified in the mod's own namespace by its name")
  void identifiesItselfInTheModNamespace() {
    assertEquals(Identifier.of("heistcraft", "glass_door"), named("glass_door").id());
  }

  @Test
  @DisplayName("a style declares only its name, block set type, and settings to be complete")
  void minimalDefinitionOpensByHandAndRendersCutout() {
    final DoorDefinition definition = named("spruce_door");

    assertSame(DoorInteractionPipeline.STANDARD, definition.interactionPipeline());
    assertSame(DoorTransparency.CUTOUT, definition.transparency());
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(
      strings = {"", "Oak_Door", "oak door", "oak-door", "heistcraft:oak_door", "oak_DOOR"})
  @DisplayName("a name that could not be an identifier path is rejected at construction")
  void rejectsNamesThatAreNotIdentifierPaths(final String name) {
    assertThrows(IllegalArgumentException.class, () -> named(name));
  }

  @ParameterizedTest
  @ValueSource(strings = {"oak", "door_frame", "_door", "doorway"})
  @DisplayName("a name that does not read as a door is rejected, keeping identifiers guessable")
  void rejectsNamesThatAreNotDoors(final String name) {
    assertThrows(IllegalArgumentException.class, () -> named(name));
  }

  @ParameterizedTest
  @ValueSource(strings = {"oak_door", "part_glazed_oak_door", "sliding_oak_door"})
  @DisplayName("a name ending in door is accepted whatever it is built from")
  void acceptsDoorNames(final String name) {
    assertEquals(name, named(name).name());
  }

  @Test
  @DisplayName("a missing block set type, settings, pipeline, or transparency is rejected")
  void rejectsMissingCollaborators() {
    assertThrows(
        IllegalArgumentException.class,
        () -> DoorDefinition.of("oak_door", null, AbstractBlock.Settings::create));
    assertThrows(
        IllegalArgumentException.class,
        () -> DoorDefinition.of("oak_door", BlockSetType.OAK, null));
    assertThrows(
        IllegalArgumentException.class,
        () -> named("oak_door").with((DoorInteractionPipeline) null));
    assertThrows(
        IllegalArgumentException.class, () -> named("oak_door").with((DoorTransparency) null));
  }

  @Test
  @DisplayName("choosing translucency leaves everything else about the style alone")
  void transparencyOverrideKeepsTheRestOfTheStyle() {
    final DoorDefinition base = named("glass_door");

    final DoorDefinition translucent = base.with(DoorTransparency.TRANSLUCENT);

    assertSame(DoorTransparency.TRANSLUCENT, translucent.transparency());
    assertEquals(base.name(), translucent.name());
    assertSame(base.blockSetType(), translucent.blockSetType());
    assertSame(base.blockSettings(), translucent.blockSettings());
    assertSame(base.interactionPipeline(), translucent.interactionPipeline());
  }

  @Test
  @DisplayName("a kind carries its own pipeline, so a saloon door never gets the multi-block one")
  void aKindCarriesItsOwnPipeline() {
    assertSame(
        DoorKind.SALOON.defaultPipeline(),
        named("oak_door").with(DoorKind.SALOON).interactionPipeline());
  }

  @Test
  @DisplayName("a pipeline chosen by hand survives a kind, whichever order the two are given in")
  void aPipelineChosenByHandSurvivesAKind() {
    final DoorInteractionPipeline locked = DoorInteractionPipeline.of(context -> ActionResult.FAIL);

    assertSame(locked, named("oak_door").with(locked).with(DoorKind.SALOON).interactionPipeline());
    assertSame(locked, named("oak_door").with(DoorKind.SALOON).with(locked).interactionPipeline());
  }

  @Test
  @DisplayName("choosing a pipeline leaves everything else about the style alone")
  void pipelineOverrideKeepsTheRestOfTheStyle() {
    final DoorDefinition base = named("iron_door");
    final DoorInteractionPipeline locked = DoorInteractionPipeline.of(context -> ActionResult.FAIL);

    final DoorDefinition overridden = base.with(locked);

    assertSame(locked, overridden.interactionPipeline());
    assertEquals(base.name(), overridden.name());
    assertSame(base.transparency(), overridden.transparency());
  }

  @Test
  @DisplayName("settings are supplied per registration so two doors never share one instance")
  void settingsAreBuiltFreshOnEachCall() {
    final DoorDefinition definition = named("oak_door");

    assertNotSame(definition.blockSettings().get(), definition.blockSettings().get());
  }

  @Test
  @DisplayName("a built-in lock survives later changes to the definition")
  void aBuiltInLockIsKeptThroughChanges() {
    final DoorDefinition definition =
        DoorDefinition.of("vault_door", BlockSetType.IRON, AbstractBlock.Settings::create)
            .with(BuiltInLockSlot.VAULT_DOOR)
            .with(DoorKind.VAULT)
            .with(DoorTransparency.TRANSLUCENT)
            .with(DoorInteractionPipeline.STANDARD);

    assertEquals(Optional.of(BuiltInLockSlot.VAULT_DOOR), definition.builtInLock());
  }

  @Test
  @DisplayName("a door has no built-in lock unless it asks for one")
  void noBuiltInLockByDefault() {
    assertEquals(
        Optional.empty(),
        DoorDefinition.of("oak_door", BlockSetType.OAK, AbstractBlock.Settings::create)
            .builtInLock());
  }
}
