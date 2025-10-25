package com.ebg.util;

import com.ebg.model.User;

/**
 * Very simple in-memory session holder for the desktop app.
 */
public final class Session {
    private static volatile User currentUser;

    private Session() { }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAuthenticated() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}


