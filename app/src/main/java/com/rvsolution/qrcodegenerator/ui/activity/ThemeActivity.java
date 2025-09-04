package com.rvsolution.qrcodegenerator.ui.activity;

import android.app.Dialog;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatDelegate;

import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

public class ThemeActivity extends BaseActivity {

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("theme");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("theme");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme);

        Dialog dialog = new Dialog(ThemeActivity.this);
        dialog.setContentView(R.layout.dialog_change_theme);
        dialog.setCancelable(false);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if(ThemeActivity.this != null && !ThemeActivity.this.isFinishing()) {
            dialog.show(); // if fragment use getActivity().isFinishing() or isAdded() method
        }
        RadioButton rb_light = dialog.findViewById(R.id.rb_light);
        RadioButton rb_dark = dialog.findViewById(R.id.rb_dark);
        RadioButton rb_sy_default = dialog.findViewById(R.id.rb_sy_default);

        if (rb_sy_default.isChecked()) {
            rb_light.setChecked(false);
            rb_dark.setChecked(false);

            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
//            SpUtil.getInstance().putInt(AppConstant.THEME, 1);

        }
        System.out.println(">>>>>>>>>>: "+ SpUtil.getInstance().getInt(AppConstant.THEME));

        if (SpUtil.getInstance().getInt(AppConstant.THEME) == 0) {
            rb_light.setChecked(false);
            rb_dark.setChecked(false);
            rb_sy_default.setChecked(true);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            SpUtil.getInstance().putInt(AppConstant.THEME, 0);
        } else if (SpUtil.getInstance().getInt(AppConstant.THEME) == 1) {
            rb_light.setChecked(false);
            rb_sy_default.setChecked(false);
            rb_dark.setChecked(true);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            SpUtil.getInstance().putInt(AppConstant.THEME, 1);

        } else if (SpUtil.getInstance().getInt(AppConstant.THEME) == 2) {
            rb_dark.setChecked(false);
            rb_sy_default.setChecked(false);
            rb_light.setChecked(true);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            SpUtil.getInstance().putInt(AppConstant.THEME, 2);

        }
        rb_light.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                rb_dark.setChecked(false);
                rb_sy_default.setChecked(false);
                rb_light.setChecked(true);
                if (b) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    SpUtil.getInstance().putInt(AppConstant.THEME, 2);

                }
                dialog.dismiss();
            }
        });
        rb_dark.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                rb_light.setChecked(false);
                rb_sy_default.setChecked(false);
                rb_dark.setChecked(true);
                if (b) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    SpUtil.getInstance().putInt(AppConstant.THEME, 1);
                }
                dialog.dismiss();
            }
        });
        rb_sy_default.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                rb_light.setChecked(false);
                rb_dark.setChecked(false);
                rb_sy_default.setChecked(true);
                if (b) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    SpUtil.getInstance().putInt(AppConstant.THEME, 0);

                }
                dialog.dismiss();
            }
        });
        
    }
}