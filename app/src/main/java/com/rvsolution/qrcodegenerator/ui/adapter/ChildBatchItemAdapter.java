package com.rvsolution.qrcodegenerator.ui.adapter;

import static com.rvsolution.qrcodegenerator.ui.fragment.BatchHistoryFragment.childItemList;
import static com.rvsolution.qrcodegenerator.utils.AppConstant.visiNewBarCodeHISTORY;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.lxj.xpopup.core.HorizontalAttachPopupView;
import com.opencsv.CSVWriter;
import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.UtilsFile;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.utils.AppConstant;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class ChildBatchItemAdapter extends RecyclerView.Adapter<ChildBatchItemAdapter.ChildViewHolder> {
    private final List<BarcodeModel> ChildItemList;
    private boolean fav;
    private boolean check;
    BarcodeItemClick listener;
    Context mcontext;
    private final DBHandler dbHandler;
    BarcodeModel childItem;

    public interface BarcodeItemClick {
        void barcodeClick(BarcodeModel barcodeModel, int pos);
        void barcodeClickEdit(BarcodeModel barcodeModel);
        void barcodeClickDelete(BarcodeModel barcodeModel);
        void barcodeClickInsert(List<BarcodeModel> barcodeModel, int position, boolean fav);
        void barcodeClickRename(BarcodeModel barcodeModel, int position);
        void barcodeViewClick(View view);
        void barcodecheck(List<BarcodeModel> childItemList_new, boolean b);
        void onSwipee(RecyclerView.ViewHolder viewHolder, int direction, ArrayList<BarcodeModel> newBarCodeHISTORY);
    }

    ChildBatchItemAdapter(Context mcontext, List<BarcodeModel> childItemList, BarcodeItemClick barcodeItemClick) {
        this.mcontext = mcontext;
        this.ChildItemList = childItemList;
        this.listener = barcodeItemClick;
        dbHandler = new DBHandler(mcontext);
    }


    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.child_item0, viewGroup, false);
        return new ChildViewHolder(view);
    }


    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder childViewHolder, @SuppressLint("RecyclerView") int i) {
        childItem = ChildItemList.get(i);
        childViewHolder.tvBarcode.setText(childItem.getResultValue());
        childViewHolder.tvTypeName.setText(childItem.getBarcodeTypeName());
        visiNewBarCodeHISTORY.clear();
        int i1 = 0;

        try {
            boolean isFavorite = childItem.isFav();
            if (isFavorite) {
                i1 = 1;
                childViewHolder.favorite_button.setImageResource(R.drawable.d_favorites_add);
            } else {
                childViewHolder.favorite_button.setImageResource(R.drawable.d_favorites);
            }
        } catch (Exception e) {
        }

        setFormatIcon(childViewHolder, childItem.getResultFormat(), childItem.getResultType());

        String formate;
        if (childItem.getResultFormat() == Barcode.FORMAT_QR_CODE) {
            formate = ("Qr Code");
        } else {
            formate = ("Barcode");
        }
        childViewHolder.tvDate.setText(convertDate(childItem.getScanDate()) + ", " + formate);

        if (UtilsFile.longClick) {
            childViewHolder.favorite_button.setVisibility(View.GONE);
            childViewHolder.contextMenu.setVisibility(View.GONE);
            childViewHolder.check_unmark.setVisibility(View.VISIBLE);
        } else {
            childViewHolder.favorite_button.setVisibility(View.VISIBLE);
            childViewHolder.contextMenu.setVisibility(View.VISIBLE);
            childViewHolder.check_unmark.setVisibility(View.GONE);
        }
        childViewHolder.check_mark.setVisibility(View.GONE);

        if (i == (getItemCount() - 1)) {
            childViewHolder.divider.setVisibility(View.GONE);
        } else {
            childViewHolder.divider.setVisibility(View.VISIBLE);
        }

        childViewHolder.favorite_button.setOnClickListener(view -> {
            try {
                fav = !ChildItemList.get(i).isFav();
                Log.e("TAG", "onBindViewHolder: "+ ChildItemList.get(i).getImage());
                if(fav){
                    dbHandler.updateCourse1(ChildItemList.get(i).getId(), fav);
                    dbHandler.updateCourse(ChildItemList.get(i).getId(), ChildItemList.get(i).getImage(), ChildItemList.get(i).getResultValue(), ChildItemList.get(i).getBarcodeTypeName(),
                            ChildItemList.get(i).getBarcodeSortName(), ChildItemList.get(i).getResultType(), ChildItemList.get(i).getResultFormat(),
                            ChildItemList.get(i).getScanDate(), ChildItemList.get(i).isScanned(), true);
                }else{
                    dbHandler.updateCourse1(ChildItemList.get(i).getId(), fav);
                    dbHandler.deletefavbyID(ChildItemList.get(i).getId());
                }
                ChildItemList.get(i).setFav(fav);
                notifyItemChanged(i);
            } catch (Exception e) {
            }
        });
        childItemList.clear();
        childViewHolder.liMain.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                UtilsFile.longClick = true;
                childViewHolder.favorite_button.setVisibility(View.GONE);
                childViewHolder.contextMenu.setVisibility(View.GONE);
                childViewHolder.check_unmark.setVisibility(View.VISIBLE);
                childViewHolder.check_mark.setVisibility(View.GONE);
                listener.barcodecheck(childItemList, true);
                notifyDataSetChanged();
                return true;
            }
        });
        childViewHolder.liMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (UtilsFile.longClick) {
                    if (!ChildItemList.get(i).isScanned()) {
                        check = true;
                        ChildItemList.get(i).setScanned(true);
                        childItemList.add(ChildItemList.get(i));
                        childViewHolder.check_unmark.setVisibility(View.GONE);
                        childViewHolder.check_mark.setVisibility(View.VISIBLE);
                    } else {
                        check = false;
                        ChildItemList.get(i).setScanned(false);
                        childViewHolder.check_unmark.setVisibility(View.VISIBLE);
                        childViewHolder.check_mark.setVisibility(View.GONE);
                        childItemList.remove(ChildItemList.get(i));
                    }
                    visiNewBarCodeHISTORY.clear();
                    visiNewBarCodeHISTORY.addAll(childItemList);

                    listener.barcodecheck(childItemList, false);
                } else {
                    Log.e("TAG", "onCreateView onClick: "+ ChildItemList.get(childViewHolder.getAdapterPosition()).getBarcodeTypeName());
                    listener.barcodeClick(ChildItemList.get(childViewHolder.getAdapterPosition()),childViewHolder.getAdapterPosition());
                }
            }
        });
        int finalI = i1;
        childViewHolder.contextMenu.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.Q)
            @Override
            public void onClick(View view) {
                View mView = LayoutInflater.from(mcontext).inflate(R.layout.drop_down_layout,
                        null, false);
                mView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                int height = mView.getMeasuredHeight();
                int width = mView.getMeasuredWidth();
//
                PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT, true);
                popUp.setWidth(width);
                popUp.setHeight(height);
                popUp.setTouchable(true);
                popUp.setFocusable(true);
                popUp.setOutsideTouchable(true);

                popUp.showAsDropDown(view, 0, 0);
                popUp.setOverlapAnchor(true);


                ImageView ivDelete = mView.findViewById(R.id.ivDelete);
                ImageView ivExportTxt = mView.findViewById(R.id.ivExportTxt);
                ImageView ivExportCsv = mView.findViewById(R.id.ivExportCsv);
                ImageView ivshare = mView.findViewById(R.id.ivshare);
                ImageView ivRename = mView.findViewById(R.id.ivRename);
                ImageView ivUnfav = mView.findViewById(R.id.ivUnfav);

                ivExportTxt.setOnClickListener(v -> subPopupMenu(v, childViewHolder, i, popUp, 0, finalI));
                ivExportCsv.setOnClickListener(v -> {
                    subPopupMenu(v, childViewHolder, i, popUp, 1, finalI);
//                        popUp.dismiss();
                });
                ivDelete.setOnClickListener(v -> {
                    listener.barcodeClickDelete(ChildItemList.get(childViewHolder.getAdapterPosition()));
                    popUp.dismiss();
                });
                ivRename.setOnClickListener(v -> {
                    Log.e("TAG", "barcodeClickRename: "+ ChildItemList.get(i).getId());
                    listener.barcodeClickRename(ChildItemList.get(i), i);
                    popUp.dismiss();
                    notifyDataSetChanged();
                });
                ivshare.setOnClickListener(v -> {
                    Intent intent_12 = new Intent(Intent.ACTION_SEND);
                    String shareBody = childViewHolder.tvBarcode.getText().toString();
                    intent_12.setType("text/plain");
                    intent_12.putExtra(Intent.EXTRA_TEXT, shareBody);
                    mcontext.startActivity(Intent.createChooser(intent_12, "Share"));
                    popUp.dismiss();
                });
            }
        });
        childViewHolder.check_mark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (UtilsFile.longClick) {
                    if (!ChildItemList.get(i).isScanned()) {
                        check = true;
                        ChildItemList.get(i).setScanned(true);
                        childItemList.add(ChildItemList.get(i));
                        childViewHolder.check_unmark.setVisibility(View.GONE);
                        childViewHolder.check_mark.setVisibility(View.VISIBLE);
                    } else {
                        check = false;
                        ChildItemList.get(i).setScanned(false);
                        childViewHolder.check_unmark.setVisibility(View.VISIBLE);
                        childViewHolder.check_mark.setVisibility(View.GONE);
                        childItemList.remove(ChildItemList.get(i));
                    }
                    visiNewBarCodeHISTORY.clear();
                    visiNewBarCodeHISTORY.addAll(childItemList);

                    listener.barcodecheck(childItemList, false);
                }
            }
        });
        childViewHolder.check_unmark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (UtilsFile.longClick) {
                    if (!ChildItemList.get(i).isScanned()) {
                        check = true;
                        ChildItemList.get(i).setScanned(true);
                        childItemList.add(ChildItemList.get(i));
                        childViewHolder.check_unmark.setVisibility(View.GONE);
                        childViewHolder.check_mark.setVisibility(View.VISIBLE);
                    } else {
                        check = false;
                        ChildItemList.get(i).setScanned(false);
                        childViewHolder.check_unmark.setVisibility(View.VISIBLE);
                        childViewHolder.check_mark.setVisibility(View.GONE);
                        childItemList.remove(ChildItemList.get(i));
                    }
                    visiNewBarCodeHISTORY.clear();
                    visiNewBarCodeHISTORY.addAll(childItemList);

                    listener.barcodecheck(childItemList, false);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return ChildItemList.size();
    }

    class ChildViewHolder extends RecyclerView.ViewHolder {
        TextView tvBarcode, tvTypeName, tvDate;
        ImageView ivFormatIcon, favorite_button, contextMenu, check_mark,check_unmark;
        ConstraintLayout liMain;
        View divider;
        ChildViewHolder(View itemView) {
            super(itemView);
            divider = itemView.findViewById(R.id.divider);
            liMain = itemView.findViewById(R.id.li_main);
            tvBarcode = itemView.findViewById(R.id.tvBarcode);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTypeName = itemView.findViewById(R.id.tvTypeName);
            ivFormatIcon = itemView.findViewById(R.id.ivFormatIcon);
            favorite_button = itemView.findViewById(R.id.favorite_button);
            contextMenu = itemView.findViewById(R.id.context_menu);
            check_mark = itemView.findViewById(R.id.check_mark);
            check_unmark = itemView.findViewById(R.id.check_unmark);
        }
    }

    private File fileLocation;
    ArrayList<String> textList = new ArrayList<>();
    String textToShare;
    private void subPopupMenu(View v, ChildViewHolder childViewHolder, int i, PopupWindow popUp, int type, int finalI) {
        View mView = LayoutInflater.from(mcontext).inflate(R.layout.drop_down_submenu_layout,
                null, false);
        mView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int height = mView.getMeasuredHeight();
        int width = mView.getMeasuredWidth();

        PopupWindow subpopUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, false);
        subpopUp.setWidth(width);
        subpopUp.setHeight(height);
        subpopUp.setTouchable(true);
        subpopUp.setFocusable(true);
        subpopUp.setOutsideTouchable(true);
        subpopUp.showAsDropDown(v, -(width + 50), -(height - 220));
        mView.findViewById(R.id.iv_share).setOnClickListener(view -> {
            FileOutputStream outputStream = null;
            File file_1 = new File(mcontext.getFilesDir() + File.separator + mcontext.getResources().getString(R.string.app_name));
            if (type == 0) {
                if (!file_1.exists()) {
                    file_1.mkdirs();
                }

                File file_p = new File(file_1.getAbsolutePath(), ChildItemList.get(i).getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                try {
                    FileOutputStream stream = new FileOutputStream(file_p);
                    stream.write(childViewHolder.tvBarcode.getText().toString().getBytes());
                    stream.close();

                    if (file_p.exists()) {
                        Uri uri = FileProvider.getUriForFile(
                                mcontext,
                                BuildConfig.APPLICATION_ID + ".provider",
                                file_p);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        mcontext.startActivity(intent);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    fileLocation = new File(file_1, "History_" + System.currentTimeMillis() + ".csv");
                    outputStream = new FileOutputStream(fileLocation, true);
                    String timeZone = TimeZone.getDefault().getDisplayName();
                    Log.e("TAG", "tz: " + timeZone);

                    String Type = "Qr Code";
                    ArrayList<String> dt = new ArrayList();
                    dt.add(ChildItemList.get(i).getResultValue());
                    Log.e("TAG", "dt>>>>>>>>>: " + dt);

                    Date a = ChildItemList.get(i).getScanDate();
                    Calendar calendar = Calendar.getInstance();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    String currentDate = sdf.format(a);
                    Log.e("TAG", "cd: " + currentDate);
                    SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss");
                    String currentTime = sdf1.format(a);
                    Log.e("TAG", "onClick:currentTime " + currentTime);

                    int i1 = 0;
                    if (ChildItemList.get(i).isFav() == true) {
                        i1 = 1;
                    } else {
                        i1 = 0;
                    }

                    outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                    StringBuilder sb = new StringBuilder();
                    sb.append(ChildItemList.get(i).getResultValue());
                    Log.e("TAG", "sb: " + sb);
                    String ste = sb.toString();
                    ste = ste.replace("\n", "");
                    Log.e("TAG", "onClick:ste " + ste);
                    String st = ste;
                    st = st.replace(",", "");
                    Log.e("TAG", "st: " + st);

                    textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + i1 + "," + currentDate + "," + currentTime + "," + ChildItemList.get(i).getNotes() + "," + ChildItemList.get(i).getNotes());
//                                                                                  }
                    Log.e("TAG", "textlist: " + textList);
                    textToShare = TextUtils.join("\n", textList);
                    outputStream.write(textToShare.getBytes());

                    outputStream.close();
                    if (fileLocation.exists()) {
                        Uri uri = FileProvider.getUriForFile(mcontext, BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        mcontext.startActivity(intent);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                childItemList.clear();
            }
            popUp.dismiss();
            subpopUp.dismiss();
        });
        mView.findViewById(R.id.ivSave).setOnClickListener(view -> {
            File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + mcontext.getResources().getString(R.string.app_name));
            if (!files.exists()) {
                files.mkdirs();
            }
            if (type == 0) {
                File filess = new File(files.getAbsolutePath(), ChildItemList.get(i).getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                try {
                    FileOutputStream stream = new FileOutputStream(filess);
                    stream.write(childViewHolder.tvBarcode.getText().toString().getBytes());
                    stream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                Toast.makeText(mcontext, "Downloads/" + mcontext.getResources().getString(R.string.app_name), Toast.LENGTH_SHORT).show();
            } else {
                saveToCSV(ChildItemList.get(i));
                childItemList.clear();
            }
            Toast.makeText(mcontext, "Success fully saved.", Toast.LENGTH_SHORT).show();
            popUp.dismiss();
            subpopUp.dismiss();
        });
    }

    String[] data1;
    public void saveToCSV(BarcodeModel historylistShare) {
        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + mcontext.getResources().getString(R.string.app_name));
        if (!file_.exists()) {
            file_.mkdirs();
        }
        File csvFile = new File(file_, "History_" + System.currentTimeMillis() + ".csv");

        try {
            FileWriter fileWriter = new FileWriter(csvFile, true); // 'true' to append data

            // Initialize CSVWriter
            CSVWriter csvWriter = new CSVWriter(fileWriter);

            String[] data = {"Date", "Time", "Timezone", "format", "text", "Favourite", "dateUTC",
                    "timeUTC",
                    "Type",
                    "Sortname"
            };
            csvWriter.writeNext(data);

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            String codedate = dateFormat.format(historylistShare.getScanDate());
            String codetime = timeFormat.format(historylistShare.getScanDate());
            TimeZone timeZone = TimeZone.getDefault();
            String timeZoneDisplayName = timeZone.getDisplayName();
            String formate;
            if (historylistShare.getResultFormat() == Barcode.FORMAT_QR_CODE) {
                formate = ("Qr Code");
            } else {
                formate = ("Barcode");
            }
            int fav = historylistShare.isFav() ? 1 : 0;
            data1 = new String[]{codedate, codetime, timeZoneDisplayName, formate,
                    historylistShare.getResultValue(), String.valueOf(fav), codedate,
                    codetime,
                    historylistShare.getBarcodeTypeName(),
                    historylistShare.getBarcodeSortName()
            };
            csvWriter.writeNext(data1);
            csvWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void insertMenuItemIcons(Context context, PopupMenu popupMenu) {
        Menu menu = popupMenu.getMenu();
        if (hasIcon(menu)) {
            for (int i = 0; i < menu.size(); i++) {
                insertMenuItemIcon(context, menu.getItem(i));
            }
        }
    }

    private static boolean hasIcon(Menu menu) {
        for (int i = 0; i < menu.size(); i++) {
            if (menu.getItem(i).getIcon() != null) return true;
        }
        return false;
    }

    private static void insertMenuItemIcon(Context context, MenuItem menuItem) {
        Drawable icon = menuItem.getIcon();

        // If there's no icon, we insert a transparent one to keep the title aligned with the items
        // which do have icons.
        if (icon == null) icon = new ColorDrawable(Color.TRANSPARENT);

        int iconSize = context.getResources().getDimensionPixelSize(R.dimen.menu_item_icon_size);
        icon.setBounds(0, 0, iconSize, iconSize);
        ImageSpan imageSpan = new ImageSpan(icon);

        // Add a space placeholder for the icon, before the title.
        SpannableStringBuilder ssb = new SpannableStringBuilder("       " + menuItem.getTitle());

        // Replace the space placeholder with the icon.
        ssb.setSpan(imageSpan, 1, 2, 0);
        menuItem.setTitle(ssb);
        // Set the icon to null just in case, on some weird devices, they've customized Android to display
        // the icon in the menu... we don't want two icons to appear.
        menuItem.setIcon(null);
    }

    public class CustomAttachPopup extends HorizontalAttachPopupView {
        Context context;

        public CustomAttachPopup(@NonNull Context context) {
            super(context);
            this.context = context;
        }

        @Override
        protected int getImplLayoutId() {
            return R.layout.custom_attach_popup;
        }

        @Override
        protected void onCreate() {
            super.onCreate();
            findViewById(R.id.tv_zan).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context, "赞", Toast.LENGTH_LONG).show();
                    dismiss();
                }
            });
            findViewById(R.id.tv_comment).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context, "评论", Toast.LENGTH_LONG).show();
                    dismiss();
                }
            });

        }

    }

    private void setFormatIcon(ChildViewHolder childViewHolder, int formatValue, int typeValue) {
        if (formatValue == Barcode.FORMAT_AZTEC) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_DATA_MATRIX) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_PDF417) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_CODE_93) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_CODE_39) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_CODE_128) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_EAN_13) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_EAN_8) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_ITF) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_UPC_A) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_UPC_E) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else if (formatValue == Barcode.FORMAT_CODABAR) {
            childViewHolder.ivFormatIcon.setImageResource(R.drawable.codeqr);
        } else {
            if (formatValue == Barcode.FORMAT_QR_CODE) {
                System.out.println("=====>>>> : TYPE_TEXT " + typeValue);
                if (typeValue == Barcode.TYPE_TEXT) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.icon_plaintext);
                } else if (typeValue == Barcode.TYPE_CALENDAR_EVENT) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.after_calendar);
                } else if (typeValue == Barcode.TYPE_CONTACT_INFO) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.contact);
                } else if (typeValue == Barcode.TYPE_EMAIL) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.email);
                } else if (typeValue == Barcode.TYPE_GEO) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.ic_location);
                } else if (typeValue == Barcode.TYPE_PHONE) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.ic_phone);
                } else if (typeValue == Barcode.TYPE_SMS) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.ic_sms);
                } else if (typeValue == Barcode.TYPE_WIFI) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.wifi);
                } else if (typeValue == Barcode.TYPE_URL) {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.icon_weblink);
                } else {
                    childViewHolder.ivFormatIcon.setImageResource(R.drawable.icon_plaintext);
                }
            }
        }
    }

    public String convertDate(Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss");

        try {

            SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat dateFormat3 = new SimpleDateFormat("HH");
            SimpleDateFormat dateFormat4 = new SimpleDateFormat("mm");
            SimpleDateFormat dateFormat5 = new SimpleDateFormat("ss");

            String format = dateFormat2.format(date);
            String format1 = dateFormat3.format(date);
            String format2 = dateFormat4.format(date);
            String format3 = dateFormat5.format(date);
            return format + " " + format(Integer.parseInt(format1), Integer.parseInt(format2), Integer.parseInt(format3));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String format(int hour, int minutes, int sec) {

        String meridiem = hour > 11 ? "PM" : "AM";

        // trim "0-23 hour" to "0-11 hour", then replace "0" with "12"
        hour = (hour %= 12) == 0 ? 12 : hour;

        // Apply desired format "HH:MM AM/PM"
        return String.format("%02d:%02d %s", hour, minutes, sec, meridiem);
    }

    public ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT | ItemTouchHelper.LEFT) {
        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            listener.onSwipee(viewHolder,direction, AppConstant.NewBarCodeHISTORY);
        }

        // You must use @RecyclerViewSwipeDecorator inside the onChildDraw method
        @Override
        public void onChildDraw (Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive){
            TypedValue typedValue = new TypedValue();
            Resources.Theme theme = mcontext.getTheme();
            theme.resolveAttribute(R.attr.bg_item, typedValue, true);
            @ColorInt
            int color = typedValue.data;
            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    .addSwipeLeftBackgroundColor(color)
                    .addSwipeLeftActionIcon(R.drawable.ic_delete2)
                    .addSwipeRightBackgroundColor(color)
                    .addSwipeRightActionIcon(R.drawable.ic_delete2)
                    .create()
                    .decorate();
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };
}
