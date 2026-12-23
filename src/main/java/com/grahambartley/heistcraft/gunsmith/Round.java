package com.grahambartley.heistcraft.gunsmith;

import java.util.List;

public enum Round {
  PISTOL("pistol_round", RoundKind.PISTOL),
  SUBSONIC_PISTOL("subsonic_pistol_round", RoundKind.PISTOL),
  HOLLOW_POINT_PISTOL("hollow_point_pistol_round", RoundKind.PISTOL),
  RUBBER_PISTOL("rubber_pistol_round", RoundKind.PISTOL),
  SILVER_PISTOL("silver_pistol_round", RoundKind.PISTOL),
  RIFLE("rifle_round", RoundKind.RIFLE),
  SUBSONIC_RIFLE("subsonic_rifle_round", RoundKind.RIFLE),
  HOLLOW_POINT_RIFLE("hollow_point_rifle_round", RoundKind.RIFLE),
  ARMOUR_PIERCING_RIFLE("armour_piercing_rifle_round", RoundKind.RIFLE),
  TRACER_RIFLE("tracer_rifle_round", RoundKind.RIFLE),
  SILVER_RIFLE("silver_rifle_round", RoundKind.RIFLE),
  SHELL("shotgun_shell", RoundKind.SHELL),
  RUBBER_SHELL("rubber_shotgun_shell", RoundKind.SHELL),
  BREACHING_SHELL("breaching_shotgun_shell", RoundKind.SHELL),
  SILVER_SHELL("silver_shotgun_shell", RoundKind.SHELL),
  SLEEP_DART("sleep_dart", RoundKind.DART),
  JAMMER_DART("jammer_dart", RoundKind.JAMMER_DART),
  NET("net", RoundKind.NET),
  HARPOON("harpoon", RoundKind.HARPOON),
  PAINT_PELLET("paint_pellet", RoundKind.PAINT),
  FLARE("flare", RoundKind.FLARE);

  private final String id;
  private final RoundKind kind;

  Round(final String id, final RoundKind kind) {
    this.id = id;
    this.kind = kind;
  }

  public String id() {
    return id;
  }

  public RoundKind kind() {
    return kind;
  }

  public boolean standard() {
    return of(kind).getFirst() == this;
  }

  public boolean silver() {
    return this == SILVER_PISTOL || this == SILVER_RIFLE || this == SILVER_SHELL;
  }

  public boolean hollowPoint() {
    return this == HOLLOW_POINT_PISTOL || this == HOLLOW_POINT_RIFLE;
  }

  public static List<Round> of(final RoundKind kind) {
    return List.of(values()).stream().filter(round -> round.kind == kind).toList();
  }
}
