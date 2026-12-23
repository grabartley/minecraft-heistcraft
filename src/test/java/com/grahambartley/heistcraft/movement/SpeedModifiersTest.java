package com.grahambartley.heistcraft.movement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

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
}
