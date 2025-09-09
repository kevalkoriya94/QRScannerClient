package com.myQRApp.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeChangeReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Ensure the action is the expected one before proceeding
        if (intent != null && Intent.ACTION_TIME_CHANGED.equals(intent.getAction())) {
            // Check the new system theme after a configuration change (e.g., theme change)
            int currentNightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            Log.e("TAG", "onReceive: " + currentNightMode);

            // Update the app's theme based on the system theme
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                // System is in dark mode, so switch to dark mode
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                // System is in light mode, so switch to light mode
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        } else {
            // Log or handle case where the intent action is not the expected one
            Log.e("TAG", "onReceive: Unexpected action " + (intent != null ? intent.getAction() : "null"));
        }
    }
}