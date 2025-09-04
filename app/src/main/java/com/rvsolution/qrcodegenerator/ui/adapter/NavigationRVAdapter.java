package com.rvsolution.qrcodegenerator.ui.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.database.model.NavigationItemModel;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;

import java.util.ArrayList;

public class NavigationRVAdapter extends RecyclerView.Adapter<NavigationRVAdapter.ViewHolder> {
    private final ArrayList<NavigationItemModel> items;
    private final int currentPos;
    private Context context;
    public int selectedPosition = RecyclerView.NO_POSITION; // Initially, no item is selected

    public NavigationRVAdapter(ArrayList<NavigationItemModel> items, int currentPos) {
        this.items = items;
        this.currentPos = currentPos;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        View navItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_nav_drawer, parent, false);
        return new ViewHolder(navItem);
    }

    @SuppressLint("Range")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final NavigationItemModel navigationItemModel = items.get(position);
        holder.textView.setText(navigationItemModel.getTitle());
        holder.imageView.setImageResource(navigationItemModel.getIcon());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (position != RecyclerView.NO_POSITION) {
                    selectedPosition = position;
                    notifyDataSetChanged(); // Refresh the RecyclerView to apply the background changes
                }
            }
        });

        String themeValue = PrefUtils.INSTANCE.getString(context, Const.THEME_VALUE);
        int nightModeFlags = context.getResources().getConfiguration().uiMode &
                Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                holder.view3.setBackgroundColor(ContextCompat.getColor(context, R.color.gray12));
                if (position == selectedPosition) {
                    holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue5)));
                    holder.textView.setTextColor(ContextCompat.getColor(context, R.color.blue5));
                    holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.gray12));
                } else {
                    holder.textView.setTextColor(ContextCompat.getColor(context, R.color.bg_main_dark));
                    holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_dark)));
                    holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.whitebg));
                }
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        holder.view3.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark1));
                        if (position == selectedPosition) {
                            holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue5)));
                            holder.textView.setTextColor(ContextCompat.getColor(context, R.color.blue5));
                            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark1));
                        } else {
                            holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.whitebg)));
                            holder.textView.setTextColor(ContextCompat.getColor(context, R.color.whitebg));
                            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark));
                        }
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        holder.view3.setBackgroundColor(ContextCompat.getColor(context, R.color.gray12));
                        if (position == selectedPosition) {
                            holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue5)));
                            holder.textView.setTextColor(ContextCompat.getColor(context, R.color.blue5));
                            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.gray12));
                        } else {
                            holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_dark)));
                            holder.textView.setTextColor(ContextCompat.getColor(context, R.color.bg_main_dark));
                            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.whitebg));
                        }
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        break;
                }
                break;
            case "Dark":
            default:
                holder.view3.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark1));
                if (position == selectedPosition) {
                    holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue5)));
                    holder.textView.setTextColor(ContextCompat.getColor(context, R.color.blue5));
                    holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark1));
                } else {
                    holder.textView.setTextColor(ContextCompat.getColor(context, R.color.whitebg));
                    holder.imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.whitebg)));
                    holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.bg_main_dark));
                }
        }
    }


    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;
        public TextView textView;
        View view3;

        View binding;

        public LinearLayout linearLAyout;

        public ViewHolder(View itemView) {
            super(itemView);
            this.view3 = itemView.findViewById(R.id.view3);
            this.imageView = itemView.findViewById(R.id.navigation_icon);
            this.textView = itemView.findViewById(R.id.navigation_title);
            this.linearLAyout = itemView.findViewById(R.id.linearLayoutDrawer);
            this.binding = itemView;
        }
    }
}
