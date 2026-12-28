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
    private static final Pattern OFFICIAL_DESTINATION = Pattern.compile(
            "(?i)\\bofficial\\b.{0,45}\\b(?:portal|site|website|page|link)\\b[^.!?;\\r\\n]{0,75}$");
    private static final Pattern QUALIFIED_CLAIM = Pattern.compile(
            "(?i)\\b(?:not|unofficial|third.party|whether|check\\s+if|verify\\s+if)\\b");

    private HostRules() {}

    static void evaluate(RiskInput input, String message, BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        List<String> reviewed = input.reviewedDomains().stream()
                .map(HostRules::normalizeDomain)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        if (input.jobUrl() != null && !input.jobUrl().isBlank()) {
            checkUrl(input.jobUrl().strip(), JOB_URL, reviewed, false, emit);
        }
        if (input.recruiterDomain() != null && !input.recruiterDomain().isBlank()) {
            // Accept a domain only. An address local part is never copied into evidence.
            String domain = normalizeDomain(input.recruiterDomain());
            if (domain != null) {
                checkDomain(new RiskFinding.Evidence(RECRUITER_DOMAIN, domain), reviewed, null, false, emit);
            }
        }
        LINK.matcher(message).results().forEach(match ->
                checkUrl(URL_SUFFIX.matcher(match.group()).replaceFirst(""), MESSAGE_URL, reviewed,
                        claimsOfficialDestination(message, match.start()), emit));
    }

    private static boolean claimsOfficialDestination(String message, int linkStart) {
        String prefix = message.substring(Math.max(0, linkStart - 150), linkStart);
        var claim = OFFICIAL_DESTINATION.matcher(prefix);
        return claim.find() && !QUALIFIED_CLAIM.matcher(prefix).find();
    }

    private static void checkUrl(String raw, RiskFinding.Evidence.Source source, List<String> reviewed,
                                 boolean claimedOfficial, BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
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
        String host = urlHost(url);
        if (host == null) {
            return;
        }
        if (url.getRawAuthority().contains("@")) {
            emit.accept(RiskRule.URL_USER_INFO, List.of(new RiskFinding.Evidence(source,
                    "User info before destination host: " + host)));
        }
        if ("http".equalsIgnoreCase(scheme)) {
            emit.accept(RiskRule.PLAIN_HTTP, List.of(new RiskFinding.Evidence(source, "http://" + host)));
        }
        checkDomain(new RiskFinding.Evidence(source, host), reviewed, url.getRawUserInfo(), claimedOfficial, emit);
    }

    /** URI.getHost() returns null for Unicode reg-names; recover only a strict authority. */
    private static String urlHost(URI url) {
        if (url.getHost() != null) {
            String host = url.getHost();
            return url.getPort() > 65_535 ? null
                    : host.startsWith("[") ? host.toLowerCase(Locale.ROOT) : normalizeDomain(host);
        }
        String authority = url.getRawAuthority();
        if (authority == null || authority.contains("%")) {
            return null;
        }
        String hostPort = authority.substring(authority.lastIndexOf('@') + 1);
        int colon = hostPort.indexOf(':');
        if (colon >= 0) {
            String port = hostPort.substring(colon + 1);
            if (!port.matches("[0-9]{1,5}") || Integer.parseInt(port) > 65_535) {
                return null;
            }
        }
        return normalizeDomain(colon < 0 ? hostPort : hostPort.substring(0, colon));
    }

    static boolean validWebUrl(String value) {
        try {
            URI uri = URI.create(value);
            return ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && urlHost(uri) != null;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static void checkDomain(RiskFinding.Evidence observed, List<String> reviewed,
                                    String userInfo, boolean claimedOfficial,
                                    BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        String host = observed.text();
        if (reviewed.stream().anyMatch(domain -> host.equals(domain) || host.endsWith("." + domain))) {
            return;
        }
        // Use whole domain labels so a coincidental substring does not become a warning.
        reviewed.stream()
                .filter(domain -> claimedOfficial || domain.equalsIgnoreCase(userInfo)
                        || ("." + host + ".").contains("." + domain + "."))
                .findFirst()
                .ifPresent(domain -> {
                    RiskFinding.Evidence destination = claimedOfficial
                            ? new RiskFinding.Evidence(observed.source(), "Claimed official destination: " + host)
                            : observed;
                    emit.accept(RiskRule.DOMAIN_MISMATCH, List.of(
                            destination, new RiskFinding.Evidence(REVIEWED_DOMAIN, domain)));
                });
    }

    static String normalizeDomain(String input) {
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
