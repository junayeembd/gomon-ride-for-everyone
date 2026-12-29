package com.gomon.service;

import com.gomon.model.User;

/** Centralized, session-only authorization for admin navigation and actions. */
public final class AdminAuthorizationService {

    private AdminAuthorizationService() {
    }

    public static boolean isAdminOrSuperAdmin(User user) {
        return user != null && (hasRole(user, "ADMIN") || hasRole(user, "SUPER_ADMIN"));
    }

    public static boolean isSuperAdmin(User user) {
        return hasRole(user, "SUPER_ADMIN");
    }

    public static boolean hasPermission(User user, String permission) {
        if (!isAdminOrSuperAdmin(user) || permission == null || permission.isBlank()) {
            return false;
        }
        if (isSuperAdmin(user)) {
            return true;
        }
        String json = user.getPermissionJson();
        if (json == null) {
            return false;
        }
        String token = "\"" + permission.trim() + "\"";
        int keyIndex = json.indexOf(token);
        if (keyIndex < 0) {
            return false;
        }
        int colonIndex = json.indexOf(':', keyIndex + token.length());
        return colonIndex >= 0
                && json.substring(colonIndex + 1).trim().startsWith("true");
    }

    private static boolean hasRole(User user, String role) {
        return user != null && role.equalsIgnoreCase(user.getRole());
    }
}
