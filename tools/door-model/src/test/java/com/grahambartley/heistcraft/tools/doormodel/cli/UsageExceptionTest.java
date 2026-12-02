package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class UsageExceptionTest {

  @Test
  void carriesTheMessageShownToTheUser() {
    final UsageException e = new UsageException("Missing -Pstyle.");
    assertEquals("Missing -Pstyle.", e.getMessage());
    assertNull(e.getCause());
  }

  @Test
  void isUncheckedSoCommandsNeedNotDeclareIt() {
    assertInstanceOf(RuntimeException.class, new UsageException("x"));
  }
}
