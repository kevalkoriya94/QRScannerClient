package com.rvsolution.qrcodegenerator.ui.fragment;

import static com.rvsolution.qrcodegenerator.ui.fragment.ScanBarcodeFragment.multiScanList;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.opencsv.CSVWriter;
import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.MainActivity;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.UtilsFile;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.databinding.FragmentHistoryBinding;
import com.rvsolution.qrcodegenerator.ui.adapter.ChildBatchItemAdapter;
import com.rvsolution.qrcodegenerator.ui.adapter.ParentItemAdapter;
import com.rvsolution.qrcodegenerator.ui.adapter.ParentItemBatchAdapter;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class BatchHistoryFragment extends Fragment implements ChildBatchItemAdapter.BarcodeItemClick, ParentItemBatchAdapter.itemOnClick {
    private FragmentHistoryBinding binding;
    public BarcodeScanner barcodeScanner;
    private DBHandler dbHandler;
    public static ArrayList<String> arr_sort = new ArrayList<>();
    private ArrayList<BarcodeModel> str = new ArrayList<>();
    private final ArrayList<BarcodeModel> strsort = new ArrayList<>();
    private final ArrayList<BarcodeModel> historylistShare = new ArrayList<>();
    private final ArrayList<BarcodeModel> strHistory = new ArrayList<>();
    private ParentItemBatchAdapter parentItemAdapter;
    int flag1 = 0, flag2 = 0, flag3 = 0, flag4 = 0, flag5 = 0, flag6 = 0, flag7 = 0, flag8 = 0, flag9 = 0, flag10 = 0, flag11 = 0, flag12 = 0, flag13 = 0, flag14 = 0, flag15 = 0, flag16 = 0, flag17 = 0;
    private String beforeCursor;
    private final int REQUEST_CODE = 250;
    ArrayList<String> date1arr = new ArrayList<>();
    ArrayList<String> newList = new ArrayList<>();
    private File fileLocation;
    int multiScanListInt = 0;
    protected Configuration mPrevConfig;
    ArrayList<String> textList = new ArrayList<>();
    String textToShare;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomUIColor();
        FillData();
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            boolean isFromGeneratePastHistory = getArguments().getBoolean(AppConstant.IS_FROM_GENERATED_PAST_HISTORY);
        }
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Boolean[] listB = SpUtil.getInstance().loadArray("history_sort");
        ((BaseActivity) requireActivity()).setCustomTheme("hist");
        if (listB.length > 0) {
        } else {
            SpUtil.getInstance().storeArray(AppConstant.qrCodeSortLBooleanList, "history_sort");
        }
        arr_sort = new ArrayList<>();
        dbHandler = new DBHandler(requireContext());

        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.rvHeader.setBackgroundColor(Color.parseColor(colorChange));
        Window window = getActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        multiScanListInt = 0;
        for (int i = 0; i < multiScanList.size(); i++) {
            multiScanListInt++;
        }
        Log.e("TAG", "onCreateView:2 " + multiScanListInt);

        binding.tvTitle.setText("0 Codes");

        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                str.clear();
                str.addAll(dbHandler.readFileFromSQLite(multiScanListInt));

                AppConstant.HISTORY1 = new ArrayList<>();
                for (int i = 0; i < str.size(); i++) {
                    DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
                    String strDate = dateFormat.format(str.get(i).getScanDate());
                    DateFormat dateFormat12 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String strDate12 = dateFormat12.format(str.get(i).getScanDate());

                    if (!newList.contains(strDate)) {
                        try {
                            newList.add(strDate);
                            date1arr.add(strDate12);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                ArrayList<String> date = new ArrayList<>();
                for (int i = 0; i < newList.size(); i++) {
                    Date date1 = null;
                    try {
                        date1 = new SimpleDateFormat("dd MMM yyyy").parse(newList.get(i));
                        date.add(date2DayTime(date1));
                        Log.e("TAG", "date: " + date);
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                }
                strHistory.clear();
                AppConstant.NNHISTORY = new ArrayList<>();
                for (int i = 0; i < str.size(); i++) {
                    for (int j = 0; j < newList.size(); j++) {
                        Date convertedDate = new Date();
                        String date_1;
                        Date finalDate = new Date();
                        try {
                            convertedDate = str.get(i).getScanDate();
                            SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");
                            date_1 = dateFormat2.format(convertedDate);
                            finalDate = dateFormat2.parse(date_1);
                            Log.e("TAG", "finaldate: " + finalDate);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }

                        if (finalDate.equals(str.get(i).getScanDate())) {
                            strHistory.add(str.get(i));
                            break;
                        }
                    }
                }
                AppConstant.NNHISTORY.clear();
                for (int i = 0; i < AppConstant.HISTORY1.size(); i++) {
                    SimpleDateFormat formatter5 = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
                    String formats1 = formatter5.format(AppConstant.HISTORY1.get(i).getScanDate());
                    Log.e("TAG", "onCreateView: " + formats1);

                    String[] words = formats1.split(" ");
                    beforeCursor = formats1.replace(words[words.length - 1], "");
                    Log.e("TAG", "BefroreCursor " + beforeCursor);

                    if (formats1.contains(beforeCursor)) {
                        AppConstant.NNHISTORY.add(AppConstant.HISTORY1.get(i));
                    }
                    break;
                }

                if (date.size() > 0) {
                    binding.parentRecyclerview.setVisibility(View.VISIBLE);
                    binding.liMainGo.setVisibility(View.GONE);
                    binding.ivSortH.setVisibility(View.VISIBLE);
                    binding.parentRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));
                    parentItemAdapter = new ParentItemBatchAdapter(requireContext(), date, date1arr, str, BatchHistoryFragment.this, BatchHistoryFragment.this, multiScanListInt);
                    binding.parentRecyclerview.setAdapter(parentItemAdapter);

                } else {
                    binding.liMainGo.setVisibility(View.VISIBLE);
                    binding.ivSortH.setVisibility(View.GONE);
                    binding.parentRecyclerview.setVisibility(View.GONE);
                }
                binding.tvTitle.setText(multiScanListInt + " Codes");

                binding.progressBar.setVisibility(View.GONE);
            }
        });

        init();

        setupDrawerContent(binding.nvViewhis);

        if (arr_sort.size() != 0) {
            binding.ivSortH.setImageResource(R.drawable.filter_list);
        } else {
            binding.ivSortH.setImageResource(R.drawable.filter_list_off);
        }

        binding.ivSortH.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (binding.draweHis.isDrawerOpen(Gravity.RIGHT)) {
                    binding.draweHis.closeDrawers();
                } else {
                    binding.draweHis.openDrawer(Gravity.RIGHT);
                }
            }
        });

        binding.ivdelte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!childItemList.isEmpty()) {
                    UtilsFile.longClick = false;
                    Dialog dialog = new Dialog(requireContext());
                    dialog.setContentView(R.layout.dialog_remove_fav);
                    dialog.setCancelable(false);
                    dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    TextView tvDone = dialog.findViewById(R.id.tvDone);
                    TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
                    TextView tvCancel = dialog.findViewById(R.id.tvCancel);
                    dialog.show();
                    tvTypeName.setText("Are you sure you want to delete " + binding.tvTitle.getText() + " items?");
                    SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    Log.e("TAG", "multiScanListInt:1 " + multiScanListInt);
                    tvDone.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            for (int i = 0; i < childItemList.size(); i++) {
                                String date = dateFormat2.format(childItemList.get(i).getScanDate());
                                Log.e("TAG", "onClick: " + childItemList.get(i).getId());
                                dbHandler.deleteByID(childItemList.get(i).getId());
                                multiScanListInt--;
                                Log.e("TAG", "multiScanListInt:2 " + multiScanListInt);
                                if (i == (childItemList.size() - 1)) {
                                    dialog.dismiss();
                                    FillData();
                                    childItemList = new ArrayList<>();

                                }
                                binding.ivSortH.setVisibility(View.VISIBLE);
                                binding.ivdelte.setVisibility(View.GONE);
                                binding.tvTitle.setText(multiScanListInt + " Codes");
                            }
                        }
                    });
                    tvCancel.setOnClickListener(v1 -> dialog.dismiss());
                } else {
                    Toast.makeText(requireContext(), "Select at least 1 QR", Toast.LENGTH_SHORT).show();
                }
            }

        });

        binding.ivmore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final View mView = LayoutInflater.from(requireContext())
                        .inflate(R.layout.drop_down_layout_share, null, false);
                final PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT, false);
                popUp.setTouchable(true);
                popUp.setFocusable(true);
                popUp.setOutsideTouchable(true);

                ImageView ivDelete = mView.findViewById(R.id.ivDelete);
                ImageView ivExportTxt = mView.findViewById(R.id.ivExportTxt);
                ImageView ivExportCsv = mView.findViewById(R.id.ivExportCsv);
                ImageView ivImportcsv = mView.findViewById(R.id.ivImportcsv);
                ImageView iv_share = mView.findViewById(R.id.iv_share);
                ImageView ivSave = mView.findViewById(R.id.ivSave);
                ImageView ivCsvshare = mView.findViewById(R.id.ivCsvshare);
                ImageView ivCsvSave = mView.findViewById(R.id.ivCsvSave);

                LinearLayout liMain = mView.findViewById(R.id.liMain);
                LinearLayout liCsvMain = mView.findViewById(R.id.liCsvMain);

                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        str.clear();
                        str.addAll(dbHandler.readFileFromSQLite(multiScanListInt));
                    }
                });

                if (UtilsFile.longClick) {
                    ivDelete.setVisibility(View.GONE);
                    ivImportcsv.setVisibility(View.GONE);
                }

                ivDelete.setOnClickListener(v12 -> {
                    Dialog dialog = new Dialog(requireContext());
                    dialog.setContentView(R.layout.dialog_remove_fav);
                    dialog.setCancelable(false);
                    dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    popUp.dismiss();
                    dialog.show();
                    TextView tvDone = dialog.findViewById(R.id.tvDone);
                    TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
                    TextView tvCancel = dialog.findViewById(R.id.tvCancel);

                    tvTypeName.setText("Are you sure you want to clear history?");

                    tvDone.setOnClickListener(v121 -> {
                        Log.e("TAG", "onClick:ivDelete "+historylistShare.size());
                        for (int i = 0; i < historylistShare.size(); i++) {
                            dbHandler.deleteByID(historylistShare.get(i).getId());
                            Log.e("TAG", "onClick:ivDelete "+historylistShare.get(i).getId());
                        }
                        str.clear();
                        strsort.clear();
                        strHistory.clear();
                        multiScanListInt = 0;
                        FillData();
                        parentItemAdapter.notifyDataSetChanged();
                        binding.tvTitle.setText("0 Code");
                        //                        for (int i = 0; i < AppConstant.NewBarCodeHISTORY.size(); i++) {
//                            if (i == AppConstant.NewBarCodeHISTORY.size() - 1) {
//
//                            }
//                        }
                        dialog.dismiss();
                        Toast.makeText(requireActivity(), "All Data Cleared", Toast.LENGTH_SHORT).show();
                    });
                    tvCancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v12) {
                            dialog.dismiss();
                        }
                    });

                });
                ivExportTxt.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        liMain.setVisibility(View.VISIBLE);
                        liCsvMain.setVisibility(View.GONE);
                        iv_share.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Log.e("TAG", "ivExportTxtiv_share.setOnClickListener: ");
                                File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
                                if (!file_.exists()) {
                                    file_.mkdirs();
                                }

                                FileOutputStream outputStream = null;
                                ArrayList<String> arr = new ArrayList<>();
                                try {
                                    if (UtilsFile.longClick) {
                                        fileLocation = new File(file_, "History_"
                                                + System.currentTimeMillis() + ".txt");
                                        for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
                                            arr.add(AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue());
                                        }
                                        outputStream = new FileOutputStream(fileLocation, true);
                                        for (int j = 0; j < arr.size(); j++) {
                                            textToShare = TextUtils.join("\n", textList);
                                        }
                                        outputStream.write(textToShare.getBytes());
                                    } else {
                                        if (!historylistShare.isEmpty()) {
                                            fileLocation = new File(file_, "History_"
                                                    + System.currentTimeMillis() + ".txt");
                                            outputStream = new FileOutputStream(fileLocation, true);
                                        }
                                        Log.e("TAG", "ivExportTxtiv_share onClick: " + historylistShare.size());
                                        for (int i = 0; i < historylistShare.size(); i++) {
                                            textList.add(historylistShare.get(i).getResultValue());
                                            textToShare = TextUtils.join("\n", textList);
                                        }
                                        outputStream.write(textToShare.getBytes());
                                    }
                                    outputStream.close();
                                    if (fileLocation.exists()) {
                                        Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                                        Intent intent = new Intent(Intent.ACTION_SEND);
                                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        intent.setType("*/*");
                                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        requireContext().startActivity(intent);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        ivSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Log.e("TAG", "ivExportTxtivSave.setOnClickListener: ");
                                File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
                                if (!file_.exists()) {
                                    file_.mkdirs();
                                }

                                FileOutputStream outputStream = null;
                                try {
                                    if (UtilsFile.longClick) {
                                        for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
                                            fileLocation = new File(file_, AppConstant.visiNewBarCodeHISTORY.get(i).getBarcodeSortName() + System.currentTimeMillis() + ".txt");
                                            outputStream = new FileOutputStream(fileLocation, true);
                                            outputStream.write((AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue() + "\n").getBytes());
                                        }
                                    } else {
                                        if (!historylistShare.isEmpty()) {
                                            fileLocation = new File(file_, "History_"
                                                    + System.currentTimeMillis() + ".txt");
                                            outputStream = new FileOutputStream(fileLocation, true);
                                        }
                                        for (int i = 0; i < historylistShare.size(); i++) {
                                            textList.add(historylistShare.get(i).getResultValue());
                                            textToShare = TextUtils.join("\n", textList);
                                        }
                                        if (outputStream != null) {
                                            outputStream.write(textToShare.getBytes());
                                        }
                                    }
                                    outputStream.close();
                                    Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                    }
                });
                ivExportCsv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        liMain.setVisibility(View.VISIBLE);
                        liCsvMain.setVisibility(View.GONE);
                        iv_share.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Log.e("TAG", "ivExportCsv iv_share.setOnClickListener: ");
                                File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
                                if (!file_.exists()) {
                                    file_.mkdirs();
                                }
                                ArrayList<String> data = new ArrayList<>();
                                FileOutputStream outputStream = null;
                                PrintWriter pw = null;
                                try {
                                    if (UtilsFile.longClick) {
                                        for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
                                            fileLocation = new File(file_, AppConstant.visiNewBarCodeHISTORY.get(i).getBarcodeSortName() + System.currentTimeMillis() + ".csv");
                                            outputStream = new FileOutputStream(fileLocation, true);


                                            String timeZone = TimeZone.getDefault().getDisplayName();
                                            Log.e("TAG", "tz: " + timeZone);

                                            String Type = "Qr Code";
                                            ArrayList<String> dt = new ArrayList();
                                            dt.add(AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue());
                                            Log.e("TAG", "dt>>>>>>>>>: " + dt);

                                            Date a = AppConstant.visiNewBarCodeHISTORY.get(i).getScanDate();
                                            Calendar calendar = Calendar.getInstance();
                                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                            String currentDate = sdf.format(a);
                                            Log.e("TAG", "cd: " + currentDate);
                                            SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss");
                                            String currentTime = sdf1.format(a);
                                            Log.e("TAG", "onClick:currentTime " + currentTime);

                                            int i1 = 0;
                                            if (AppConstant.visiNewBarCodeHISTORY.get(i).isFav() == true) {
                                                i1 = 1;
                                            } else {
                                                i1 = 0;
                                            }

                                            outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                                            StringBuilder sb = new StringBuilder();
                                            sb.append(AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue());
                                            Log.e("TAG", "sb: " + sb);
                                            String ste = sb.toString();
                                            ste = ste.replace("\n", "");
                                            Log.e("TAG", "onClick:ste " + ste);
                                            String st = ste;
                                            st = st.replace(",", "");
                                            Log.e("TAG", "st: " + st);

                                            textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + i1 + "," + currentDate + "," + currentTime + "," + AppConstant.visiNewBarCodeHISTORY.get(i).getNotes() + "," + AppConstant.visiNewBarCodeHISTORY.get(i).getNotes());
//                                                                                  }
                                            Log.e("TAG", "textlist: " + textList);
                                            textToShare = TextUtils.join("\n", textList);
                                            outputStream.write(textToShare.getBytes());
                                        }
                                    } else {
                                        fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");
                                        outputStream = new FileOutputStream(fileLocation, true);
                                        for (int i = 0; i < historylistShare.size(); i++) {
                                            String timeZone = TimeZone.getDefault().getDisplayName();
                                            Log.e("TAG", "tz: " + timeZone);

                                            String Type = "Qr Code";
                                            ArrayList<String> dt = new ArrayList();
                                            dt.add(historylistShare.get(i).getResultValue());
                                            Log.e("TAG", "dt>>>>>>>>>: " + dt);

                                            Date a = historylistShare.get(i).getScanDate();
                                            Calendar calendar = Calendar.getInstance();
                                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                            String currentDate = sdf.format(a);
                                            Log.e("TAG", "cd: " + currentDate);
                                            SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss");
                                            String currentTime = sdf1.format(a);
                                            Log.e("TAG", "onClick:currentTime " + currentTime);

                                            int i1 = 0;
                                            if (historylistShare.get(i).isFav() == true) {
                                                i1 = 1;
                                            } else {
                                                i1 = 0;
                                            }

                                            outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                                            StringBuilder sb = new StringBuilder();
                                            sb.append(historylistShare.get(i).getResultValue());
                                            Log.e("TAG", "sb: " + sb);
                                            String ste = sb.toString();
                                            ste = ste.replace("\n", "");
                                            Log.e("TAG", "onClick:ste " + ste);
                                            String st = ste;
                                            st = st.replace(",", "");
                                            Log.e("TAG", "st: " + st);

                                            textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + i1 + "," + currentDate + "," + currentTime + "," + historylistShare.get(i).getNotes() + "," + historylistShare.get(i).getNotes());
//                                                                                  }
                                            Log.e("TAG", "textlist: " + textList);
                                            textToShare = TextUtils.join("\n", textList);
                                        }
                                        outputStream.write(textToShare.getBytes());
                                    }
                                    outputStream.close();
                                    if (fileLocation.exists()) {
                                        Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                                        Intent intent = new Intent(Intent.ACTION_SEND);
                                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        intent.setType("*/*");
                                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        requireContext().startActivity(intent);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                        ivSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Log.e("TAG", "ivExportCsv ivSave.setOnClickListener: ");
                                File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
                                if (!file_.exists()) {
                                    file_.mkdirs();
                                }

                                try {
                                    if (UtilsFile.longClick) {
                                        saveToCSV(AppConstant.visiNewBarCodeHISTORY);
                                    } else {
                                        saveToCSV(historylistShare);
                                    }
                                    Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                popUp.dismiss();
                            }
                        });
                    }
                });
                ivCsvshare.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.e("TAG", "ivCsvshare.setOnClickListener: ");
                        File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
                        if (!file_.exists()) {
                            file_.mkdirs();
                        }
                        ArrayList<String> textList = new ArrayList<>();
                        String textToShare;


                        FileOutputStream outputStream = null;
                        try {
                            if (UtilsFile.longClick) {
                                for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
                                    fileLocation = new File(file_, AppConstant.visiNewBarCodeHISTORY.get(i).getBarcodeSortName()
                                            + System.currentTimeMillis() + ".csv");
                                    outputStream = new FileOutputStream(fileLocation, true);
                                    outputStream.write((AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue()
                                            + "\n").getBytes());

                                }
                            } else {
                                for (int i = 0; i < str.size(); i++) {
                                    fileLocation = new File(file_, str.get(i).getBarcodeSortName()
                                            + System.currentTimeMillis() + ".csv");

                                    outputStream = new FileOutputStream(fileLocation, true);
                                    textList.add(str.get(i).getResultValue());
                                    textToShare = TextUtils.join("\n", textList);
                                    outputStream.write(textToShare.getBytes());

                                }
                            }
                            outputStream.close();
                            if (fileLocation.exists()) {
                                Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                                Intent intent = new Intent(Intent.ACTION_SEND);
                                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                intent.setType("*/*");
                                intent.putExtra(Intent.EXTRA_STREAM, uri);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                requireContext().startActivity(intent);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        popUp.dismiss();
                    }
                });
                ivCsvSave.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.e("TAG", "ivCsvSave.setOnClickListener: ");
                        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
                        if (!file_.exists()) {
                            file_.mkdirs();
                        }
                        ArrayList<String> textList = new ArrayList<>();
                        String textToShare;

                        FileOutputStream outputStream = null;
                        try {
                            if (UtilsFile.longClick) {
                                for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
                                    fileLocation = new File(file_, AppConstant.visiNewBarCodeHISTORY.get(i).getBarcodeSortName() + System.currentTimeMillis() + ".csv");

                                    outputStream = new FileOutputStream(fileLocation, true);
                                    outputStream.write((AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue() + "\n").getBytes());

                                }
                            } else {
                                for (int i = 0; i < str.size(); i++) {
                                    fileLocation = new File(file_, str.get(i).getBarcodeSortName()
                                            + System.currentTimeMillis() + ".csv");

                                    outputStream = new FileOutputStream(fileLocation, true);
                                    textList.add(str.get(i).getResultValue());
                                    textToShare = TextUtils.join("\n", textList);
                                    outputStream.write(textToShare.getBytes());
                                }
                            }
                            Toast.makeText(requireActivity(), "Saved", Toast.LENGTH_SHORT).show();
                            outputStream.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        popUp.dismiss();
                    }
                });
                ivImportcsv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("text/*");
                        startActivityForResult(intent, REQUEST_CODE);
                        popUp.dismiss();

                    }
                });
                popUp.showAsDropDown(v);
            }
        });

        binding.draweHis.setDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(@NonNull View drawerView) {

            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                str = new ArrayList<>();
//                System.out.println(">>>>ARR: " + arr_sort.size());
                Log.e("TAG", "onDrawerClosed: " + multiScanListInt);
                if (arr_sort.size() > 0) {
                    str = dbHandler.readSortFileFromSQLite(multiScanListInt, arr_sort);
                    Log.e("TAG", "onDrawerClosed: " + str.size());
                    strsort.clear();
                    for (int i = 0; i < str.size(); i++) {
                        for (int j = 0; j < arr_sort.size(); j++) {
                            Log.e("TAG", "onDrawerClosed:1 " + str.get(i).getBarcodeSortName());
                            Log.e("TAG", "onDrawerClosed:2 " + arr_sort.get(j));
                            if (str.get(i).getBarcodeSortName().equals(arr_sort.get(j))) {
                                strsort.add(str.get(i));
                            }
                        }
                    }
                    ArrayList<String> newList = new ArrayList<>();

                    for (int i = 0; i < strsort.size(); i++) {

                        DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
                        String strDate = dateFormat.format(strsort.get(i).getScanDate());

                        if (!newList.contains(strDate)) {
                            try {
                                Date date1 = new SimpleDateFormat("dd MMM yyyy").parse(strDate);
                                newList.add(strDate);
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }

                    ArrayList<String> date = new ArrayList<>();
                    for (int i = 0; i < newList.size(); i++) {
                        Date date1 = null;
                        try {
                            date1 = new SimpleDateFormat("dd MMM yyyy").parse(newList.get(i));
                            date.add(date2DayTime(date1));
                            Log.e("TAG", "onDrawerClosed>>: " + date);
                        } catch (ParseException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    strHistory.clear();
                    for (int i = 0; i < strsort.size(); i++) {
                        for (int j = 0; j < newList.size(); j++) {
                            SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                            Date convertedDate = new Date();
                            String date_1;
                            Date finalDate = new Date();
                            try {
                                convertedDate = strsort.get(i).getScanDate();
                                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");
                                date_1 = dateFormat2.format(convertedDate);
                                finalDate = dateFormat2.parse(date_1);
                                Log.e("TAG", "onDrawerClosed----- " + finalDate);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                            if (finalDate.equals(strsort.get(i).getScanDate())) {
                                strHistory.add(strsort.get(i));
                                break;
                            }
                        }
                    }
                    historylistShare.clear();
                    historylistShare.addAll(strsort);
                    Log.e("TAG", strsort.size() + " onDrawerClosed: " + multiScanListInt);
                    if (date.size() > 0) {
                        binding.liMainGo.setVisibility(View.GONE);
                        binding.parentRecyclerview.setVisibility(View.VISIBLE);
                        binding.parentRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
                        parentItemAdapter = new ParentItemBatchAdapter(requireContext(), date, date1arr, strsort, BatchHistoryFragment.this, BatchHistoryFragment.this, multiScanListInt);
                        binding.parentRecyclerview.setAdapter(parentItemAdapter);
                    } else {
                        binding.parentRecyclerview.setVisibility(View.GONE);
                        binding.liMainGo.setVisibility(View.VISIBLE);
                        binding.tvTypeName.setVisibility(View.GONE);
                        binding.tvDate.setText("No Data meet the criteria.");
                    }
                    binding.progressBar.setVisibility(View.GONE);
                } else {
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            str.addAll(dbHandler.readFileFromSQLite(multiScanListInt));

                            AppConstant.HISTORY1 = new ArrayList<>();
                            for (int i = 0; i < str.size(); i++) {

                                DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
                                String strDate = dateFormat.format(str.get(i).getScanDate());
                                DateFormat dateFormat12 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                String strDate12 = dateFormat12.format(str.get(i).getScanDate());

                                if (!newList.contains(strDate)) {
                                    try {
                                        newList.add(strDate);
                                        date1arr.add(strDate12);
                                        Log.e("TAG", "favourite: " + date1arr);
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }
                            ArrayList<String> date = new ArrayList<>();

                            for (int i = 0; i < newList.size(); i++) {
                                Date date1 = null;
                                try {
                                    date1 = new SimpleDateFormat("dd MMM yyyy").parse(newList.get(i));
                                    date.add(date2DayTime(date1));
                                } catch (ParseException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            strHistory.clear();
                            AppConstant.NNHISTORY = new ArrayList<>();
                            for (int i = 0; i < str.size(); i++) {
                                for (int j = 0; j < newList.size(); j++) {
                                    SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    Date convertedDate = new Date();
                                    String date_1;
                                    Date finalDate = new Date();

                                    try {
                                        convertedDate = str.get(i).getScanDate();
                                        SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                                        date_1 = dateFormat2.format(convertedDate);
                                        finalDate = dateFormat2.parse(date_1);

                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                    }

                                    if (finalDate.equals(str.get(i).getScanDate())) {
                                        strHistory.add(str.get(i));
                                        break;
                                    }
                                }
                            }
                            AppConstant.NNHISTORY.clear();
                            historylistShare.clear();
                            historylistShare.addAll(str);

                            for (int i = 0; i < AppConstant.HISTORY1.size(); i++) {
                                SimpleDateFormat formatter5 = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
                                String formats1 = formatter5.format(AppConstant.HISTORY1.get(i).getScanDate());

                                String[] words = formats1.split(" ");
                                beforeCursor = formats1.replace(words[words.length - 1], "");
                                if (formats1.contains(beforeCursor)) {
                                    AppConstant.NNHISTORY.add(AppConstant.HISTORY1.get(i));
                                }
                                break;
                            }
                            binding.parentRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));
                            parentItemAdapter = new ParentItemBatchAdapter(requireContext(), date, date1arr, str, BatchHistoryFragment.this, BatchHistoryFragment.this, multiScanListInt);
                            binding.parentRecyclerview.setAdapter(parentItemAdapter);
                            binding.progressBar.setVisibility(View.GONE);
                        }
                    });
                }
            }

            @Override
            public void onDrawerStateChanged(int newState) {

            }
        });

        return binding.getRoot();
    }

    String[] data1;

    public void saveToCSV(ArrayList<BarcodeModel> historylistShare) {
        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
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

            for (int i = 0; i < historylistShare.size(); i++) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                String codedate = dateFormat.format(historylistShare.get(i).getScanDate());
                String codetime = timeFormat.format(historylistShare.get(i).getScanDate());
                TimeZone timeZone = TimeZone.getDefault();
                String timeZoneDisplayName = timeZone.getDisplayName();
                String formate;
                if (historylistShare.get(i).getResultFormat() == Barcode.FORMAT_QR_CODE) {
                    formate = ("Qr Code");
                } else {
                    formate = ("Barcode");
                }
                int fav = historylistShare.get(i).isFav() ? 1 : 0;
                data1 = new String[]{codedate, codetime, timeZoneDisplayName, formate,
                        historylistShare.get(i).getResultValue(), String.valueOf(fav), codedate,
                        codetime,
                        historylistShare.get(i).getBarcodeTypeName(),
                        historylistShare.get(i).getBarcodeSortName()
                };
                csvWriter.writeNext(data1);
            }
            csvWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String date2DayTime(Date oldTime) {
        Date newTime = new Date();
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(newTime);
            Calendar oldCal = Calendar.getInstance();
            oldCal.setTime(oldTime);

            int oldYear = oldCal.get(Calendar.YEAR);
            int year = cal.get(Calendar.YEAR);
            int oldDay = oldCal.get(Calendar.DAY_OF_YEAR);
            int day = cal.get(Calendar.DAY_OF_YEAR);

            if (oldYear == year) {
                int value = oldDay - day;
                if (value == -1) {
                    return "yesterday";
                } else if (value == 0) {
                    return "today";
                } else {
                    SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd");

                    return dateFormat2.format(oldTime);
                }
            }
        } catch (Exception e) {

        }
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd");

        return dateFormat2.format(oldTime);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.e("Content", "In onactivity");
        if (requestCode == REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            String path = String.valueOf(data.getData());
        }

    }

    private int getWindowHeight() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }


    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo
            menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getActivity().getMenuInflater().inflate(R.menu.popup_fav, menu);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        setHasOptionsMenu(true);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

        if (item.getItemId() == R.id.item_delete_fav) {
            Toast.makeText(requireActivity(), "calling code", Toast.LENGTH_LONG).show();
        } else if (item.getItemId() == R.id.menuItem_upload_fav) {
            Toast.makeText(requireActivity(), "sending sms code", Toast.LENGTH_LONG).show();
        } else {
            return false;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void barcodeClick(BarcodeModel barcodeModel, int pos) {
        barcodeScanner = BarcodeScanning.getClient();
        Bitmap bitmap = null;
        if (barcodeModel != null) {

            bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());

            if (barcodeScanner != null) {

                barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                    @Override
                    public void onSuccess(List<Barcode> barcodes) {

                        if (barcodes.size() > 0) {
                            if (barcodes.get(0) != null) {
                                AppConstant.BarcodeResult = barcodes.get(0);
                                AppConstant.BarcodeModelResult = barcodeModel;
                                AppConstant.isFromScanned = true;
                                AppConstant.IS_FROM_GENERATED_EDIT_ = false;

                                Bundle bundle = new Bundle();
                                bundle.putBoolean(AppConstant.IS_FROM_HISTORY, true);
                                bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, false);
//                                startActivity(new Intent(requireContext(), ScanResultActivity.class));

                                MainActivity.i = 7;
                                Fragment fragment = null;
                                Class fragmentClass;
                                fragmentClass = ScanResult1Fragment.class;
                                try {
                                    fragment = (Fragment) fragmentClass.newInstance();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (fragment != null) {
                                    fragment.setArguments(bundle);
                                }

                                FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                        .commit();
                            }
                        }
                    }
                });

            } else {
                System.out.println(">>>>>barcodeScanner nullll");
            }
        }
    }

    @Override
    public void barcodeClickEdit(BarcodeModel barcodeModel) {
        barcodeScanner = BarcodeScanning.getClient();
        Bitmap bitmap = null;
        if (barcodeModel != null) {

            bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());

            if (barcodeScanner != null) {

                barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                    @Override
                    public void onSuccess(List<Barcode> barcodes) {

                        if (barcodes.size() > 0) {
                            if (barcodes.get(0) != null) {
                                AppConstant.BarcodeResult = barcodes.get(0);
                                AppConstant.BarcodeModelResult = barcodeModel;
                                AppConstant.isFromScanned = true;
                                AppConstant.IS_FROM_GENERATED_EDIT_ = false;


                                Bundle bundle = new Bundle();
                                bundle.putBoolean(AppConstant.IS_FROM_HISTORY, true);
                                bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, false);
//                                startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                MainActivity.i = 7;
                                Fragment fragment = null;
                                Class fragmentClass;
                                fragmentClass = ScanResult1Fragment.class;
                                try {
                                    fragment = (Fragment) fragmentClass.newInstance();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (fragment != null) {
                                    fragment.setArguments(bundle);
                                }

                                FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                        .commit();
                            }
                        }
                    }
                });
            } else {
                System.out.println(">>>>>barcodeScanner nullll");
            }
        }
    }

    @Override
    public void barcodeClickDelete(BarcodeModel barcodeModel) {
        Log.e("TAG", "onClick:barcodeClickDelete " + barcodeModel.getId());
        if (multiScanListInt > 0) {
            multiScanListInt = multiScanListInt - 1;
        }
        dbHandler.updateDeleted(barcodeModel.getId(), true);
        parentItemAdapter.notifyDataSetChanged();

//        FillData();
        Snackbar snackbar = Snackbar.make(binding.mainFrame, "Deleted", Snackbar.LENGTH_LONG)
                .setAction("UNDO", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.e("TAG", "onClick:ids " + barcodeModel.getId());
                        dbHandler.updateDeleted(barcodeModel.getId(), false);
//                        FillData();
                        parentItemAdapter.notifyDataSetChanged();
                    }
                });

        @SuppressLint("RestrictedApi") Snackbar.SnackbarLayout layout = (Snackbar.SnackbarLayout) snackbar.getView();
        layout.setPadding(0, 0, 0, 0);
        snackbar.show();
    }

    private void setCustomUIColor() {
        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        Log.e("TAG", nightModeFlags + " setCustomUIColor: " + themeValue);
        switch (themeValue) {
            case "Light":
                binding.nvViewhis.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                binding.mainFrame.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                binding.draweHis.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                binding.fmTabLayout.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_white)));
                binding.parentRecyclerview.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_white)));
                binding.tvTypeName.setTextColor(getContext().getColor(R.color.black));
                binding.tvDate.setTextColor(getContext().getColor(R.color.black));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.nvViewhis.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.mainFrame.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.draweHis.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
//                        binding.fmTabLayout.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_dark)));
                        binding.parentRecyclerview.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_dark)));
                        binding.tvTypeName.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.tvDate.setTextColor(getContext().getColor(R.color.whitebg));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.nvViewhis.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        binding.mainFrame.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        binding.draweHis.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
//                        binding.fmTabLayout.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_white)));
                        binding.parentRecyclerview.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_white)));
                        binding.tvTypeName.setTextColor(getContext().getColor(R.color.black));
                        binding.tvDate.setTextColor(getContext().getColor(R.color.black));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.nvViewhis.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.mainFrame.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.draweHis.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.fmTabLayout.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_dark)));
                binding.parentRecyclerview.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.bg_main_dark)));
                binding.tvTypeName.setTextColor(getContext().getColor(R.color.whitebg));
                binding.tvDate.setTextColor(getContext().getColor(R.color.whitebg));
        }
    }

    private void FillData() {
        newList.clear();
        date1arr.clear();
        str.clear();
        str = new ArrayList<>();

        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                str.addAll(dbHandler.readFileFromSQLite(multiScanListInt));

                AppConstant.HISTORY1 = new ArrayList<>();
                for (int i = 0; i < str.size(); i++) {
                    Log.e("TAG", "FillData: " + str.size());
                    DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
                    String strDate = dateFormat.format(str.get(i).getScanDate());
                    DateFormat dateFormat12 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String strDate12 = dateFormat12.format(str.get(i).getScanDate());

                    if (!newList.contains(strDate)) {
                        try {
                            newList.add(strDate);
                            date1arr.add(strDate12);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }

                ArrayList<String> date = new ArrayList<>();
                for (int i = 0; i < newList.size(); i++) {
                    Date date1 = null;
                    try {
                        date1 = new SimpleDateFormat("dd MMM yyyy").parse(newList.get(i));
                        date.add(date2DayTime(date1));

                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }

                }
                strHistory.clear();
                AppConstant.NNHISTORY = new ArrayList<>();

                for (int i = 0; i < str.size(); i++) {
                    for (int j = 0; j < newList.size(); j++) {
                        Date convertedDate = new Date();
                        String date_1;
                        Date finalDate = new Date();

                        try {

                            convertedDate = str.get(i).getScanDate();

                            SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                            date_1 = dateFormat2.format(convertedDate);
                            finalDate = dateFormat2.parse(date_1);

                        } catch (ParseException e) {
                            e.printStackTrace();
                        }

                        if (finalDate.equals(str.get(i).getScanDate())) {
                            strHistory.add(str.get(i));
                            break;
                        }
                    }
                }

                AppConstant.NNHISTORY.clear();
                for (int i = 0; i < AppConstant.HISTORY1.size(); i++) {
                    SimpleDateFormat formatter5 = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
                    String formats1 = formatter5.format(AppConstant.HISTORY1.get(i).getScanDate());
                    String afterCursor = formats1;
                    String[] words = afterCursor.split(" ");
                    beforeCursor = afterCursor.replace(words[words.length - 1], "");
                    if (formats1.contains(beforeCursor)) {
                        AppConstant.NNHISTORY.add(AppConstant.HISTORY1.get(i));
                    }
                    break;
                }

                historylistShare.clear();
                historylistShare.addAll(strHistory);
                if (date.size() > 0) {
                    binding.parentRecyclerview.setVisibility(View.VISIBLE);
                    binding.liMainGo.setVisibility(View.GONE);
                    if (!UtilsFile.longClick) {
                        binding.ivSortH.setVisibility(View.VISIBLE);
                    }
                    binding.parentRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));
                    parentItemAdapter = new ParentItemBatchAdapter(requireContext(), date, date1arr, str, BatchHistoryFragment.this, BatchHistoryFragment.this, multiScanListInt);
                    binding.parentRecyclerview.setAdapter(parentItemAdapter);

                } else {
                    binding.liMainGo.setVisibility(View.VISIBLE);
                    binding.ivSortH.setVisibility(View.GONE);
                    binding.parentRecyclerview.setVisibility(View.GONE);
                }
                binding.parentRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));
                parentItemAdapter = new ParentItemBatchAdapter(requireContext(), date, date1arr, str, BatchHistoryFragment.this, BatchHistoryFragment.this, multiScanListInt);
                binding.parentRecyclerview.setAdapter(parentItemAdapter);
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void barcodeClickInsert(List<BarcodeModel> barcodeModel, int position, boolean fav) {
        if (fav) {
            dbHandler.updateCourse1(barcodeModel.get(position).getId(), true);
            dbHandler.updateCourse(barcodeModel.get(position).getId(), barcodeModel.get(position).getImage(), barcodeModel.get(position).getResultValue(), barcodeModel.get(position).getBarcodeTypeName(),
                    barcodeModel.get(position).getBarcodeSortName(), barcodeModel.get(position).getResultType(), barcodeModel.get(position).getResultFormat(),
                    barcodeModel.get(position).getScanDate(), barcodeModel.get(position).isScanned(), true);
            str.get(position).setFav(true);
            parentItemAdapter.notifyItemChanged(position);

            if (ParentItemAdapter.childItemAdapter != null) {
                ParentItemAdapter.childItemAdapter.notifyItemChanged(position);
            }

        } else {
//            dbHandler.updateCourse1(barcodeModel.get(position).getId(), false, barcodeModel.get(position).getScanDate());
//            dbHandler.updateCourse(barcodeModel.get(position).getImage(), barcodeModel.get(position).getResultValue(), barcodeModel.get(position).getBarcodeTypeName(),
//                    barcodeModel.get(position).getBarcodeSortName(), barcodeModel.get(position).getResultType(), barcodeModel.get(position).getResultFormat(),
//                    barcodeModel.get(position).getScanDate(), barcodeModel.get(position).isScanned(), false);

            dbHandler.updateCourse1(barcodeModel.get(position).getId(), false);
            dbHandler.deletefavbyID(barcodeModel.get(position).getId());

            str.get(position).setFav(false);
            parentItemAdapter.notifyItemChanged(position);
        }
    }

    @Override
    public void barcodeClickRename(BarcodeModel barcodeModel, int position) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_rename);
        dialog.setCancelable(false);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.show();
        TextView tvdone = dialog.findViewById(R.id.tvDone);
        TextView tvCancel = dialog.findViewById(R.id.tvCancel);
        EditText editName = dialog.findViewById(R.id.editName);
        editName.setText(barcodeModel.getBarcodeTypeName());

        tvdone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editName.getText().toString().isEmpty()) {
                    barcodeModel.setBarcodeTypeName(barcodeModel.getBarcodeTypeName());
                } else {
                    barcodeModel.setBarcodeTypeName(editName.getText().toString());
                }

                dbHandler.updateHistory(editName.getText().toString(), barcodeModel.getId());
                parentItemAdapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });
        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    @Override
    public void barcodeViewClick(View view) {
        registerForContextMenu(view);
    }

    public static List<BarcodeModel> childItemList = new ArrayList<>();

    @Override
    public void barcodecheck(List<BarcodeModel> childItemList_new, boolean b) {
        System.out.println(">>>>>>>>>>>CHILL: " + childItemList_new.size());

        //todo new

        binding.ivSortH.setVisibility(View.GONE);
        binding.ivdelte.setVisibility(View.VISIBLE);

        if (b) {
            FillData();
            if (parentItemAdapter != null) {
//                parentItemAdapter.notifyDataSetChanged();
            }
        }
        binding.tvTitle.setText(childItemList_new.size() + " Selected");
    }

    @Override
    public void onSwipee(RecyclerView.ViewHolder viewHolder, int direction, ArrayList<BarcodeModel> newBarCodeHISTORY) {

    }


    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("hist");
        setCustomUIColor();
        FillData();
    }

    void init() {

    }

    private void setupDrawerContent(NavigationView navigationView) {
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @SuppressLint("ResourceAsColor")
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
//                navigationView.getMenu().findItem(menuItem.getItemId()).setChecked(true);

                int itemId = menuItem.getItemId();
                if (itemId == R.id.nav_clipboard) {
                    if (flag1 == 0) {
                        flag1 = 1;
                        navigationView.getMenu().getItem(0).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_clipboard).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag1 = 0;
                        navigationView.getMenu().getItem(0).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_clipboard).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_website) {
                    if (flag2 == 0) {
                        flag2 = 1;
                        navigationView.getMenu().getItem(1).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_website).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag2 = 0;
                        navigationView.getMenu().getItem(1).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_website).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_text) {
                    if (flag3 == 0) {
                        flag3 = 1;
                        navigationView.getMenu().getItem(2).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_text).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag3 = 0;
                        navigationView.getMenu().getItem(2).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_text).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_wifi) {
                    if (flag4 == 0) {

                        flag4 = 1;
                        navigationView.getMenu().getItem(3).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_wifi).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag4 = 0;
                        navigationView.getMenu().getItem(3).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_wifi).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_event) {
                    if (flag5 == 0) {

                        flag5 = 1;
                        navigationView.getMenu().getItem(4).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_event).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag5 = 0;
                        navigationView.getMenu().getItem(4).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_event).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_contact) {
                    if (flag6 == 0) {

                        flag6 = 1;
                        navigationView.getMenu().getItem(5).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_contact).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag6 = 0;
                        navigationView.getMenu().getItem(5).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_contact).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_sms) {
                    if (flag7 == 0) {

                        flag7 = 1;
                        navigationView.getMenu().getItem(6).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_sms).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag7 = 0;
                        navigationView.getMenu().getItem(6).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_sms).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_phone) {
                    if (flag8 == 0) {

                        flag8 = 1;
                        navigationView.getMenu().getItem(7).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_phone).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag8 = 0;
                        navigationView.getMenu().getItem(7).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_phone).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_email) {
                    if (flag9 == 0) {

                        flag9 = 1;
                        navigationView.getMenu().getItem(8).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_email).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag9 = 0;
                        navigationView.getMenu().getItem(8).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_email).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_code128) {
                    if (flag10 == 0) {

                        flag10 = 1;
                        navigationView.getMenu().getItem(9).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code128).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag10 = 0;
                        navigationView.getMenu().getItem(9).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code128).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_code39) {
                    if (flag11 == 0) {

                        flag11 = 1;
                        navigationView.getMenu().getItem(10).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code39).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag11 = 0;
                        navigationView.getMenu().getItem(10).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code39).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_code93) {
                    if (flag12 == 0) {

                        flag12 = 1;
                        navigationView.getMenu().getItem(11).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code93).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag12 = 0;
                        navigationView.getMenu().getItem(11).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_code93).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_EAN13) {
                    if (flag13 == 0) {

                        flag13 = 1;
                        navigationView.getMenu().getItem(12).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_EAN13).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag13 = 0;
                        navigationView.getMenu().getItem(12).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_EAN13).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_EAN8) {
                    if (flag14 == 0) {

                        flag14 = 1;
                        navigationView.getMenu().getItem(13).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_EAN8).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag14 = 0;
                        navigationView.getMenu().getItem(13).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_EAN8).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_PDF417) {
                    if (flag15 == 0) {

                        flag15 = 1;
                        navigationView.getMenu().getItem(14).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_PDF417).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag15 = 0;
                        navigationView.getMenu().getItem(14).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_PDF417).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_ITF14) {
                    if (flag16 == 0) {

                        flag16 = 1;
                        navigationView.getMenu().getItem(15).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_ITF14).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag16 = 0;
                        navigationView.getMenu().getItem(15).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_ITF14).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                } else if (itemId == R.id.nav_Aztec) {
                    if (flag17 == 0) {

                        flag17 = 1;
                        navigationView.getMenu().getItem(16).setChecked(true);
                        arr_sort.add(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_Aztec).setChecked(true);
                        menuItem.setChecked(true);
                    } else {
                        flag17 = 0;
                        navigationView.getMenu().getItem(16).setChecked(false);
                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
                        navigationView.getMenu().findItem(R.id.nav_Aztec).setChecked(false);
                        menuItem.setChecked(false);
                    }
                    allData();
                }

                return false;
            }
        });
    }

    private void allData() {
        if (arr_sort.size() != 0) {
            binding.ivSortH.setImageResource(R.drawable.filter_list);
        } else {
            binding.ivSortH.setImageResource(R.drawable.filter_list_off);
//            FillData();
        }
    }


    @Override
    public void clickDelete(ArrayList<BarcodeModel> hisAllDate, String convert) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_remove_fav);
        dialog.setCancelable(false);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.show();
        TextView tvDone = dialog.findViewById(R.id.tvDone);
        TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
        TextView tvCancel = dialog.findViewById(R.id.tvCancel);


        tvTypeName.setText("Are you sure you want to delete all scans from " + convert + "?");

        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (int i = 0; i < hisAllDate.size(); i++) {
                    String date = dateFormat2.format(hisAllDate.get(i).getScanDate());
                    dbHandler.deleteByID(hisAllDate.get(i).getId());
                    if (i == hisAllDate.size() - 1) {
                        System.out.println(">>>>>>>>>>==hisAllDate.size():: " + hisAllDate.size());
                        FillData();
                    }
                }
                dialog.dismiss();
            }
        });
        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });


    }

    @Override
    public void clickChildDelete(ArrayList<BarcodeModel> hisAllDate, String convert) {

    }

}