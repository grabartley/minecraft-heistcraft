package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.knock.KnockMaterial;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModSoundsTest {

  private static final String SOUNDS_FILE = "/assets/heistcraft/sounds.json";
  private static final String SOUND_DIRECTORY = "/assets/heistcraft/sounds/";
  private static final int FEWEST_KNOCK_TAKES = 3;

  @BeforeAll
  static void registerSounds() {
    ModSounds.register();
  }

  private static JsonObject shippedSounds() {
    try (InputStream stream =
        Objects.requireNonNull(
            ModSoundsTest.class.getResourceAsStream(SOUNDS_FILE),
            "No sound definitions at " + SOUNDS_FILE)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (final IOException ex) {
      throw new UncheckedIOException("Could not read " + SOUNDS_FILE, ex);
    }
  }

  private static Stream<String> soundNames() {
    return Stream.concat(
        Stream.concat(
            DoorSoundEvents.ALL.stream().map(event -> event.getId().getPath()),
            Stream.of(
                ModSounds.LOCK_NAME,
                ModSounds.UNLOCK_NAME,
                ModSounds.RATTLE_NAME,
                ModSounds.PICK_NAME,
                ModSounds.PICK_BREAK_NAME,
                ModSounds.CHIME_NAME,
                ModSounds.PORTCULLIS_CHAIN_NAME,
                ModSounds.PORTCULLIS_SLAM_NAME,
                ModSounds.PORTCULLIS_CATCH_NAME,
                ModSounds.SHUTTER_RATTLE_NAME,
                ModSounds.SHUTTER_SHUT_NAME,
                ModSounds.SHUTTER_STOW_NAME,
                ModSounds.SKILL_POINT_NAME,
                ModSounds.GOLEMS_TURN_NAME)),
        Arrays.stream(KnockMaterial.values()).map(KnockMaterial::soundName));
  }

  private static List<Arguments> accessors() {
    return List.of(
        Arguments.of(ModSounds.LOCK_NAME, (Supplier<SoundEvent>) ModSounds::lock),
        Arguments.of(ModSounds.UNLOCK_NAME, (Supplier<SoundEvent>) ModSounds::unlock),
        Arguments.of(ModSounds.RATTLE_NAME, (Supplier<SoundEvent>) ModSounds::rattle),
        Arguments.of(ModSounds.PICK_NAME, (Supplier<SoundEvent>) ModSounds::pick),
        Arguments.of(ModSounds.PICK_BREAK_NAME, (Supplier<SoundEvent>) ModSounds::pickBreak),
        Arguments.of(ModSounds.CHIME_NAME, (Supplier<SoundEvent>) ModSounds::chime),
        Arguments.of(
            ModSounds.PORTCULLIS_CHAIN_NAME, (Supplier<SoundEvent>) ModSounds::portcullisChain),
        Arguments.of(
            ModSounds.PORTCULLIS_SLAM_NAME, (Supplier<SoundEvent>) ModSounds::portcullisSlam),
        Arguments.of(
            ModSounds.PORTCULLIS_CATCH_NAME, (Supplier<SoundEvent>) ModSounds::portcullisCatch),
        Arguments.of(
            ModSounds.SHUTTER_RATTLE_NAME, (Supplier<SoundEvent>) ModSounds::shutterRattle),
        Arguments.of(ModSounds.SHUTTER_SHUT_NAME, (Supplier<SoundEvent>) ModSounds::shutterShut),
        Arguments.of(ModSounds.SHUTTER_STOW_NAME, (Supplier<SoundEvent>) ModSounds::shutterStow),
        Arguments.of(ModSounds.SKILL_POINT_NAME, (Supplier<SoundEvent>) ModSounds::skillPoint),
        Arguments.of(ModSounds.GOLEMS_TURN_NAME, (Supplier<SoundEvent>) ModSounds::golemsTurn));
  }

  private static Set<String> filesOf(final String name) {
    final Set<String> files = new HashSet<>();
    for (final JsonElement sound : shippedSounds().getAsJsonObject(name).getAsJsonArray("sounds")) {
      if (sound.isJsonPrimitive()) {
        files.add(sound.getAsString().replace("heistcraft:", ""));
      }
    }
    return files;
  }

  @ParameterizedTest
  @MethodSource("soundNames")
  @DisplayName("every sound the mod plays is defined and ships every audio file it names")
  void everySoundIsDefinedAndShipped(final String name) {
    assertTrue(shippedSounds().has(name), "No sound definition for " + name);
    for (final String file : filesOf(name)) {
      assertTrue(
          ModSoundsTest.class.getResource(SOUND_DIRECTORY + file + ".ogg") != null,
          "No audio file shipped at " + SOUND_DIRECTORY + file + ".ogg");
    }
  }

  @ParameterizedTest
  @MethodSource("soundNames")
  @DisplayName("every sound the mod plays has an English subtitle")
  void everySoundHasAnEnglishSubtitle(final String name) {
    final String subtitle = shippedSounds().getAsJsonObject(name).get("subtitle").getAsString();
    assertTrue(EnglishText.hasTextFor(subtitle), "No shipped text for " + subtitle);
  }

  @Test
  @DisplayName("the mod defines no sound it never registers")
  void definesNothingUnregistered() {
    assertEquals(Set.copyOf(soundNames().toList()), shippedSounds().keySet());
  }

  @ParameterizedTest
  @MethodSource("accessors")
  @DisplayName("each named sound is registered under this mod's namespace")
  void eachSoundIsRegisteredUnderItsName(final String name, final Supplier<SoundEvent> sound) {
    assertEquals("heistcraft:" + name, sound.get().getId().toString());
  }

  @ParameterizedTest
  @EnumSource(KnockMaterial.class)
  @DisplayName("each knock material is registered under its own sound name")
  void eachKnockIsRegistered(final KnockMaterial material) {
    assertEquals(
        "heistcraft:" + material.soundName(), ModSounds.knock(material).getId().toString());
  }

  @ParameterizedTest
  @EnumSource(KnockMaterial.class)
  @DisplayName("each material knocks with several takes, so repeated knocking does not loop")
  void eachMaterialHasSeveralTakes(final KnockMaterial material) {
    assertTrue(
        filesOf(material.soundName()).size() >= FEWEST_KNOCK_TAKES,
        material + " needs at least " + FEWEST_KNOCK_TAKES + " takes");
  }

  @Test
  @DisplayName("no two materials share a take, and the chime is none of them")
  void materialsShareNoTakes() {
    final Set<String> seen = new HashSet<>();
    for (final KnockMaterial material : KnockMaterial.values()) {
      for (final String file : filesOf(material.soundName())) {
        assertTrue(seen.add(file), file + " is used by more than one material");
      }
    }
    assertFalse(seen.removeAll(filesOf(ModSounds.CHIME_NAME)), "The chime must not be a knock");
  }

  @Test
  @DisplayName("no entry carries a category, which 1.21.1 never reads")
  void noEntryCarriesACategory() {
    for (final String name : shippedSounds().keySet()) {
      assertFalse(
          shippedSounds().getAsJsonObject(name).has("category"), name + " carries a category");
    }
  }
}
