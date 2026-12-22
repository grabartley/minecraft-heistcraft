package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.vault.disguise.DisguiseTags;
import com.grahambartley.shared.guns.api.GunItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;

final class Weapons {

  private Weapons() {}

  static boolean used(final DamageSource source, final float dealt) {
    if (source.getSource() != source.getAttacker()) {
      return dealt > 0.0f;
    }
    return source.getAttacker() instanceof LivingEntity attacker
        && isWeapon(attacker.getMainHandStack());
  }

  private static boolean isWeapon(final ItemStack stack) {
    return stack.isIn(DisguiseTags.DRAWS_SUSPICION)
        || stack.getItem() instanceof GunItem
        || stack
            .getOrDefault(
                DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT)
            .modifiers()
            .stream()
            .anyMatch(entry -> entry.attribute().matches(EntityAttributes.GENERIC_ATTACK_DAMAGE));
  }
}
