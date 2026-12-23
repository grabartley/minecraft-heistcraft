package com.grahambartley.heistcraft.client.body;

import com.grahambartley.shared.guns.api.GunKeyNames;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class InteractHeld {

  private InteractHeld() {}

  public static boolean now(final MinecraftClient client) {
    if (client.currentScreen != null) {
      return false;
    }
    for (final KeyBinding binding : client.options.allKeys) {
      if (binding.getTranslationKey().equals(GunKeyNames.INTERACT)) {
        return isDown(client.getWindow().getHandle(), KeyBindingHelper.getBoundKeyOf(binding));
      }
    }
    return false;
  }

  private static boolean isDown(final long window, final InputUtil.Key key) {
    if (key.equals(InputUtil.UNKNOWN_KEY)) {
      return false;
    }
    return key.getCategory() == InputUtil.Type.MOUSE
        ? GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS
        : InputUtil.isKeyPressed(window, key.getCode());
  }
}
