package com.myQRApp.ui.adapter;

//import static com.myQRApp.ui.activity.Contact_Show_QR.arr_sort;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.myQRApp.BuildConfig;
import com.myQRApp.CONST;
import com.myQRApp.MainActivity;
import com.myQRApp.R;
import com.myQRApp.RatingPreference;
import com.myQRApp.UtilsFile;
import com.myQRApp.database.DBHandler;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.utils.AppConstant;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;
public class ParentItemAdapter extends RecyclerView.Adapter<ParentItemAdapter.ParentViewHolder> {
    public static ChildItemAdapter childItemAdapter;
    final Context HistoryFragment;
    final itemOnClick itemOnClick;
    final ChildItemAdapter.BarcodeItemClick barcodeItemClick;
    final ArrayList<String> textList = new ArrayList<>();
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();
    private final ArrayList<String> itemList;
    private final DBHandler dbHandler;
    File file1;
    String textToShare;
    ArrayList<String> arr_sort = new ArrayList<>();

    public ParentItemAdapter(Context context, ArrayList<String> itemList, itemOnClick itemOnClick, ChildItemAdapter.BarcodeItemClick barcodeItemClick, ArrayList<String> sortArray) {
        this.itemList = itemList;
        this.itemOnClick = itemOnClick;
        this.HistoryFragment = context;
        this.barcodeItemClick = barcodeItemClick;
        dbHandler = new DBHandler(HistoryFragment);
        arr_sort = sortArray;
        Log.e("TAG", "ParentItemAdapter: " + itemList.size());
    }


    @NonNull
    @Override
    public ParentViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.parent_item, viewGroup, false);
        return new ParentViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ParentViewHolder parentViewHolder, int position) {
        parentViewHolder.ParentItemTitle.setText(Convert(itemList.get(position)));
        AppConstant.NewBarCodeHISTORY = new ArrayList<>();
        AppConstant.visiNewBarCodeHISTORY = new ArrayList<>();

        ((Activity) HistoryFragment).runOnUiThread(() -> {
            AppConstant.HISTORY.addAll(dbHandler.hisAllDate(newdate(itemList.get(position))));
            AppConstant.NewBarCodeHISTORY.addAll(AppConstant.NNHISTORY);
            AppConstant.NewNHISTORY = new ArrayList<>();
            Log.e("TAG19", "NewBarHISTORY:1 " + AppConstant.NewBarCodeHISTORY.size());
            if (!arr_sort.isEmpty()) {
                Log.e("TAG19", "NewBarHISTORY:02 " + AppConstant.NewBarCodeHISTORY.size());
                AppConstant.NNHISTORY.addAll(AppConstant.NewNHISTORY);

                AppConstant.NewBarHISTORY = new ArrayList<>();
                AppConstant.NewBarCodeHISTORY = new ArrayList<>();
                for (int i = 0; i < AppConstant.NNHISTORY.size(); i++) {
                    System.out.println(">>>>>>ARR:jjBAR: " + AppConstant.NNHISTORY.get(i).getBarcodeTypeName());
                    for (int j = 0; j < arr_sort.size(); j++) {
                        if (AppConstant.NNHISTORY.get(i).getBarcodeSortName().equals(arr_sort.get(j))) {
                            System.out.println(">>>>>>ARR:EQUAL: " + AppConstant.NNHISTORY.get(i));
                            AppConstant.NewBarHISTORY.add(AppConstant.NNHISTORY.get(i));
                            System.out.println(">>>>>>ARR:EQUAL:_: " + AppConstant.NNHISTORY.get(i).getBarcodeTypeName());
                        }
                    }
                }
                AppConstant.NewBarCodeHISTORY.addAll(AppConstant.NewBarHISTORY);
            }

            Log.e("TAG19", "NewBarHISTORY:2 " + AppConstant.NewBarCodeHISTORY.size());

            if (UtilsFile.longClick) {
                parentViewHolder.img_more.setVisibility(View.GONE);
            }
            LinearLayoutManager layoutManager = new LinearLayoutManager(ParentViewHolder.ChildRecyclerView.getContext(), LinearLayoutManager.VERTICAL, false);
            childItemAdapter = new ChildItemAdapter(HistoryFragment, AppConstant.NewBarCodeHISTORY, barcodeItemClick);
            ItemTouchHelper itemTouchHelper = new ItemTouchHelper(childItemAdapter.simpleItemTouchCallback);
            itemTouchHelper.attachToRecyclerView(ParentViewHolder.ChildRecyclerView);
            ParentViewHolder.ChildRecyclerView.setLayoutManager(layoutManager);
            ParentViewHolder.ChildRecyclerView.setAdapter(childItemAdapter);
            ParentViewHolder.ChildRecyclerView.setRecycledViewPool(viewPool);
        });

        parentViewHolder.img_more.setOnClickListener(v -> {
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
            ivDelete.setOnClickListener(v18 -> {
                itemOnClick.clickDelete(dbHandler.hisAllDate(newdate(itemList.get(position))), Convert(itemList.get(position)));
                popUp.dismiss();
            });
            ivshare.setOnClickListener(v17 -> {
                popUp.dismiss();
                Intent intent_12 = new Intent(Intent.ACTION_SEND);

                intent_12.setType("text/plain");
                for (int i = 0; i < dbHandler.hisAllDate(newdate(itemList.get(position))).size(); i++) {
                    textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());

                    textToShare = TextUtils.join("\n", textList);

                }
                intent_12.putExtra(Intent.EXTRA_TEXT, textToShare);

                HistoryFragment.startActivity(Intent.createChooser(intent_12, "Share"));
            });
            ivCsvshare.setOnClickListener(v16 -> {
                Toast.makeText(HistoryFragment, "shared", Toast.LENGTH_SHORT).show();
                File file_ = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                if (!file_.exists()) {
                    file_.mkdirs();
                }
                File fileLocation = null;

                FileOutputStream outputStream = null;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(newdate(itemList.get(position))).size(); i++) {
                        fileLocation = new File(file_, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");
                        outputStream = new FileOutputStream(fileLocation, true);


                        outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                        // textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                        textToShare = TextUtils.join("\n", textList);
                        ArrayList<String> arr = new ArrayList<>();
                        arr.add(String.valueOf(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getScanDate()));

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                        String currentDate = sdf.format(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getScanDate());
                        Log.e("TAG", "cd....: " + currentDate);
                        SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
                        String currentTime = sdf1.format(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getScanDate());
                        Log.e("TAG", "onClick: " + currentTime);
                        String timeZone = TimeZone.getDefault().getDisplayName();
                        Log.e("TAG", "tz: " + timeZone);
                        String ste = dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue();
                        ste = ste.replace("\n", "");
                        String st = ste;
                        st = st.replace(",", "");
                        textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + 0 + "," + currentDate + "," + currentTime + "," + dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getNotes() + "," + dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getNotes());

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
                }
                popUp.dismiss();
            });
            ivCsvSave.setOnClickListener(v15 -> {
                File file2 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                if (!file2.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file2.mkdirs();
                }

                FileOutputStream stream = null;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(newdate(itemList.get(position))).size(); i++) {
                        File fileLocation = new File(file2, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");

                        stream = new FileOutputStream(fileLocation, true);
                        textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                        textToShare = TextUtils.join("\n", textList);

                        stream.write(textToShare.getBytes());
                        stream.close();
                    }
                } catch (Exception e) {
                }
                popUp.dismiss();
            });
            iv_share.setOnClickListener(v14 -> {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                if (!file.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file.mkdirs();
                }

                FileOutputStream o = null;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(newdate(itemList.get(position))).size(); i++) {
                        file1 = new File(file, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                        o = new FileOutputStream(file1, true);
                        textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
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

                }
                popUp.dismiss();
            });
            ivSave.setOnClickListener(v13 -> {
                File file_1 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                if (!file_1.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file_1.mkdirs();
                }

                FileOutputStream stream1 = null;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(newdate(itemList.get(position))).size(); i++) {
                        File fileLocation = new File(file_1, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                        stream1 = new FileOutputStream(fileLocation, true);
                        textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                        textToShare = TextUtils.join("\n", textList);

                        stream1.write(textToShare.getBytes());
                        stream1.close();
                    }
                } catch (Exception e) {
                }
                popUp.dismiss();
            });
            ivExportTxt.setOnClickListener(v12 -> {
                liMain.setVisibility(View.VISIBLE);
                liCsvMain.setVisibility(View.GONE);
            });
            ivExportCsv.setOnClickListener(v1 -> {
                liMain.setVisibility(View.GONE);
                liCsvMain.setVisibility(View.VISIBLE);
            });

        });
    }


    public String newdate(String s) {
        if (s.equals("today")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LocalDate today = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                return today.format(formatter);
            } else {
                // Fallback for older versions
                Calendar cal = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    cal = Calendar.getInstance();
                }
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    return dateFormat.format(cal.getTime());
                }
            }
        } else if (s.equals("yesterday")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LocalDate yesterday = LocalDate.now().minusDays(1);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                return yesterday.format(formatter);
            } else {
                // Fallback for older versions
                Calendar cal = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    cal = Calendar.getInstance();
                }
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    cal.add(Calendar.DATE, -1);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    return dateFormat.format(cal.getTime());
                }
            }
        } else {
            return s;
        }
        return s;
    }


    private String Convert(String s) {
        if (s.equals("today")) {
            return "Today";
        } else if (s.equals("yesterday")) {
            return "Yesterday";
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            try {
                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                String date = dateFormat2.format(Objects.requireNonNull(dateFormat.parse(s)));
                System.out.println(">>>>>>>>>>==DATE66:" + date);
                return date;
            } catch (ParseException ignored) {
            }
        }
        return s;
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public interface itemOnClick {
        void clickDelete(ArrayList<BarcodeModel> hisAllDate, String convert);

        /**
         * @noinspection EmptyMethod
         */
        void clickChildDelete(ArrayList<BarcodeModel> hisAllDate, String convert);
    }

    static class ParentViewHolder extends RecyclerView.ViewHolder {
        public static RecyclerView ChildRecyclerView;
        public final ProgressBar progressBar;
        private final TextView ParentItemTitle;
        private final ImageView img_more;

        ParentViewHolder(final View itemView) {
            super(itemView);
            progressBar = itemView.findViewById(R.id.progressBar);
            ParentItemTitle = itemView.findViewById(R.id.parent_item_title);
            img_more = itemView.findViewById(R.id.img_more);
            ChildRecyclerView = itemView.findViewById(R.id.child_recyclerview);
        }
    }




}
