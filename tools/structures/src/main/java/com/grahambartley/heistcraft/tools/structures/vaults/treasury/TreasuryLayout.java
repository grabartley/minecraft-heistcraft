package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MD;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

final class TreasuryLayout {

  static final String SHELL = MD + "reinforced_blackstone";
  static final String BRICKS = "polished_blackstone_bricks";
  static final String CHAIN = of("chain", "axis", "y");
  static final String HANGING_LANTERN = of("soul_lantern", "hanging", "true");
  static final String POOL = MD + "vault/black_treasury/";
  static final String RUIN = MD + "vault/scorched_blackstone";
  static final int START_Y = 40;
  static final int Y_OFFICE = 22;
  static final int Y_TOP = 27;
  static final int CEILING = 122;
  static final int SKIN_DROP = 8;

  private TreasuryLayout() {}
}
