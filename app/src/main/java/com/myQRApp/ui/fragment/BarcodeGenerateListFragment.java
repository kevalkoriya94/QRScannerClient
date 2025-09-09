package com.myQRApp.ui.fragment;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.databinding.FragmentBarcodeGenerateListBinding;
import com.myQRApp.ui.activity.GenerateBarcodeActivity;
import com.myQRApp.ui.adapter.QRCodeListAdapter;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.Const;
import com.myQRApp.utils.PrefUtils;
import com.myQRApp.utils.SpUtil;


public class BarcodeGenerateListFragment extends Fragment implements QRCodeListAdapter.BarcodeItemClick {
    protected Configuration mPrevConfig;
    private FragmentBarcodeGenerateListBinding binding;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomUIColor();
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("");
        setCustomUIColor();
    }

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("");
        binding = FragmentBarcodeGenerateListBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        setCustomUIColor();
        mPrevConfig = new Configuration(getResources().getConfiguration());
        return root;
    }


    private void setCustomUIColor() {
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.clHeader.setBackgroundColor(Color.parseColor(colorChange));
        Window window = requireActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        binding.rvQrCode.setAdapter(new QRCodeListAdapter(requireContext(), AppConstant.qrCodeList, AppConstant.qrCodeIconList, BarcodeGenerateListFragment.this, true));
        binding.rvQrCode.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));

        binding.rvBarCode.setAdapter(new QRCodeListAdapter(requireContext(), AppConstant.BarCodeList, AppConstant.qrCodeIconList, BarcodeGenerateListFragment.this, false));
        binding.rvBarCode.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));


        binding.rvQrCode.setNestedScrollingEnabled(false);
        binding.rvBarCode.setNestedScrollingEnabled(false);


        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                binding.tvQRCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.tvBarcodeCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
                binding.rvQrCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
                binding.rvBarCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.tvQRCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.tvBarcodeCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
                        binding.rvQrCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark));
                        binding.rvBarCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.tvQRCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.tvBarcodeCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
                        binding.rvQrCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
                        binding.rvBarCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.tvQRCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.tvBarcodeCode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
                binding.rvQrCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark));
                binding.rvBarCode.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onSelectCode(int pos, boolean isQrcode) {
        Bundle bundle = new Bundle();
        bundle.putInt(AppConstant.SELECTED_CODE_POS, pos);
        bundle.putBoolean(AppConstant.SELECTED_CODE_IS_QR, isQrcode);

        startActivity(new Intent(requireContext(), GenerateBarcodeActivity.class).putExtra(AppConstant.SELECTED_CODE_POS, pos)
                .putExtra(AppConstant.SELECTED_CODE_IS_QR, isQrcode));

    }

}