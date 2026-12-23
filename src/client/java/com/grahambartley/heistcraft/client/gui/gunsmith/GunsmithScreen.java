package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import com.grahambartley.shared.menus.client.api.ChoiceList;
import com.grahambartley.shared.menus.client.api.ChoiceListLayout;
import com.grahambartley.shared.menus.client.api.ChoiceListSprites;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class GunsmithScreen extends HandledScreen<GunsmithScreenHandler> {

  public static final Identifier BACKGROUND =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/gunsmith_bench.png");
  static final ChoiceListLayout CHOICES = new ChoiceListLayout(123, 16, 2, 3, 156, 16);

  private final ChoiceList choices;

  public GunsmithScreen(
      final GunsmithScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = GunsmithLayout.WIDTH;
    this.backgroundHeight = GunsmithLayout.HEIGHT;
    this.titleX = GunsmithLayout.INVENTORY_X;
    this.playerInventoryTitleY = GunsmithLayout.INVENTORY_LABEL_Y;
    this.choices =
        new ChoiceList(
            CHOICES,
            ChoiceListSprites.STONECUTTER,
            handler::choices,
            handler::picked,
            this::choose);
  }

  @Override
  protected void init() {
    super.init();
    choices.placeOn(x, y);
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    drawMouseoverTooltip(context, mouseX, mouseY);
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    context.drawTexture(BACKGROUND, x, y, 0, 0, GunsmithLayout.WIDTH, GunsmithLayout.HEIGHT);
    choices.draw(context, textRenderer, mouseX, mouseY);
  }

  @Override
  protected void drawMouseoverTooltip(
      final DrawContext context, final int mouseX, final int mouseY) {
    super.drawMouseoverTooltip(context, mouseX, mouseY);
    if (handler.getCursorStack().isEmpty()) {
      choices.drawTooltip(context, textRenderer, mouseX, mouseY);
    }
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    return choices.click(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean choose(final int choice) {
    final int button = handler.button(choice);
    if (client == null
        || client.interactionManager == null
        || !handler.onButtonClick(client.player, button)) {
      return false;
    }
    client
        .getSoundManager()
        .play(PositionedSoundInstance.master(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
    client.interactionManager.clickButton(handler.syncId, button);
    return true;
  }

  @Override
  public boolean mouseDragged(
      final double mouseX,
      final double mouseY,
      final int button,
      final double deltaX,
      final double deltaY) {
    return choices.drag(mouseY) || super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
  }

  @Override
  public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
    choices.release();
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    return choices.wheel(mouseX, mouseY, vertical)
        || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
  }
}
