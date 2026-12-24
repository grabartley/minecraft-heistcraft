package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.JobConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JobOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withJobs(new JobConfig(false, 35));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return JobOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({"jobs.villageChestsOwned,false", "jobs.grudgeFadePerDay,35"})
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({"jobs.villageChestsOwned,true", "jobs.grudgeFadePerDay,20"})
  @DisplayName("each option defaults to what the settings table says")
  void defaultsAsTheTableSays(final String id, final String value) {
    assertEquals(value, option(id).displayValue(HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest
  @CsvSource({
    "jobs.villageChestsOwned,true",
    "jobs.grudgeFadePerDay,1",
    "jobs.grudgeFadePerDay,200"
  })
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @CsvSource({"jobs.grudgeFadePerDay,0", "jobs.grudgeFadePerDay,201"})
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }

  @Test
  @DisplayName("the section is the jobs section and holds its two options in order")
  void sectionIsJobs() {
    assertEquals("jobs", JobOptions.section().id());
    assertEquals(
        List.of("jobs.villageChestsOwned", "jobs.grudgeFadePerDay"),
        JobOptions.options().stream().map(ConfigOption::id).toList());
  }
}
