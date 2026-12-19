package com.grahambartley.heistcraft.explosive;

import java.util.Optional;
import net.minecraft.util.math.Vec3d;

public interface ThrownProp {

  ThrownSpin spin();

  boolean liesOnItsSide();

  Optional<Vec3d> stuckFacing();
}
