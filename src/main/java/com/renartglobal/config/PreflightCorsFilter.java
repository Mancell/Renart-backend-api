package com.renartglobal.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PreflightCorsFilter extends OncePerRequestFilter {

    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String origin = request.getHeader("Origin");
        if (origin != null) {
            // Use incoming Origin if allowed list is wildcard; else echo only if matches
            String cfg = allowedOrigins.replace(" ", "");
            boolean allowAny = "*".equals(cfg);
            boolean allowed = allowAny || cfg.contains(origin);
            if (allowed) {
                response.setHeader("Access-Control-Allow-Origin", allowAny ? "*" : origin);
                response.setHeader("Vary", "Origin");
                response.setHeader("Access-Control-Allow-Credentials", "false");
                String reqHeaders = request.getHeader("Access-Control-Request-Headers");
                response.setHeader("Access-Control-Allow-Headers", reqHeaders == null || reqHeaders.isEmpty() ? "*" : reqHeaders);
                response.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
                response.setHeader("Access-Control-Max-Age", "3600");
            }
        }

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        filterChain.doFilter(request, response);
    }
}


