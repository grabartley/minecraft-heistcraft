package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.vault.loot.BoxAtOrigin;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.loot.VaultLootTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;

public final class BindDeedFunction extends ConditionalLootFunction {

  public static final MapCodec<BindDeedFunction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance -> addConditionsField(instance).apply(instance, BindDeedFunction::new));

  private BindDeedFunction(final List<LootCondition> conditions) {
    super(conditions);
  }

  @Override
  public LootFunctionType<BindDeedFunction> getType() {
    return VaultLootTypes.BIND_DEED;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return Set.of(LootContextParameters.ORIGIN);
  }

  @Override
  protected ItemStack process(final ItemStack stack, final LootContext context) {
    BoxAtOrigin.siteOf(context)
        .ifPresent(
            site ->
                stack.set(
                    VaultItems.deedRecord(),
                    new DeedRecord(
                        site.key(),
                        site.type(),
                        context.getWorld().getRegistryKey().getValue(),
                        site.entrance())));
    return stack;
  }
}
