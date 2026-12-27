package com.careershield.verification;

import com.careershield.risk.RiskFinding;
import com.careershield.employer.OpeningResult;

import java.util.List;

public record VerificationReport(String mode, List<Check> checks, List<String> limitations, OpeningResult opening) {

    public record Check(String check, State state, String code, String message,
                        List<RiskFinding.Evidence> evidence, String nextStep, List<RiskFinding> indicators) {
    }

    public enum State {
        CONFIRMED_EVIDENCE("Confirmed evidence"),
        SUSPICIOUS_INDICATOR("Suspicious indicator"),
        UNRESOLVED("Unresolved"),
        NO_INDICATOR_OBSERVED("No indicator observed");

        private final String label;

        State(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
