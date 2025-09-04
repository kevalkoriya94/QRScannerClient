package com.rvsolution.qrcodegenerator;

import android.app.Application;
import android.content.res.Configuration;
import android.util.Log;

import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

public class App extends Application {

    private static App instance;

    public static App getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        SpUtil.getInstance().init(this);

        String themeValue = PrefUtils.INSTANCE.getString(this, Const.THEME_VALUE);
        Log.e("TAG", "onResume: " + themeValue);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;

        if (themeValue.equals(getString(R.string.light))) {
            setTheme(R.style.LightTheme);
        } else if (themeValue.equals(getString(R.string.dark))) {
            setTheme(R.style.DarkTheme);
        } else if (themeValue.equals(getString(R.string.system_default))) {
            if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
                setTheme(R.style.DarkTheme);
            } else if (nightModeFlags == Configuration.UI_MODE_NIGHT_NO) {
                setTheme(R.style.LightTheme);
            } else if (nightModeFlags == Configuration.UI_MODE_NIGHT_UNDEFINED) {
                // Handle UI_MODE_NIGHT_UNDEFINED as needed
            }
        }
    }

}
