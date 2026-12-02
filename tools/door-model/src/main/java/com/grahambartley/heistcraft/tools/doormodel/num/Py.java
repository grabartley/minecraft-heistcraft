package com.grahambartley.heistcraft.tools.doormodel.num;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

public final class Py {

  private Py() {}

  public static double d(final Object value) {
    return ((Number) value).doubleValue();
  }

  public static boolean isInt(final Object value) {
    return value instanceof Long || value instanceof Integer;
  }

  public static Object num(final Object value) {
    return value instanceof Integer i ? (Object) (long) i : value;
  }

  public static Object add(final Object a, final Object b) {
    return isInt(a) && isInt(b) ? (Object) (lng(a) + lng(b)) : (Object) (d(a) + d(b));
  }

  public static Object sub(final Object a, final Object b) {
    return isInt(a) && isInt(b) ? (Object) (lng(a) - lng(b)) : (Object) (d(a) - d(b));
  }

  public static Object mul(final Object a, final Object b) {
    return isInt(a) && isInt(b) ? (Object) (lng(a) * lng(b)) : (Object) (d(a) * d(b));
  }

  public static Object neg(final Object a) {
    return isInt(a) ? (Object) (-lng(a)) : (Object) (-d(a));
  }

  public static Object mod(final Object a, final Object b) {
    if (isInt(a) && isInt(b)) {
      return Math.floorMod(lng(a), lng(b));
    }
    return floatMod(d(a), d(b));
  }

  public static double floatMod(final double x, final double y) {
    double mod = x % y;
    if (mod != 0) {
      if ((y < 0) != (mod < 0)) {
        mod += y;
      }
    } else {
      mod = Math.copySign(0.0, y);
    }
    return mod;
  }

  public static Object round(final Object value, final int places) {
    if (isInt(value)) {
      return num(value);
    }
    final double v = d(value);
    if (Double.isNaN(v) || Double.isInfinite(v)) {
      return v;
    }
    final double rounded = new BigDecimal(v).setScale(places, RoundingMode.HALF_EVEN).doubleValue();
    return rounded == 0 ? Math.copySign(0.0, v) : rounded;
  }

  public static Object rounded(final Object value) {
    final Object r = round(value, 4);
    if (isInt(r)) {
      return r;
    }
    final double v = (Double) r;
    if (v != Math.rint(v)) {
      return v;
    }
    if (v >= 0x1p63 || v < -0x1p63) {
      throw new IllegalArgumentException("A whole number past the range of a long: " + v);
    }
    return (long) v;
  }

  public static boolean truthy(final Object value) {
    return switch (value) {
      case null -> false;
      case Boolean b -> b;
      case Number n -> n.doubleValue() != 0;
      case String s -> !s.isEmpty();
      case Collection<?> c -> !c.isEmpty();
      case Map<?, ?> m -> !m.isEmpty();
      default -> true;
    };
  }

  public static boolean eq(final Object a, final Object b) {
    if (a instanceof Number x && b instanceof Number y) {
      return x.doubleValue() == y.doubleValue();
    }
    return Objects.equals(a, b);
  }

  private static long lng(final Object value) {
    return ((Number) value).longValue();
  }
}
