package com.careershield.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
final class CheckRequestGuard extends OncePerRequestFilter {

    private static final long MAX_BODY_BYTES = 32 * 1024;
    private static final int MAX_TRACKED_CLIENTS = 4_096;
    private final Map<String, Integer> counts = new HashMap<>();
    private final int perMinute;
    private long window;

    CheckRequestGuard(@Value("${careershield.checks-per-minute:10}") int perMinute) {
        this.perMinute = Math.max(1, perMinute);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("Content-Security-Policy", "default-src 'self'; img-src 'self' data:; object-src 'none'; base-uri 'none'; "
                + "frame-ancestors 'none'; form-action 'self'");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("X-Content-Type-Options", "nosniff");
        boolean api = request.getRequestURI().startsWith(request.getContextPath() + "/api/");
        if (request.getMethod().equals("POST")) {
            response.setHeader("Cache-Control", "no-store");
            if (request.getContentLengthLong() > MAX_BODY_BYTES) {
                reject(response, api, 413, "PAYLOAD_TOO_LARGE", "The request exceeds the 32 KiB limit.");
                return;
            }
            if (request.getContentLengthLong() < 0) {
                reject(response, api, 411, "LENGTH_REQUIRED", "Send a request with a known content length.");
                return;
            }
            if ("cross-site".equals(request.getHeader("Sec-Fetch-Site"))) {
                reject(response, api, 403, "CROSS_SITE_REQUEST", "Submit checks directly from CareerShield AI.");
                return;
            }
            long minute = Instant.now().getEpochSecond() / 60;
            if (!admit(request.getRemoteAddr(), minute)) {
                response.setHeader("Retry-After", "60");
                reject(response, api, 429, "RATE_LIMITED", "Too many checks. Try again in a minute.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private synchronized boolean admit(String client, long minute) {
        if (minute != window) {
            counts.clear();
            window = minute;
        }
        int count = counts.getOrDefault(client, 0);
        if (count >= perMinute || count == 0 && counts.size() >= MAX_TRACKED_CLIENTS) {
            return false;
        }
        counts.put(client, count + 1);
        return true;
    }

    private static void reject(HttpServletResponse response, boolean api, int status, String code, String detail)
            throws IOException {
        response.setStatus(status);
        if (api) {
            response.setContentType("application/problem+json;charset=UTF-8");
            // Values are fixed server strings, never derived from the request.
            response.getWriter().printf("{\"status\":%d,\"code\":\"%s\",\"detail\":\"%s\"}", status, code, detail);
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().printf("<!doctype html><html lang=\"en\"><meta charset=\"utf-8\">"
                    + "<title>CareerShield AI</title><main><h1>Check could not be submitted</h1>"
                    + "<p>%s</p><a href=\"/\">Return to CareerShield AI</a></main></html>", detail);
        }
    }
}
