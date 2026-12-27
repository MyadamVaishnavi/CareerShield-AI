package com.careershield.risk;

import java.net.IDN;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import static com.careershield.risk.RiskFinding.Evidence.Source.*;

final class HostRules {

    private static final Pattern LINK = Pattern.compile("(?i)\\bhttps?://[^\\s<>\"]+");
    private static final Pattern URL_SUFFIX = Pattern.compile("[),.;!?\\]'}]+$");

    private HostRules() {}

    static void evaluate(RiskInput input, String message, BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        List<String> reviewed = input.reviewedDomains().stream()
                .map(HostRules::normalizeDomain)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        if (input.jobUrl() != null && !input.jobUrl().isBlank()) {
            checkUrl(input.jobUrl().strip(), JOB_URL, reviewed, emit);
        }
        if (input.recruiterDomain() != null && !input.recruiterDomain().isBlank()) {
            // Accept a domain only. An address local part is never copied into evidence.
            String domain = normalizeDomain(input.recruiterDomain());
            if (domain != null) {
                checkDomain(new RiskFinding.Evidence(RECRUITER_DOMAIN, domain), reviewed, emit);
            }
        }
        LINK.matcher(message).results().forEach(match ->
                checkUrl(URL_SUFFIX.matcher(match.group()).replaceFirst(""), MESSAGE_URL, reviewed, emit));
    }

    private static void checkUrl(String raw, RiskFinding.Evidence.Source source, List<String> reviewed,
                                 BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        URI url;
        try {
            url = URI.create(raw);
        } catch (IllegalArgumentException exception) {
            return;
        }
        String scheme = url.getScheme();
        if (scheme == null || !Set.of("https", "http").contains(scheme.toLowerCase(Locale.ROOT))) {
            return;
        }

        // URI parsing is local. No DNS, network lookup, redirect or URL connection is used.
        String host = normalizeDomain(url.getHost());
        if (host == null) {
            return;
        }
        if (url.getRawUserInfo() != null) {
            emit.accept(RiskRule.URL_USER_INFO, List.of(new RiskFinding.Evidence(source,
                    "User info before destination host: " + host)));
        }
        if ("http".equalsIgnoreCase(scheme)) {
            emit.accept(RiskRule.PLAIN_HTTP, List.of(new RiskFinding.Evidence(source, "http://" + host)));
        }
        checkDomain(new RiskFinding.Evidence(source, host), reviewed, emit);
    }

    private static void checkDomain(RiskFinding.Evidence observed, List<String> reviewed,
                                    BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        String host = observed.text();
        if (reviewed.stream().anyMatch(domain -> host.equals(domain) || host.endsWith("." + domain))) {
            return;
        }
        // Use whole domain labels so a coincidental substring does not become a warning.
        reviewed.stream()
                .filter(domain -> ("." + host + ".").contains("." + domain + "."))
                .findFirst()
                .ifPresent(domain -> emit.accept(RiskRule.DOMAIN_MISMATCH, List.of(
                        observed, new RiskFinding.Evidence(REVIEWED_DOMAIN, domain))));
    }

    private static String normalizeDomain(String input) {
        if (input == null) {
            return null;
        }
        String value = input.strip();
        if (value.isEmpty() || value.length() > 254) {
            return null;
        }
        try {
            String domain = IDN.toASCII(value, IDN.USE_STD3_ASCII_RULES).toLowerCase(Locale.ROOT);
            if (domain.endsWith(".")) {
                domain = domain.substring(0, domain.length() - 1);
            }
            return domain.indexOf('.') > 0 ? domain : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
