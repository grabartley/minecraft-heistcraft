package com.grahambartley.heistcraft.client.render.gadget;

import com.grahambartley.heistcraft.client.render.thrown.ThrownPropRenderer;
import com.grahambartley.heistcraft.gadget.FlareEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.math.BlockPos;

final class FlareRenderer extends ThrownPropRenderer<FlareEntity> {

  private static final int FULL_LIGHT = 15;

  FlareRenderer(final EntityRendererFactory.Context context) {
    super(context);
  }

  @Override
  protected int getBlockLight(final FlareEntity flare, final BlockPos pos) {
    return FULL_LIGHT;
  }
}
