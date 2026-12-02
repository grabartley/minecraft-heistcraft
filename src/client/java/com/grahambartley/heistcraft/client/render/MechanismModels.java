package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.client.lock.FittedLockModels;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.util.Identifier;

public final class MechanismModels implements ModelLoadingPlugin {

  public static void register() {
    ModelLoadingPlugin.register(new MechanismModels());
  }

  public static List<Identifier> all() {
    final List<Identifier> models = new ArrayList<>(FittedLockModels.all());
    models.add(VaultPartsRenderer.WHEEL);
    models.add(VaultPartsRenderer.COLLAR);
    models.add(VaultPartsRenderer.BOLT);
    models.add(GateLeverRenderer.HANDLE);
    models.add(PetFlapRenderer.FLAP);
    models.add(ThermalDrillRenderer.BIT);
    models.addAll(HatchHandles.all());
    return models;
  }

  @Override
  public void onInitializeModelLoader(final Context context) {
    context.addModels(all());
  }
}
