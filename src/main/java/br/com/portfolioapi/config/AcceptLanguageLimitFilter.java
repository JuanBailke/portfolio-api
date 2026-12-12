package br.com.portfolioapi.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

@Configuration
public class AcceptLanguageLimitFilter {

    private static final int MAX_LOCALES = 10;

    @Bean
    public FilterRegistrationBean<Filter> localeLimitFilterRegistration() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain filterChain
            ) throws ServletException, IOException {
                HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
                    private String limitedHeaderValue() {
                        String raw = super.getHeader("Accept-Language");
                        if (raw == null || raw.isBlank()) {
                            return null;
                        }
                        List<String> parts = Arrays.stream(raw.split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .limit(MAX_LOCALES)
                                .toList();
                        return String.join(", ", parts);
                    }

                    private List<Locale> parseLimitedLocales() {
                        String header = limitedHeaderValue();
                        if (header == null || header.isBlank()) {
                            return List.of(Locale.getDefault());
                        }

                        List<Locale> locales = new ArrayList<>();
                        for (String entry : header.split(",")) {
                            String tagPart = entry.split(";")[0].trim();
                            if (tagPart.isEmpty() || "*".equals(tagPart)) {
                                continue;
                            }
                            Locale locale = Locale.forLanguageTag(tagPart);
                            if (!locale.getLanguage().isEmpty()) {
                                locales.add(locale);
                            }
                            if (locales.size() >= MAX_LOCALES) {
                                break;
                            }
                        }

                        return locales.isEmpty() ? List.of(Locale.getDefault()) : locales;
                    }

                    @Override
                    public Locale getLocale() {
                        return parseLimitedLocales().get(0);
                    }

                    @Override
                    public Enumeration<Locale> getLocales() {
                        return Collections.enumeration(parseLimitedLocales());
                    }

                    @Override
                    public String getHeader(String name) {
                        if ("Accept-Language".equalsIgnoreCase(name)) {
                            return limitedHeaderValue();
                        }
                        return super.getHeader(name);
                    }

                    @Override
                    public Enumeration<String> getHeaders(String name) {
                        if ("Accept-Language".equalsIgnoreCase(name)) {
                            String limited = limitedHeaderValue();
                            return limited != null
                                    ? Collections.enumeration(List.of(limited))
                                    : Collections.emptyEnumeration();
                        }
                        return super.getHeaders(name);
                    }
                };

                filterChain.doFilter(wrapped, response);
            }
        });
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }
}