package com.rvsolution.qrcodegenerator;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatDelegate;

import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("splsh");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        Button start = findViewById(R.id.start);
        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dialog dialog = new Dialog(SplashActivity.this);
                dialog.setContentView(R.layout.dialog_change_theme);
                dialog.setCancelable(false);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

                dialog.show();
                RadioButton rb_light = (RadioButton) dialog.findViewById(R.id.rb_light);
                RadioButton rb_dark = (RadioButton) dialog.findViewById(R.id.rb_dark);
                RadioButton rb_sy_default = (RadioButton) dialog.findViewById(R.id.rb_sy_default);

                if (rb_sy_default.isChecked()) {
                    rb_light.setChecked(false);
                    rb_dark.setChecked(false);

                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
//                    SpUtil.getInstance().putInt(AppConstant.THEME, 1);

                }
                System.out.println(">>>>>>>>>>: " + SpUtil.getInstance().getInt(AppConstant.THEME));

                if (SpUtil.getInstance().getInt(AppConstant.THEME) == 0) {
                    rb_light.setChecked(false);
                    rb_dark.setChecked(false);
                    rb_sy_default.setChecked(true);
//                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
//                    SpUtil.getInstance().putInt(AppConstant.THEME, 0);
                } else if (SpUtil.getInstance().getInt(AppConstant.THEME) == 1) {
                    rb_light.setChecked(false);
                    rb_sy_default.setChecked(false);
                    rb_dark.setChecked(true);
//                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
//                    SpUtil.getInstance().putInt(AppConstant.THEME, 1);

                } else if (SpUtil.getInstance().getInt(AppConstant.THEME) == 2) {
                    rb_dark.setChecked(false);
                    rb_sy_default.setChecked(false);
                    rb_light.setChecked(true);
//                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
//                    SpUtil.getInstance().putInt(AppConstant.THEME, 2);

                }
//
                rb_light.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        rb_dark.setChecked(false);
                        rb_sy_default.setChecked(false);
                        rb_light.setChecked(true);
//                        if (b) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                            SpUtil.getInstance().putInt(AppConstant.THEME, 2);

//                        }
                        dialog.dismiss();
                    }
                });
                rb_dark.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        rb_light.setChecked(false);
                        rb_sy_default.setChecked(false);
                        rb_dark.setChecked(true);
//                        if (b) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                            SpUtil.getInstance().putInt(AppConstant.THEME, 1);
                            startActivity(new Intent(SplashActivity.this,MainActivity.class));
//                        }
                        dialog.dismiss();
                    }
                });
                rb_sy_default.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        rb_light.setChecked(false);
                        rb_dark.setChecked(false);
                        rb_sy_default.setChecked(true);
//                        if (b) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                            SpUtil.getInstance().putInt(AppConstant.THEME, 0);

//                        }
                        dialog.dismiss();
//
                    }
                });
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("splsh");
    }
}