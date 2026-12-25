package com.grahambartley.heistcraft.skill;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.shared.skills.api.LearnedSkill;
import com.grahambartley.shared.skills.api.PoolProgress;
import com.grahambartley.shared.skills.api.SkillData;
import com.mojang.serialization.Lifecycle;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class SkilledPlayers {

  private static final SkillData DATA = ShippedSkills.data();
  private static final DynamicRegistryManager REGISTRIES =
      new DynamicRegistryManager.ImmutableImpl(
          List.of(
              registry(SkillData.TREES, DATA.trees()),
              registry(SkillData.BRANCHES, DATA.branches()),
              registry(SkillData.SKILLS, DATA.skills())));

  private SkilledPlayers() {}

  public static ServerPlayerEntity knowing(final String skill, final int rank) {
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    final ServerWorld world = mock(ServerWorld.class);
    when(player.getWorld()).thenReturn(world);
    when(player.getServerWorld()).thenReturn(world);
    teach(player, skill, rank);
    return player;
  }

  public static ServerPlayerEntity marked(final ServerPlayerEntity player, final boolean on) {
    final EntityAttributeInstance speed = mock(EntityAttributeInstance.class);
    when(player.getAttributes()).thenReturn(mock(AttributeContainer.class));
    when(player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)).thenReturn(speed);
    when(speed.hasModifier(any())).thenReturn(on);
    return player;
  }

  public static void teach(final PlayerEntity player, final String skill, final int rank) {
    learned(player, Collections.nCopies(rank, new LearnedSkill(ShippedSkills.id(skill), 1)));
  }

  public static void teachWholeTree(final PlayerEntity player, final String branch) {
    learned(
        player,
        DATA.skills().entrySet().stream()
            .filter(entry -> entry.getValue().branch().equals(ShippedSkills.id(branch)))
            .flatMap(
                entry ->
                    Collections.nCopies(
                        entry.getValue().maxRank(), new LearnedSkill(entry.getKey(), 1))
                        .stream())
            .toList());
  }

  private static void learned(final PlayerEntity player, final List<LearnedSkill> skills) {
    when(player.getWorld().getRegistryManager()).thenReturn(REGISTRIES);
    when(player.getAttachedOrElse(any(), any()))
        .thenReturn(Map.of(HeistSkills.POOL.id(), PoolProgress.EMPTY.withLearned(skills)));
  }

  private static <T> Registry<T> registry(
      final RegistryKey<Registry<T>> key, final Map<Identifier, T> entries) {
    final SimpleRegistry<T> registry = new SimpleRegistry<>(key, Lifecycle.stable());
    entries.forEach((id, entry) -> Registry.register(registry, id, entry));
    return registry;
  }
}
