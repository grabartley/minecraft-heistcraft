package com.grahambartley.heistcraft.wanted;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public record WantedLook(List<Identifier> armour, Optional<Identifier> mount) {

  public static final int ITEMS_THAT_FOOL = 2;

  static final List<EquipmentSlot> SLOTS =
      List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

  public static final Codec<WantedLook> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC
                          .listOf(SLOTS.size(), SLOTS.size())
                          .fieldOf("armour")
                          .forGetter(WantedLook::armour),
                      Identifier.CODEC.optionalFieldOf("mount").forGetter(WantedLook::mount))
                  .apply(instance, WantedLook::new));

  public WantedLook {
    armour = List.copyOf(armour);
  }

  public static WantedLook of(final PlayerEntity player) {
    return new WantedLook(
        SLOTS.stream()
            .map(slot -> Registries.ITEM.getId(player.getEquippedStack(slot).getItem()))
            .toList(),
        Optional.ofNullable(player.getVehicle()).map(mount -> EntityType.getId(mount.getType())));
  }

  public WantedLook withSlot(final EquipmentSlot slot, final WantedLook worn) {
    final int changed = SLOTS.indexOf(slot);
    return new WantedLook(
        IntStream.range(0, SLOTS.size())
            .mapToObj(at -> (at == changed ? worn : this).armour.get(at))
            .toList(),
        mount);
  }

  public boolean isFooledBy(final WantedLook worn) {
    return IntStream.range(0, SLOTS.size())
            .filter(at -> !armour.get(at).equals(worn.armour.get(at)))
            .count()
        >= ITEMS_THAT_FOOL;
  }
}
