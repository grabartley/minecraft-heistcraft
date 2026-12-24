package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.unique.UniqueLuck;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public record PrizeRoll(List<ItemStack> ordinary, Optional<ItemStack> unique) {

  private static final long ORDINARY_SALT = 0x5DEECE66DL;
  private static final long UNIQUE_SALT = 0x2545F4914F6CDD1DL;

  public static final Codec<PrizeRoll> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      ItemStack.CODEC.listOf().fieldOf("ordinary").forGetter(PrizeRoll::ordinary),
                      ItemStack.CODEC.optionalFieldOf("unique").forGetter(PrizeRoll::unique))
                  .apply(instance, PrizeRoll::new));

  public PrizeRoll {
    ordinary = ordinary.stream().filter(stack -> !stack.isEmpty()).toList();
    unique = unique.filter(stack -> !stack.isEmpty());
  }

  public static PrizeRoll of(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final ServerPlayerEntity player,
      final UUID owner) {
    final long run = InteriorRoll.seed(world.getSeed(), site.key(), site.runs());
    final List<ItemStack> ordinary =
        world
            .getServer()
            .getReloadableRegistries()
            .getLootTable(VaultTables.prizeFor(site.type()))
            .generateLoot(
                new LootContextParameterSet.Builder(world)
                    .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(box))
                    .add(LootContextParameters.THIS_ENTITY, player)
                    .build(LootContextTypes.CHEST),
                ordinarySeed(run, box, owner));
    ordinary.forEach(StolenStamp::stampLoot);
    final Optional<Identifier> unique =
        VaultTypes.of(world, site.type())
            .uniques()
            .flatMap(
                uniques ->
                    uniques.roll(
                        Random.create(uniqueSeed(run, box, owner)),
                        UniqueLuck.extraPoints(player, site.type()),
                        ServerConfigHolder.current().vaults(),
                        Registries.ITEM::containsId));
    return new PrizeRoll(ordinary, unique.map(id -> new ItemStack(Registries.ITEM.get(id))));
  }

  static long ordinarySeed(final long run, final BlockPos box, final UUID owner) {
    return seed(run, ORDINARY_SALT, box, owner);
  }

  static long uniqueSeed(final long run, final BlockPos box, final UUID owner) {
    return seed(run, UNIQUE_SALT, box, owner);
  }

  private static long seed(final long run, final long salt, final BlockPos box, final UUID owner) {
    return ShareSeed.of(run ^ salt, 0, box.asLong(), owner);
  }

  public List<ItemStack> stacks() {
    return Stream.concat(ordinary.stream(), unique.stream()).map(ItemStack::copy).toList();
  }
}
