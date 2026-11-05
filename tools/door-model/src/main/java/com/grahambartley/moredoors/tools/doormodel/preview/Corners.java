package com.grahambartley.moredoors.tools.doormodel.preview;

import com.grahambartley.moredoors.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.List;

public final class Corners {

  private Corners() {}

  public static List<Object> low(final List<Object> a, final List<Object> b) {
    final List<Object> corner = new ArrayList<>();
    for (int i = 0; i < a.size(); i++) {
      corner.add(Py.d(b.get(i)) < Py.d(a.get(i)) ? b.get(i) : a.get(i));
    }
    return corner;
  }

  public static List<Object> high(final List<Object> a, final List<Object> b) {
    final List<Object> corner = new ArrayList<>();
    for (int i = 0; i < a.size(); i++) {
      corner.add(Py.d(b.get(i)) > Py.d(a.get(i)) ? b.get(i) : a.get(i));
    }
    return corner;
  }
}
