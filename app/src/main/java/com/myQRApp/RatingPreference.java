package com.myQRApp;

import android.content.Context;
import android.content.SharedPreferences;

public class RatingPreference {

    private static final String RATE = "RATE_APP_VC" + BuildConfig.VERSION_CODE;
    private final SharedPreferences pref;

    public RatingPreference(Context context) {
        String PREF_NAME = BuildConfig.APPLICATION_ID + BuildConfig.VERSION_CODE;
        int PRIVATE_MODE = 0;
        pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
    }


    public void rateGiven() {
        SharedPreferences.Editor editor = pref.edit();
        editor.putBoolean(RATE, false);
        editor.apply();
    }

    public boolean isGivenNot() {
        return pref.getBoolean(RATE, true);
    }


}
