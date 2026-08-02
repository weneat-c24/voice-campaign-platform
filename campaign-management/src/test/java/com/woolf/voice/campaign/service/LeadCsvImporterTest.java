package com.woolf.voice.campaign.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class LeadCsvImporterTest {
    @Test
    void parsesQuotedCommasAndEscapedQuotes() {
        assertThat(LeadCsvImporter.parseLine("+919999999999,\"Doe, Jane\",\"said \"\"hello\"\"\""))
                .isEqualTo(List.of("+919999999999", "Doe, Jane", "said \"hello\""));
    }
}
