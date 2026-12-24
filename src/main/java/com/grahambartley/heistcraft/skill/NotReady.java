package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.skills.api.PowerAim;
import com.grahambartley.shared.skills.api.PowerEffect;
import com.grahambartley.shared.skills.api.PowerEffectType;
import com.grahambartley.shared.skills.api.PowerRefusal;
import com.grahambartley.shared.skills.api.PowerUse;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Identifier;

public enum NotReady implements PowerEffect {
  INSTANCE;

  public static final Identifier ID = Identifier.of(HeistCraft.MOD_ID, "not_ready");
  public static final PowerRefusal REFUSAL = new PowerRefusal(ID);

  private static final PowerEffectType<NotReady> TYPE =
      PowerEffectType.register(ID, MapCodec.unit(INSTANCE));

  public static void register() {}

  @Override
  public PowerEffectType<?> type() {
    return TYPE;
  }

  @Override
  public PowerAim aim(final PowerUse use) {
    return PowerAim.refused(REFUSAL);
  }
}
