package com.rvsolution.qrcodegenerator.ui.adapter;

import static com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment.childItemList;
import static com.rvsolution.qrcodegenerator.utils.AppConstant.visiNewBarCodeHISTORY;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Log;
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

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.lxj.xpopup.core.HorizontalAttachPopupView;
import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.UtilsFile;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class ParentItemAdapter1 extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    static Context HistoryFragment;
    itemOnClicks itemOnClick;
    ChildItemAdapter.BarcodeItemClick barcodeItemClick;
    private final Map<String, List<BarcodeModel>> groupedImages;
    private static final int VIEW_TYPE_DATE_HEADER = 1;
    private static final int VIEW_TYPE_IMAGE_ITEM = 2;
    private final DBHandler dbHandler;
    private String Formate;
    private boolean fav;
    private boolean check;

    File file1;
    ArrayList<String> textList = new ArrayList<>();
    String textToShare;

    public interface itemOnClicks {
        void clickDelete(ArrayList<BarcodeModel> hisAllDate, String convert);

        void clickChildDelete(ArrayList<BarcodeModel> hisAllDate, String convert);
    }

    public ParentItemAdapter1(Context context, Map<String, List<BarcodeModel>> groupedImages, itemOnClicks itemOnClick, ChildItemAdapter.BarcodeItemClick barcodeItemClick) {
        this.itemOnClick = itemOnClick;
        HistoryFragment = context;
        this.barcodeItemClick = barcodeItemClick;
        this.groupedImages = groupedImages;
        dbHandler = new DBHandler(HistoryFragment);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(HistoryFragment);
        if (viewType == VIEW_TYPE_DATE_HEADER) {
            View view = inflater.inflate(R.layout.parent_item1, viewGroup, false);
            return new ParentViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.child_item1, viewGroup, false);
            return new ChildViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        int count = 0;
        for (Map.Entry<String, List<BarcodeModel>> entry : groupedImages.entrySet()) {
            if (position == count) {
                BarcodeModel barcodeModel = entry.getValue().get(0);
                ParentViewHolder parentViewHolder = (ParentViewHolder) holder;

                SimpleDateFormat inputSDF = new SimpleDateFormat("EEE MMM dd HH:mm:ss 'GMT'Z yyyy", Locale.getDefault());
                SimpleDateFormat outputSDF = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                try {
                    Date date = inputSDF.parse(entry.getKey());
                    String formattedDateString = outputSDF.format(date);
                    parentViewHolder.ParentItemTitle.setText(formattedDateString);
                } catch (ParseException e) {
                    e.getMessage();
                    Log.e("TAGGG", "errror: " + e.getMessage());
                }

                parentViewHolder.img_more.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        View mView = LayoutInflater.from(HistoryFragment).inflate(R.layout.drop_down_share_date,
                                null, false);
                        mView.measure(View.MeasureSpec.UNSPECIFIED,
                                View.MeasureSpec.UNSPECIFIED);
                        int height = mView.getMeasuredHeight();
                        int width = mView.getMeasuredWidth();

                        PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT, false);
                        popUp.setWidth(width);
                        popUp.setHeight(height);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            popUp.setIsClippedToScreen(false);
                        }
                        popUp.setFocusable(true);
                        popUp.setOutsideTouchable(true);
                        popUp.showAsDropDown(v, 0, 5);

                        ImageView ivDelete = mView.findViewById(R.id.ivDelete);
                        ImageView ivExportTxt = mView.findViewById(R.id.ivExportTxt);
                        ImageView ivExportCsv = mView.findViewById(R.id.ivExportCsv);
                        LinearLayout liMain = mView.findViewById(R.id.liMain);
                        LinearLayout liCsvMain = mView.findViewById(R.id.liCsvMain);

                        ImageView ivshare = mView.findViewById(R.id.ivshare);
                        ImageView iv_share = mView.findViewById(R.id.iv_share);
                        ImageView ivSave = mView.findViewById(R.id.ivSave);
                        ImageView ivCsvshare = mView.findViewById(R.id.ivCsvshare);
                        ImageView ivCsvSave = mView.findViewById(R.id.ivCsvSave);
                        ivDelete.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                itemOnClick.clickDelete(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")), Convert(barcodeModel.getScanDate() + ""));
                                popUp.dismiss();
                            }
                        });
                        ivshare.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                popUp.dismiss();
                                Intent intent_12 = new Intent(Intent.ACTION_SEND);

                                intent_12.setType("text/plain");
                                for (int i = 0; i < dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).size(); i++) {
                                    textList.add(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getResultValue());

                                    textToShare = TextUtils.join("\n", textList);

                                }
                                intent_12.putExtra(Intent.EXTRA_TEXT, textToShare);

                                HistoryFragment.startActivity(Intent.createChooser(intent_12, "Share"));
                            }
                        });
                        ivCsvshare.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Toast.makeText(HistoryFragment, "shared", Toast.LENGTH_SHORT).show();
                                File file_ = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                                if (!file_.exists()) {
                                    file_.mkdirs();
                                }
                                File fileLocation = null;

                                FileOutputStream outputStream = null;
                                try {

                                    for (int i = 0; i < dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).size(); i++) {
                                        fileLocation = new File(file_, Convert(barcodeModel.getScanDate() + "") + "_" + System.currentTimeMillis() + ".csv");
                                        outputStream = new FileOutputStream(fileLocation, true);


                                        outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                                        // textList.add(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate()+"")).get(i).getResultValue());
                                        textToShare = TextUtils.join("\n", textList);
                                        ArrayList<String> arr = new ArrayList();
                                        arr.add(String.valueOf(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getScanDate()));

                                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                        String currentDate = sdf.format(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getScanDate());
                                        Log.e("TAG", "cd....: " + currentDate);
                                        SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss");
                                        String currentTime = sdf1.format(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getScanDate());
                                        Log.e("TAG", "onClick: " + currentTime);
                                        String timeZone = TimeZone.getDefault().getDisplayName();
                                        Log.e("TAG", "tz: " + timeZone);
                                        String ste = dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getResultValue();
                                        ste = ste.replace("\n", "");
                                        String st = ste;
                                        st = st.replace(",", "");

                                        textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + 0 + "," + currentDate + "," + currentTime + "," + dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getNotes() + "," + dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getNotes());

                                    }
                                    Log.e("TAG", "textlist: " + textList);
                                    textToShare = TextUtils.join("\n", textList);
                                    outputStream.write(textToShare.getBytes());

                                    if (fileLocation.exists()) {
                                        Uri uri = FileProvider.getUriForFile(
                                                HistoryFragment,
                                                BuildConfig.APPLICATION_ID + ".provider",
                                                fileLocation);
                                        Intent intent = new Intent(Intent.ACTION_SEND);
                                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        intent.setType("*/*");
                                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        HistoryFragment.startActivity(intent);
                                    }
                                } catch (Exception e) {
                                    System.out.println(">>>>>>>>>>>E:: " + e.getMessage());
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        ivCsvSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                File file2 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                                if (!file2.exists()) {
                                    file2.mkdirs();
                                }

                                FileOutputStream stream = null;
                                try {
                                    for (int i = 0; i < dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).size(); i++) {
                                        File fileLocation = new File(file2, Convert(barcodeModel.getScanDate() + "") + "_" + System.currentTimeMillis() + ".csv");

                                        stream = new FileOutputStream(fileLocation, true);
                                        textList.add(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getResultValue());
                                        textToShare = TextUtils.join("\n", textList);

                                        stream.write(textToShare.getBytes());
                                        stream.close();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        iv_share.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                                if (!file.exists()) {
                                    file.mkdirs();
                                }

                                FileOutputStream o = null;
                                try {

                                    for (int i = 0; i < dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).size(); i++) {
                                        file1 = new File(file, Convert(barcodeModel.getScanDate() + "") + "_" + System.currentTimeMillis() + ".txt");

                                        o = new FileOutputStream(file1, true);
                                        textList.add(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getResultValue());
                                        textToShare = TextUtils.join("\n", textList);
                                        o.write(textToShare.getBytes());
                                    }
                                    o.close();
                                    if (file1.exists()) {
                                        Uri uri = FileProvider.getUriForFile(
                                                HistoryFragment,
                                                BuildConfig.APPLICATION_ID + ".provider",
                                                file1);
                                        Intent intent = new Intent(Intent.ACTION_SEND);
                                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        intent.setType("*/*");
                                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        HistoryFragment.startActivity(intent);
                                    }
                                } catch (Exception e) {
                                    System.out.println(">>>>>>>>>>>==E:: " + e.getMessage());

                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        ivSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                File file_1 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                                if (!file_1.exists()) {
                                    file_1.mkdirs();
                                }

                                FileOutputStream stream1 = null;
                                try {

                                    for (int i = 0; i < dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).size(); i++) {
                                        File fileLocation = new File(file_1, Convert(barcodeModel.getScanDate() + "") + "_" + System.currentTimeMillis() + ".txt");

                                        stream1 = new FileOutputStream(fileLocation, true);
                                        textList.add(dbHandler.HisAllDate(newdate(barcodeModel.getScanDate() + "")).get(i).getResultValue());
                                        textToShare = TextUtils.join("\n", textList);

                                        stream1.write(textToShare.getBytes());

                                        stream1.close();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        ivExportTxt.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                liMain.setVisibility(View.VISIBLE);
                                liCsvMain.setVisibility(View.GONE);
                            }
                        });
                        ivExportCsv.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                liMain.setVisibility(View.GONE);
                                liCsvMain.setVisibility(View.VISIBLE);
                            }
                        });

                    }
                });

                return;
            }
            count++; // Increment for the date header
            int imageCount = entry.getValue().size();
            if (position < count + imageCount) {
                BarcodeModel childItem = entry.getValue().get(position - count);
                ChildViewHolder childViewHolder = (ChildViewHolder) holder;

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
                        i1 = 0;
                        childViewHolder.favorite_button.setImageResource(R.drawable.d_favorites);
                    }

                } catch (Exception e) {
                }

                setFormatIcon(childViewHolder, childItem.getResultFormat(), childItem.getResultType());

                if (childItem.getResultFormat() == Barcode.FORMAT_QR_CODE) {
                    Formate = ("Qr Code");
                } else {
                    Formate = ("Barcode");
                }
                childViewHolder.tvDate.setText(convertDate(childItem.getScanDate()) + "," + Formate);

                if (UtilsFile.longClick) {
                    childViewHolder.favorite_button.setVisibility(View.GONE);
                    childViewHolder.contextMenu.setVisibility(View.GONE);
                    childViewHolder.check_mark.setVisibility(View.VISIBLE);
                } else {
                    childViewHolder.check_mark.setColorFilter(ContextCompat.getColor(HistoryFragment,
                            R.color.gray5), android.graphics.PorterDuff.Mode.SRC_IN);

                    childViewHolder.favorite_button.setVisibility(View.VISIBLE);
                    childViewHolder.contextMenu.setVisibility(View.VISIBLE);
                    childViewHolder.check_mark.setVisibility(View.GONE);
                }

                if (position == (getItemCount() - 1)) {
                    childViewHolder.divider.setVisibility(View.GONE);
                } else {
                    childViewHolder.divider.setVisibility(View.VISIBLE);
                }


                childViewHolder.favorite_button.setOnClickListener(view -> {
                    try {
                        fav = !childItem.isFav();
                        Log.e("TAG", "onBindViewHolder: "+ fav);
                        if(fav){
                            dbHandler.updateCourse1(childItem.getId(), fav);
                            dbHandler.updateCourse(childItem.getId(), childItem.getImage(), childItem.getResultValue(), childItem.getBarcodeTypeName(),
                                    childItem.getBarcodeSortName(), childItem.getResultType(), childItem.getResultFormat(),
                                    childItem.getScanDate(), childItem.isScanned(), fav);
                        }else{
                            dbHandler.updateCourse1(childItem.getId(), fav);
                            dbHandler.deletefavbyID(childItem.getId());
                        }
                        childItem.setFav(fav);
                        notifyItemChanged(position);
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
                        childViewHolder.check_mark.setVisibility(View.VISIBLE);
                        barcodeItemClick.barcodecheck(childItemList, true);

                        notifyDataSetChanged();

                        return true;
                    }
                });
                childViewHolder.liMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (UtilsFile.longClick) {
                            if (!childItem.isScanned()) {
                                check = true;
                                childItem.setScanned(check);
                                childItemList.add(childItem);
                                childViewHolder.check_mark.setColorFilter(ContextCompat.getColor(HistoryFragment,
                                        R.color.bg_main_dark), android.graphics.PorterDuff.Mode.SRC_IN);
                            } else {
                                check = false;
                                childItem.setScanned(check);
                                childViewHolder.check_mark.setColorFilter(ContextCompat.getColor(HistoryFragment, R.color.gray5), android.graphics.PorterDuff.Mode.SRC_IN);

                                childItemList.remove(childItem);
                            }
                            visiNewBarCodeHISTORY.clear();
                            visiNewBarCodeHISTORY.addAll(childItemList);

                            barcodeItemClick.barcodecheck(childItemList, false);
                        } else {
                            barcodeItemClick.barcodeClick(childItem,position);
                        }
                    }
                });

                int finalI = i1;
                childViewHolder.contextMenu.setOnClickListener(new View.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.Q)
                    @Override
                    public void onClick(View view) {
                        View mView = LayoutInflater.from(HistoryFragment).inflate(R.layout.drop_down_layout,
                                null, false);
                        mView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                        int height = mView.getMeasuredHeight();
                        int width = mView.getMeasuredWidth();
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

                        ivExportTxt.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                subPopupMenu(v, childViewHolder, position, popUp, 0, finalI,childItem);
                            }
                        });
                        ivExportCsv.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                subPopupMenu(v, childViewHolder, position, popUp, 1, finalI, childItem);
                            }
                        });
                        ivDelete.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                barcodeItemClick.barcodeClickDelete(childItem);
                                popUp.dismiss();
                            }
                        });
                        ivRename.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Log.e("TAG", "barcodeClickRename: "+ childItem.getId());
                                barcodeItemClick.barcodeClickRename(childItem, position);
                                popUp.dismiss();
                                notifyDataSetChanged();
                            }
                        });
                        ivshare.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent_12 = new Intent(android.content.Intent.ACTION_SEND);
                                String shareBody = childViewHolder.tvBarcode.getText().toString();
                                intent_12.setType("text/plain");
                                intent_12.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
                                HistoryFragment.startActivity(Intent.createChooser(intent_12, "Share"));
                                popUp.dismiss();
                            }
                        });
                    }
                });

                childViewHolder.check_mark.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        System.out.println(">>>>>>>>>CHILD..: " + childItem.isScanned());

                        if (!childItem.isScanned()) {
                            check = true;
                            childItem.setScanned(check);
                            childItemList.add(childItem);

                            childViewHolder.check_mark.setColorFilter(ContextCompat.getColor(HistoryFragment,
                                    R.color.bg_main_dark), android.graphics.PorterDuff.Mode.SRC_IN);
                        } else {
                            check = false;
                            childItem.setScanned(check);
                            childViewHolder.check_mark.setColorFilter(ContextCompat.getColor(HistoryFragment, R.color.gray5), android.graphics.PorterDuff.Mode.SRC_IN);

                            childItemList.remove(childItem);
                        }
                        System.out.println(">>>>>>>>>CHILD: " + childItemList.size());
                        visiNewBarCodeHISTORY.clear();
                        visiNewBarCodeHISTORY.addAll(childItemList);

                        barcodeItemClick.barcodecheck(childItemList, false);
                    }
                });
                return;
            }
            count += imageCount;
        }
    }

    @Override
    public int getItemCount() {
        int itemCount = 0;
        for (List<BarcodeModel> items : groupedImages.values()) {
            itemCount += items.size() + 1; // Add one for the date header
        }
        return itemCount;
    }

    @Override
    public int getItemViewType(int position) {
        int count = 0;
        for (Map.Entry<String, List<BarcodeModel>> entry : groupedImages.entrySet()) {
            if (position == count) {
                return VIEW_TYPE_DATE_HEADER;
            }
            count++; // Increment for the date header
            int imageCount = entry.getValue().size();
            if (position < count + imageCount) {
                return VIEW_TYPE_IMAGE_ITEM;
            }
            count += imageCount;
        }
        return VIEW_TYPE_IMAGE_ITEM;
    }

    static class ParentViewHolder extends RecyclerView.ViewHolder {
        private final TextView ParentItemTitle;
        private final ImageView img_more;

        ParentViewHolder(final View itemView) {
            super(itemView);
            ParentItemTitle = itemView.findViewById(R.id.parent_item_title);
            img_more = itemView.findViewById(R.id.img_more);
        }

        public void bind(String key) {

        }
    }

    static class ChildViewHolder extends RecyclerView.ViewHolder {
        TextView tvBarcode, tvTypeName, tvDate;
        ImageView ivFormatIcon, favorite_button, contextMenu, check_mark;
        LinearLayout liMain;
        View divider;

        ChildViewHolder(@NonNull View itemView) {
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
        }

        void bind(BarcodeModel childItem) {
            tvBarcode.setText(childItem.getResultValue());
            tvTypeName.setText(childItem.getBarcodeTypeName());
        }
    }


    private String newdate(String s) {
        if (s.equals("today")) {
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            return dateFormat.format(cal.getTime());
        } else if (s.equals("yesterday")) {
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            cal.add(Calendar.DATE, -1);
            return dateFormat.format(cal.getTime());
        } else {
            return s;
        }
    }

    private String Convert(String s) {
        if (s.equals("today")) {
            return "Today";
        } else if (s.equals("yesterday")) {
            return "Yesterday";
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            try {
                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd MMM yyyy");
                String date = dateFormat2.format(dateFormat.parse(s));
                System.out.println(">>>>>>>>>>==DATE66:" + date);
                return date;
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void subPopupMenu(View v, ChildViewHolder childViewHolder, int i, PopupWindow popUp, int type, int finalI, BarcodeModel childItem) {
        View mView = LayoutInflater.from(HistoryFragment).inflate(R.layout.drop_down_submenu_layout,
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
        mView.findViewById(R.id.iv_share).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type == 0) {
                    File file_1 = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                    if (!file_1.exists()) {
                        file_1.mkdirs();
                    }

                    File file_p = new File(file_1.getAbsolutePath(), childItem.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                    try {
                        FileOutputStream stream = new FileOutputStream(file_p);
                        stream.write(childViewHolder.tvBarcode.getText().toString().getBytes());
                        stream.close();

                        if (file_p.exists()) {
                            Uri uri = FileProvider.getUriForFile(
                                    HistoryFragment,
                                    BuildConfig.APPLICATION_ID + ".provider",
                                    file_p);
                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            intent.setType("*/*");
                            intent.putExtra(Intent.EXTRA_STREAM, uri);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            HistoryFragment.startActivity(intent);
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else {
                    File file_1 = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                    if (!file_1.exists()) {
                        file_1.mkdirs();
                    }

                    File file_p = new File(file_1.getAbsolutePath(), childItem.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");
                    try {
                        FileOutputStream stream = new FileOutputStream(file_p);

                        Log.e("TAG", "onClick: " + childViewHolder.tvBarcode.getText().toString());
                        Log.e("TAG", "onClick: " + childViewHolder.tvDate.getText().toString());
                        Log.e("TAG", "onClick: " + childViewHolder.tvTypeName.getText().toString());
                        Log.e("TAG", "onClick: " + childViewHolder.ivFormatIcon.toString());
                        Log.e("TAG", "onClick: " + childViewHolder.tvBarcode.getText().toString());
                        Log.e("TAG", "onClick: " + childViewHolder.ivFormatIcon.toString());

                        String timeZone = TimeZone.getDefault().getDisplayName();
                        Log.e("TAG", "tz: " + timeZone);

                        CharSequence currentDate = android.text.format.DateFormat.format("yy-MM-dd", childViewHolder.tvDate.getText().toString().charAt(i));
                        CharSequence currentTime = android.text.format.DateFormat.format("hh-mm-ss", childViewHolder.tvDate.getText().toString().charAt(i));
                        Log.e("TAG", "onClick: " + currentDate);
                        Log.e("TAG", "onClick: " + currentTime);


                        ArrayList<String> arr = new ArrayList<>();

                        stream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());
                        String ste = childViewHolder.tvBarcode.getText().toString();
                        ste = ste.replace("\n", "");
                        String st = ste;
                        st = st.replace(",", "");

                        String ste2 = childViewHolder.tvDate.getText().toString();
                        ste2 = ste2.replace("\n", "");
                        String st2 = ste2;
                        st2 = st2.replace(",", "");
                        stream.write((st2 + "," + currentTime + "," + timeZone + "," + st + "," + finalI + "," + st2 + "," + currentTime + "," + "" + "," + "").getBytes());
                        stream.close();

                        if (file_p.exists()) {
                            Uri uri = FileProvider.getUriForFile(
                                    HistoryFragment,
                                    BuildConfig.APPLICATION_ID + ".provider",
                                    file_p);
                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            intent.setType("*/*");
                            intent.putExtra(Intent.EXTRA_STREAM, uri);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            HistoryFragment.startActivity(intent);
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    childItemList.clear();
                }

                popUp.dismiss();
                subpopUp.dismiss();
            }
        });
        mView.findViewById(R.id.ivSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type == 0) {
                    File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                    if (!files.exists()) {
                        files.mkdirs();
                    }

                    File filess = new File(files.getAbsolutePath(), childItem.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                    try {
                        FileOutputStream stream = new FileOutputStream(filess);
                        stream.write(childViewHolder.tvBarcode.getText().toString().getBytes());
                        stream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(HistoryFragment, "Downloads/" + HistoryFragment.getResources().getString(R.string.app_name), Toast.LENGTH_SHORT).show();
                } else {
                    File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                    if (!file.exists()) {
                        file.mkdirs();
                    }

                    File fileL = new File(file, childItem.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");
                    try {
                        FileOutputStream stream = new FileOutputStream(fileL);
                        stream.write(childViewHolder.tvBarcode.getText().toString().getBytes());
                        stream.close();

                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }
                Toast.makeText(HistoryFragment, "Success fully saved.", Toast.LENGTH_SHORT).show();
                popUp.dismiss();
                subpopUp.dismiss();
            }
        });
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

}
