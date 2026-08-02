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

@Component
public class LeadCsvImporter {
    private final CampaignService campaignService;

    public LeadCsvImporter(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    public ImportResult importFile(String campaignId, InputStream input) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV file is empty");
            }
            List<String> headers = parseLine(headerLine).stream()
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
                if (line.isBlank()) continue;
                List<String> values = parseLine(line);
                if (phoneIndex >= values.size() || values.get(phoneIndex).isBlank()) {
                    rejected.add("Line " + lineNumber + ": missing phone_number");
                    continue;
                }
                Map<String, String> attributes = new HashMap<>();
                for (int i = 0; i < Math.min(headers.size(), values.size()); i++) {
                    if (i != phoneIndex && i != nameIndex) attributes.put(headers.get(i), values.get(i));
                }
                String name = nameIndex >= 0 && nameIndex < values.size() ? values.get(nameIndex) : null;
                imported.add(campaignService.addLead(campaignId,
                        new AddLead(values.get(phoneIndex), name, attributes)));
            }
            return new ImportResult(imported.size(), rejected.size(), rejected);
        }
    }

    static List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"'); i++;
                } else quoted = !quoted;
            } else if (ch == ',' && !quoted) {
                values.add(value.toString().trim()); value.setLength(0);
            } else value.append(ch);
        }
        values.add(value.toString().trim());
        return values;
    }

    public record ImportResult(int imported, int rejected, List<String> errors) {}
}
