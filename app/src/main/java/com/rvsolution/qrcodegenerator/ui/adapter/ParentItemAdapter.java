package com.rvsolution.qrcodegenerator.ui.adapter;

import static com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment.arr_sort;

import android.annotation.SuppressLint;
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
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.UtilsFile;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.utils.AppConstant;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.TimeZone;

public class ParentItemAdapter extends RecyclerView.Adapter<ParentItemAdapter.ParentViewHolder> {
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();
    private final ArrayList<String> itemList;
    private final DBHandler dbHandler;
    Context HistoryFragment;
    itemOnClick itemOnClick;
    public static ChildItemAdapter childItemAdapter;
    ChildItemAdapter.BarcodeItemClick barcodeItemClick;

    File file1;
    String textToShare;
    ArrayList<String> textList = new ArrayList<>();

    public interface itemOnClick {
        void clickDelete(ArrayList<BarcodeModel> hisAllDate, String convert);

        void clickChildDelete(ArrayList<BarcodeModel> hisAllDate, String convert);
    }

    public ParentItemAdapter(Context context, ArrayList<String> itemList, itemOnClick itemOnClick, ChildItemAdapter.BarcodeItemClick barcodeItemClick) {
        this.itemList = itemList;
        this.itemOnClick = itemOnClick;
        this.HistoryFragment = context;
        this.barcodeItemClick = barcodeItemClick;
        dbHandler = new DBHandler(HistoryFragment);
        Log.e("TAG", "ParentItemAdapter: "+ itemList.size());
    }

    @NonNull
    @Override
    public ParentViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.parent_item, viewGroup, false);
        return new ParentViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ParentViewHolder parentViewHolder, @SuppressLint("RecyclerView") int position) {
        parentViewHolder.ParentItemTitle.setText(Convert(itemList.get(position)));
        AppConstant.NewBarCodeHISTORY = new ArrayList<>();
        AppConstant.visiNewBarCodeHISTORY = new ArrayList<>();

        ((Activity)HistoryFragment).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                AppConstant.HISTORY.addAll(dbHandler.HisAllDate(newdate(itemList.get(position))));
                AppConstant.NewBarCodeHISTORY.addAll(AppConstant.NNHISTORY);
                AppConstant.NewNHISTORY = new ArrayList<>();
                Log.e("TAG19", "NewBarHISTORY:1 "+ AppConstant.NewBarCodeHISTORY.size());
                if (arr_sort.size() != 0) {
                    Log.e("TAG19", "NewBarHISTORY:02 "+ AppConstant.NewBarCodeHISTORY.size());
                    AppConstant.NNHISTORY.addAll(AppConstant.NewNHISTORY);

                    AppConstant.NewBarHISTORY = new ArrayList<>();
                    AppConstant.NewBarCodeHISTORY = new ArrayList<>();
                    for (int i = 0; i < AppConstant.NNHISTORY.size(); i++) {
                        System.out.println(">>>>>>ARR:jjBAR: " + AppConstant.NNHISTORY.get(i).getBarcodeTypeName());
                        for (int j = 0; j < arr_sort.size(); j++) {
//
                            if (AppConstant.NNHISTORY.get(i).getBarcodeSortName().equals(arr_sort.get(j))) {
                                System.out.println(">>>>>>ARR:EQUAL: " + AppConstant.NNHISTORY.get(i));
                                AppConstant.NewBarHISTORY.add(AppConstant.NNHISTORY.get(i));
                                System.out.println(">>>>>>ARR:EQUAL:_: " + AppConstant.NNHISTORY.get(i).getBarcodeTypeName());
                            }
                        }
                    }
                    AppConstant.NewBarCodeHISTORY.addAll(AppConstant.NewBarHISTORY);
//            AppConstant.HISTORY.addAll(dbHandler.His_Short(com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment.arr_sort));
                }

                Log.e("TAG19", "NewBarHISTORY:2 "+ AppConstant.NewBarCodeHISTORY.size());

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
            }
        });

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
                popUp.setWidth( width );
                popUp.setHeight( height );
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
                        itemOnClick.clickDelete(dbHandler.HisAllDate(newdate(itemList.get(position))), Convert(itemList.get(position)));
                        popUp.dismiss();
                    }
                });
                ivshare.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        popUp.dismiss();
                        Intent intent_12 = new Intent(Intent.ACTION_SEND);

                        intent_12.setType("text/plain");
                        for (int i = 0; i < dbHandler.HisAllDate(newdate(itemList.get(position))).size(); i++) {
                            textList.add(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());

                            textToShare = TextUtils.join("\n", textList);

                        }
                        intent_12.putExtra(Intent.EXTRA_TEXT, textToShare);

                        HistoryFragment.startActivity(Intent.createChooser(intent_12, "Share"));
                    }
                });
                ivCsvshare.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(HistoryFragment, "shared",Toast.LENGTH_SHORT).show();
                        File file_ = new File(HistoryFragment.getFilesDir() + File.separator + HistoryFragment.getResources().getString(R.string.app_name));
                        if (!file_.exists()) {
                            file_.mkdirs();
                        }
                        File fileLocation = null;

                        FileOutputStream outputStream = null;
                        try {

                            for (int i = 0; i < dbHandler.HisAllDate(newdate(itemList.get(position))).size(); i++) {
                                fileLocation = new File(file_, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");
                                outputStream = new FileOutputStream(fileLocation, true);


                                outputStream.write(("date"+","+"time"+","+"TimeZone"+","+"text"+","+"favourite"+","+"date_utc"+","+"time_utc"+","+"notes"+","+"details"+"\n").getBytes());

                                // textList.add(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                                textToShare = TextUtils.join("\n", textList);
                                ArrayList<String> arr=new ArrayList();
                                arr.add(String.valueOf(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getScanDate()));

                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                String currentDate = sdf.format(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getScanDate());
                                Log.e("TAG", "cd....: "+currentDate);
                                SimpleDateFormat sdf1= new SimpleDateFormat("hh:mm:ss");
                                String currentTime = sdf1.format(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getScanDate());
                                Log.e("TAG", "onClick: "+currentTime );
                                String timeZone= TimeZone.getDefault().getDisplayName();
                                Log.e("TAG", "tz: "+timeZone );
                                StringBuilder sb=new StringBuilder();
                                sb.append(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
                                String ste=sb.toString();
                                ste=ste.replace("\n","");
                                String st=ste;
                                st=st.replace(",","");
                                //                                String data=dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue();
//                                data=data.replace(",","");
//                                Log.e("TAG", "onClick: "+data);
                                // outputStream.write((currentDate+","+currentTime+","+timeZone+","+ste+","+0+","+currentDate+","+currentTime+","+dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getNotes()+","+dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getNotes()).getBytes());
                                //   outputStream.close();
                                textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + 0 + "," + currentDate + "," + currentTime + "," + dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getNotes() + "," + dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getNotes());

                            }
                            Log.e("TAG", "textlist: "+textList);
                            textToShare= TextUtils.join("\n", textList);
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

                            for (int i = 0; i < dbHandler.HisAllDate(newdate(itemList.get(position))).size(); i++) {
                                File fileLocation = new File(file2, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".csv");

                                stream = new FileOutputStream(fileLocation, true);
                                textList.add(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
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

                            for (int i = 0; i < dbHandler.HisAllDate(newdate(itemList.get(position))).size(); i++) {
                                file1 = new File(file, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                                o = new FileOutputStream(file1, true);
                                textList.add(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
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

                            for (int i = 0; i < dbHandler.HisAllDate(newdate(itemList.get(position))).size(); i++) {
                                File fileLocation = new File(file_1, Convert(itemList.get(position)) + "_" + System.currentTimeMillis() + ".txt");

                                stream1 = new FileOutputStream(fileLocation, true);
                                textList.add(dbHandler.HisAllDate(newdate(itemList.get(position))).get(i).getResultValue());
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

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ParentViewHolder extends RecyclerView.ViewHolder {
        private final TextView ParentItemTitle;
        private final ImageView img_more;
        public static RecyclerView ChildRecyclerView;
        public ProgressBar progressBar;

        ParentViewHolder(final View itemView) {
            super(itemView);
            progressBar = itemView.findViewById(R.id.progressBar);
            ParentItemTitle = itemView.findViewById(R.id.parent_item_title);
            img_more = itemView.findViewById(R.id.img_more);
            ChildRecyclerView = itemView.findViewById(R.id.child_recyclerview);
        }
    }
}
