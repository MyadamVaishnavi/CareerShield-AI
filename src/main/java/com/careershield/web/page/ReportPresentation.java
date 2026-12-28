package com.careershield.web.page;

import com.careershield.risk.RiskFinding;
import com.careershield.verification.VerificationReport;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** HTML view of an existing report. Evidence and assessment decisions stay in the service. */
public record ReportPresentation(boolean messageNotAssessed, List<Indicator> indicators,
                                 List<Snippet> evidence, long high, long medium, long low) {

    static ReportPresentation from(VerificationReport report) {
        Map<String, Snippet> snippets = new LinkedHashMap<>();
        List<RiskFinding> findings = report.checks().stream()
                .flatMap(check -> check.indicators().stream())
                .sorted(Comparator.comparing(RiskFinding::severity))
                .toList();
        var indicators = findings.stream().map(finding -> new Indicator(finding, finding.evidence().stream()
                .map(item -> snippets.computeIfAbsent(item.text(), text -> new Snippet(snippets.size() + 1, text)))
                .distinct()
                .toList())).toList();
        boolean messageNotAssessed = report.checks().stream()
                .anyMatch(check -> check.code().equals("MESSAGE_NOT_PROVIDED"));
        return new ReportPresentation(messageNotAssessed, indicators, List.copyOf(snippets.values()),
                count(findings, "HIGH"), count(findings, "MEDIUM"), count(findings, "LOW"));
    }

    private static long count(List<RiskFinding> findings, String severity) {
        return findings.stream().filter(finding -> finding.severity().name().equals(severity)).count();
    }

    public record Indicator(RiskFinding finding, List<Snippet> evidence) {}

    public record Snippet(int number, String text) {}
}
