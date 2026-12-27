package com.careershield.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class CheckRequestGuardTest {

    @Test
    void limitsEachClientWithoutTrustingForwardedHeaders() throws Exception {
        var guard = new CheckRequestGuard(1);
        var first = new MockFilterChain();
        guard.doFilter(checkRequest(), new MockHttpServletResponse(), first);
        assertThat(first.getRequest()).isNotNull();

        var next = checkRequest();
        next.addHeader("X-Forwarded-For", "192.0.2.8");
        var response = new MockHttpServletResponse();
        var blocked = new MockFilterChain();
        guard.doFilter(next, response, blocked);

        assertThat(blocked.getRequest()).isNull();
        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader("Retry-After")).isEqualTo("60");
    }

    @Test
    void rejectsUnknownLengthBeforeReadingTheBody() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/v1/checks");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();
        new CheckRequestGuard(10).doFilter(request, response, chain);
        assertThat(chain.getRequest()).isNull();
        assertThat(response.getStatus()).isEqualTo(411);
    }

    private static MockHttpServletRequest checkRequest() {
        var request = new MockHttpServletRequest("POST", "/api/v1/checks");
        request.setContent("{}".getBytes(StandardCharsets.UTF_8));
        return request;
    }
}
