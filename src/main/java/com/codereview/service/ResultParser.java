package com.codereview.service;

import com.codereview.model.Finding;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Parses the two-level JSON envelope from "claude --output-format json".
 *
 * Outer: { type, subtype, is_error, result(string), total_cost_usd, duration_ms, session_id }
 * Inner (result field): { summary, findings[] }
 */
@Service
public class ResultParser {

    private static final Logger log = LoggerFactory.getLogger(ResultParser.class);
    private static final Map<String, Integer> SEVERITY_ORDER =
        Map.of("critical", 0, "high", 1, "medium", 2, "low", 3);
    private final ObjectMapper mapper = new ObjectMapper();

    public record ParsedResult(String summary, List<Finding> findings,
                                double costUsd, long durationMs, String sessionId) {}

    public ParsedResult parse(String envelopeJson) throws Exception {
        JsonNode envelope = mapper.readTree(envelopeJson);
        if (envelope.path("is_error").asBoolean(false))
            throw new RuntimeException("Claude is_error=true: " + envelope.path("result").asText());

        double costUsd   = envelope.path("total_cost_usd").asDouble(0);
        long durationMs  = envelope.path("duration_ms").asLong(0);
        String sessionId = envelope.path("session_id").asText("");

        String innerRaw = stripFences(envelope.path("result").asText().trim());
        JsonNode inner;
        try {
            inner = mapper.readTree(innerRaw);
        } catch (Exception e) {
            log.warn("Inner JSON parse failed, attempting recovery");
            int start = innerRaw.indexOf('{'), end = innerRaw.lastIndexOf('}');
            if (start >= 0 && end > start) inner = mapper.readTree(innerRaw.substring(start, end + 1));
            else throw new RuntimeException("Cannot parse Claude inner JSON: " + innerRaw, e);
        }

        List<Finding> findings = new ArrayList<>();
        for (JsonNode n : inner.path("findings")) {
            Finding f = new Finding();
            f.setFile(n.path("file").asText());
            f.setLine(n.path("line").asInt(0));
            f.setSeverity(n.path("severity").asText("low"));
            f.setCategory(n.path("category").asText("maintainability"));
            f.setIssue(n.path("issue").asText());
            f.setSuggestion(n.path("suggestion").asText());
            findings.add(f);
        }
        findings.sort(Comparator.comparingInt(f -> SEVERITY_ORDER.getOrDefault(f.getSeverity(), 99)));
        return new ParsedResult(inner.path("summary").asText("No summary."), findings, costUsd, durationMs, sessionId);
    }

    private String stripFences(String s) {
        if (s.startsWith("```")) {
            int nl = s.indexOf('\n');
            if (nl >= 0) s = s.substring(nl + 1);
            if (s.endsWith("```")) s = s.substring(0, s.length() - 3);
        }
        return s.trim();
    }
}
