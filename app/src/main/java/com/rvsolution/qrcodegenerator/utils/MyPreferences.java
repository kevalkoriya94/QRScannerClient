package com.rvsolution.qrcodegenerator.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class MyPreferences {
    private SharedPreferences preferences;
    private int darkMode;
    private boolean isbatchMode;

    private static final String DARK_STATUS = "darkStatus";
    private static final String BATCHMODE = "batchmode";
    private static final int ZERO = 0;

    public MyPreferences(Context context) {
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
        darkMode = preferences.getInt(DARK_STATUS, ZERO);
    }

    public int getDarkMode() {
        return darkMode;
    }

    public void setDarkMode(int value) {
        preferences.edit().putInt(DARK_STATUS, value).apply();
    }

    public boolean isIsbatchMode() {
        return preferences.getBoolean(BATCHMODE,false);
    }

    public void setIsbatchMode(boolean isbatchMode) {
        preferences.edit().putBoolean(BATCHMODE, isbatchMode).apply();
    }
}