package com.careershield.ai;

import java.io.IOException;
import java.util.List;

public interface AiProvider {

    String id();

    String recipient();

    boolean configured();

    /** The excerpt is the entire applicant-supplied text approved for this request. */
    List<AiClaim> extract(String excerpt) throws IOException;
}
