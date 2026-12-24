package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.SiteRecord;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class StaffKeyItem extends KeyItem {

  private static final String OPENS_KEY = "heistcraft.staff_key.tooltip";
  private static final String BLANK_KEY = "heistcraft.staff_key.tooltip.blank";

  public StaffKeyItem(final Settings settings) {
    super(LockMetal.IRON, settings);
  }

  @Override
  public boolean canBeCopied() {
    return false;
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    final SiteRecord site = stack.get(VaultItems.siteRecord());
    lines.add(
        (site == null
                ? Text.translatable(BLANK_KEY)
                : Text.translatable(
                    OPENS_KEY,
                    Text.translatable(VaultTypes.nameKey(site.type())),
                    site.entrance().getX(),
                    site.entrance().getZ()))
            .formatted(Formatting.GRAY));
  }
}
