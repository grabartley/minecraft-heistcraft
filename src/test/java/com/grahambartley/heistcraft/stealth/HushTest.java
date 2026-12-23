package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HushTest {

  private final Entity guard = entity();
  private final Entity bystander = entity();

  private static Entity entity() {
    return entity(Entity.class);
  }

  private static <E extends Entity> E entity(final Class<E> kind) {
    final E entity = mock(kind);
    when(entity.getUuid()).thenReturn(UUID.randomUUID());
    return entity;
  }

  @AfterEach
  void clear() {
    Hush.clear();
  }

  @Test
  @DisplayName("a still entity shakes nothing and can still be heard")
  void still() {
    Hush.still(guard);
    assertTrue(Hush.shakesNothing(guard));
    assertFalse(Hush.mutes(guard));
    assertFalse(Hush.shakesNothing(bystander));
  }

  @Test
  @DisplayName("a muted entity makes no sound and shakes nothing")
  void mute() {
    Hush.mute(guard);
    assertTrue(Hush.shakesNothing(guard));
    assertTrue(Hush.mutes(guard));
    assertFalse(Hush.mutes(bystander));
  }

  @Test
  @DisplayName("lifting the hush gives one entity its noise back")
  void lift() {
    Hush.mute(guard);
    Hush.mute(bystander);
    Hush.lift(guard);
    assertFalse(Hush.shakesNothing(guard));
    assertFalse(Hush.mutes(guard));
    assertTrue(Hush.mutes(bystander));
  }

  @Test
  @DisplayName("a server that stops leaves nobody hushed")
  void clearing() {
    Hush.mute(guard);
    Hush.clear();
    assertFalse(Hush.shakesNothing(guard));
    assertFalse(Hush.mutes(guard));
  }

  @Test
  @DisplayName("a quiet blow hushes its target only while it lands")
  void quietly() {
    Hush.quietly(guard, () -> assertTrue(Hush.shakesNothing(guard)));
    assertFalse(Hush.shakesNothing(guard));
  }

  @Test
  @DisplayName("a quiet blow leaves a hush that was already there alone")
  void quietlyDuringAStruggle() {
    Hush.mute(guard);
    Hush.quietly(guard, () -> {});
    assertTrue(Hush.shakesNothing(guard));
    assertTrue(Hush.mutes(guard));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(classes = {ItemEntity.class, ExperienceOrbEntity.class})
  @DisplayName("what a quiet blow knocks loose lands unheard, and what falls later does not")
  void knockedLoose(final Class<? extends Entity> kind) {
    final Entity dropped = entity(kind);
    final Entity later = entity(kind);
    Hush.quietly(guard, () -> Hush.spawned(dropped));
    Hush.spawned(later);
    assertTrue(Hush.shakesNothing(dropped));
    assertFalse(Hush.shakesNothing(later));
  }

  @Test
  @DisplayName("a mob that turns up during a quiet blow can be heard")
  void reinforcements() {
    Hush.quietly(guard, () -> Hush.spawned(bystander));
    assertFalse(Hush.shakesNothing(bystander));
  }

  @Test
  @DisplayName("a blow that throws still gives the noise back")
  void quietlyThrowing() {
    assertThrows(
        IllegalStateException.class,
        () ->
            Hush.quietly(
                guard,
                () -> {
                  throw new IllegalStateException();
                }));
    final Entity later = entity(ItemEntity.class);
    Hush.spawned(later);
    assertFalse(Hush.shakesNothing(guard));
    assertFalse(Hush.shakesNothing(later));
  }
}
