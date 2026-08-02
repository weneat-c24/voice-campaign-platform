package com.woolf.voice.campaign.service;

import com.woolf.voice.campaign.api.Requests.AddLead;
import com.woolf.voice.campaign.domain.Lead;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Imports campaign leads from CSV files and maps extra columns into lead attributes. */
@Component
public class LeadCsvImporter {
  private final CampaignService campaignService;

  /** Uses CampaignService so imported rows follow the same validation and scheduling path as API leads. */
  public LeadCsvImporter(CampaignService campaignService) {
    this.campaignService = campaignService;
  }

  /** Reads CSV input, rejects invalid rows, and creates leads for rows with phone numbers. */
  public ImportResult importFile(String campaignId, InputStream input) throws IOException {
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
      String headerLine = reader.readLine();
      if (headerLine == null) {
        throw new IllegalArgumentException("CSV file is empty");
      }

      List<String> headers =
          parseLine(headerLine).stream()
              .map(value -> value.trim().toLowerCase(Locale.ROOT))
              .toList();
      int phoneIndex = headers.indexOf("phone_number");
      if (phoneIndex < 0) {
        throw new IllegalArgumentException("CSV requires a phone_number column");
      }
      int nameIndex = headers.indexOf("name");

      List<Lead> imported = new ArrayList<>();
      List<String> rejected = new ArrayList<>();
      String line;
      int lineNumber = 1;
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        if (line.isBlank()) {
          continue;
        }
        List<String> values = parseLine(line);
        if (phoneIndex >= values.size() || values.get(phoneIndex).isBlank()) {
          rejected.add("Line " + lineNumber + ": missing phone_number");
          continue;
        }

        Map<String, String> attributes = new HashMap<>();
        for (int index = 0; index < Math.min(headers.size(), values.size()); index++) {
          if (index != phoneIndex && index != nameIndex) {
            attributes.put(headers.get(index), values.get(index));
          }
        }
        String name = nameIndex >= 0 && nameIndex < values.size() ? values.get(nameIndex) : null;
        imported.add(
            campaignService.addLead(
                campaignId, new AddLead(values.get(phoneIndex), name, attributes)));
      }
      return new ImportResult(imported.size(), rejected.size(), rejected);
    }
  }

  /** Parses one CSV line with support for quoted commas and escaped quote characters. */
  static List<String> parseLine(String line) {
    List<String> values = new ArrayList<>();
    StringBuilder value = new StringBuilder();
    boolean quoted = false;
    for (int index = 0; index < line.length(); index++) {
      char character = line.charAt(index);
      if (character == '"') {
        if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
          value.append('"');
          index++;
        } else {
          quoted = !quoted;
        }
      } else if (character == ',' && !quoted) {
        values.add(value.toString().trim());
        value.setLength(0);
      } else {
        value.append(character);
      }
    }
    values.add(value.toString().trim());
    return values;
  }

  /** Reports how many CSV rows were imported or rejected and includes row-level errors. */
  public record ImportResult(int imported, int rejected, List<String> errors) {
  }
}
