package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.LockSounds;
import com.grahambartley.moredoors.lock.Lockpicks;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickControlPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

public class LockpickingScreen extends HandledScreen<LockpickingScreenHandler> {

  public static final int NUDGE = 1;
  public static final int TITLE_COLOUR = 0x404040;
  public static final int READOUT_COLOUR = 0xE0E0E0;
  public static final int HINT_COLOUR = 0xFFFFFF;

  private final PickInput input;
  private PickControl sent;
  private int ticks;
  private int heardLift;
  private float heardStrain;

  public LockpickingScreen(
      final LockpickingScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = LockpickingLayout.PANEL_WIDTH;
    this.backgroundHeight = LockpickingLayout.PANEL_HEIGHT;
    this.input = new PickInput(handler.data().pins());
  }

  @Override
  protected void init() {
    super.init();
    this.titleY = 6;
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  protected void handledScreenTick() {
    super.handledScreenTick();
    ticks++;
    if (input.isDragging() && this.client != null && !this.client.isWindowFocused()) {
      send(input.release());
    }
    PickCues.scrape(handler.feel(), heardLift, handler.lift(), handler.closeness())
        .ifPresent(this::play);
    PickCues.creak(heardStrain, handler.strain(), ticks).ifPresent(this::play);
    heardLift = handler.lift();
    heardStrain = handler.strain();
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
    drawStrain(context);
    drawWrench(context);
    draw(
        context,
        LockpickingSheet.frameFor(handler.data().metal()),
        x + LockpickingLayout.FRAME_X,
        y + LockpickingLayout.FRAME_Y);
    PickReadout.feelIcon(handler.feel())
        .ifPresent(
            icon ->
                draw(context, icon, x + LockpickingLayout.FEEL_X, y + LockpickingLayout.FEEL_Y));
    drawPickCondition(context);
    drawPick(context);
  }

  @Override
  protected void drawForeground(final DrawContext context, final int mouseX, final int mouseY) {
    context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, TITLE_COLOUR, false);
    context.drawText(
        this.textRenderer,
        Text.translatable(PickReadout.feelKey(handler.feel())),
        LockpickingLayout.READOUT_X,
        LockpickingLayout.READOUT_Y,
        READOUT_COLOUR,
        false);
    context.drawText(
        this.textRenderer,
        Text.translatable(
            PickReadout.TENSION_KEY, input.control().tension(), PuzzleDifficulty.MOST_TENSION),
        LockpickingLayout.READOUT_X,
        LockpickingLayout.READOUT_Y + LockpickingLayout.READOUT_LINE,
        READOUT_COLOUR,
        false);
    context.drawText(
        this.textRenderer,
        Text.translatable(PickReadout.PINS_KEY, handler.pinsSet(), handler.data().pins()),
        LockpickingLayout.PINS_X,
        LockpickingLayout.PINS_Y,
        TITLE_COLOUR,
        false);
    final Text hint = Text.translatable(PickReadout.hintKey(handler.feel()));
    context.drawText(
        this.textRenderer,
        hint,
        (LockpickingLayout.PANEL_WIDTH - this.textRenderer.getWidth(hint)) / 2,
        LockpickingLayout.HINT_Y,
        HINT_COLOUR,
        true);
  }

  @Override
  public void mouseMoved(final double mouseX, final double mouseY) {
    send(input.hover(LockpickingLayout.pinAt(mouseX - x, handler.data().pins())));
    super.mouseMoved(mouseX, mouseY);
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      send(input.press(mouseY));
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseDragged(
      final double mouseX,
      final double mouseY,
      final int button,
      final double deltaX,
      final double deltaY) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && input.isDragging()) {
      send(input.drag(mouseY));
      return true;
    }
    return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
  }

  @Override
  public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && input.isDragging()) {
      send(input.release());
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX,
      final double mouseY,
      final double horizontalAmount,
      final double verticalAmount) {
    if (verticalAmount != 0.0) {
      send(input.stepTension(verticalAmount > 0.0 ? NUDGE : -NUDGE));
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
  }

  @Override
  public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
    final Optional<PickControl> steered =
        switch (keyCode) {
          case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> Optional.of(input.stepPin(-NUDGE));
          case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> Optional.of(input.stepPin(NUDGE));
          case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> Optional.of(input.stepLift(NUDGE));
          case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> Optional.of(input.stepLift(-NUDGE));
          case GLFW.GLFW_KEY_R -> Optional.of(input.stepTension(NUDGE));
          case GLFW.GLFW_KEY_F -> Optional.of(input.stepTension(-NUDGE));
          default -> Optional.empty();
        };
    if (steered.isPresent()) {
      send(steered.get());
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private void send(final PickControl control) {
    if (control.equals(sent)) {
      return;
    }
    sent = control;
    ClientPlayNetworking.send(new PickControlPayload(handler.syncId, control));
  }

  private void play(final PickCues.Cue cue) {
    if (this.client != null) {
      this.client
          .getSoundManager()
          .play(PositionedSoundInstance.master(LockSounds.pick(), cue.pitch(), cue.volume()));
    }
  }

  private void drawPins(final DrawContext context) {
    final int pins = handler.data().pins();
    final int under = input.control().pin();
    for (int pin = 0; pin < pins; pin++) {
      final boolean set = handler.isSet(pin);
      final int rise =
          set || pin != under
              ? 0
              : LockpickingLayout.pinRise(handler.lift())
                  + LockpickingLayout.jitter(handler.closeness(), ticks);
      draw(
          context,
          set ? LockpickingSheet.PIN_SET : LockpickingSheet.PIN_UP,
          x + LockpickingLayout.pinX(pin, pins),
          y + LockpickingLayout.PIN_Y - rise);
    }
  }

  private void drawStrain(final DrawContext context) {
    draw(
        context,
        LockpickingSheet.TOLERANCE_TRACK,
        x + LockpickingLayout.TRACK_X,
        y + LockpickingLayout.TRACK_Y);
    final int filled = LockpickingLayout.strainWidth(handler.strain());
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

  private void drawWrench(final DrawContext context) {
    final int tension = input.control().tension();
    final SheetRegion wrench =
        (tension > 0 ? LockpickingSheet.WRENCH_APPLIED : LockpickingSheet.WRENCH_SLACK).region();
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(
        x + LockpickingLayout.WRENCH_X + wrench.width() / 2.0,
        y + LockpickingLayout.WRENCH_Y + wrench.height(),
        0.0);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(
            LockpickingLayout.wrenchTurn(tension, handler.feel() == PinFeel.SEIZED, ticks)));
    matrices.translate(-wrench.width() / 2.0, -(double) wrench.height(), 0.0);
    context.drawTexture(
        LockpickingSheet.TEXTURE, 0, 0, wrench.x(), wrench.y(), wrench.width(), wrench.height());
    matrices.pop();
  }

  private void drawPick(final DrawContext context) {
    final SheetRegion pick = LockpickingSheet.PICK.region();
    final int pins = handler.data().pins();
    context.enableScissor(
        x + LockpickingLayout.WINDOW_LEFT,
        y + LockpickingLayout.WINDOW_TOP,
        x + LockpickingLayout.WINDOW_RIGHT,
        y + LockpickingLayout.WINDOW_BOTTOM);
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(
        x + LockpickingLayout.pickLeft(input.control().pin(), pins),
        y + LockpickingLayout.pickTop(input.control().lift()) + (double) pick.height(),
        0.0);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(LockpickingLayout.pickBend(handler.strain())));
    matrices.translate(0.0, -(double) pick.height(), 0.0);
    context.drawTexture(
        LockpickingSheet.TEXTURE, 0, 0, pick.x(), pick.y(), pick.width(), pick.height());
    matrices.pop();
    context.disableScissor();
  }

  private void drawPickCondition(final DrawContext context) {
    final ItemStack pick = heldPick();
    if (pick.isEmpty()) {
      return;
    }
    final int left = x + LockpickingLayout.CONDITION_X;
    final int top = y + LockpickingLayout.CONDITION_Y;
    context.drawItem(pick, left, top);
    context.drawItemInSlot(this.textRenderer, pick, left, top);
  }

  private ItemStack heldPick() {
    if (this.client == null || this.client.player == null) {
      return ItemStack.EMPTY;
    }
    return Lockpicks.heldPick(this.client.player);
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
