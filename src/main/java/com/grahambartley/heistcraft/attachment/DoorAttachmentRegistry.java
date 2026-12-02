package com.grahambartley.heistcraft.attachment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class DoorAttachmentRegistry {

  private static final DoorAttachmentRegistry SHARED = new DoorAttachmentRegistry();

  private final List<DoorAttachmentBinding<?>> bindings = new ArrayList<>();
  private final List<DoorAttachmentBinding<?>> view = Collections.unmodifiableList(bindings);
  private final Set<String> ids = new LinkedHashSet<>();

  public static DoorAttachmentRegistry shared() {
    return SHARED;
  }

  public <A> DoorAttachmentType<A> register(
      final DoorAttachmentType<A> type, final DoorAttachmentListener<A> listener) {
    if (!ids.add(type.id())) {
      throw new IllegalArgumentException("Attachment type " + type.id() + " is already registered");
    }
    bindings.add(new DoorAttachmentBinding<>(type, listener));
    return type;
  }

  public List<DoorAttachmentBinding<?>> bindings() {
    return view;
  }

  public boolean isEmpty() {
    return bindings.isEmpty();
  }

  public int size() {
    return bindings.size();
  }
}
