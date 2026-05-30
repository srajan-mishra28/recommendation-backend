package com.cardekho.recommendation.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String allowedDomain;

    public CorsConfig(@Value("${ALLOWED_DOMAIN:http://localhost:3000}") String allowedDomain) {
        this.allowedDomain = allowedDomain;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(getAllowedDomains())
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }

    private String[] getAllowedDomains() {
        return Arrays.stream(allowedDomain.split(","))
                .map(String::trim)
                .filter(domain -> !domain.isBlank())
                .toArray(String[]::new);
    }
}
