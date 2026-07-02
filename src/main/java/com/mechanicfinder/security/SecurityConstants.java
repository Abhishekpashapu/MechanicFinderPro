package com.mechanicfinder.security;

public class SecurityConstants {

    private SecurityConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";
    public static final String LOGIN_URL = "/api/auth/login";
    public static final String REGISTER_URL = "/api/auth/register";
    public static final String SEND_OTP_URL = "/api/auth/send-otp";
    public static final String VERIFY_OTP_URL = "/api/auth/verify-otp";
    public static final String REFRESH_TOKEN_URL = "/api/auth/refresh";
    public static final String LOGOUT_URL = "/api/auth/logout";
    public static final String SWAGGER_URLS = "/swagger-ui/**";
    public static final String API_DOCS = "/v3/api-docs/**";

    // Token expiry messages
    public static final String TOKEN_EXPIRED = "Token has expired. Please login again.";
    public static final String TOKEN_INVALID = "Invalid token. Please login again.";
    public static final String SESSION_EXPIRED = "Session expired. Please login again.";
}
