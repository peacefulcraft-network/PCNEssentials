package net.peacefulcraft.rtp.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.Set;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class ConfigurationTest {

  private static void load(String yaml) {
    new Configuration(YamlConfiguration.loadConfiguration(new StringReader(yaml)));
  }

  @Test
  void disabledRtpWithoutRangesDoesNotThrow() {
    assertDoesNotThrow(() -> load("rtp:\n  enabled: false\n"));
    assertTrue(Configuration.getRtpRanges().isEmpty());
  }

  @Test
  void disabledRtpDoesNotLoadConfiguredRanges() {
    load("rtp:\n  enabled: false\n  ranges:\n    default:\n      min: 0\n      max: 10000\n");

    assertTrue(Configuration.getRtpRanges().isEmpty());
  }

  @Test
  void enabledRtpWithoutRangesSectionDoesNotThrow() {
    assertDoesNotThrow(() -> load("rtp:\n  enabled: true\n"));
    assertTrue(Configuration.getRtpRanges().isEmpty());
  }

  @Test
  void enabledRtpWithEmptyRangesSectionLoadsNothing() {
    assertDoesNotThrow(() -> load("rtp:\n  enabled: true\n  ranges: {}\n"));
    assertTrue(Configuration.getRtpRanges().isEmpty());
  }

  @Test
  void enabledRtpLoadsValidRanges() {
    load("rtp:\n  enabled: true\n  ranges:\n    default:\n      min: 100\n      max: 5000\n"
        + "    nether:\n      min: 0\n      max: 200\n");

    assertEquals(Set.of("default", "nether"), Configuration.getRtpRanges().keySet());
    assertEquals(100, Configuration.getRtpRanges().get("default").getMinRadius());
    assertEquals(5000, Configuration.getRtpRanges().get("default").getMaxRadius());
    assertEquals(0, Configuration.getRtpRanges().get("nether").getMinRadius());
    assertEquals(200, Configuration.getRtpRanges().get("nether").getMaxRadius());
  }

  @Test
  void enabledRtpSkipsMalformedRangeEntries() {
    load("rtp:\n  enabled: true\n  ranges:\n    missingMax:\n      min: 10\n"
        + "    badShape: 5\n    good:\n      min: 1\n      max: 2\n");

    assertEquals(Set.of("good"), Configuration.getRtpRanges().keySet());
    assertEquals(1, Configuration.getRtpRanges().get("good").getMinRadius());
    assertEquals(2, Configuration.getRtpRanges().get("good").getMaxRadius());
  }

  @Test
  void disablingRtpClearsPreviouslyLoadedRanges() {
    load("rtp:\n  enabled: true\n  ranges:\n    default:\n      min: 0\n      max: 10000\n");
    assertFalse(Configuration.getRtpRanges().isEmpty());

    load("rtp:\n  enabled: false\n");

    assertTrue(Configuration.getRtpRanges().isEmpty());
  }
}
