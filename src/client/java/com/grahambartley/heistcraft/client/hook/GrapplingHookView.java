package com.grahambartley.heistcraft.client.hook;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.hook.GrapplingHookClips;
import com.grahambartley.heistcraft.vault.kit.hook.GrapplingHookItem;
import com.grahambartley.heistcraft.vault.kit.hook.GrapplingHooks;
import com.grahambartley.shared.animation.client.api.ClientClips;
import com.grahambartley.shared.grapple.client.api.GrappleRope;
import com.grahambartley.shared.grapple.client.api.GrappleRopes;
import com.grahambartley.shared.hud.client.api.FillRing;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class GrapplingHookView {

  private static final Identifier ROPE =
      Identifier.ofVanilla("textures/block/stripped_oak_log.png");
  private static final Vec3d MUZZLE = new Vec3d(8.0, 12.6, -3.0);
  private static final Identifier FIRED = Identifier.of(HeistCraft.MOD_ID, "fired");

  private static boolean ledgeInReach;

  private GrapplingHookView() {}

  public static void register() {
    final Item hook = HeistGear.grapplingHook();
    GrappleRopes.register(GrapplingHooks.PULL, GrappleRope.fromItem(ROPE, hook, MUZZLE));
    ModelPredicateProviderRegistry.register(
        hook, FIRED, (stack, world, holder, seed) -> isFiredBy(holder, stack) ? 1.0f : 0.0f);
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> ledgeInReach = client.player != null && isLedgeInReachOf(client.player));
    HudRenderCallback.EVENT.register(GrapplingHookView::renderMark);
  }

  private static boolean isFiredBy(final LivingEntity holder, final ItemStack stack) {
    return holder instanceof AbstractClientPlayerEntity player
        && (player.getMainHandStack() == stack || player.getOffHandStack() == stack)
        && ClientClips.playing(player, 0.0f).stream()
            .anyMatch(playing -> playing.play().clip().equals(GrapplingHookClips.RIDE));
  }

  private static boolean isLedgeInReachOf(final ClientPlayerEntity player) {
    for (final Hand hand : Hand.values()) {
      if (player.getStackInHand(hand).getItem() instanceof GrapplingHookItem hook) {
        return !player.getItemCooldownManager().isCoolingDown(hook)
            && hook.inReachOf(player).isPresent();
      }
    }
    return false;
  }

  private static void renderMark(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (ledgeInReach
        && !client.options.hudHidden
        && client.options.getPerspective().isFirstPerson()) {
      FillRing.CROSSHAIR.drawRoundCrosshair(context, 1.0f);
    }
  }
}
