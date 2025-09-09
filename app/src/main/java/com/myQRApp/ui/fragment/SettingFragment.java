package com.myQRApp.ui.fragment;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.myQRApp.CONST;
import com.myQRApp.R;
import com.myQRApp.RatingPreference;
import com.myQRApp.databinding.ActivityScanResultBinding;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.databinding.FragmentSettingsBinding;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.Const;
import com.myQRApp.utils.PrefUtils;
import com.myQRApp.utils.SpUtil;


public class SettingFragment extends Fragment {
    protected Configuration mPrevConfig;
    private FragmentSettingsBinding binding;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        mPrevConfig = new Configuration(newConfig);
        updateUIBasedOnMode();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        updateUIBasedOnMode();
    }

    /**
     * @noinspection DataFlowIssue
     */
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.includeHeader.clHeader.setBackgroundColor(Color.parseColor(colorChange));
        Window window = getActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        updateUIBasedOnMode();
        binding.checkBeep.setChecked(SpUtil.getInstance().getBoolean(AppConstant.SCAN_SOUND, false));
        binding.checkVibrate.setChecked(SpUtil.getInstance().getBoolean(AppConstant.SCAN_VIBRATE, false));
        binding.checkKeepDuplicates.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate));
        binding.checkUautoFocus.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
        binding.checkTouchFocus.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus));
        binding.checkBatch.setChecked(SpUtil.getInstance().getBoolean(AppConstant.Batch, false));
        binding.checkAddHistory.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus));
        binding.checkAuto.setChecked(SpUtil.getInstance().getBoolean(AppConstant.checkAuto, false));

        binding.checkBeep.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, b));
        binding.tvTheme.setText(PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE));


        if (SpUtil.getInstance().getInt(AppConstant.CAMERALENS, 0) == 0) {
            binding.txtSubCamera.setText(R.string.settings_camera_sub1);
        } else {
            binding.txtSubCamera.setText(R.string.settings_camera_sub2);
        }

        binding.layBeep.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_SOUND)) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, false);
                binding.checkBeep.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, true);
                binding.checkBeep.setChecked(true);
            }
        });

        binding.layTheme.setOnClickListener(v -> {
            final Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialog_change_theme);
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);

            TextView btnCancel = (TextView) dialog.findViewById(R.id.tvCancel);
            RadioGroup radioGroup = dialog.findViewById(R.id.radioGroup);
            String themeType = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);

            RadioButton radioLight = dialog.findViewById(R.id.rb_light);
            RadioButton radioDark = dialog.findViewById(R.id.rb_dark);
            RadioButton radioSystem = dialog.findViewById(R.id.rb_sy_default);

            radioLight.setChecked(themeType.equals(getString(R.string.light)));
            radioDark.setChecked(themeType.equals(getString(R.string.dark)));
            radioSystem.setChecked(themeType.equals(getString(R.string.system_default)));

//            radioGroup.setOnCheckedChangeListener((group, id) -> {
//                String selectedTheme = ((RadioButton) dialog.findViewById(id)).getText().toString();
//                PrefUtils.INSTANCE.storeString(requireActivity(), Const.THEME_VALUE, selectedTheme);
//                updateUIBasedOnMode();
//                new Handler().postDelayed(dialog::dismiss, 50);
//            });

            radioGroup.setOnCheckedChangeListener((group, id) -> {
                RadioButton selectedButton = dialog.findViewById(id);
                if (selectedButton != null) {
                    String selectedTheme = selectedButton.getText().toString();
                    PrefUtils.INSTANCE.storeString(requireActivity(), Const.THEME_VALUE, selectedTheme);
                    new Handler().postDelayed(dialog::dismiss, 50);
                    updateUIBasedOnMode();
                }
            });

            btnCancel.setOnClickListener(view -> {
                dialog.dismiss();
            });
            dialog.show();
        });

        binding.includeHeader.imgBack.setVisibility(View.GONE);
        binding.includeHeader.imgDone.setVisibility(View.GONE);
        binding.includeHeader.imgContact.setVisibility(View.GONE);
        binding.includeHeader.ivSortHistory.setVisibility(View.GONE);

        binding.includeHeader.txtHeder.setText(R.string.settings);
        binding.checkVibrate.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, b));
        binding.layVibrate.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_VIBRATE)) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, false);
                binding.checkVibrate.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, true);
                binding.checkVibrate.setChecked(true);
            }
        });

        binding.layCamera.setOnClickListener(view -> {
            Dialog dialog = new Dialog(requireContext());
            dialog.setContentView(R.layout.dialog_camera);
            dialog.setCancelable(false);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.show();
            RadioButton camera00 = (RadioButton) dialog.findViewById(R.id.camera1);
            RadioButton camera01 = (RadioButton) dialog.findViewById(R.id.camera2);
            TextView tvCancel = (TextView) dialog.findViewById(R.id.tvCancel);

            tvCancel.setOnClickListener(view1 -> dialog.dismiss());

            if (SpUtil.getInstance().getInt(AppConstant.CAMERALENS, 0) == 0) {
                camera00.setChecked(true);
                camera01.setChecked(false);
            } else {
                camera00.setChecked(false);
                camera01.setChecked(true);
            }

            camera00.setOnCheckedChangeListener((compoundButton, b) -> {
                if (b) {
                    SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 0);
                    binding.txtSubCamera.setText(R.string.settings_camera_sub1);
                }
                dialog.dismiss();
            });
            camera01.setOnCheckedChangeListener((compoundButton, b) -> {
                if (b) {
                    SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 1);
                    binding.txtSubCamera.setText(R.string.settings_camera_sub2);
                }
                dialog.dismiss();
            });

        });

        binding.checkCopy.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, b));

        binding.layCopy.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_COPY)) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, false);
                binding.checkCopy.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, true);
                binding.checkCopy.setChecked(true);
            }
        });

        binding.checkBatch.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.Batch, b));

        binding.layBatch.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBoolean(AppConstant.Batch)) {
                SpUtil.getInstance().putBoolean(AppConstant.Batch, false);
                binding.checkBatch.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.Batch, true);
                binding.checkBatch.setChecked(true);
            }
        });

        binding.checkKeepDuplicates.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.Duplicate, b));

        binding.layDuplicates.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                SpUtil.getInstance().putBoolean(AppConstant.Duplicate, false);
                binding.checkKeepDuplicates.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.Duplicate, true);
                binding.checkKeepDuplicates.setChecked(true);
            }
        });

        binding.checkUautoFocus.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, b));

        binding.layUseAuto.setOnClickListener(view -> {
            Log.e("Sett", "layUseAuto: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
            if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus)) {
                SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, false);
                binding.checkUautoFocus.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, true);
                binding.checkUautoFocus.setChecked(true);
            }
        });


        binding.checkTouchFocus.setOnCheckedChangeListener((compoundButton, b) -> {
            Log.e("Sett", "onClick: " + b);
            SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, b);
        });

        binding.layTouchFocus.setOnClickListener(view -> {
            Log.e("Sett", "layTouchFocus: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
            if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus)) {
                SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, false);
                binding.checkTouchFocus.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, true);
                binding.checkTouchFocus.setChecked(true);
            }
        });


        binding.checkAddHistory.setOnCheckedChangeListener((compoundButton, b) -> {
            Log.e("Sett", "checkAddHistory: " + b);
            SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, b);
        });

        binding.rlAddScan.setOnClickListener(view -> {
            Log.e("Sett", "rlAddScan: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
            if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.AddScan)) {
                SpUtil.getInstance().putBoolean(AppConstant.AddScan, false);
                binding.checkAddHistory.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.AddScan, true);
                binding.checkAddHistory.setChecked(true);
            }
        });


        binding.checkAuto.setOnCheckedChangeListener((compoundButton, b) -> SpUtil.getInstance().putBoolean(AppConstant.checkAuto, b));

        binding.layCheckauto.setOnClickListener(view -> {
            if (SpUtil.getInstance().getBoolean(AppConstant.checkAuto)) {
                SpUtil.getInstance().putBoolean(AppConstant.checkAuto, false);
                binding.checkAuto.setChecked(false);
            } else {
                SpUtil.getInstance().putBoolean(AppConstant.checkAuto, true);
                binding.checkAuto.setChecked(true);
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }







    private void updateUIBasedOnMode() {
        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);

        int textColor, textColor2, bgColor;
        textColor = ContextCompat.getColor(requireActivity(),R.color.black);
        textColor2 = ContextCompat.getColor(requireActivity(),R.color.gray6);
        bgColor = ContextCompat.getColor(requireActivity(),R.color.bg_main_white);

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if ("Dark".equals(themeValue) || ("System default".equals(themeValue) && nightModeFlags == Configuration.UI_MODE_NIGHT_YES)) {
            textColor = ContextCompat.getColor(requireActivity(),R.color.whitebg);
            textColor2 = ContextCompat.getColor(requireActivity(),R.color.gray5);
            bgColor = ContextCompat.getColor(requireActivity(),R.color.bg_main_dark);
        }

        binding.tvTheme.setText(PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE));

        binding.setTextColor(textColor);
        binding.setTextColor2(textColor2);
        binding.setBackgroundColor(bgColor);
    }




}