package com.grahambartley.moredoors.lock;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record PickPuzzle(List<LockPin> pins, List<Integer> bindingOrder, int window) {

  public PickPuzzle {
    if (pins == null || pins.isEmpty() || pins.size() > PuzzleDifficulty.MOST_PINS) {
      throw new IllegalArgumentException("A lock has between one and eight pins");
    }
    pins = List.copyOf(pins);
    if (bindingOrder == null || !isEveryPinOnce(bindingOrder, pins.size())) {
      throw new IllegalArgumentException("Every pin binds exactly once: " + bindingOrder);
    }
    bindingOrder = List.copyOf(bindingOrder);
    for (final LockPin pin : pins) {
      if (window < 1 || pin.shearLine() + window > PuzzleDifficulty.LIFT_TOP) {
        throw new IllegalArgumentException("A pin's set window must fit its travel: " + window);
      }
    }
  }

  private static boolean isEveryPinOnce(final List<Integer> order, final int pins) {
    final Set<Integer> seen = new HashSet<>();
    for (final Integer pin : order) {
      if (pin == null || pin < 0 || pin >= pins || !seen.add(pin)) {
        return false;
      }
    }
    return seen.size() == pins;
  }

  public int size() {
    return pins.size();
  }

  public LockPin pin(final int pin) {
    return pins.get(pin);
  }

  public boolean isSet(final int pin, final int pinsSet) {
    final int turn = bindingOrder.indexOf(pin);
    return turn >= 0 && turn < pinsSet;
  }

  public int setMask(final int pinsSet) {
    int mask = 0;
    for (int turn = 0; turn < Math.min(pinsSet, size()); turn++) {
      mask |= 1 << bindingOrder.get(turn);
    }
    return mask;
  }

  public PinFeel feelOf(
      final int pin, final int tension, final int pinsSet, final boolean overset) {
    if (pin < 0 || pin >= size()) {
      return PinFeel.SPRINGY;
    }
    if (isSet(pin, pinsSet)) {
      return PinFeel.SET;
    }
    if (tension <= 0 || pinsSet >= size() || bindingOrder.get(pinsSet) != pin) {
      return PinFeel.SPRINGY;
    }
    if (overset) {
      return PinFeel.OVERSET;
    }
    final LockPin binding = pin(pin);
    if (binding.seizesUnder(tension)) {
      return PinFeel.SEIZED;
    }
    return binding.slipsUnder(tension) ? PinFeel.SPRINGY : PinFeel.BINDING;
  }
}
