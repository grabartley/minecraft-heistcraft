package com.grahambartley.heistcraft.passive;

import com.grahambartley.heistcraft.HeistCraft;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class GhostMovement {

  private static final Identifier LIGHT_FEET = Identifier.of(HeistCraft.MOD_ID, "light_feet");
  private static final Identifier QUICK_CROUCH = Identifier.of(HeistCraft.MOD_ID, "quick_crouch");

  private GhostMovement() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> server.getPlayerManager().getPlayerList().forEach(GhostMovement::refresh));
  }

  static void refresh(final ServerPlayerEntity player) {
    final double usual = EntityAttributes.PLAYER_SNEAKING_SPEED.value().getDefaultValue();
    add(
        player,
        EntityAttributes.PLAYER_SNEAKING_SPEED,
        QUICK_CROUCH,
        GhostPassives.sneakSpeed(player, usual) - usual);
    add(
        player,
        EntityAttributes.GENERIC_SAFE_FALL_DISTANCE,
        LIGHT_FEET,
        GhostPassives.extraSafeFall(player));
  }

  private static void add(
      final ServerPlayerEntity player,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id,
      final double amount) {
    final EntityAttributeInstance instance = player.getAttributeInstance(attribute);
    final EntityAttributeModifier held = instance.getModifier(id);
    if (amount == (held == null ? 0.0 : held.value())) {
      return;
    }
    instance.removeModifier(id);
    if (amount != 0.0) {
      instance.addTemporaryModifier(
          new EntityAttributeModifier(id, amount, EntityAttributeModifier.Operation.ADD_VALUE));
    }
  }
}
