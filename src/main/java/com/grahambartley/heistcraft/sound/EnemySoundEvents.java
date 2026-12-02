package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class EnemySoundEvents {

  public static final SoundEvent TURNKEY_AMBIENT = event("entity.turnkey.ambient");
  public static final SoundEvent TURNKEY_HURT = event("entity.turnkey.hurt");
  public static final SoundEvent TURNKEY_DEATH = event("entity.turnkey.death");
  public static final SoundEvent BELLRINGER_AMBIENT = event("entity.bellringer.ambient");
  public static final SoundEvent BELLRINGER_HURT = event("entity.bellringer.hurt");
  public static final SoundEvent BELLRINGER_DEATH = event("entity.bellringer.death");
  public static final SoundEvent CLERK_AMBIENT = event("entity.clerk.ambient");
  public static final SoundEvent CLERK_HURT = event("entity.clerk.hurt");
  public static final SoundEvent CLERK_DEATH = event("entity.clerk.death");
  public static final SoundEvent CLERK_CALL = event("entity.clerk.call");
  public static final SoundEvent BAILIFF_AMBIENT = event("entity.bailiff.ambient");
  public static final SoundEvent BAILIFF_HURT = event("entity.bailiff.hurt");
  public static final SoundEvent BAILIFF_DEATH = event("entity.bailiff.death");
  public static final SoundEvent BAILIFF_STEP = event("entity.bailiff.step");
  public static final SoundEvent BAILIFF_CLANK = event("entity.bailiff.clank");
  public static final SoundEvent AUDITOR_AMBIENT = event("entity.auditor.ambient");
  public static final SoundEvent AUDITOR_HURT = event("entity.auditor.hurt");
  public static final SoundEvent AUDITOR_DEATH = event("entity.auditor.death");
  public static final SoundEvent AUDITOR_PHASE = event("entity.auditor.phase");
  public static final SoundEvent AUDITOR_LEVY = event("entity.auditor.levy");

  public static final List<SoundEvent> ALL =
      List.of(
          TURNKEY_AMBIENT,
          TURNKEY_HURT,
          TURNKEY_DEATH,
          BELLRINGER_AMBIENT,
          BELLRINGER_HURT,
          BELLRINGER_DEATH,
          CLERK_AMBIENT,
          CLERK_HURT,
          CLERK_DEATH,
          CLERK_CALL,
          BAILIFF_AMBIENT,
          BAILIFF_HURT,
          BAILIFF_DEATH,
          BAILIFF_STEP,
          BAILIFF_CLANK,
          AUDITOR_AMBIENT,
          AUDITOR_HURT,
          AUDITOR_DEATH,
          AUDITOR_PHASE,
          AUDITOR_LEVY);

  private EnemySoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
