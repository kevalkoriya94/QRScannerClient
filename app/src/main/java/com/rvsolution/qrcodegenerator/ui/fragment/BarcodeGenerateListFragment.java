package com.rvsolution.qrcodegenerator.ui.fragment;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.databinding.FragmentBarcodeGenerateListBinding;
import com.rvsolution.qrcodegenerator.ui.activity.GenerateBarcodeActivity;
import com.rvsolution.qrcodegenerator.ui.adapter.QRCodeListAdapter;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

public class BarcodeGenerateListFragment extends Fragment implements QRCodeListAdapter.BarcodeItemClick  {
    private FragmentBarcodeGenerateListBinding binding;
    protected Configuration mPrevConfig;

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
        Window window = getActivity().getWindow();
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
                binding.tvQRCode.setTextColor(getContext().getColor(R.color.gray));
                binding.tvBarcodeCode.setTextColor(getContext().getColor(R.color.gray));
                binding.clMain.setBackgroundColor(getContext().getColor(R.color.gray4));
                binding.rvQrCode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                binding.rvBarCode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.tvQRCode.setTextColor(getContext().getColor(R.color.gray12));
                        binding.tvBarcodeCode.setTextColor(getContext().getColor(R.color.gray12));
                        binding.clMain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.rvQrCode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                        binding.rvBarCode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.tvQRCode.setTextColor(getContext().getColor(R.color.gray));
                        binding.tvBarcodeCode.setTextColor(getContext().getColor(R.color.gray));
                        binding.clMain.setBackgroundColor(getContext().getColor(R.color.gray4));
                        binding.rvQrCode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                        binding.rvBarCode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.tvQRCode.setTextColor(getContext().getColor(R.color.gray12));
                binding.tvBarcodeCode.setTextColor(getContext().getColor(R.color.gray12));
                binding.clMain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.rvQrCode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                binding.rvBarCode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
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
//        Navigation.findNavController(binding.fmResult)
//                .navigate(R.id.action_navigation_barcode_generate_list_to_navigation_generate_barcode, bundle);



        startActivity(new Intent(requireContext(), GenerateBarcodeActivity.class).putExtra(AppConstant.SELECTED_CODE_POS,pos)
                .putExtra(AppConstant.SELECTED_CODE_IS_QR,isQrcode));


    }

}