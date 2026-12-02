package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.UUID;

public final class GetawayRules {

  public static final float CLEAN_RUN_LUCK = 1.0f;

  private GetawayRules() {}

  public static boolean pays(final VaultRun run, final UUID player, final boolean gotAway) {
    return gotAway && run.owesGetaway(player);
  }

  public static float luck(final float playerLuck, final boolean cleanRun) {
    return cleanRun ? playerLuck + CLEAN_RUN_LUCK : playerLuck;
  }
}
