package com.myQRApp.ui.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.myQRApp.BuildConfig;
import com.myQRApp.R;
import com.myQRApp.UtilsFile;
import com.myQRApp.database.DBHandler;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.ui.fragment.BatchHistoryFragment;
import com.myQRApp.utils.AppConstant;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;


public class ParentItemBatchAdapter extends RecyclerView.Adapter<ParentItemBatchAdapter.ParentViewHolder> {

    public ChildBatchItemAdapter childItemAdapter;
    final Context HistoryFragment;
    final itemOnClick itemOnClick;
    final ChildBatchItemAdapter.BarcodeItemClick barcodeItemClick;
    final ArrayList<String> textList = new ArrayList<>();
    final int limit;
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();
    private final ArrayList<String> itemList;
    private final DBHandler dbHandler;
    File file1;
    String textToShare;

    public ParentItemBatchAdapter(Context context, ArrayList<String> itemList, ArrayList<String> date1arr, ArrayList<BarcodeModel> str, itemOnClick itemOnClick, ChildBatchItemAdapter.BarcodeItemClick barcodeItemClick, int size) {
        this.itemList = itemList;
        this.itemOnClick = itemOnClick;
        this.HistoryFragment = context;
        this.barcodeItemClick = barcodeItemClick;
        this.dbHandler = new DBHandler(HistoryFragment);
        this.limit = size;
    }


    @NonNull
    @Override
    public ParentViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.parent_item, viewGroup, false);
        return new ParentViewHolder(view);
    }

    public String legacyNewDate(String dateString) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date date = inputFormat.parse(dateString);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return dateString; // Return the original string if parsing fails
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ParentViewHolder parentViewHolder, int position) {
        String date = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) ? newdate(itemList.get(position)) : legacyNewDate(itemList.get(position));
        parentViewHolder.ParentItemTitle.setVisibility(View.GONE);
        parentViewHolder.img_more.setVisibility(View.GONE);
        AppConstant.NewBarCodeHISTORY = new ArrayList<>();
        AppConstant.visiNewBarCodeHISTORY = new ArrayList<>();
        Log.e("TAG", "onBindViewHolder: " + limit);

        ((Activity) HistoryFragment).runOnUiThread(() -> {
            AppConstant.HISTORY.clear();
            AppConstant.HISTORY.addAll(dbHandler.batchAllDate(date, limit));
            AppConstant.NewNHISTORY = new ArrayList<>();
            if (!BatchHistoryFragment.arr_sort.isEmpty()) {
                for (int i = 0; i < BatchHistoryFragment.arr_sort.size(); i++) {
                    for (int j = 0; j < AppConstant.HISTORY.size(); j++) {
                        if (BatchHistoryFragment.arr_sort.get(i).equals(AppConstant.HISTORY.get(j).getBarcodeSortName())) {
                            AppConstant.NewNHISTORY.add(AppConstant.HISTORY.get(j));
                            Log.e("TAG", BatchHistoryFragment.arr_sort.get(i) + " run: " + AppConstant.HISTORY.get(j).getBarcodeSortName());
                        }
                    }
                }
            } else {
                AppConstant.NewNHISTORY.addAll(AppConstant.HISTORY);
            }

            Log.e("TAG", limit + "run: " + AppConstant.NewNHISTORY.size());
            if (UtilsFile.longClick) {
                Log.e("ABCD", "---More Gone");
                parentViewHolder.img_more.setVisibility(View.GONE);
            }

            LinearLayoutManager layoutManager = new LinearLayoutManager(ParentViewHolder.ChildRecyclerView.getContext(), LinearLayoutManager.VERTICAL, false);
            childItemAdapter = new ChildBatchItemAdapter(HistoryFragment, AppConstant.NewNHISTORY, barcodeItemClick);
            ParentViewHolder.ChildRecyclerView.setLayoutManager(layoutManager);
            ParentViewHolder.ChildRecyclerView.setAdapter(childItemAdapter);
            ParentViewHolder.ChildRecyclerView.setRecycledViewPool(viewPool);
        });


        parentViewHolder.img_more.setOnClickListener(v -> {
            View mView = LayoutInflater.from(HistoryFragment).inflate(R.layout.drop_down_share_date, null, false);
            mView.measure(View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED);
            int height = mView.getMeasuredHeight();
            int width = mView.getMeasuredWidth();

            PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, false);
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

                itemOnClick.clickDelete(dbHandler.hisAllDate(date), Convert(itemList.get(position)));
                popUp.dismiss();
            });
            ivshare.setOnClickListener(v17 -> {
                popUp.dismiss();
                Intent intent_12 = new Intent(Intent.ACTION_SEND);

                intent_12.setType("text/plain");
                for (int i = 0; i < dbHandler.hisAllDate(date).size(); i++) {
                    textList.add(dbHandler.hisAllDate(date).get(i).getResultValue());

                    textToShare = TextUtils.join("\n", textList);

                }
                intent_12.putExtra(Intent.EXTRA_TEXT, textToShare);

                HistoryFragment.startActivity(Intent.createChooser(intent_12, "Share"));
            });
            ivCsvshare.setOnClickListener(v16 -> {
                Toast.makeText(HistoryFragment, "shared", Toast.LENGTH_SHORT).show();
                File file_ = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                if (!file_.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file_.mkdirs();
                }
                File fileLocation = null;

                FileOutputStream outputStream = null;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(date).size(); i++) {
                        fileLocation = new File(file_, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");
                        outputStream = new FileOutputStream(fileLocation, true);


                        outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                        // textList.add(dbHandler.hisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                        textToShare = TextUtils.join("\n", textList);
                        ArrayList<String> arr = new ArrayList<>();
                        arr.add(String.valueOf(dbHandler.hisAllDate(date).get(i).getScanDate()));

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                        String currentDate = sdf.format(dbHandler.hisAllDate(date).get(i).getScanDate());
                        Log.e("TAG", "cd....: " + currentDate);
                        SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
                        String currentTime = sdf1.format(dbHandler.hisAllDate(date).get(i).getScanDate());
                        Log.e("TAG", "onClick: " + currentTime);
                        String timeZone = TimeZone.getDefault().getDisplayName();
                        Log.e("TAG", "tz: " + timeZone);
                        String ste = dbHandler.hisAllDate(date).get(i).getResultValue();
                        ste = ste.replace("\n", "");
                        String st = ste;
                        st = st.replace(",", "");
                        textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + 0 + "," + currentDate + "," + currentTime + "," + dbHandler.hisAllDate(date).get(i).getNotes() + "," + dbHandler.hisAllDate(date).get(i).getNotes());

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

                FileOutputStream stream;
                try {

                    for (int i = 0; i < dbHandler.hisAllDate(date).size(); i++) {
                        File fileLocation = new File(file2, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");

                        stream = new FileOutputStream(fileLocation, true);
                        textList.add(dbHandler.hisAllDate(date).get(i).getResultValue());
                        textToShare = TextUtils.join("\n", textList);

                        stream.write(textToShare.getBytes());
                        stream.close();
                    }
                } catch (Exception ignored) {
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

                    for (int i = 0; i < dbHandler.hisAllDate(date).size(); i++) {
                        file1 = new File(file, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                        o = new FileOutputStream(file1, true);
                        textList.add(dbHandler.hisAllDate(date).get(i).getResultValue());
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

                    for (int i = 0; i < dbHandler.hisAllDate(date).size(); i++) {
                        File fileLocation = new File(file_1, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                        stream1 = new FileOutputStream(fileLocation, true);
                        textList.add(dbHandler.hisAllDate(date).get(i).getResultValue());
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


    @RequiresApi(api = Build.VERSION_CODES.N)
    public String newdate(String s) {
        if (s.equals("today")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LocalDate today = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                return today.format(formatter);
            } else {
                // Fallback for older versions
                Calendar cal = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    cal = Calendar.getInstance();
                }
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                return dateFormat.format(cal.getTime());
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
                return dateFormat.format(cal.getTime());
            }
        } else {
            return s;
        }
    }


    /**
     * @noinspection DataFlowIssue
     */
    private String Convert(String s) {
        if (s.equals("today")) {
            return "Today";
        } else if (s.equals("yesterday")) {
            return "Yesterday";
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            try {
                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                String date = dateFormat2.format(dateFormat.parse(s));
                System.out.println(">>>>>>>>>>==DATE66:" + date);
                return date;
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public interface itemOnClick {
        void clickDelete(ArrayList<BarcodeModel> hisAllDate, String convert);

        void clickChildDelete(ArrayList<BarcodeModel> hisAllDate, String convert);
    }

    public static class ParentViewHolder extends RecyclerView.ViewHolder {
        public static RecyclerView ChildRecyclerView;
        private final TextView ParentItemTitle;
        private final ImageView img_more;

        ParentViewHolder(final View itemView) {
            super(itemView);
            ParentItemTitle = itemView.findViewById(R.id.parent_item_title);
            img_more = itemView.findViewById(R.id.img_more);
            ChildRecyclerView = itemView.findViewById(R.id.child_recyclerview);
        }
    }

}
