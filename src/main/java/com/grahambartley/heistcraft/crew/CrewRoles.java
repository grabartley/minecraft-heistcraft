package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.lock.pick.PuzzleEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import java.util.stream.StreamSupport;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CrewRoles {

  private CrewRoles() {}

  public static void register() {
    PuzzleEvents.DIFFICULTY.register(
        (player, difficulty) ->
            perkApplies(player, Role.LOCKSMITH) ? difficulty.withLocksmithPerk() : difficulty);
  }

  public static boolean perkApplies(final ServerPlayerEntity player, final Role role) {
    return VaultOccupants.siteOf(player)
            .flatMap(site -> Crews.of(player.getServer()).roster().roleOf(player.getUuid(), site))
            .filter(role::equals)
            .isPresent()
        && carriesKit(player, role);
  }

  public static boolean carriesKit(final ServerPlayerEntity player, final Role role) {
    return role.kit().heldBy(tag -> carries(player, tag), tag -> worn(player, tag));
  }

  private static boolean carries(final ServerPlayerEntity player, final TagKey<Item> tag) {
    return player.getInventory().containsAny(stack -> stack.isIn(tag));
  }

  private static int worn(final ServerPlayerEntity player, final TagKey<Item> tag) {
    return (int)
        StreamSupport.stream(player.getArmorItems().spliterator(), false)
            .filter(stack -> stack.isIn(tag))
            .count();
  }
}
