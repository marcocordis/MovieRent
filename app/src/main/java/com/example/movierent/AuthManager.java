package com.example.movierent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthManager {

    private static FirebaseAuth mAuth;

    private static FirebaseAuth getAuth() {
        if (mAuth == null) {
            try {
                mAuth = FirebaseAuth.getInstance();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return mAuth;
    }

    public static FirebaseUser getUser() {
        FirebaseAuth auth = getAuth();
        return auth != null ? auth.getCurrentUser() : null;
    }

    public static boolean isLoggedIn() {
        return getUser() != null;
    }

    public static String getEmail() {
        FirebaseUser user = getUser();
        return user != null ? user.getEmail() : null;
    }

    public static void logout() {
        FirebaseAuth auth = getAuth();
        if (auth != null) auth.signOut();
    }
}
