package com.careershield.risk;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import static com.careershield.risk.RiskFinding.Evidence.Source.MESSAGE_EXCERPT;

final class MessageRules {

    // Separate adjacent claims so a no-fee statement cannot suppress a subsequent demand.
    private static final Pattern CLAUSE_BREAK = Pattern.compile(
            "(?i)[\\r\\n!;]+|(?<=\\?)\\s+|(?<!\\brs)\\.(?=\\s|$)|(?<=\\s)(?:but|however|although|yet)\\b,?"
                    + "|,(?=\\s*(?:please\\s+)?(?:pay|send|transfer|upload|share)\\b)");
    private static final Pattern PAYMENT = words("pay|payment|fees?|charges?|deposits?|money|upi|₹|inr|rs\\.?");
    private static final Pattern PAYMENT_DIRECTIVE = pattern(
            "\\b(?:pay|send|transfer|deposit|remit|submit)\\s+(?:a\\s+|the\\s+|us\\s+|via\\s+|to\\s+)?"
                    + "(?:₹|inr\\b|rs\\.?\\s*\\d|\\d|(?:platform\\s+|interview\\s+|registration\\s+|processing\\s+|"
                    + "refundable\\s+|security\\s+|training\\s+|verification\\s+|onboarding\\s+)*(?:fee|deposit|money|amount|charge|payment)\\b)"
                    + "|\\b(?:pay\\s+(?:via|using|by)\\s+upi|(?:make|complete)\\s+(?:a|the|your)\\s+payment)\\b"
                    + "|\\b(?:purchase|buy)\\b.{0,48}\\b(?:entry\\s+)?(?:voucher|ticket|pass)\\b");
    private static final Pattern PAYMENT_REQUIREMENT = pattern(
            "\\b(?:must|needs?\\s+to|ha(?:ve|s)\\s+to|requir(?:e[ds]?|ing)|mandatory|compulsory|only after)\\b");
    private static final Pattern RECRUITMENT_STEP = words(
            "interviews?|shortlist(?:ed|ing)?|recruitment|hiring|onboarding|joining|recruiting|"
                    + "application|registration|assessments?|jobs?|offers?|selection|background\\s+(?:check|verification)|document\\s+verification");
    private static final Pattern PAID_ACCESS = pattern(
            "\\b(?:buy|purchase|subscribe\\s+to|upgrade\\s+to|pay\\s+for|paid|premium)\\b"
                    + ".{0,45}\\b(?:packages?|plans?|memberships?|subscriptions?|job\\s+access)\\b"
                    + ".{0,55}\\b(?:job(?:s|\\s+(?:listings|openings|leads|access))?|referrals|interview\\s+slots|placement)\\b"
                    + "|\\b(?:pay\\s+for|purchase|buy|subscribe\\s+for)\\s+(?:access\\s+to\\s+)?"
                    + "(?:job\\s+(?:listings|openings|leads|access)|referrals|interview\\s+slots)\\b"
                    + "|\\b(?:jobs?|job\\s+listings|interviews?|referrals)\\s+(?:are\\s+|become\\s+)?(?:available|unlocked|accessible)\\s+"
                    + "(?:only\\s+)?(?:after|with|through)\\s+(?:payment|a\\s+paid\\s+package|a\\s+subscription)\\b"
                    + "|\\baccess\\s+requires\\s+(?:buying|purchasing)\\b.{0,65}\\b(?:roles|vacancies|jobs|referrals)\\b");
    private static final Pattern RECRUITMENT_ACCESS = words(
            "jobs?|vacancies|job\\s+board|recruiter\\s+contact(?:s|\\s+details)?|referrals|interviews?|placement");
    private static final Pattern COMMERCIAL_ACCESS = pattern(
            "\\b(?:pay|payment|paid|paying|buy|purchase|subscribe|premium)\\b|₹|\\binr\\s*\\d");
    private static final Pattern ACCESS_RESTRICTION = pattern(
            "\\b(?:only|restricted\\s+to|exclusive\\s+to|unlock|requires?|required|must|qualify|"
                    + "to\\s+(?:view|access|book|see)|in\\s+order\\s+to)\\b");
    private static final Pattern ACCESS_OFFER = pattern(
            "\\b(?:memberships?|subscriptions?|subscribers?|members?|plans?|packages?|access)\\b");
    private static final Pattern UNLOCK_ACCESS = words("unlock|unlocking|unlocked");
    private static final Pattern FREE_ACCESS = pattern(
            "\\b(?:same|equal)\\s+access\\b|\\b(?:free\\s+(?:access|recruitment)|for\\s+free|"
                    + "not\\s+required\\s+to\\s+(?:apply|contact|attend|view|access)|"
                    + "(?:do\\s+not|don't|don’t|never)\\s+(?:buy|purchase|subscribe))\\b");
    private static final Pattern OPTIONAL = pattern(
            "\\b(?:optional|voluntary|if\\s+you\\s+(?:choose|wish)|separate\\s+from\\s+hiring|"
                    + "at\\s+your\\s+discretion|without\\s+(?:paying|payment))\\b");
    private static final Pattern EMPLOYER_PAYS = pattern(
            "\\b(?:we|the\\s+employer|the\\s+company)\\s+(?:will\\s+)?pay\\b|"
                    + "\\b(?:salary|stipend|reimbursement)\\b.{0,35}\\b(?:is|paid|of|up\\s+to)\\b");
    private static final Pattern PAYMENT_NEGATED = pattern(
            "\\b(?:no\\s+(?:[\\p{L}-]+\\s+){0,3}(?:fees?|payment|charges?|deposits?)|"
                    + "never\\s+(?:pay|charge|ask\\s+for)|(?:do\\s+not|don't|don’t)\\s+(?:pay|send\\s+money)|"
                    + "(?:fee|payment|charge|deposit)\\s+(?:is\\s+)?not\\s+required|"
                    + "not\\s+(?:required|asked|expected)\\s+to\\s+pay|free\\s+of\\s+charge|"
                    + "(?:do\\s+not|does\\s+not|don't|doesn't|don’t|doesn’t)\\s+(?:need|have)\\s+to\\s+pay|"
                    + "no\\s+cost|(?:does\\s+not|doesn't|doesn’t|not)\\s+charge)\\b");
    private static final Pattern WARNING = pattern(
            "\\b(?:scammers?|fraudsters?|beware|watch\\s+out|report\\s+(?:any|a)\\s+(?:payment|fee)\\s+request|"
                    + "example\\s+of\\s+(?:a\\s+)?scam)\\b");
    private static final Pattern QUESTION = pattern(
            "^\\s*(?:is|are|was|were|will|do|does|did|can|should|must|would|could|how\\s+much)\\b.*\\?\\s*$");
    private static final Pattern REQUEST = words(
            "send|share|provide|submit|upload|enter|reply\\s+with|disclose|forward|give|required|need\\s+(?:your|to)|"
                    + "must\\s+be\\s+(?:entered|submitted|provided|uploaded)");
    private static final Pattern SECRET = words(
            "otp|one[- ]time\\s+(?:password|passcode|code)|verification\\s+code|password|passcode|"
                    + "cvv|upi\\s+pin|card\\s+pin|credit\\s+card\\s+(?:number|details)|debit\\s+card\\s+(?:number|details)");
    private static final Pattern PERSONAL_DATA = words(
            "aadhaar|aadhar|pan\\s+(?:card|number)|passport(?:\\s+(?:number|copy))?|government\\s+id|"
                    + "bank\\s+(?:account|details|statement)|account\\s+number|identity\\s+(?:card|document)|tax\\s+identifier");
    private static final Pattern SENSITIVE_NEGATED = pattern(
            "\\b(?:do\\s+not|don't|don’t|never)\\s+(?:send|share|provide|submit|upload|enter|disclose|ask|request)|"
                    + "\\bno\\s+(?:password|otp|documents?|bank\\s+details)\\s+(?:is\\s+|are\\s+)?(?:required|needed)|"
                    + "\\b(?:otp|password|bank\\s+details|documents?|passport(?:\\s+copy)?|aadhaar|pan\\s+(?:card|number))"
                    + "\\s+(?:is\\s+|are\\s+)?not\\s+(?:required|needed)");
    private static final Pattern PORTAL_WORKFLOW = pattern(
            "\\b(?:after\\s+(?:accepting\\s+(?:your|the)\\s+offer|offer\\s+acceptance)|"
                    + "on\\s+your\\s+first\\s+day|for\\s+payroll|after\\s+joining)\\b");
    private static final Pattern GUARANTEE = pattern(
            "\\b(?:guaranteed?\\s+(?:a\\s+|your\\s+)?(?:job(?:\\s+placement)?|employment|placement|selection|offer)|"
                    + "(?:job|employment|placement|selection|offer)\\s+(?:is\\s+)?guaranteed|"
                    + "100\\s*%\\s+(?:job\\s+placement|selection|employment|placement)|"
                    + "(?:automatic|assured)\\s+(?:job\\s+)?(?:selection|employment|placement)|"
                    + "promise\\s+(?:a\\s+)?(?:permanent\\s+)?(?:position|job|employment)\\s+to\\s+(?:every|all))\\b");
    private static final Pattern GUARANTEE_NEGATED = pattern(
            "\\b(?:no\\s+(?:job\\s+|placement\\s+)?guarantee|not\\s+guaranteed|"
                    + "(?:do\\s+not|don't|don’t|cannot|never)\\s+guarantee)\\b");
    private static final Pattern EMPLOYMENT_OUTCOME = words(
            "employment\\s+contract|job|employment|offer\\s+letter|selection|appointment|hired");
    private static final Pattern UNCONDITIONAL_ACCEPTANCE = pattern(
            "\\bno\\s+(?:candidate|applicant)\\s+will\\s+be\\s+rejected\\b");
    private static final Pattern UNCONDITIONAL = pattern(
            "\\b(?:every|all|everyone)\\b.{0,65}\\b(?:will|receives?|gets?)\\b|"
                    + "\\bregardless\\s+of\\s+(?:your\\s+)?(?:qualifications|eligibility|interview|assessment)|"
                    + "\\b(?:selection|appointment|employment)\\b.{0,45}\\bconfirmed\\b.{0,45}"
                    + "\\bwithout\\b.{0,35}\\b(?:interview|assessment)");
    private static final Pattern MERIT_CONDITION = pattern(
            "\\b(?:subject\\s+to|contingent\\s+on|depends\\s+on|if\\s+you|"
                    + "(?:successful|selected|approved)\\s+(?:applicants?|candidates?)|"
                    + "after\\s+(?:you\\s+)?(?:pass|clear|successfully\\s+complet))");
    private static final String DURATION = "(?:\\d{1,3}|one|two|three|four|five|six|seven|eight|nine|ten|"
            + "eleven|twelve|thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen|twenty|thirty|"
            + "forty|fifty|sixty|a\\s+few|a\\s+couple\\s+of)\\s+(?:minutes?|mins?|hours?|days?)";
    private static final Pattern SHORT_DEADLINE = pattern(
            "\\b(?:now|today|immediately|right\\s+away|(?:in|within)\\s+(?:the\\s+next\\s+)?" + DURATION
                    + "|(?:have|next)\\s+" + DURATION + ")\\b");
    private static final Pattern COERCION = pattern(
            "\\b(?:lose|forfeit)\\s+(?:your|the)\\s+(?:job|offer|interview|slot|eligibility|place)|"
                    + "\\b(?:offer|slot|application|eligibility)\\s+(?:will\\s+be\\s+|will\\s+)?"
                    + "(?:cancelled|canceled|withdrawn|rejected|expires?|lapses?)|"
                    + "\\bonly\\s+\\w+\\s+(?:interview\\s+)?slots?\\s+(?:remaining|left)\\b");
    private static final Pattern DISCOURAGES_VERIFICATION = pattern(
            "\\b(?:do\\s+not|don't|don’t|never)\\s+(?:contact|verify\\s+with)\\s+(?:the\\s+)?"
                    + "(?:employer|company|official\\s+(?:hr|recruiter))");
    private static final Pattern LINK = pattern("https?://[^\\s<>]+");
    private static final Pattern EMAIL = pattern("[\\p{L}\\p{N}._%+-]+@[\\p{L}\\p{N}.-]+\\.[\\p{L}]{2,}");
    private static final Pattern SECRET_VALUE = pattern(
            "\\b((?:otp|password|passcode|cvv|(?:upi\\s+|card\\s+)?pin|account\\s+number|pan\\s+number|"
                    + "passport\\s+number|aadhaar(?:\\s+number)?|(?:debit|credit|payment)\\s+card\\s+(?:number|details))"
                    + "\\s*(?:is\\s+|[:=]\\s*))[^\\s,;]+");
    private static final Pattern DIGITS = pattern("\\b\\d(?:[ -]?\\d){3,}\\b");

    private MessageRules() {}

    static void evaluate(String text, BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        // A standalone payment directive can follow an interview or shortlist sentence.
        Excerpt previousRecruitmentContext = null;
        Excerpt previousCommercialOffer = null;
        for (Excerpt excerpt : excerpts(text)) {
            String clause = Normalizer.normalize(excerpt.text(), Normalizer.Form.NFKC);
            if (matches(WARNING, clause) || matches(QUESTION, clause)) {
                previousRecruitmentContext = null;
                previousCommercialOffer = null;
                continue;
            }
            boolean recruitmentContext = matches(RECRUITMENT_STEP, clause);
            boolean feeNegated = matches(PAYMENT_NEGATED, clause) || matches(OPTIONAL, clause) || matches(EMPLOYER_PAYS, clause);
            boolean commercialOffer = matches(COMMERCIAL_ACCESS, clause) && matches(ACCESS_OFFER, clause);
            boolean accessRestricted = matches(RECRUITMENT_ACCESS, clause) && matches(ACCESS_RESTRICTION, clause)
                    && (commercialOffer || previousCommercialOffer != null
                    || matches(UNLOCK_ACCESS, clause) && matches(COMMERCIAL_ACCESS, clause));
            boolean paidAccess = !feeNegated && !matches(FREE_ACCESS, clause)
                    && (matches(PAID_ACCESS, clause) || accessRestricted);
            if (paidAccess) {
                List<RiskFinding.Evidence> support = previousCommercialOffer != null
                        ? List.of(toEvidence(previousCommercialOffer, COMMERCIAL_ACCESS), toEvidence(excerpt, ACCESS_RESTRICTION))
                        : evidence(excerpt, COMMERCIAL_ACCESS);
                emit.accept(RiskRule.PAID_JOB_ACCESS, support);
            } else if (!feeNegated) {
                checkPayment(clause, excerpt, recruitmentContext, previousRecruitmentContext, emit);
            }
            previousRecruitmentContext = recruitmentContext ? excerpt : null;
            previousCommercialOffer = commercialOffer && !feeNegated && !matches(FREE_ACCESS, clause) ? excerpt : null;
            checkSensitiveData(clause, excerpt, emit);
            boolean guarantee = matches(GUARANTEE, clause);
            boolean unconditional = !matches(MERIT_CONDITION, clause)
                    && (matches(UNCONDITIONAL_ACCEPTANCE, clause)
                    || matches(UNCONDITIONAL, clause) && matches(EMPLOYMENT_OUTCOME, clause));
            if ((guarantee || unconditional) && !matches(GUARANTEE_NEGATED, clause)) {
                Pattern anchor = guarantee ? GUARANTEE
                        : matches(UNCONDITIONAL_ACCEPTANCE, clause) ? UNCONDITIONAL_ACCEPTANCE : UNCONDITIONAL;
                emit.accept(RiskRule.GUARANTEED_PLACEMENT, evidence(excerpt, anchor));
            }
            boolean paymentDemand = paidAccess || matches(PAYMENT_DIRECTIVE, clause) && !feeNegated;
            boolean sensitiveDemand = matches(REQUEST, clause) && (matches(SECRET, clause) || matches(PERSONAL_DATA, clause))
                    && !matches(SENSITIVE_NEGATED, clause);
            boolean coercion = matches(COERCION, clause);
            boolean deadline = matches(SHORT_DEADLINE, clause);
            boolean timedOrThreatenedDemand = (paymentDemand || sensitiveDemand) && (deadline || coercion)
                    || deadline && coercion;
            if (timedOrThreatenedDemand || matches(DISCOURAGES_VERIFICATION, clause)) {
                Pattern anchor = matches(DISCOURAGES_VERIFICATION, clause) ? DISCOURAGES_VERIFICATION
                        : matches(COERCION, clause) ? COERCION : SHORT_DEADLINE;
                emit.accept(RiskRule.PRESSURE, evidence(excerpt, anchor));
            }
        }
    }

    private static void checkPayment(String clause, Excerpt excerpt, boolean recruitmentContext, Excerpt previousContext,
                                     BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        if ((recruitmentContext || previousContext != null)
                && (matches(PAYMENT_DIRECTIVE, clause)
                || matches(PAYMENT, clause) && matches(PAYMENT_REQUIREMENT, clause))) {
            Pattern anchor = matches(PAYMENT_DIRECTIVE, clause) ? PAYMENT_DIRECTIVE : PAYMENT;
            List<RiskFinding.Evidence> supportingEvidence = recruitmentContext
                    ? evidence(excerpt, anchor)
                    : List.of(toEvidence(excerpt, anchor), toEvidence(previousContext, RECRUITMENT_STEP));
            emit.accept(RiskRule.REQUIRED_FEE, supportingEvidence);
        }
    }

    private static void checkSensitiveData(String clause, Excerpt excerpt,
                                           BiConsumer<RiskRule, List<RiskFinding.Evidence>> emit) {
        if (!matches(REQUEST, clause) || matches(SENSITIVE_NEGATED, clause)) {
            return;
        }
        if (matches(SECRET, clause)) {
            emit.accept(RiskRule.CREDENTIAL_REQUEST, evidence(excerpt, SECRET));
        }
        if (matches(PERSONAL_DATA, clause) && !matches(PORTAL_WORKFLOW, clause)) {
            emit.accept(RiskRule.EARLY_PERSONAL_DATA, evidence(excerpt, PERSONAL_DATA));
        }
    }

    private static List<RiskFinding.Evidence> evidence(Excerpt excerpt, Pattern anchor) {
        return List.of(toEvidence(excerpt, anchor));
    }

    private static RiskFinding.Evidence toEvidence(Excerpt original, Pattern anchor) {
        Excerpt excerpt = focus(original, anchor);
        String masked = LINK.matcher(excerpt.text()).replaceAll("[link]");
        masked = EMAIL.matcher(masked).replaceAll("[email]");
        masked = SECRET_VALUE.matcher(masked).replaceAll("$1[redacted]");
        masked = DIGITS.matcher(masked).replaceAll("[redacted number]");
        // Bound expanded evidence even when one input clause spans the entire message.
        if (masked.length() > 400) {
            masked = masked.substring(0, 400) + "…";
        }
        return new RiskFinding.Evidence(MESSAGE_EXCERPT, masked,
                excerpt.start() < 0 ? null : excerpt.start(), excerpt.end() < 0 ? null : excerpt.end());
    }

    private static Excerpt focus(Excerpt excerpt, Pattern anchor) {
        if (excerpt.text().length() <= 400) {
            return excerpt;
        }
        String text = Normalizer.normalize(excerpt.text(), Normalizer.Form.NFKC);
        boolean originalOffsets = text.equals(excerpt.text());
        var match = anchor.matcher(text);
        if (!match.find()) {
            return new Excerpt(text.substring(0, Math.min(400, text.length())), -1, -1);
        }
        int start = Math.max(0, match.start() - 95);
        int end = Math.min(text.length(), match.end() + 160);
        if (start > 0) {
            int boundary = text.indexOf(' ', start);
            start = boundary >= 0 && boundary < match.start() ? boundary + 1 : match.start();
        }
        if (end < text.length()) {
            int boundary = text.lastIndexOf(' ', end);
            end = boundary > match.end() ? boundary : match.end();
        }
        return new Excerpt(text.substring(start, end),
                originalOffsets ? excerpt.start() + start : -1, originalOffsets ? excerpt.start() + end : -1);
    }

    private static List<Excerpt> excerpts(String text) {
        List<Excerpt> excerpts = new ArrayList<>();
        var delimiters = CLAUSE_BREAK.matcher(text);
        int start = 0;
        while (delimiters.find()) {
            addExcerpt(excerpts, text, start, delimiters.start());
            start = delimiters.end();
        }
        addExcerpt(excerpts, text, start, text.length());
        return excerpts;
    }

    private static void addExcerpt(List<Excerpt> excerpts, String text, int start, int end) {
        String original = text.substring(start, end);
        String content = original.strip();
        if (!content.isEmpty()) {
            int contentStart = start + original.indexOf(content);
            excerpts.add(new Excerpt(content, contentStart, contentStart + content.length()));
        }
    }

    private record Excerpt(String text, int start, int end) {}

    private static Pattern words(String alternatives) {
        return pattern("(?<![\\p{L}\\p{N}])(?:" + alternatives + ")(?![\\p{L}\\p{N}])");
    }

    private static Pattern pattern(String expression) {
        return Pattern.compile(expression, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    private static boolean matches(Pattern pattern, String text) {
        return pattern.matcher(text).find();
    }
}
