package com.example.store;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Enumeration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration(proxyBeanMethods = false)
public class ApiAccessConfiguration {

    @Bean
    FilterRegistrationBean<OncePerRequestFilter> apiAccessFilter(
            @Value("${STORE_API_TOKEN:}") String token) {

        if (!token.matches("[a-fA-F0-9]{64}")) {
            throw new IllegalStateException(
                    "Set STORE_API_TOKEN to a 64-character hexadecimal token.");
        }

        byte[] expectedToken = token.getBytes(StandardCharsets.UTF_8);

        OncePerRequestFilter filter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain chain) throws ServletException, IOException {

                response.setHeader("Cache-Control", "no-store");

                Enumeration<String> headers = request.getHeaders("Authorization");
                if (hasValidToken(headers, expectedToken)) {
                    chain.doFilter(request, response);
                    return;
                }

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setHeader("WWW-Authenticate", "Bearer");
                response.setContentType("application/json");
                response.getWriter().write("""
                        {"error":"UNAUTHORIZED","message":"A valid service credential is required.","status":401}
                        """);
            }
        };

        var registration = new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/api/*");
        return registration;
    }

    private static boolean hasValidToken(
            Enumeration<String> headers, byte[] expectedToken) {

        if (!headers.hasMoreElements()) {
            return false;
        }

        String header = headers.nextElement();
        String prefix = "Bearer ";

        if (headers.hasMoreElements()
                || !header.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return false;
        }

        byte[] suppliedToken = header.substring(prefix.length())
                .getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expectedToken, suppliedToken);
    }
}