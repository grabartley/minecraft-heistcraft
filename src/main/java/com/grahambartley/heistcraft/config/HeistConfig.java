package com.grahambartley.heistcraft.config;

public record HeistConfig(
    int crewMaxSize,
    int suspicionGain,
    int noticeSpeed,
    boolean awarenessIndicators,
    int markSeconds,
    boolean interiorRerollEnabled,
    int planBonus,
    CrewShares crewShares,
    boolean downedEnabled) {

  public static final int DEFAULT_CREW_MAX_SIZE = 4;
  public static final int LOWEST_CREW_MAX_SIZE = 2;
  public static final int HIGHEST_CREW_MAX_SIZE = 8;
  public static final int DEFAULT_SUSPICION_GAIN = 100;
  public static final int LOWEST_SUSPICION_GAIN = 10;
  public static final int HIGHEST_SUSPICION_GAIN = 500;
  public static final int DEFAULT_NOTICE_SPEED = 100;
  public static final int LOWEST_NOTICE_SPEED = 25;
  public static final int HIGHEST_NOTICE_SPEED = 400;
  public static final boolean DEFAULT_AWARENESS_INDICATORS = true;
  public static final int DEFAULT_MARK_SECONDS = 60;
  public static final int LOWEST_MARK_SECONDS = 10;
  public static final int HIGHEST_MARK_SECONDS = 600;
  public static final boolean DEFAULT_INTERIOR_REROLL_ENABLED = true;
  public static final int DEFAULT_PLAN_BONUS = 15;
  public static final int LOWEST_PLAN_BONUS = 0;
  public static final int HIGHEST_PLAN_BONUS = 100;
  public static final boolean DEFAULT_DOWNED_ENABLED = true;

  public static final HeistConfig DEFAULT =
      new HeistConfig(
          DEFAULT_CREW_MAX_SIZE,
          DEFAULT_SUSPICION_GAIN,
          DEFAULT_NOTICE_SPEED,
          DEFAULT_AWARENESS_INDICATORS,
          DEFAULT_MARK_SECONDS,
          DEFAULT_INTERIOR_REROLL_ENABLED,
          DEFAULT_PLAN_BONUS,
          CrewShares.DEFAULT,
          DEFAULT_DOWNED_ENABLED);

  public HeistConfig {
    crewMaxSize = Math.clamp(crewMaxSize, LOWEST_CREW_MAX_SIZE, HIGHEST_CREW_MAX_SIZE);
    suspicionGain = Math.clamp(suspicionGain, LOWEST_SUSPICION_GAIN, HIGHEST_SUSPICION_GAIN);
    noticeSpeed = Math.clamp(noticeSpeed, LOWEST_NOTICE_SPEED, HIGHEST_NOTICE_SPEED);
    markSeconds = Math.clamp(markSeconds, LOWEST_MARK_SECONDS, HIGHEST_MARK_SECONDS);
    planBonus = Math.clamp(planBonus, LOWEST_PLAN_BONUS, HIGHEST_PLAN_BONUS);
    crewShares = crewShares == null ? CrewShares.DEFAULT : crewShares;
  }

  public HeistConfig withCrewMaxSize(final int updated) {
    return new HeistConfig(
        updated,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withSuspicionGain(final int updated) {
    return new HeistConfig(
        crewMaxSize,
        updated,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withNoticeSpeed(final int updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        updated,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withAwarenessIndicators(final boolean updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        updated,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withMarkSeconds(final int updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        updated,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withInteriorRerollEnabled(final boolean updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        updated,
        planBonus,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withPlanBonus(final int updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        updated,
        crewShares,
        downedEnabled);
  }

  public HeistConfig withCrewShares(final CrewShares updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        updated,
        downedEnabled);
  }

  public HeistConfig withDownedEnabled(final boolean updated) {
    return new HeistConfig(
        crewMaxSize,
        suspicionGain,
        noticeSpeed,
        awarenessIndicators,
        markSeconds,
        interiorRerollEnabled,
        planBonus,
        crewShares,
        updated);
  }
}
