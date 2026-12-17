package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.vault.VaultTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class SurveyMapItem extends Item {

  private static final String NAME_KEY = "item.heistcraft.survey_map.to";

  public SurveyMapItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack held = user.getStackInHand(hand);
    if (world instanceof ServerWorld server && user instanceof ServerPlayerEntity holder) {
      SurveyJobs.begin(server, holder, target(held));
    }
    return TypedActionResult.success(held, world.isClient());
  }

  @Override
  public Text getName(final ItemStack stack) {
    return Text.translatable(NAME_KEY, placeName(target(stack)));
  }

  static Text placeName(final SurveyTarget target) {
    return Text.translatable(target.nameKey());
  }

  static SurveyTarget target(final ItemStack stack) {
    return stack.getOrDefault(VaultKit.surveyTarget(), SurveyTarget.of(VaultTypes.WAYSTATION));
  }
}
