package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.passive.ConPassives;
import com.grahambartley.heistcraft.passive.GhostMovement;
import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.shared.skills.api.PointCurve;
import com.grahambartley.shared.skills.api.SkillPool;
import net.minecraft.util.Identifier;

public final class HeistSkills {

  public static final PointCurve CURVE = new PointCurve(200, 1.0);

  public static final SkillPool POOL =
      SkillPool.builder(Identifier.of(HeistCraft.MOD_ID, "tricks"), CURVE)
          .capped()
          .enabledWhen(SkillSwitch::on)
          .cooldownCut(GhostPassives::cooldownCuts)
          .cooldownCut(ConPassives::cooldownCuts)
          .cooldownCut(LoudPassives::cooldownCuts)
          .register();

  private HeistSkills() {}

  public static void register() {
    NotReady.register();
    GhostMovement.register();
    DoorwayRush.register();
    SkillNotices.register();
    RunExperience.register();
    SkillAdvancements.register();
  }
}
