package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.kit.gear.SaddlebagMount;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorseEntity.class)
public abstract class SaddlebagMountMixin extends AnimalEntity implements SaddlebagMount {

  @Unique private static final String KEY_SADDLEBAGS = "heistcraft_saddlebags";

  @Unique
  private static final TrackedData<ItemStack> HEISTCRAFT$SADDLEBAGS =
      DataTracker.registerData(AbstractHorseEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

  protected SaddlebagMountMixin(final EntityType<? extends AnimalEntity> type, final World world) {
    super(type, world);
  }

  @Inject(method = "initDataTracker", at = @At("TAIL"))
  private void heistcraft$trackSaddlebags(
      final DataTracker.Builder builder, final CallbackInfo ci) {
    builder.add(HEISTCRAFT$SADDLEBAGS, ItemStack.EMPTY);
  }

  @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
  private void heistcraft$saveSaddlebags(final NbtCompound nbt, final CallbackInfo ci) {
    final ItemStack saddlebags = heistcraft$saddlebags();
    if (!saddlebags.isEmpty()) {
      nbt.put(KEY_SADDLEBAGS, saddlebags.encode(getRegistryManager()));
    }
  }

  @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
  private void heistcraft$loadSaddlebags(final NbtCompound nbt, final CallbackInfo ci) {
    heistcraft$setSaddlebags(
        ItemStack.fromNbt(getRegistryManager(), nbt.getCompound(KEY_SADDLEBAGS))
            .orElse(ItemStack.EMPTY));
  }

  @Inject(method = "dropInventory", at = @At("TAIL"))
  private void heistcraft$dropSaddlebags(final CallbackInfo ci) {
    final ItemStack saddlebags = heistcraft$saddlebags();
    if (!saddlebags.isEmpty()) {
      dropStack(saddlebags);
      heistcraft$setSaddlebags(ItemStack.EMPTY);
    }
  }

  @Override
  public ItemStack heistcraft$saddlebags() {
    return dataTracker.get(HEISTCRAFT$SADDLEBAGS);
  }

  @Override
  public void heistcraft$setSaddlebags(final ItemStack saddlebags) {
    dataTracker.set(HEISTCRAFT$SADDLEBAGS, saddlebags.copy());
  }
}
