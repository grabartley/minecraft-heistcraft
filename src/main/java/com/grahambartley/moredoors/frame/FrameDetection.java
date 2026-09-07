package com.grahambartley.moredoors.frame;

public sealed interface FrameDetection {

  record Detected(Opening opening) implements FrameDetection {}

  record Refused(RefusalReason reason) implements FrameDetection {}

  static FrameDetection detected(final Opening opening) {
    return new Detected(opening);
  }

  static FrameDetection refused(final RefusalReason reason) {
    return new Refused(reason);
  }
}
