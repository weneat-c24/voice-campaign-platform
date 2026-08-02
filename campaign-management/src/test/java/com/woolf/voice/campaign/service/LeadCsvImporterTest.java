package com.woolf.voice.campaign.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Verifies CSV parsing edge cases before imported rows are converted into leads. */
class LeadCsvImporterTest {

  /** Ensures quoted commas and escaped quotes stay inside a single parsed CSV value. */
  @Test
  void parsesQuotedCommasAndEscapedQuotes() {
    assertThat(LeadCsvImporter.parseLine("+919999999999,\"Doe, Jane\",\"said \"\"hello\"\"\""))
        .isEqualTo(List.of("+919999999999", "Doe, Jane", "said \"hello\""));
  }
}
