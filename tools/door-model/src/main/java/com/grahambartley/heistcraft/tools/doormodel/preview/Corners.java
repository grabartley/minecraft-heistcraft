package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.List;

public final class Corners {

  private Corners() {}

  public static List<Object> low(final List<Object> a, final List<Object> b) {
    final List<Object> corner = new ArrayList<>();
    for (int i = 0; i < a.size(); i++) {
      corner.add(min(a.get(i), b.get(i)));
    }
    return corner;
  }

  public static List<Object> high(final List<Object> a, final List<Object> b) {
    final List<Object> corner = new ArrayList<>();
    for (int i = 0; i < a.size(); i++) {
      corner.add(max(a.get(i), b.get(i)));
    }
    return corner;
  }

  public static Object min(final Object a, final Object b) {
    return Py.d(b) < Py.d(a) ? b : a;
  }

  public static Object max(final Object a, final Object b) {
    return Py.d(b) > Py.d(a) ? b : a;
  }
}
