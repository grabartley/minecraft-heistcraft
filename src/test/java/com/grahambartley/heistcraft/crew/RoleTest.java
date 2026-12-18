package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.tag.TagKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RoleTest {

  @Test
  @DisplayName("the roles are the six in the role table")
  void sixRoles() {
    assertEquals(
        List.of("mastermind", "locksmith", "lookout", "engineer", "muscle", "wheelman"),
        List.of(Role.values()).stream().map(Role::asString).toList());
  }

  @Test
  @DisplayName("a Locksmith needs a pick and a stethoscope")
  void locksmithKit() {
    final TagKey<Item> picks = Role.kitTag("locksmith_picks");
    final TagKey<Item> ears = Role.kitTag("locksmith_ears");

    assertTrue(Role.LOCKSMITH.kit().heldBy(Set.of(picks, ears)::contains, tag -> 0));
    assertFalse(Role.LOCKSMITH.kit().heldBy(Set.of(picks)::contains, tag -> 0));
    assertFalse(Role.LOCKSMITH.kit().heldBy(Set.of(ears)::contains, tag -> 0));
  }

  @Test
  @DisplayName("a Muscle wears three or more pieces of their armour tag")
  void muscleKit() {
    final TagKey<Item> armour = Role.kitTag("muscle_armour");

    assertEquals(new RoleKit.Worn(armour, 3), Role.MUSCLE.kit());
  }

  @ParameterizedTest
  @EnumSource(
      value = Role.class,
      names = {"MASTERMIND", "LOOKOUT", "ENGINEER", "WHEELMAN"})
  @DisplayName("every other role carries one tag named after it")
  void carriedRoles(final Role role) {
    assertEquals(new RoleKit.Carried(List.of(Role.kitTag(role.asString()))), role.kit());
  }

  @ParameterizedTest
  @EnumSource(Role.class)
  @DisplayName("a role survives a save by its name")
  void codec(final Role role) {
    assertEquals(
        role,
        Role.CODEC
            .parse(NbtOps.INSTANCE, Role.CODEC.encodeStart(NbtOps.INSTANCE, role).getOrThrow())
            .getOrThrow());
  }
}
