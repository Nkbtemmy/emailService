package com.urutare.emailservice.config.security;

public class WhiteList {
    public static final String[] WHITELIST_URLS = {
            "/api/v1/email-service/swagger-ui/**",
            "/api/v1/email-service/api-docs/**",
            "/api/v1/email-service/docs/**",
            "/api/v1/email-service/assets/**",
    };
}