package com.memeverse.util;

import java.util.regex.Pattern;

public final class CampusUtil {
    private static final Pattern EDU_EMAIL = Pattern.compile(
            "^[\\w.+-]+@([\\w-]+(?:\\.[\\w-]+)*\\.(?:edu|edu\\.[a-z]{2,}))$",
            Pattern.CASE_INSENSITIVE
    );

    private CampusUtil() {}

    public static String extractCampusDomain(String email) {
        if (email == null) return null;
        var matcher = EDU_EMAIL.matcher(email.trim());
        if (matcher.matches()) {
            return matcher.group(1).toLowerCase();
        }
        return null;
    }

    public static boolean isCollegeEmail(String email) {
        return extractCampusDomain(email) != null;
    }
}
