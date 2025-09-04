package com.rvsolution.qrcodegenerator.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.databinding.ItemQrcodeListBinding;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;

public class QRCodeListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    ItemQrcodeListBinding binding;
    String[] ageModels;
    int[] qrCodeIconList;
    Context context;
    BarcodeItemClick listener;
    boolean isQrCode;

    public interface BarcodeItemClick {
        void onSelectCode(int pos, boolean isQrcode);
    }

    public QRCodeListAdapter(Context context, String[] ageModels, int[] qrCodeIconList, BarcodeItemClick listener, boolean isQrCode) {
        this.context = context;
        this.ageModels = ageModels;
        this.qrCodeIconList = qrCodeIconList;
        this.isQrCode = isQrCode;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        binding = ItemQrcodeListBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent, false
        );
        return new EmiViewHolder(binding);
    }


    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        holder.setIsRecyclable(false);
        setCustomUIColor();
        binding.tvResultCode.setText(ageModels[holder.getAdapterPosition()]);

        if (isQrCode) {
            binding.ivIconType.setImageResource(qrCodeIconList[holder.getAdapterPosition()]);
        } else {
            binding.ivIconType.setImageResource(R.drawable.codeqr);
        }

        if(position==(getItemCount()-1)){
            binding.divider.setVisibility(View.GONE);
        }else{
            binding.divider.setVisibility(View.VISIBLE);
        }

        binding.fmClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println(">>>>>>>>>>ISQR ");
                listener.onSelectCode(position, isQrCode);
            }});

    }

    private void setCustomUIColor() {
        String themeValue = PrefUtils.INSTANCE.getString(context, Const.THEME_VALUE);
        int nightModeFlags = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                binding.tvResultCode.setTextColor(context.getColor(R.color.bg_main_dark));
                binding.ivIconType.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_dark)));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.tvResultCode.setTextColor(context.getColor(R.color.whitebg));
                        binding.ivIconType.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.whitebg)));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.tvResultCode.setTextColor(context.getColor(R.color.bg_main_dark));
                        binding.ivIconType.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_dark)));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.tvResultCode.setTextColor(context.getColor(R.color.whitebg));
                binding.ivIconType.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.whitebg)));
        }
    }

    @Override
    public int getItemCount() {
        return ageModels.length;
    }

    private class EmiViewHolder extends RecyclerView.ViewHolder {
        public EmiViewHolder(ItemQrcodeListBinding binding) {
            super(binding.getRoot());
        }
    }
}
