package com.grahambartley.heistcraft.gunsmith;

import java.util.List;

public enum Round {
  PISTOL("pistol_round", RoundKind.PISTOL, AmmoType.STANDARD),
  SUBSONIC_PISTOL("subsonic_pistol_round", RoundKind.PISTOL, AmmoType.SUBSONIC),
  HOLLOW_POINT_PISTOL("hollow_point_pistol_round", RoundKind.PISTOL, AmmoType.HOLLOW_POINT),
  RUBBER_PISTOL("rubber_pistol_round", RoundKind.PISTOL, AmmoType.RUBBER),
  SILVER_PISTOL("silver_pistol_round", RoundKind.PISTOL, AmmoType.SILVER),
  RIFLE("rifle_round", RoundKind.RIFLE, AmmoType.STANDARD),
  SUBSONIC_RIFLE("subsonic_rifle_round", RoundKind.RIFLE, AmmoType.SUBSONIC),
  HOLLOW_POINT_RIFLE("hollow_point_rifle_round", RoundKind.RIFLE, AmmoType.HOLLOW_POINT),
  ARMOUR_PIERCING_RIFLE("armour_piercing_rifle_round", RoundKind.RIFLE, AmmoType.ARMOUR_PIERCING),
  TRACER_RIFLE("tracer_rifle_round", RoundKind.RIFLE, AmmoType.TRACER),
  SILVER_RIFLE("silver_rifle_round", RoundKind.RIFLE, AmmoType.SILVER),
  SHELL("shotgun_shell", RoundKind.SHELL, AmmoType.STANDARD),
  RUBBER_SHELL("rubber_shotgun_shell", RoundKind.SHELL, AmmoType.RUBBER),
  BREACHING_SHELL("breaching_shotgun_shell", RoundKind.SHELL, AmmoType.BREACHING),
  SILVER_SHELL("silver_shotgun_shell", RoundKind.SHELL, AmmoType.SILVER),
  SLEEP_DART("sleep_dart", RoundKind.DART, AmmoType.STANDARD),
  JAMMER_DART("jammer_dart", RoundKind.JAMMER_DART, AmmoType.STANDARD),
  NET("net", RoundKind.NET, AmmoType.STANDARD),
  HARPOON("harpoon", RoundKind.HARPOON, AmmoType.STANDARD),
  PAINT_PELLET("paint_pellet", RoundKind.PAINT, AmmoType.STANDARD),
  FLARE("flare", RoundKind.FLARE, AmmoType.STANDARD);

  private final String id;
  private final RoundKind kind;
  private final AmmoType type;

  Round(final String id, final RoundKind kind, final AmmoType type) {
    this.id = id;
    this.kind = kind;
    this.type = type;
  }

  public String id() {
    return id;
  }

  public RoundKind kind() {
    return kind;
  }

  public AmmoType type() {
    return type;
  }

  public static List<Round> of(final RoundKind kind) {
    return List.of(values()).stream().filter(round -> round.kind == kind).toList();
  }
}
