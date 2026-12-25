package com.grahambartley.heistcraft.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SpeedModifiersTest {

  private static final Identifier BURDEN = Identifier.of("heistcraft", "burden");
  private static final Identifier OTHER = Identifier.of("heistcraft", "other");

  private final LivingEntity entity = mock(LivingEntity.class);

  @Test
  @DisplayName("an entity still being built carries no modifier")
  void noAttributesYet() {
    assertFalse(SpeedModifiers.has(entity, BURDEN));
  }

  @Test
  @DisplayName("an entity with no walking speed carries no modifier")
  void noSpeed() {
    when(entity.getAttributes()).thenReturn(mock(AttributeContainer.class));
    assertFalse(SpeedModifiers.has(entity, BURDEN));
  }

  @Test
  @DisplayName("only the modifier asked about counts")
  void askedAbout() {
    final EntityAttributeInstance speed = mock(EntityAttributeInstance.class);
    when(speed.hasModifier(BURDEN)).thenReturn(true);
    when(entity.getAttributes()).thenReturn(mock(AttributeContainer.class));
    when(entity.getAttributeInstance(any())).thenReturn(speed);
    assertTrue(SpeedModifiers.has(entity, BURDEN));
    assertFalse(SpeedModifiers.has(entity, OTHER));
  }

  @ParameterizedTest(name = "{0}, then {1}, multiplies the speed by {2}")
  @CsvSource({"-0.4, -0.4, 0.6", "-0.4, -0.2, 0.8", "-0.2, 0.0, 1.0"})
  @DisplayName("the last change asked for is the only one that counts")
  void lastChangeCounts(final double first, final double second, final double expected) {
    final EntityAttributeInstance speed =
        new EntityAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED, changed -> {});
    speed.setBaseValue(1.0);
    when(entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)).thenReturn(speed);
    SpeedModifiers.scale(entity, BURDEN, first);
    SpeedModifiers.scale(entity, BURDEN, second);
    assertEquals(expected, speed.getValue(), 1.0e-6);
  }

  @Test
  @DisplayName("asking for the same change again leaves the attribute alone")
  void unchangedIsLeftAlone() {
    final AtomicInteger updates = new AtomicInteger();
    final EntityAttributeInstance speed =
        new EntityAttributeInstance(
            EntityAttributes.GENERIC_MOVEMENT_SPEED, changed -> updates.incrementAndGet());
    when(entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)).thenReturn(speed);
    SpeedModifiers.scale(entity, BURDEN, -0.4);
    final int afterTheFirst = updates.get();
    SpeedModifiers.scale(entity, BURDEN, -0.4);
    assertEquals(afterTheFirst, updates.get());
  }
}
