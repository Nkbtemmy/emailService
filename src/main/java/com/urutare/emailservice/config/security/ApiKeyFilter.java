
// Updated ApiKeyFilter.java
package com.urutare.emailservice.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${app.api.key}")
    private String apiKey;

    private static final String API_KEY_HEADER = "X-API-KEY";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // Check if the request path is whitelisted
        if (isWhitelisted(requestPath)) {
            // Skip API key validation for whitelisted endpoints
            filterChain.doFilter(request, response);
            return;
        }

        String requestApiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey.equals(requestApiKey)) {
            filterChain.doFilter(request, response); // proceed
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Unauthorized: Invalid API Key\", \"message\": \"Please provide a valid API key in the " + API_KEY_HEADER + " header\"}");
        }
    }

    /**
     * Check if the request path is whitelisted using the predefined WHITELIST_URLS
     * @param requestPath the request URI path
     * @return true if whitelisted, false otherwise
     */
    private boolean isWhitelisted(String requestPath) {
        return Arrays.stream(WhiteList.WHITELIST_URLS)
                .anyMatch(pattern -> matchesPattern(requestPath, pattern));
    }

    /**
     * Pattern matching for wildcards - supports /** wildcard pattern
     * @param path the request path
     * @param pattern the pattern to match (supports /** wildcards)
     * @return true if path matches pattern
     */
    private boolean matchesPattern(String path, String pattern) {
        if (pattern.endsWith("/**")) {
            // Remove /** from pattern and check if path starts with the base pattern
            String basePattern = pattern.substring(0, pattern.length() - 3);
            return path.startsWith(basePattern);
        }
        // Exact match for patterns without wildcards
        return path.equals(pattern);
    }
}