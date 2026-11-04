package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.Hinge;
import net.minecraft.client.util.math.MatrixStack;

public final class HingeMatrices {

  private HingeMatrices() {}

  public static void turn(final MatrixStack matrices, final Hinge hinge, final float degrees) {
    matrices.translate(hinge.pivot().x, hinge.pivot().y, hinge.pivot().z);
    matrices.multiply(hinge.rotation(degrees));
    matrices.translate(-hinge.pivot().x, -hinge.pivot().y, -hinge.pivot().z);
  }
}
