package com.mechanicfinder.util;

public final class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static final String APP_NAME = "MechanicFinderPro";
    public static final String APP_VERSION = "1.0.0";
    public static final String DEFAULT_PAGE_SIZE = "12";
    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final int MAX_PAGE_SIZE = 100;

    // API Paths
    public static final String BASE_API = "/api";
    public static final String AUTH_API = BASE_API + "/auth";
    public static final String MECHANIC_API = BASE_API + "/mechanics";
    public static final String BOOKING_API = BASE_API + "/bookings";
    public static final String REVIEW_API = BASE_API + "/mechanics/{mechanicId}/reviews";

    // Regex Patterns
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    public static final String PHONE_PATTERN = "^\\+?[1-9]\\d{9,14}$";
    public static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

    // Roles
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_MECHANIC = "ROLE_MECHANIC";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
}
