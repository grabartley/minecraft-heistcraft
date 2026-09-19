package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PinOutcome;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickPinPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class LockpickingScreen extends HandledScreen<LockpickingScreenHandler> {

  public LockpickingScreen(
      final LockpickingScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = LockpickingLayout.PANEL_WIDTH;
    this.backgroundHeight = LockpickingLayout.PANEL_HEIGHT;
  }

  @Override
  protected void init() {
    super.init();
    this.titleY = 4;
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    draw(context, LockpickingSheet.PANEL, x, y);
    draw(
        context,
        LockpickingSheet.KEYWAY,
        x + LockpickingLayout.KEYWAY_X,
        y + LockpickingLayout.KEYWAY_Y);
    drawPins(context);
    drawProgress(context);
    draw(
        context,
        LockpickingSheet.frameFor(handler.data().metal()),
        x + LockpickingLayout.FRAME_X,
        y + LockpickingLayout.FRAME_Y);
    badge()
        .ifPresent(
            badge ->
                draw(context, badge, x + LockpickingLayout.BADGE_X, y + LockpickingLayout.BADGE_Y));
    draw(
        context,
        handler.pinsSet() > 0 ? LockpickingSheet.WRENCH_APPLIED : LockpickingSheet.WRENCH_SLACK,
        x + LockpickingLayout.WRENCH_X,
        y + LockpickingLayout.WRENCH_Y);
    draw(
        context,
        LockpickingSheet.PICK,
        LockpickingLayout.pickLeft(
            PickTrack.KEYWAY.pixelFor(PickTrack.KEYWAY.positionAt(mouseX, x), x),
            x,
            LockpickingSheet.PICK.region().width()),
        y + LockpickingLayout.PICK_Y);
  }

  @Override
  protected void drawForeground(final DrawContext context, final int mouseX, final int mouseY) {
    context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0x404040, false);
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    if (button == 0 && PickTrack.KEYWAY.holds(mouseX, x) && overTheKeyway(mouseY)) {
      ClientPlayNetworking.send(
          new PickPinPayload(
              handler.syncId, handler.pinsSet(), PickTrack.KEYWAY.positionAt(mouseX, x)));
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean overTheKeyway(final double mouseY) {
    final double top = y + LockpickingLayout.KEYWAY_Y;
    return mouseY >= top
        && mouseY
            < top
                + LockpickingSheet.KEYWAY.region().height()
                + LockpickingSheet.PICK.region().height();
  }

  private void drawPins(final DrawContext context) {
    for (int pin = 0; pin < handler.data().pins(); pin++) {
      draw(
          context,
          pin < handler.pinsSet() ? LockpickingSheet.PIN_SET : LockpickingSheet.PIN_UP,
          x + LockpickingLayout.pinX(pin),
          y + LockpickingLayout.PIN_Y);
    }
  }

  private void drawProgress(final DrawContext context) {
    draw(
        context,
        LockpickingSheet.TOLERANCE_TRACK,
        x + LockpickingLayout.TRACK_X,
        y + LockpickingLayout.TRACK_Y);
    final int filled = LockpickingLayout.fillWidth(handler.pinsSet(), handler.data().pins());
    if (filled > 0) {
      final SheetRegion fill = LockpickingSheet.TOLERANCE_FILL.region();
      context.drawTexture(
          LockpickingSheet.TEXTURE,
          x + LockpickingLayout.TRACK_X,
          y + LockpickingLayout.TRACK_Y,
          fill.x(),
          fill.y(),
          filled,
          fill.height());
    }
  }

  private Optional<LockpickingSheet> badge() {
    return handler.lastOutcome().flatMap(LockpickingScreen::badgeFor);
  }

  private static Optional<LockpickingSheet> badgeFor(final PinOutcome outcome) {
    return switch (outcome) {
      case SET, SOLVED -> Optional.of(LockpickingSheet.SET);
      case BINDING -> Optional.of(LockpickingSheet.BINDING);
      case STALE -> Optional.empty();
    };
  }

  private void draw(
      final DrawContext context, final LockpickingSheet entry, final int left, final int top) {
    final SheetRegion region = entry.region();
    context.drawTexture(
        LockpickingSheet.TEXTURE,
        left,
        top,
        region.x(),
        region.y(),
        region.width(),
        region.height());
  }
}
