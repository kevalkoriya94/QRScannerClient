package com.rvsolution.qrcodegenerator.ui.fragment;

import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.databinding.FragmentSettingsBinding;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

public class SettingFragment extends Fragment {
    private FragmentSettingsBinding binding;
    protected Configuration mPrevConfig;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomUIColor();
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        setCustomUIColor();
    }

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("sett");
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.includeHeader.clHeader.setBackgroundColor(Color.parseColor(colorChange));
        Window window = getActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        setCustomUIColor();
        binding.checkBeep.setChecked(SpUtil.getInstance().getBoolean(AppConstant.SCAN_SOUND, false));
        binding.checkVibrate.setChecked(SpUtil.getInstance().getBoolean(AppConstant.SCAN_VIBRATE, false));
        binding.checkKeepDuplicates.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate));
        binding.checkUautoFocus.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
        binding.checkTouchFocus.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus));
        binding.checkBatch.setChecked(SpUtil.getInstance().getBoolean(AppConstant.Batch, false));
        binding.checkAddHistory.setChecked(SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus));
        binding.checkAuto.setChecked(SpUtil.getInstance().getBoolean(AppConstant.checkAuto, false));

        binding.checkBeep.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, b);
            }
        });
        binding.tvTheme.setText(PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE));
        if (SpUtil.getInstance().getInt(AppConstant.CAMERALENS, 0) == 0) {
            binding.txtSubCamera.setText("Camera 2");
        } else {
            binding.txtSubCamera.setText("Camera 1 -recommended");
        }

        binding.layBeep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_SOUND)) {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, false);
                    binding.checkBeep.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, true);
                    binding.checkBeep.setChecked(true);
                }
            }
        });

        binding.layTheme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openThemeDialog();
            }
        });

        binding.includeHeader.imgBack.setVisibility(View.GONE);
        binding.includeHeader.txtHeder.setText(R.string._setiings);
        binding.checkVibrate.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, b);
            }
        });
        binding.layVibrate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_VIBRATE)) {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, false);
                    binding.checkVibrate.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, true);
                    binding.checkVibrate.setChecked(true);
                }
            }
        });

        binding.layCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dialog dialog = new Dialog(requireContext());
                dialog.setContentView(R.layout.dialog_camera);
                dialog.setCancelable(false);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dialog.show();
                RadioButton camera1 = (RadioButton) dialog.findViewById(R.id.camera1);
                RadioButton camera2 = (RadioButton) dialog.findViewById(R.id.camera2);
                TextView tvCancel = (TextView) dialog.findViewById(R.id.tvCancel);

                tvCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });

                if (SpUtil.getInstance().getInt(AppConstant.CAMERALENS, 0) == 1) {
                    camera1.setChecked(true);
                    camera2.setChecked(false);

                } else {
                    camera1.setChecked(false);
                    camera2.setChecked(true);
                }

                camera1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        camera2.setChecked(false);
                        dialog.dismiss();
                        if (b) {
                            SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 1);
                            binding.txtSubCamera.setText("Camera 1 -recommended");
                        }
                    }
                });
                camera2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        camera1.setChecked(false);
                        dialog.dismiss();
                        if (b) {
                            SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 0);
                            binding.txtSubCamera.setText("Camera 2");
                        }
                    }
                });

            }
        });

        binding.checkCopy.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, b);
            }
        });

        binding.layCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_COPY)) {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, false);
                    binding.checkCopy.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.SCAN_COPY, true);
                    binding.checkCopy.setChecked(true);
                }
            }
        });

        binding.checkBatch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.Batch, b);
            }
        });

        binding.layBatch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBoolean(AppConstant.Batch)) {
                    SpUtil.getInstance().putBoolean(AppConstant.Batch, false);
                    binding.checkBatch.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.Batch, true);
                    binding.checkBatch.setChecked(true);
                }
            }
        });

        binding.checkKeepDuplicates.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.Duplicate, b);
            }
        });

        binding.layDuplicates.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                    SpUtil.getInstance().putBoolean(AppConstant.Duplicate, false);
                    binding.checkKeepDuplicates.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.Duplicate, true);
                    binding.checkKeepDuplicates.setChecked(true);
                }
            }
        });

        binding.checkUautoFocus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, b);
            }
        });

        binding.layUseAuto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("Sett", "layUseAuto: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
                if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus)) {
                    SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, false);
                    binding.checkUautoFocus.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.UAutoFocus, true);
                    binding.checkUautoFocus.setChecked(true);
                }
            }
        });


        binding.checkTouchFocus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                Log.e("Sett", "onClick: " + b);
                SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, b);
            }
        });

        binding.layTouchFocus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("Sett", "layTouchFocus: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
                if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus)) {
                    SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, false);
                    binding.checkTouchFocus.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, true);
                    binding.checkTouchFocus.setChecked(true);
                }
            }
        });


        binding.checkAddHistory.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                Log.e("Sett", "checkAddHistory: " + b);
                SpUtil.getInstance().putBoolean(AppConstant.TouchFocus, b);
            }
        });

        binding.rlAddScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("Sett", "rlAddScan: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.UAutoFocus));
                if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.AddScan)) {
                    SpUtil.getInstance().putBoolean(AppConstant.AddScan, false);
                    binding.checkAddHistory.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.AddScan, true);
                    binding.checkAddHistory.setChecked(true);
                }
            }
        });


        binding.checkAuto.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                SpUtil.getInstance().putBoolean(AppConstant.checkAuto, b);
            }
        });

        binding.layCheckauto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (SpUtil.getInstance().getBoolean(AppConstant.checkAuto)) {
                    SpUtil.getInstance().putBoolean(AppConstant.checkAuto, false);
                    binding.checkAuto.setChecked(false);
                } else {
                    SpUtil.getInstance().putBoolean(AppConstant.checkAuto, true);
                    binding.checkAuto.setChecked(true);
                }
            }
        });
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

//    @Override
//    public void onSettingClick(int pos, boolean b) {
//        System.out.println(">>>> selected pos : " + pos + " - " + b);
//        switch (pos) {
//            case AppConstant.SCAN_EFFECT_0:
//                SpUtil.getInstance().putBoolean(AppConstant.SCAN_EFFECT, b);
//                break;
//            case AppConstant.SCAN_VIBRATE_1:
//                SpUtil.getInstance().putBoolean(AppConstant.SCAN_VIBRATE, b);
//                break;
//            case AppConstant.SCAN_SOUND_2:
//                SpUtil.getInstance().putBoolean(AppConstant.SCAN_SOUND, b);
//                break;
//            case AppConstant.OPEN_SITE_3:
//                SpUtil.getInstance().putBoolean(AppConstant.OPEN_SITE, b);
//                break;
//            case AppConstant.AUTO_COPY_4:
//                SpUtil.getInstance().putBoolean(AppConstant.AUTO_COPY, b);
//                break;
//            case AppConstant.AUTO_PASTE_5:
//                SpUtil.getInstance().putBoolean(AppConstant.AUTO_PASTE, b);
//                break;
//        }
//
//    }
//
//    @Override
//    public void onMoreClick(int pos) {
//
//        switch (pos) {
//            case AppConstant.MORE_SHARE_0:
//                try {
//                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
//                    shareIntent.setType("text/plain");
//                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name");
//                    String shareMessage = getString(R.string.app_name);
//                    shareMessage = shareMessage + "\n" + "https://play.google.com/store/apps/details?id=" + requireContext().getPackageName() + "\n\n";
//                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
//                    startActivity(Intent.createChooser(shareIntent, "Share"));
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//                break;
//            case AppConstant.MORE_RATE_1:
//                AppConstant.openAppRating(requireContext());
//                break;
//            case AppConstant.MORE_FEEDBACK_2:
//                showBottomSheetDialog();
//                break;
//            case AppConstant.MORE_PRIVACY_POLICY_3:
//                String url = "https://whatsdirectchatlite.blogspot.com/2021/10/qr-scanner-privacy-policy.html";
//                Uri webpage = Uri.parse(url);
//                Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
//                if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
//                    startActivity(intent);
//                }
//                break;
//        }
//    }

    private int getWindowHeight() {
        // Calculate window height for fullscreen use
        DisplayMetrics displayMetrics = new DisplayMetrics();
        requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }

//    private void showBottomSheetDialog() {
//
//        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireActivity(), R.style.BottomSheetDialog);
//        bottomSheetDialog.setContentView(R.layout.bottom_sheet_dialog_suggestion);
//
//
//        FrameLayout bottomSheet = (FrameLayout) bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
//        BottomSheetBehavior behavior = BottomSheetBehavior.from(bottomSheet);
//        ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
//
//        int windowHeight = getWindowHeight();
//        if (layoutParams != null) {
//            layoutParams.height = windowHeight;
//        }
//        bottomSheet.setLayoutParams(layoutParams);
//        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
//
//        TextView tvCancel = bottomSheetDialog.findViewById(R.id.tvCancel);
//        TextView tvSubmit = bottomSheetDialog.findViewById(R.id.tvSubmit);
//        EditText editSuggestion = bottomSheetDialog.findViewById(R.id.editSuggestion);
//
//        tvCancel.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                editSuggestion.setText("");
//                bottomSheetDialog.dismiss();
//            }
//        });
//
//        tvSubmit.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                PackageManager packageManager = requireContext().getPackageManager();
//                Intent i = new Intent(Intent.ACTION_VIEW);
//
//                try {
//                    String url = "https://api.whatsapp.com/send?phone=" + getString(R.string.phone_number) +
//                            "&text=" + URLEncoder.encode(editSuggestion.getText().toString(), "UTF-8");
//                    i.setPackage("com.whatsapp");
//                    i.setData(Uri.parse(url));
//                    if (i.resolveActivity(packageManager) != null) {
//                        requireContext().startActivity(i);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                bottomSheetDialog.dismiss();
//            }
//        });
//
//        bottomSheetDialog.show();
//    }

    private void openThemeDialog() {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_change_theme);
        dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);

        TextView btnCancel = dialog.findViewById(R.id.tvCancel);
        RadioGroup radioGroup = dialog.findViewById(R.id.radioGroup);
        RadioButton radioLight = dialog.findViewById(R.id.rb_light);
        RadioButton radioDark = dialog.findViewById(R.id.rb_dark);
        RadioButton radioSystem = dialog.findViewById(R.id.rb_sy_default);

        String themeType = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        if (themeType.equals(getString(R.string.light))) {
            radioLight.setChecked(true);
        } else if (themeType.equals(getString(R.string.dark))) {
            radioDark.setChecked(true);
        } else {
            radioSystem.setChecked(true);
        }


        radioGroup.setOnCheckedChangeListener((radioGroup1, i) -> {
            RadioButton selectedTheme = (RadioButton) dialog.findViewById(i);
            int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            int id = selectedTheme.getId();
            if (id == R.id.rb_light) {
                PrefUtils.INSTANCE.storeString(requireActivity(), Const.THEME_VALUE, getString(R.string.light));
                binding.tvTheme.setText(getString(R.string.light));
                binding.setTextColor(getContext().getColor(R.color.black));
                binding.setTextColor2(getContext().getColor(R.color.gray6));
                binding.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
            } else if (id == R.id.rb_dark) {
                PrefUtils.INSTANCE.storeString(requireActivity(), Const.THEME_VALUE, getString(R.string.dark));
                binding.tvTheme.setText(getString(R.string.dark));
                binding.setTextColor(getContext().getColor(R.color.whitebg));
                binding.setTextColor2(getContext().getColor(R.color.gray5));
                binding.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
            } else {
                PrefUtils.INSTANCE.storeString(requireActivity(), Const.THEME_VALUE, getString(R.string.system_default));
                binding.tvTheme.setText(getString(R.string.system_default));
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.setTextColor2(getContext().getColor(R.color.gray5));
                        binding.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.setTextColor(getContext().getColor(R.color.black));
                        binding.setTextColor2(getContext().getColor(R.color.gray6));
                        binding.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
            }
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    dialog.dismiss();
                }
            }, 100);
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void setCustomUIColor() {
        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                binding.setTextColor(getContext().getColor(R.color.black));
                binding.setTextColor2(getContext().getColor(R.color.gray6));
                binding.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.setTextColor2(getContext().getColor(R.color.gray5));
                        binding.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.setTextColor(getContext().getColor(R.color.black));
                        binding.setTextColor2(getContext().getColor(R.color.gray6));
                        binding.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.setTextColor(getContext().getColor(R.color.whitebg));
                binding.setTextColor2(getContext().getColor(R.color.gray5));
                binding.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
        }
    }
}