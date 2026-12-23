package com.grahambartley.heistcraft.item;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ClubItem extends Item {

  private static final double PLAYER_BASE_ATTACK_DAMAGE = 1.0;
  private static final double PLAYER_BASE_ATTACK_SPEED = 4.0;

  protected ClubItem(final Settings settings, final double damage, final double speed) {
    super(settings.attributeModifiers(strikes(damage, speed)));
  }

  private static AttributeModifiersComponent strikes(final double damage, final double speed) {
    return AttributeModifiersComponent.builder()
        .add(
            EntityAttributes.GENERIC_ATTACK_DAMAGE,
            new EntityAttributeModifier(
                BASE_ATTACK_DAMAGE_MODIFIER_ID,
                damage - PLAYER_BASE_ATTACK_DAMAGE,
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .add(
            EntityAttributes.GENERIC_ATTACK_SPEED,
            new EntityAttributeModifier(
                BASE_ATTACK_SPEED_MODIFIER_ID,
                speed - PLAYER_BASE_ATTACK_SPEED,
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .build();
  }

  @Override
  public boolean postHit(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    return true;
  }

  @Override
  public void postDamageEntity(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    stack.damage(1, attacker, EquipmentSlot.MAINHAND);
  }
}
