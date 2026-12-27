package com.careershield.employer;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Component
public class EmployerRegistry {

    private static final List<Employer> REVIEWED = List.of(
            guided("accenture", "Accenture", Set.of("Accenture India"),
                    "https://www.accenture.com/in-en/careers/jobsearch",
                    "https://www.accenture.com/en/support/email-employment-investment-scam-alert",
                    "Accenture employment scam alert", "India job number, for example ATCI-5700957-S2061630",
                    "Ask for the job number and search for it on Accenture Careers.", Set.of("accenture.com")),
            guided("amazon", "Amazon", Set.of("Amazon India", "AWS", "Amazon Web Services"),
                    "https://www.amazon.jobs/en/search",
                    "https://www.aboutamazon.in/news/amazon-india-news/identifying-and-protecting-against-recruitment-fraud",
                    "Amazon India recruitment fraud advisory", "Numeric Amazon Jobs ID, for example 3134249",
                    "Compare the job ID, title and location in Amazon Jobs. Use the separate official offer guidance for offer documents.",
                    Set.of("amazon.jobs", "amazon.com", "aboutamazon.in")),
            guided("walmart", "Walmart", Set.of("Walmart India", "Walmart Global Tech", "Walmart Global Tech India"),
                    "https://tech.walmart.com/content/walmart-global-tech/en_us/careers.html",
                    "https://corporate.walmart.com/privacy-security/fraud-alerts",
                    "Walmart general fraud alerts", "External Workday requisition, for example R-2711086",
                    "Open Walmart Global Tech Careers and compare the requisition on the external applicant portal.",
                    Set.of("walmart.com", "walmart.wd504.myworkdayjobs.com")),
            guided("cgi", "CGI", Set.of("CGI India"),
                    "https://www.cgi.com/india/en/careers/join-our-team-of-experienced-talented-professionals",
                    "https://www.cgi.com/en/careers/warning-fraudulent-job-offers",
                    "CGI recruitment fraud warning", "CGI posting number, for example J0626-1196",
                    "Follow the official CGI careers search and compare the Job ID on its Njoyn applicant portal.",
                    Set.of("cgi.com", "cgi.njoyn.com", "cgi.cgi.njoyn.com")),
            guided("infosys", "Infosys", Set.of("Infosys Limited", "Infosys India"),
                    "https://career.infosys.com/joblist?countrycode=IN&type=ALL",
                    "https://www.infosys.com/careers/apply/recruitment-fraud-alert.html",
                    "Infosys recruitment fraud alert and offer validation", "India job reference, for example INFSYS-EXTERNAL-254269",
                    "Search the Infosys India careers portal for the reference. Use the validator linked by Infosys for offer letters.",
                    Set.of("infosys.com")));

    public Optional<Employer> find(String employerName) {
        if (employerName == null || employerName.isBlank()) {
            return Optional.empty();
        }
        String key = normalize(employerName);
        return REVIEWED.stream()
                .filter(employer -> normalize(employer.name()).equals(key)
                        || employer.aliases().stream().map(EmployerRegistry::normalize).anyMatch(key::equals))
                .findFirst();
    }

    public List<Employer> reviewedEmployers() {
        return REVIEWED;
    }

    private static String normalize(String name) {
        return name.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static Employer guided(String id, String name, Set<String> aliases, String careers,
                                   String advisory, String advisoryLabel, String format, String guidance,
                                   Set<String> domains) {
        return new Employer(id, name, aliases, URI.create(careers), URI.create(advisory), advisoryLabel,
                format, guidance, domains, null);
    }
}
