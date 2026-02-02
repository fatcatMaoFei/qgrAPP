package com.qiuguanru.coursenotes.data;

import android.content.Context;
import android.content.SharedPreferences;

public final class AuthStore {
    private static final String PREF = "course_notes_auth";
    private static final String KEY_TOKEN = "token";

    private AuthStore() {
    }

    public static void saveToken(Context context, String token) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_TOKEN, token == null ? "" : token).apply();
    }

    public static String getToken(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String token = sp.getString(KEY_TOKEN, "");
        return token == null ? "" : token;
    }

    public static void clear(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().clear().apply();
    }
}

