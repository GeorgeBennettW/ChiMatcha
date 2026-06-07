package com.chimatcha.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "ChiMatchaSession";
    private static final String KEY_LOGGED_IN = "isLoggedIn";
    private static final String KEY_IS_GUEST = "isGuest";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_BRANCH_ID = "selectedBranchId";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void login(String name, String email) {
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_GUEST, false);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public void loginAsGuest() {
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_GUEST, true);
        editor.putString(KEY_USER_NAME, "Guest");
        editor.putString(KEY_USER_EMAIL, "");
        editor.apply();
    }

    public void logout() {
        editor.clear().apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public boolean isGuest() {
        return prefs.getBoolean(KEY_IS_GUEST, false);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public void setSelectedBranchId(int id) {
        editor.putInt(KEY_BRANCH_ID, id).apply();
    }

    public int getSelectedBranchId() {
        return prefs.getInt(KEY_BRANCH_ID, 1);
    }
}
