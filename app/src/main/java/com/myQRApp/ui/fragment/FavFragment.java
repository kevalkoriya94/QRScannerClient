//package com.myQRApp.ui.fragment;
//
//import android.app.Activity;
//import android.app.Dialog;
//import android.content.Context;
//import android.content.Intent;
//import android.content.res.ColorStateList;
//import android.content.res.Configuration;
//import android.content.res.Resources;
//import android.graphics.Bitmap;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Environment;
//import android.text.TextUtils;
//import android.util.Log;
//import android.util.TypedValue;
//import android.view.Gravity;
//import android.view.LayoutInflater;
//import android.view.MenuItem;
//import android.view.MotionEvent;
//import android.view.View;
//import android.view.ViewGroup;
//import android.view.Window;
//import android.view.WindowManager;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.PopupWindow;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.ColorInt;
//import androidx.annotation.NonNull;
//import androidx.annotation.RequiresApi;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.FileProvider;
//import androidx.core.view.MotionEventCompat;
//import androidx.drawerlayout.widget.DrawerLayout;
//import androidx.fragment.app.Fragment;
//import androidx.fragment.app.FragmentManager;
//import androidx.recyclerview.widget.DividerItemDecoration;
//import androidx.recyclerview.widget.ItemTouchHelper;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.google.android.material.internal.NavigationMenuView;
//import com.google.android.material.navigation.NavigationView;
//import com.google.mlkit.vision.barcode.BarcodeScanner;
//import com.google.mlkit.vision.barcode.BarcodeScanning;
//import com.google.mlkit.vision.barcode.common.Barcode;
//import com.google.mlkit.vision.common.InputImage;
//import com.myQRApp.BuildConfig;
//import com.myQRApp.MainActivity;
//import com.myQRApp.R;
//import com.myQRApp.UtilsFile;
//import com.myQRApp.base.BaseActivity;
//import com.myQRApp.database.DBHandler;
//import com.myQRApp.database.model.BarcodeModel;
//import com.myQRApp.databinding.FragmentFavBinding;
//import com.myQRApp.databinding.ItemFavBinding;
//import com.myQRApp.swipe.ItemTouchHelperAdapter;
//import com.myQRApp.swipe.OnStartDragListener;
//import com.myQRApp.swipe.SimpleItemTouchHelperCallback;
//import com.myQRApp.ui.adapter.FavBarcodeItemClick;
//import com.myQRApp.utils.AppConstant;
//import com.myQRApp.utils.Const;
//import com.myQRApp.utils.PrefUtils;
//import com.myQRApp.utils.SpUtil;
//import com.opencsv.CSVWriter;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.FileWriter;
//import java.io.IOException;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Collections;
//import java.util.Date;
//import java.util.List;
//import java.util.Locale;
//import java.util.TimeZone;
//
//import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;
//
///**
// * @noinspection ALL, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, SuspiciousDateFormat, SuspiciousDateFormat
// */
//public class FavFragment extends Fragment implements FavBarcodeItemClick, OnStartDragListener {
//
//    private static final int REQUEST_CODE = 500;
//    final int selectedItemPosition = -1;
//    final ArrayList<String> textList = new ArrayList<>();
//    private final ArrayList<BarcodeModel> historylist = new ArrayList<>();
//    protected Configuration mPrevConfig;
//    FragmentFavBinding binding;
//    ArrayList<BarcodeModel> arrayList;
//    DBHandler dbHandler;
//    FavouriteAdapter favouriteAdapter;
//    ArrayList<String> arr_sort;
//    int flag1 = 0, flag2 = 0, flag3 = 0, flag4 = 0, flag5 = 0, flag6 = 0, flag7 = 0, flag8 = 0, flag9 = 0, flag10 = 0, flag11 = 0, flag12 = 0, flag13 = 0, flag14 = 0, flag15 = 0, flag16 = 0, flag17 = 0;
//    String textToShare;
//    String[] data1;
//    private ItemTouchHelper mItemTouchHelper;
//    private File fileLocation;
//
//    @Override
//    public void onConfigurationChanged(@NonNull Configuration newConfig) {
//        super.onConfigurationChanged(newConfig);
//        setCustomUIColor();
//        FillData();
//        mPrevConfig = new Configuration(newConfig);
//    }
//
//    @Override
//    public void onResume() {
//        super.onResume();
//        ((BaseActivity) requireActivity()).setCustomTheme("fav");
//        setCustomUIColor();
//        FillData();
//    }
//
//
//    @RequiresApi(api = Build.VERSION_CODES.O)
//    @Override
//    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        ((BaseActivity) requireActivity()).setCustomTheme("fav");
//        binding = FragmentFavBinding.inflate(inflater, container, false);
//        setCustomUIColor();
//        dbHandler = new DBHandler(requireContext());
//        mPrevConfig = new Configuration(getResources().getConfiguration());
//
//        String colorChange = SpUtil.getInstance().getString("HeaderColor");
//        binding.consTopFav.setBackgroundColor(Color.parseColor(colorChange));
//        Window window = requireActivity().getWindow();
//        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        window.setStatusBarColor(Color.parseColor(colorChange));
//
//        arrayList = new ArrayList<>();
//        arr_sort = new ArrayList<>();
//        requireActivity().runOnUiThread(() -> {
//            historylist.addAll(dbHandler.readFile());
//
//            arrayList = dbHandler.readFavourite();
//            Log.e("TAG", "run: " + arrayList.size());
//            if (!arrayList.isEmpty()) {
//                binding.recycleFavourite.setVisibility(View.VISIBLE);
//                binding.liMainGo.setVisibility(View.GONE);
//                binding.ivSortFav.setVisibility(View.VISIBLE);
//                binding.recycleFavourite.setNestedScrollingEnabled(false);
//                binding.recycleFavourite.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
////                binding.recycleFavourite.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
//                favouriteAdapter = new FavouriteAdapter(requireContext(), arrayList, FavFragment.this, FavFragment.this, binding.recycleFavourite);
//                binding.recycleFavourite.setAdapter(favouriteAdapter);
//                ItemTouchHelper itemTouchHelper = new ItemTouchHelper(favouriteAdapter.simpleItemTouchCallback);
//                itemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//
//                ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//                mItemTouchHelper = new ItemTouchHelper(callback);
//                mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//            } else {
//                binding.liMainGo.setVisibility(View.VISIBLE);
//                binding.ivSortFav.setVisibility(View.GONE);
//                binding.recycleFavourite.setVisibility(View.GONE);
//            }
//        });
//        setupDrawerContent(binding.nvViewfav);
//        if (!arr_sort.isEmpty()) {
//            binding.ivSortFav.setImageResource(R.drawable.filter_list);
//        } else {
//            binding.ivSortFav.setImageResource(R.drawable.filter_list_off);
//        }
//
//        binding.ivmore.setOnClickListener(v -> {
//            final View mView = LayoutInflater.from(requireContext())
//                    .inflate(R.layout.drop_down_layout_share, null, false);
//            final PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT,
//                    LinearLayout.LayoutParams.WRAP_CONTENT, false);
//            popUp.setTouchable(true);
//            popUp.setFocusable(true);
//            popUp.setOutsideTouchable(true);
//
//            historylist.clear();
//            requireActivity().runOnUiThread(() -> historylist.addAll(dbHandler.readFile()));
//
//            ImageView ivDelete = mView.findViewById(R.id.ivDelete);
//            ImageView ivExportTxt = mView.findViewById(R.id.ivExportTxt);
//            ImageView ivExportCsv = mView.findViewById(R.id.ivExportCsv);
//            ImageView ivImportcsv = mView.findViewById(R.id.ivImportcsv);
//            LinearLayout liMain = mView.findViewById(R.id.liMain);
//            LinearLayout liCsvMain = mView.findViewById(R.id.liCsvMain);
//
//            ImageView iv_share = mView.findViewById(R.id.iv_share);
//            ImageView ivSave = mView.findViewById(R.id.ivSave);
//            ImageView ivCsvshare = mView.findViewById(R.id.ivCsvshare);
//            ImageView ivCsvSave = mView.findViewById(R.id.ivCsvSave);
//
//            ivDelete.setOnClickListener(v1 -> {
//                Dialog dialog = new Dialog(requireContext());
//                dialog.setContentView(R.layout.dialog_remove_fav);
//                dialog.setCancelable(false);
//                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//                popUp.dismiss();
//                dialog.show();
//                TextView tvDone = dialog.findViewById(R.id.tvDone);
//                TextView tvCancel = dialog.findViewById(R.id.tvCancel);
//
//                tvDone.setOnClickListener(v112 -> {
//                    for (int i = 0; i < arrayList.size(); i++) {
//                        dbHandler.updateFavourite(arrayList.get(i).getId(), false);
//                        dbHandler.deleteFavouriteByID(arrayList.get(i).getId());
//
//                        if (i == arrayList.size() - 1) {
//                            dialog.dismiss();
//                            favouriteAdapter.notifyDataSetChanged();
//                        }
//                    }
//                    arrayList = new ArrayList<>();
//                    binding.recycleFavourite.setVisibility(View.GONE);
//                    binding.liMainGo.setVisibility(View.VISIBLE);
//                    binding.ivSortFav.setVisibility(View.GONE);
//                    dialog.dismiss();
//                    favouriteAdapter.notifyDataSetChanged();
//                });
//                tvCancel.setOnClickListener(v11 -> dialog.dismiss());
//
//            });
//
//            ivExportTxt.setOnClickListener(v12 -> {
//                liMain.setVisibility(View.VISIBLE);
//                liCsvMain.setVisibility(View.GONE);
//                iv_share.setOnClickListener(v121 -> {
//                    File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//
//                    FileOutputStream outputStream = null;
//                    try {
//                        if (UtilsFile.longClick) {
//                            fileLocation = new File(file_, "Favourite_"
//                                    + System.currentTimeMillis() + ".txt");
//                            for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
//                                outputStream = new FileOutputStream(fileLocation, true);
//                                outputStream.write((AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue()
//                                        + "\n").getBytes());
//                            }
//                        } else {
//                            fileLocation = new File(file_, "Favourite_"
//                                    + System.currentTimeMillis() + ".txt");
//                            outputStream = new FileOutputStream(fileLocation, true);
//                            for (int i = 0; i < historylist.size(); i++) {
//                                textList.add(historylist.get(i).getResultValue());
//                                Log.e("TAG", "onClick: " + textList);
//                                textToShare = TextUtils.join("\n", textList);
//                            }
//                            outputStream.write(textToShare.getBytes());
//                        }
//                        outputStream.close();
//                        if (fileLocation.exists()) {
//                            Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
//                            Intent intent = new Intent(Intent.ACTION_SEND);
//                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                            intent.setType("*/*");
//                            intent.putExtra(Intent.EXTRA_STREAM, uri);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            requireContext().startActivity(intent);
//                        }
//                    } catch (Exception e) {
//                    }
//                    popUp.dismiss();
//                });
//                ivSave.setOnClickListener(v13 -> {
//                    File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//                    FileOutputStream outputStream = null;
//                    try {
//                        fileLocation = new File(file_, "Favourite_" + System.currentTimeMillis() + ".txt");
//                        for (int i = 0; i < arrayList.size(); i++) {
//                            outputStream = new FileOutputStream(fileLocation, true);
//                            outputStream.write((arrayList.get(i).getResultValue() + "\n").getBytes());
//                        }
//                        Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
//                        outputStream.close();
//                    } catch (Exception e) {
//                    }
//                    popUp.dismiss();
//                });
//            });
//
//
//            ivExportCsv.setOnClickListener(v15 -> {
//                liMain.setVisibility(View.GONE);
//                liCsvMain.setVisibility(View.VISIBLE);
//                iv_share.setOnClickListener(v151 -> {
//                    File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//                    ArrayList<String> textList = new ArrayList<>();
//                    String textToShare;
//
//                    FileOutputStream outputStream = null;
//                    try {
//                        if (UtilsFile.longClick) {
//                            fileLocation = new File(file_, "Favourite_" + System.currentTimeMillis() + ".csv");
//                            for (int i = 0; i < AppConstant.visiNewBarCodeHISTORY.size(); i++) {
//                                outputStream = new FileOutputStream(fileLocation, true);
//
//                                String timeZone = TimeZone.getDefault().getDisplayName();
//                                Log.e("TAG", "tz: " + timeZone);
//
//                                String Type = "Qr Code";
//                                ArrayList<String> dt = new ArrayList<>();
//                                dt.add(AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue());
//                                Log.e("TAG", "dt>>>>>>>>>: " + dt);
//
//                                Date a = AppConstant.visiNewBarCodeHISTORY.get(i).getScanDate();
//                                Calendar calendar = Calendar.getInstance();
//                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
//                                String currentDate = sdf.format(a);
//                                Log.e("TAG", "cd: " + currentDate);
//                                SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
//                                String currentTime = sdf1.format(a);
//                                Log.e("TAG", "onClick:currentTime " + currentTime);
//
//                                int i1 = 0;
//                                if (AppConstant.visiNewBarCodeHISTORY.get(i).isFav()) {
//                                    i1 = 1;
//                                } else {
//                                    i1 = 0;
//                                }
//
//                                outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());
//
//                                StringBuilder sb = new StringBuilder();
//                                sb.append(AppConstant.visiNewBarCodeHISTORY.get(i).getResultValue());
//                                Log.e("TAG", "sb: " + sb);
//                                String ste = sb.toString();
//                                ste = ste.replace("\n", "");
//                                Log.e("TAG", "onClick:ste " + ste);
//                                String st = ste;
//                                st = st.replace(",", "");
//                                Log.e("TAG", "st: " + st);
//
//                                textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + i1 + "," + currentDate + "," + currentTime + "," + AppConstant.visiNewBarCodeHISTORY.get(i).getNotes() + "," + AppConstant.visiNewBarCodeHISTORY.get(i).getNotes());
////                                                                                  }
//                                Log.e("TAG", "textlist: " + textList);
//                                textToShare = TextUtils.join("\n", textList);
//                                outputStream.write(textToShare.getBytes());
//                            }
//                        } else {
//                            fileLocation = new File(file_, "Favourite_"
//                                    + System.currentTimeMillis() + ".csv");
//                            outputStream = new FileOutputStream(fileLocation, true);
//                            for (int i = 0; i < historylist.size(); i++) {
//                                textList.add(historylist.get(i).getResultValue());
//                                textToShare = TextUtils.join("\n", textList);
//                                String timeZone = TimeZone.getDefault().getDisplayName();
//                                Log.e("TAG", "tz: " + timeZone);
//
//                                Date a = historylist.get(i).getScanDate();
//                                Calendar calendar = Calendar.getInstance();
//                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
//                                String currentDate = sdf.format(a);
//                                Log.e("TAG", "cd: " + currentDate);
//                                SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
//                                String currentTime = sdf1.format(a);
//                                Log.e("TAG", "onClick: " + currentTime);
//
//                                int i1 = 0;
//                                if (historylist.get(i).isFav()) {
//                                    i1 = 1;
//                                } else {
//                                    i1 = 0;
//                                }
//
//                                outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());
//                                outputStream.write((currentDate + "," + currentTime + "," + timeZone + "," + historylist.get(i).getResultValue() + "," + i1 + "," + currentDate + "," + currentTime + "," + historylist.get(i).getNotes() + "," + historylist.get(i).getNotes()).getBytes());
//                            }
//                            outputStream.write(("\n").getBytes());
//                        }
//                        outputStream.close();
//                        if (fileLocation.exists()) {
//                            Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
//                            Intent intent = new Intent(Intent.ACTION_SEND);
//                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                            intent.setType("*/*");
//                            intent.putExtra(Intent.EXTRA_STREAM, uri);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            requireContext().startActivity(intent);
//                        }
//                    } catch (Exception e) {
//                    }
//                    popUp.dismiss();
//                });
//                ivCsvSave.setOnClickListener(v17 -> {
//                    Log.e("TAG", "ivCsvSave: ");
//                    File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//
//                    try {
//                        saveToCSV(arrayList);
//                        Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
//                    } catch (Exception e) {
//                    }
//                    popUp.dismiss();
//                });
//            });
//
//            ivSave.setOnClickListener(v13 -> {
//                File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//                if (!file_.exists()) {
//                    file_.mkdirs();
//                }
//                FileOutputStream outputStream = null;
//                try {
//                    fileLocation = new File(file_, "Favourite_" + System.currentTimeMillis() + ".txt");
//                    for (int i = 0; i < arrayList.size(); i++) {
//                        outputStream = new FileOutputStream(fileLocation, true);
//                        outputStream.write((arrayList.get(i).getResultValue() + "\n").getBytes());
//                    }
//                    Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
//                    outputStream.close();
//                } catch (Exception e) {
//                }
//                popUp.dismiss();
//            });
//            iv_share.setOnClickListener(v14 -> {
//                File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
//                if (!file_.exists()) {
//                    file_.mkdirs();
//                }
//
//                FileOutputStream outputStream = null;
//                try {
//                    fileLocation = new File(file_, "Favourite_" + System.currentTimeMillis() + ".txt");
//                    for (int i = 0; i < arrayList.size(); i++) {
//                        outputStream = new FileOutputStream(fileLocation, true);
//                        outputStream.write((arrayList.get(i).getResultValue() + "\n").getBytes());
//                    }
//                    outputStream.close();
//                    if (fileLocation.exists()) {
//                        Uri uri = FileProvider.getUriForFile(
//                                requireContext(),
//                                BuildConfig.APPLICATION_ID + ".provider",
//                                fileLocation);
//                        Intent intent = new Intent(Intent.ACTION_SEND);
//                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        intent.setType("*/*");
//                        intent.putExtra(Intent.EXTRA_STREAM, uri);
//                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        requireContext().startActivity(intent);
//                    }
//                } catch (Exception e) {
//                }
//                popUp.dismiss();
//            });
//            ivCsvshare.setOnClickListener(v16 -> {
//                File file_ = new File(requireContext().getFilesDir() + File.separator + requireContext().getResources().getString(R.string.app_name));
//                if (!file_.exists()) {
//                    file_.mkdirs();
//                }
//
//                FileOutputStream outputStream = null;
//                try {
//                    fileLocation = new File(file_, "Favourite_" + System.currentTimeMillis() + ".csv");
//                    outputStream = new FileOutputStream(fileLocation, true);
//                    for (int i = 0; i < arrayList.size(); i++) {
//                        Date a = historylist.get(i).getScanDate();
//                        Calendar calendar = Calendar.getInstance();
//                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
//                        String currentDate = sdf.format(a);
//                        Log.e("TAG", "cd: " + currentDate);
//                        SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
//                        String currentTime = sdf1.format(a);
//                        Log.e("TAG", "onClick: " + currentTime);
//
//                        int i1 = 0;
//                        if (arrayList.get(i).isFav()) {
//                            i1 = 1;
//                        } else {
//                            i1 = 0;
//                        }
//                        String timeZone = TimeZone.getDefault().getDisplayName();
//                        outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());
//                        outputStream.write((currentDate + "," + currentTime + "," + timeZone + "," + arrayList.get(i).getResultValue() + "," + i1 + "," + currentDate + "," + currentTime + "," + arrayList.get(i).getNotes() + "," + arrayList.get(i).getNotes()).getBytes());
//                    }
//                    outputStream.close();
//
//                    if (fileLocation.exists()) {
//                        Uri uri = FileProvider.getUriForFile(
//                                requireContext(),
//                                BuildConfig.APPLICATION_ID + ".provider",
//                                fileLocation);
//                        Intent intent = new Intent(Intent.ACTION_SEND);
//                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        intent.setType("*/*");
//                        intent.putExtra(Intent.EXTRA_STREAM, uri);
//                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        requireContext().startActivity(intent);
//                    }
//                } catch (Exception e) {
//                }
//                popUp.dismiss();
//            });
//            ivCsvSave.setOnClickListener(v17 -> {
//                Log.e("TAG", "ivCsvSave: ");
//                File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//                if (!file_.exists()) {
//                    file_.mkdirs();
//                }
//
//                try {
//                    saveToCSV(arrayList);
//                    Toast.makeText(requireActivity(), "Saved in " + file_.getPath(), Toast.LENGTH_SHORT).show();
//                } catch (Exception e) {
//                }
//                popUp.dismiss();
//            });
//
//            ivImportcsv.setOnClickListener(v18 -> {
//                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//                intent.addCategory(Intent.CATEGORY_OPENABLE);
//                intent.setType("text/*");
//                startActivityForResult(intent, REQUEST_CODE);
//                popUp.dismiss();
//            });
//            popUp.showAsDropDown(v);
//        });
//        binding.ivSortFav.setOnClickListener(view -> {
//            if (binding.draweFav.isDrawerOpen(Gravity.END)) {
//                binding.draweFav.closeDrawers();
//            } else {
//                binding.draweFav.openDrawer(Gravity.END);
//            }
//        });
//        binding.draweFav.setDrawerListener(new DrawerLayout.DrawerListener() {
//            @Override
//            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {
//
//            }
//
//            @Override
//            public void onDrawerOpened(@NonNull View drawerView) {
//
//            }
//
//            @Override
//            public void onDrawerClosed(@NonNull View drawerView) {
//
//                arrayList = new ArrayList<>();
//
//                if (!arr_sort.isEmpty()) {
//                    arrayList = dbHandler.shortFavourite(arr_sort);
//                    System.out.println("<<<<>>>>  SORT LIST arrayList ::  " + arrayList.size());
//
//                    if (!arrayList.isEmpty()) {
//                        System.out.println("<<<<>>>>  SORT LIST  ::  " + arrayList.size());
//                        binding.recycleFavourite.setVisibility(View.VISIBLE);
//                        binding.liMainGo.setVisibility(View.GONE);
//                        binding.tvTypeName.setVisibility(View.VISIBLE);
//                        binding.recycleFavourite.setNestedScrollingEnabled(false);
//                        binding.recycleFavourite.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
////                        binding.recycleFavourite.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
//                        favouriteAdapter = new FavouriteAdapter(requireContext(), arrayList, FavFragment.this, FavFragment.this, binding.recycleFavourite);
//                        binding.recycleFavourite.setAdapter(favouriteAdapter);
//
//                        ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//                        mItemTouchHelper = new ItemTouchHelper(callback);
//                        mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//                    } else {
//                        binding.recycleFavourite.setVisibility(View.GONE);
//                        binding.liMainGo.setVisibility(View.VISIBLE);
//                        binding.tvTypeName.setVisibility(View.GONE);
//                        binding.tvDate.setText(R.string.no_data_criteria);
//                    }
//                } else {
//                    arrayList = dbHandler.readFavourite();
//                    System.out.println(">>>>  SORT LIST  if ::  " + arrayList.size());
//                    if (!arrayList.isEmpty()) {
//
//                        binding.recycleFavourite.setVisibility(View.VISIBLE);
//                        binding.liMainGo.setVisibility(View.GONE);
//                        binding.tvTypeName.setVisibility(View.VISIBLE);
//                        binding.recycleFavourite.setNestedScrollingEnabled(false);
//                        binding.recycleFavourite.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
////                        binding.recycleFavourite.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
//                        favouriteAdapter = new FavouriteAdapter(requireContext(), arrayList, FavFragment.this, FavFragment.this, binding.recycleFavourite);
//                        binding.recycleFavourite.setAdapter(favouriteAdapter);
//
//                        ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//                        mItemTouchHelper = new ItemTouchHelper(callback);
//                        mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//                    } else {
//                        binding.recycleFavourite.setVisibility(View.GONE);
//                        binding.liMainGo.setVisibility(View.VISIBLE);
//                        binding.tvTypeName.setVisibility(View.GONE);
//                        binding.tvDate.setText(R.string.no_data_criteria);
//                    }
//                }
//
//            }
//
//            @Override
//            public void onDrawerStateChanged(int newState) {
//
//            }
//        });
//
//        return binding.getRoot();
//    }
//
//    /**
//     * @noinspection ResultOfMethodCallIgnored
//     */
//    public void saveToCSV(ArrayList<BarcodeModel> historylistShare) {
//        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//        if (!file_.exists()) {
//            file_.mkdirs();
//        }
//        File csvFile = new File(file_, "Favourite_" + System.currentTimeMillis() + ".csv");
//
//        try {
//            FileWriter fileWriter = new FileWriter(csvFile, true); // 'true' to append data
//
//            // Initialize CSVWriter
//            CSVWriter csvWriter = new CSVWriter(fileWriter);
//
//            String[] data = {"Date", "Time", "Timezone", "format", "text", "Favourite", "dateUTC",
//                    "timeUTC",
//                    "Type",
//                    "Sortname"
//            };
//            csvWriter.writeNext(data);
//
//            for (int i = 0; i < historylistShare.size(); i++) {
//                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
//                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//                String codedate = dateFormat.format(historylistShare.get(i).getScanDate());
//                String codetime = timeFormat.format(historylistShare.get(i).getScanDate());
//                TimeZone timeZone = TimeZone.getDefault();
//                String timeZoneDisplayName = timeZone.getDisplayName();
//                String formate;
//                if (historylistShare.get(i).getResultFormat() == Barcode.FORMAT_QR_CODE) {
//                    formate = ("Qr Code");
//                } else {
//                    formate = ("Barcode");
//                }
//                int fav = historylistShare.get(i).isFav() ? 1 : 0;
//                data1 = new String[]{codedate, codetime, timeZoneDisplayName, formate,
//                        historylistShare.get(i).getResultValue(), String.valueOf(fav), codedate,
//                        codetime,
//                        historylistShare.get(i).getBarcodeTypeName(),
//                        historylistShare.get(i).getBarcodeSortName()
//                };
//                csvWriter.writeNext(data1);
//            }
//            csvWriter.close();
//        } catch (IOException e) {
//        }
//    }
//
//    /**
//     * @noinspection ResultOfMethodCallIgnored
//     */
//    public void saveToCSV2(BarcodeModel historylistShare) {
//        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireContext().getResources().getString(R.string.app_name));
//        if (!file_.exists()) {
//            file_.mkdirs();
//        }
//        File csvFile = new File(file_, "Favourite_" + System.currentTimeMillis() + ".csv");
//
//        try {
//            FileWriter fileWriter = new FileWriter(csvFile, true); // 'true' to append data
//
//            // Initialize CSVWriter
//            CSVWriter csvWriter = new CSVWriter(fileWriter);
//
//            String[] data = {"Date", "Time", "Timezone", "format", "text", "Favourite", "dateUTC",
//                    "timeUTC",
//                    "Type",
//                    "Sortname"
//            };
//            csvWriter.writeNext(data);
//
//            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
//            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//            String codedate = dateFormat.format(historylistShare.getScanDate());
//            String codetime = timeFormat.format(historylistShare.getScanDate());
//            TimeZone timeZone = TimeZone.getDefault();
//            String timeZoneDisplayName = timeZone.getDisplayName();
//            String formate;
//            if (historylistShare.getResultFormat() == Barcode.FORMAT_QR_CODE) {
//                formate = ("Qr Code");
//            } else {
//                formate = ("Barcode");
//            }
//            int fav = historylistShare.isFav() ? 1 : 0;
//            data1 = new String[]{codedate, codetime, timeZoneDisplayName, formate,
//                    historylistShare.getResultValue(), String.valueOf(fav), codedate,
//                    codetime,
//                    historylistShare.getBarcodeTypeName(),
//                    historylistShare.getBarcodeSortName()
//            };
//            csvWriter.writeNext(data1);
//            csvWriter.close();
//        } catch (IOException e) {
//        }
//    }
//
//
//    private void setCustomUIColor() {
//        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
//        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
//        switch (themeValue) {
//            case "Light":
//                binding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                binding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
//                binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                binding.recycleFavourite.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.whitebg)));
//                binding.nvViewfav.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_white));
//                break;
//            case "System default":
//                switch (nightModeFlags) {
//                    case Configuration.UI_MODE_NIGHT_YES:
//                        binding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
//                        binding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_white));
//                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                        binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                        binding.recycleFavourite.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark)));
//                        binding.nvViewfav.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                        break;
//                    case Configuration.UI_MODE_NIGHT_NO:
//                        binding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                        binding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
//                        binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                        binding.recycleFavourite.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.whitebg)));
//                        binding.nvViewfav.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_white));
//                        break;
//                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
//                    default:
//                        // Do nothing or handle this case as needed.
//                        break;
//                }
//                break;
//            case "Dark":
//            default:
//                binding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
//                binding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_white));
//                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                binding.liMainGo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                binding.recycleFavourite.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_item_dark)));
//                binding.nvViewfav.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//        }
//    }
//
//    private void setupDrawerContent(NavigationView navigationView) {
//        NavigationMenuView navMenuView = (NavigationMenuView) navigationView.getChildAt(0);
//        navMenuView.addItemDecoration(new DividerItemDecoration(requireActivity(), DividerItemDecoration.VERTICAL));
//        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
//            @Override
//            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
//
//                int itemId = menuItem.getItemId();
//                if (itemId == R.id.nav_clipboard) {
//                    if (flag1 == 0) {
//                        flag1 = 1;
//                        navigationView.getMenu().getItem(0).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_clipboard).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag1 = 0;
//                        navigationView.getMenu().getItem(0).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_clipboard).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_website) {
//                    if (flag2 == 0) {
//                        flag2 = 1;
//                        navigationView.getMenu().getItem(1).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_website).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag2 = 0;
//                        navigationView.getMenu().getItem(1).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_website).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_text) {
//                    if (flag3 == 0) {
//                        flag3 = 1;
//                        navigationView.getMenu().getItem(2).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_text).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag3 = 0;
//                        navigationView.getMenu().getItem(2).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_text).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_wifi) {
//                    if (flag4 == 0) {
//
//                        flag4 = 1;
//                        navigationView.getMenu().getItem(3).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_wifi).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag4 = 0;
//                        navigationView.getMenu().getItem(3).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_wifi).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_event) {
//                    if (flag5 == 0) {
//
//                        flag5 = 1;
//                        navigationView.getMenu().getItem(4).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_event).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag5 = 0;
//                        navigationView.getMenu().getItem(4).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_event).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_contact) {
//                    if (flag6 == 0) {
//
//                        flag6 = 1;
//                        navigationView.getMenu().getItem(5).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_contact).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag6 = 0;
//                        navigationView.getMenu().getItem(5).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_contact).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_sms) {
//                    if (flag7 == 0) {
//
//                        flag7 = 1;
//                        navigationView.getMenu().getItem(6).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_sms).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag7 = 0;
//                        navigationView.getMenu().getItem(6).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_sms).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_phone) {
//                    if (flag8 == 0) {
//
//                        flag8 = 1;
//                        navigationView.getMenu().getItem(7).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_phone).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag8 = 0;
//                        navigationView.getMenu().getItem(7).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_phone).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_email) {
//                    if (flag9 == 0) {
//
//                        flag9 = 1;
//                        navigationView.getMenu().getItem(8).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_email).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag9 = 0;
//                        navigationView.getMenu().getItem(8).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_email).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_code128) {
//                    if (flag10 == 0) {
//
//                        flag10 = 1;
//                        navigationView.getMenu().getItem(9).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code128).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag10 = 0;
//                        navigationView.getMenu().getItem(9).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code128).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_code39) {
//                    if (flag11 == 0) {
//
//                        flag11 = 1;
//                        navigationView.getMenu().getItem(10).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code39).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag11 = 0;
//                        navigationView.getMenu().getItem(10).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code39).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_code93) {
//                    if (flag12 == 0) {
//
//                        flag12 = 1;
//                        navigationView.getMenu().getItem(11).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code93).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag12 = 0;
//                        navigationView.getMenu().getItem(11).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_code93).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_EAN13) {
//                    if (flag13 == 0) {
//
//                        flag13 = 1;
//                        navigationView.getMenu().getItem(12).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_EAN13).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag13 = 0;
//                        navigationView.getMenu().getItem(12).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_EAN13).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_EAN8) {
//                    if (flag14 == 0) {
//
//                        flag14 = 1;
//                        navigationView.getMenu().getItem(13).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_EAN8).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag14 = 0;
//                        navigationView.getMenu().getItem(13).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_EAN8).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_PDF417) {
//                    if (flag15 == 0) {
//
//                        flag15 = 1;
//                        navigationView.getMenu().getItem(14).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_PDF417).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag15 = 0;
//                        navigationView.getMenu().getItem(14).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_PDF417).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_ITF14) {
//                    if (flag16 == 0) {
//
//                        flag16 = 1;
//                        navigationView.getMenu().getItem(15).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_ITF14).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag16 = 0;
//                        navigationView.getMenu().getItem(15).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_ITF14).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                } else if (itemId == R.id.nav_Aztec) {
//                    if (flag17 == 0) {
//
//                        flag17 = 1;
//                        navigationView.getMenu().getItem(16).setChecked(true);
//                        arr_sort.add(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_Aztec).setChecked(true);
//                        menuItem.setChecked(true);
//                    } else {
//                        flag17 = 0;
//                        navigationView.getMenu().getItem(16).setChecked(false);
//                        arr_sort.remove(String.valueOf(menuItem.getTitle()));
//                        navigationView.getMenu().findItem(R.id.nav_Aztec).setChecked(false);
//                        menuItem.setChecked(false);
//                    }
//                    allData();
//                }
//
//                return false;
//            }
//        });
//    }
//
//    private void allData() {
//        if (!arr_sort.isEmpty()) {
//            binding.ivSortFav.setImageResource(R.drawable.filter_list);
//        } else {
//            binding.ivSortFav.setImageResource(R.drawable.filter_list_off);
////            FillData();
//        }
//    }
//
//    private void FillData() {
//        dbHandler = new DBHandler(requireContext());
//        arrayList = new ArrayList<>();
//        arr_sort = new ArrayList<>();
//
//        requireActivity().runOnUiThread(() -> {
//            arrayList = dbHandler.readFavourite();
//
//            if (!arrayList.isEmpty()) {
//                binding.recycleFavourite.setVisibility(View.VISIBLE);
//                binding.liMainGo.setVisibility(View.GONE);
//                binding.ivSortFav.setVisibility(View.VISIBLE);
//                binding.recycleFavourite.setNestedScrollingEnabled(false);
//                binding.recycleFavourite.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
////                    binding.recycleFavourite.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
//                favouriteAdapter = new FavouriteAdapter(requireContext(), arrayList, FavFragment.this, FavFragment.this, binding.recycleFavourite);
//                binding.recycleFavourite.setAdapter(favouriteAdapter);
//
//                ItemTouchHelper itemTouchHelper = new ItemTouchHelper(favouriteAdapter.simpleItemTouchCallback);
//                itemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//
//                ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//                mItemTouchHelper = new ItemTouchHelper(callback);
//                mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//            } else {
//                binding.liMainGo.setVisibility(View.VISIBLE);
//                binding.ivSortFav.setVisibility(View.GONE);
//                binding.recycleFavourite.setVisibility(View.GONE);
//            }
//        });
//    }
//
//    @Override
//    public void onStartDrag(RecyclerView.ViewHolder viewHolder) {
//        mItemTouchHelper.startDrag(viewHolder);
//    }
//
//    @Override
//    public void barcodeClick(BarcodeModel barcodeModel) {
//
//    }
//
//    @Override
//    public void barcodeClickEdit(BarcodeModel barcodeModel) {
//
//    }
//
//    @Override
//    public void barcodeClickDelete(BarcodeModel barcodeModel) {
//        dbHandler.deleteCourse(barcodeModel.getResultValue());
//        favouriteAdapter.notifyDataSetChanged();
////        showBottomSheetDialog(barcodeModel);
//    }
//
//    @RequiresApi(api = Build.VERSION_CODES.O)
//    @Override
//    public void barcodeClickUnfav(BarcodeModel barcodeModel, int position) {
//
//        dbHandler.updateFavourite(barcodeModel.getId(), false);
//        dbHandler.deleteFavouriteByID(barcodeModel.getId());
//
//        barcodeModel.setFav(false);
//
//        dbHandler = new DBHandler(requireContext());
//        arrayList = new ArrayList<>();
//
//        arrayList = dbHandler.readFavourite();
//
//        if (!arrayList.isEmpty()) {
//
////            Toast.makeText(requireContext(), "" + arrayList.size(), Toast.LENGTH_SHORT).show();
//            binding.recycleFavourite.setVisibility(View.VISIBLE);
//            binding.liMainGo.setVisibility(View.GONE);
//            binding.ivSortFav.setVisibility(View.VISIBLE);
//            binding.recycleFavourite.setNestedScrollingEnabled(false);
//            binding.recycleFavourite.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
////            binding.recycleFavourite.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
//            favouriteAdapter = new FavouriteAdapter(requireContext(), arrayList, FavFragment.this, this, binding.recycleFavourite);
//            binding.recycleFavourite.setAdapter(favouriteAdapter);
//
//            ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//            mItemTouchHelper = new ItemTouchHelper(callback);
//            mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//        } else {
//            binding.recycleFavourite.setVisibility(View.GONE);
//            binding.liMainGo.setVisibility(View.VISIBLE);
//            binding.ivSortFav.setVisibility(View.GONE);
//
//        }
//
//        ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(favouriteAdapter);
//        mItemTouchHelper = new ItemTouchHelper(callback);
//        mItemTouchHelper.attachToRecyclerView(binding.recycleFavourite);
//    }
//
//    @Override
//    public void barcodeClickInsert(List<BarcodeModel> barcodeModel, int position, boolean fav) {
//
//    }
//
//    @Override
//    public void barcodeClickRename(BarcodeModel barcodeModel) {
//        Dialog dialog = new Dialog(requireContext());
//        dialog.setContentView(R.layout.dialog_rename);
//        dialog.setCancelable(false);
//        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        dialog.show();
//        TextView tvdone = dialog.findViewById(R.id.tvDone);
//        TextView tvCancel = dialog.findViewById(R.id.tvCancel);
//        EditText editName = dialog.findViewById(R.id.editName);
//        editName.setText(barcodeModel.getBarcodeTypeName());
//
//        tvdone.setOnClickListener(view -> {
//            if (editName.getText().toString().isEmpty()) {
//                barcodeModel.setBarcodeTypeName(barcodeModel.getBarcodeTypeName());
//            } else {
//                barcodeModel.setBarcodeTypeName(editName.getText().toString());
//            }
//
//            SimpleDateFormat sdf1 = new SimpleDateFormat("EEE mmm dd HH:mm:ss z yyyy", Locale.US);
//            String currentDateandTime = sdf1.format(new Date());
//            Date date1 = null;
//            try {
//                date1 = new SimpleDateFormat("EEE mmm dd HH:mm:ss z yyyy", Locale.US).parse(currentDateandTime);
//                System.out.println(">>>>>>>>>>currentDateandTime): " + currentDateandTime);
//                barcodeModel.setScanDate(date1);
//
//            } catch (ParseException e) {
//                throw new RuntimeException(e);
//            }
//
//            dbHandler.updateName(editName.getText().toString(), barcodeModel.getScanDate());
//
////                barcodeViewModel.update(barcodeModel);
//
//            favouriteAdapter.notifyDataSetChanged();
//
//            dialog.dismiss();
//
//
//        });
//        tvCancel.setOnClickListener(view -> dialog.dismiss());
//
//    }
//
//    /**
//     * @noinspection deprecation
//     */
//    @Override
//    public void onActivityResult(int requestCode, int resultCode, Intent data) {
//        Log.e("Content", "In onactivity");
//        if (requestCode == REQUEST_CODE && resultCode == Activity.RESULT_OK) {
//            String path = String.valueOf(data.getData());
////            getPath(requireContext(),data.getData());
//        }
//
//    }
//
//    /**
//     * @noinspection RedundantMethodOverride, RedundantMethodOverride, UnusedAssignment, ExtractMethodRecommender, RedundantSuppression, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, rawtypes
//     */
//    public class FavouriteAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements ItemTouchHelperAdapter {
//        final Context context;
//        final FavBarcodeItemClick barcodeItemClick;
//        final RecyclerView recyclerView;
//        private final List<BarcodeModel> barcodeModelListSort;
//        private final OnStartDragListener mDragStartListener;
//        BarcodeScanner barcodeScanner;
//        ItemFavBinding itemFavBinding;
//
//        public FavouriteAdapter(Context mContext, List<BarcodeModel> barcodeModelListSort, FavBarcodeItemClick barcodeItemClick,
//                                OnStartDragListener dragStartListener, RecyclerView recyclerView) {
//            this.context = mContext;
//            this.barcodeModelListSort = barcodeModelListSort;
//            this.barcodeItemClick = barcodeItemClick;
//            this.recyclerView = recyclerView;
//            this.mDragStartListener = dragStartListener;
//        }
//
//
//        @NonNull
//        @Override
//        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//            itemFavBinding = ItemFavBinding.inflate(
//                    LayoutInflater.from(parent.getContext()),
//                    parent, false
//            );
//            return new EmiViewHolder(itemFavBinding);
//        }
//
//
//        @Override
//        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
//            holder.setIsRecyclable(false);
//            setCustomUIColor();
//
//            BarcodeModel model = barcodeModelListSort.get(holder.getAdapterPosition());
//            itemFavBinding.tvBarcode.setText(model.getResultValue());
//            itemFavBinding.tvTypeName.setText(model.getBarcodeTypeName());
//            itemFavBinding.tvDate.setText(AppConstant.getDateStr(model.getScanDate()));
//
//            setFormatIcon(model.getResultFormat(), model.getResultType());
//
//            if (model.getResultFormat() == Barcode.FORMAT_QR_CODE) {
//                itemFavBinding.tvBarcodeType.setText(", QR Code");
//            } else {
//                itemFavBinding.tvBarcodeType.setText(", Barcode");
//            }
//
//            if (position == 0) {
//                itemFavBinding.swipeForegroundContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.history_item_fill2));
//            } else if (position == (getItemCount() - 1)) {
//                itemFavBinding.swipeForegroundContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.history_item_fill3));
//            }
//
//            itemFavBinding.swipeForegroundContainer.setOnClickListener(v -> {
//                Log.e("TAG", "onClick: " + barcodeModelListSort.get(position).isFav());
//
//                barcodeScanner = BarcodeScanning.getClient();
//                Bitmap bitmap = null;
//                if (barcodeModelListSort.get(position) != null) {
//                    bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModelListSort.get(position).getImage());
//
//                    if (barcodeScanner != null) {
//                        barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(barcodes -> {
//
//                            if (!barcodes.isEmpty()) {
//                                if (barcodes.get(0) != null) {
//                                    AppConstant.BarcodeResult = barcodes.get(0);
//                                    AppConstant.BarcodeModelResult = barcodeModelListSort.get(position);
//                                    AppConstant.isFromScanned = true;
//
//                                    AppConstant.IS_FROM_GENERATED_EDIT_ = false;
//                                    Bundle bundle = new Bundle();
//                                    bundle.putInt("selectedItemPosition", selectedItemPosition);
//                                    bundle.putBoolean(AppConstant.IS_FROM_HISTORY, true);
//                                    bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, false);
//                                    bundle.putBoolean(AppConstant.ISFAV, true);
//                                    MainActivity.i = 7;
//                                    Fragment fragment = null;
//                                    Class fragmentClass;
//                                    fragmentClass = ScanResult1Fragment.class;
//                                    try {
//                                        fragment = (Fragment) fragmentClass.newInstance();
//                                    } catch (Exception e) {
//                                    }
//                                    if (fragment != null) {
//                                        fragment.setArguments(bundle);
//                                    }
//
//                                    FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
//                                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
//                                            .commit();
//                                }
//                            }
//                        });
//
//                    } else {
//                        System.out.println(">>>>>barcodeScanner nullll");
//                    }
//                }
//            });
//
//            itemFavBinding.contextMenu.setOnClickListener(view -> {
//                View mView = LayoutInflater.from(context).inflate(R.layout.drop_down_layout_fav,
//                        null, false);
//                mView.measure(View.MeasureSpec.UNSPECIFIED,
//                        View.MeasureSpec.UNSPECIFIED);
//                int height = mView.getMeasuredHeight();
//                int width = mView.getMeasuredWidth();
//
//                PopupWindow popUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT,
//                        LinearLayout.LayoutParams.WRAP_CONTENT, false);
//                popUp.setWidth(width);
//                popUp.setHeight(height);
//                popUp.setTouchable(true);
//                popUp.setFocusable(true);
//                popUp.setOutsideTouchable(true);
//                popUp.showAsDropDown(view, 0, 5);
//
//
//                ImageView ivDelete = mView.findViewById(R.id.ivDelete);
//                ImageView ivExportTxt = mView.findViewById(R.id.ivExportTxt);
//                ImageView ivExportCsv = mView.findViewById(R.id.ivExportCsv);
//                ImageView ivshare = mView.findViewById(R.id.ivshare);
//                ImageView ivRename = mView.findViewById(R.id.ivRename);
//                ImageView ivUnfav = mView.findViewById(R.id.ivUnfav);
//
//                ivExportTxt.setOnClickListener(v -> subPopupMenu(v, arrayList.get(position), position, popUp, 0));
//                ivExportCsv.setOnClickListener(v -> subPopupMenu(v, arrayList.get(position), position, popUp, 1));
//
//                ivDelete.setOnClickListener(v -> {
//                    Dialog dialog = new Dialog(requireContext());
//                    dialog.setContentView(R.layout.dialog_remove_fav);
//                    dialog.setCancelable(false);
//                    dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//                    dialog.show();
//                    TextView tvDone = dialog.findViewById(R.id.tvDone);
//                    TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
//                    tvTypeName.setText(R.string.fav_delete_question_single);
//                    TextView tvCancel = dialog.findViewById(R.id.tvCancel);
//
//                    tvDone.setOnClickListener(v12 -> {
//                        barcodeItemClick.barcodeClickUnfav(barcodeModelListSort.get(holder.getAdapterPosition()), position);
//                        popUp.dismiss();
//                        dialog.dismiss();
//                    });
//                    tvCancel.setOnClickListener(v1 -> dialog.dismiss());
//
//                });
//                ivRename.setOnClickListener(v -> {
//                    barcodeItemClick.barcodeClickRename(barcodeModelListSort.get(position));
//                    popUp.dismiss();
//                });
//                ivUnfav.setOnClickListener(v -> {
//                    barcodeItemClick.barcodeClickUnfav(barcodeModelListSort.get(holder.getAdapterPosition()), position);
//                    popUp.dismiss();
//                });
//                ivshare.setOnClickListener(v -> {
//                    Intent intent_12 = new Intent(Intent.ACTION_SEND);
//                    Log.e("TAG", "onClick: " + (arrayList.get(position).getResultValue()));
//                    String shareBody = arrayList.get(position).getResultValue();
//                    intent_12.setType("text/plain");
//                    intent_12.putExtra(Intent.EXTRA_TEXT, shareBody);
//                    context.startActivity(Intent.createChooser(intent_12, "Share"));
//                    popUp.dismiss();
//                });
//
//                popUp.showAsDropDown(view);
//            });
//
//            itemFavBinding.reorderIcon.setOnTouchListener((v, event) -> {
//                if (MotionEventCompat.getActionMasked(event) == MotionEvent.ACTION_DOWN) {
//                    mDragStartListener.onStartDrag(holder);
//                }
//                return false;
//            });
//
//            if (position == (getItemCount() - 1)) {
//                itemFavBinding.divider.setVisibility(View.GONE);
//            }
//        }
//
//        /**
//         * @noinspection ResultOfMethodCallIgnored, ResultOfMethodCallIgnored, ResultOfMethodCallIgnored, RedundantSuppression, RedundantSuppression
//         */
//        private void subPopupMenu(View v, BarcodeModel childViewHolder, int position, PopupWindow popUp, int type) {
//            View mView = LayoutInflater.from(context).inflate(R.layout.drop_down_submenu_layout,
//                    null, false);
//            mView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
//            int height = mView.getMeasuredHeight();
//            int width = mView.getMeasuredWidth();
//
//            PopupWindow subpopUp = new PopupWindow(mView, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, false);
//            subpopUp.setWidth(width);
//            subpopUp.setHeight(height);
//            subpopUp.setTouchable(true);
//            subpopUp.setFocusable(true);
//            subpopUp.setOutsideTouchable(true);
//            subpopUp.showAsDropDown(v, -(width + 50), -(height - 220));
//            mView.findViewById(R.id.iv_share).setOnClickListener(view -> {
//                if (type == 0) {
//                    File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + context.getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//                    File fileLocation = new File(file_, barcodeModelListSort.get(position).getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
//                    try {
//                        FileOutputStream stream = new FileOutputStream(fileLocation);
//                        stream.write(arrayList.get(position).getResultValue().getBytes());
//                        stream.close();
//                        if (fileLocation.exists()) {
//                            Uri uri = FileProvider.getUriForFile(
//                                    context,
//                                    BuildConfig.APPLICATION_ID + ".provider",
//                                    fileLocation);
//                            Intent intent = new Intent(Intent.ACTION_SEND);
//                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                            intent.setType("*/*");
//                            intent.putExtra(Intent.EXTRA_STREAM, uri);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            context.startActivity(intent);
//                        }
//                    } catch (Exception e) {
//                    }
//                } else {
//                    File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + context.getResources().getString(R.string.app_name));
//                    if (!file_.exists()) {
//                        file_.mkdirs();
//                    }
//                    File fileLocation = new File(file_, barcodeModelListSort.get(position).getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");
//                    try {
//                        try {
//                            FileWriter fileWriter = new FileWriter(fileLocation, true);
//
//                            CSVWriter csvWriter = new CSVWriter(fileWriter);
//
//                            String[] data = {"Date", "Time", "Timezone", "format", "text", "Favourite", "dateUTC",
//                                    "timeUTC",
//                                    "Type",
//                                    "Sortname"
//                            };
//                            csvWriter.writeNext(data);
//
//                            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
//                            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//                            String codedate = dateFormat.format(barcodeModelListSort.get(position).getScanDate());
//                            String codetime = timeFormat.format(barcodeModelListSort.get(position).getScanDate());
//                            TimeZone timeZone = TimeZone.getDefault();
//                            String timeZoneDisplayName = timeZone.getDisplayName();
//                            String formate;
//                            if (barcodeModelListSort.get(position).getResultFormat() == Barcode.FORMAT_QR_CODE) {
//                                formate = ("Qr Code");
//                            } else {
//                                formate = ("Barcode");
//                            }
//                            int fav = barcodeModelListSort.get(position).isFav() ? 1 : 0;
//                            data1 = new String[]{codedate, codetime, timeZoneDisplayName, formate,
//                                    barcodeModelListSort.get(position).getResultValue(), String.valueOf(fav), codedate,
//                                    codetime,
//                                    barcodeModelListSort.get(position).getBarcodeTypeName(),
//                                    barcodeModelListSort.get(position).getBarcodeSortName()
//                            };
//                            csvWriter.writeNext(data1);
//                            csvWriter.close();
//                        } catch (IOException e) {
//                        }
//                        if (fileLocation.exists()) {
//                            Uri uri = FileProvider.getUriForFile(
//                                    context,
//                                    BuildConfig.APPLICATION_ID + ".provider",
//                                    fileLocation);
//                            Intent intent = new Intent(Intent.ACTION_SEND);
//                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                            intent.setType("*/*");
//                            intent.putExtra(Intent.EXTRA_STREAM, uri);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            context.startActivity(intent);
//                        }
//                    } catch (Exception e) {
//                    }
//                }
//
//                popUp.dismiss();
//                subpopUp.dismiss();
//            });
//            mView.findViewById(R.id.ivSave).setOnClickListener(view -> {
//                if (type == 0) {
//                    File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + context.getResources().getString(R.string.app_name));
//                    if (!files.exists()) {
//                        files.mkdirs();
//                    }
//                    File filess = new File(files.getAbsolutePath(), barcodeModelListSort.get(position).getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
//                    try {
//                        FileOutputStream stream = new FileOutputStream(filess);
//                        stream.write(itemFavBinding.tvBarcode.getText().toString().getBytes());
//                        stream.close();
//                        Toast.makeText(context, "Success fully saved.", Toast.LENGTH_SHORT).show();
//                    } catch (IOException e) {
//                    }
//                } else {
//                    saveToCSV2(barcodeModelListSort.get(position));
//                }
//                Toast.makeText(context, "Success fully saved.", Toast.LENGTH_SHORT).show();
//                popUp.dismiss();
//                subpopUp.dismiss();
//            });
//        }
//
//
//        private void setCustomUIColor() {
//            String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
//            int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
//            switch (themeValue) {
//                case "Light":
//                    itemFavBinding.tvBarcodeType.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                    itemFavBinding.tvBarcode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                    itemFavBinding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                    itemFavBinding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                    itemFavBinding.ivFormatIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                    itemFavBinding.reorderIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.gray)));
//                    itemFavBinding.contextMenu.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.gray)));
//                    itemFavBinding.checkMark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                    break;
//                case "System default":
//                    switch (nightModeFlags) {
//                        case Configuration.UI_MODE_NIGHT_YES:
//                            itemFavBinding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
//                            itemFavBinding.tvBarcodeType.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                            itemFavBinding.tvBarcode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                            itemFavBinding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                            itemFavBinding.ivFormatIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                            itemFavBinding.reorderIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                            itemFavBinding.contextMenu.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                            itemFavBinding.checkMark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                            break;
//                        case Configuration.UI_MODE_NIGHT_NO:
//                            itemFavBinding.tvBarcodeType.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                            itemFavBinding.tvBarcode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                            itemFavBinding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                            itemFavBinding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
//                            itemFavBinding.ivFormatIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                            itemFavBinding.reorderIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.gray)));
//                            itemFavBinding.contextMenu.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.gray)));
//                            itemFavBinding.checkMark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark)));
//                            break;
//                        case Configuration.UI_MODE_NIGHT_UNDEFINED:
//                        default:
//                            // Do nothing or handle this case as needed.
//                            break;
//                    }
//                    break;
//                case "Dark":
//                default:
//                    itemFavBinding.tvTypeName.setTextColor(ContextCompat.getColor(requireActivity(), R.color.whitebg));
//                    itemFavBinding.tvBarcodeType.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                    itemFavBinding.tvBarcode.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                    itemFavBinding.tvDate.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
//                    itemFavBinding.ivFormatIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                    itemFavBinding.reorderIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                    itemFavBinding.contextMenu.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//                    itemFavBinding.checkMark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireActivity(), R.color.bg_main_white)));
//            }
//        }
//
//        private void setFormatIcon(int formatValue, int typeValue) {
//            if (formatValue == Barcode.FORMAT_AZTEC) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_DATA_MATRIX) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_PDF417) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_CODE_93) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_CODE_39) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_CODE_128) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_EAN_13) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_EAN_8) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_ITF) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_UPC_A) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_UPC_E) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else if (formatValue == Barcode.FORMAT_CODABAR) {
//                itemFavBinding.ivFormatIcon.setImageResource(R.drawable.codeqr);
//            } else {
//                if (formatValue == Barcode.FORMAT_QR_CODE) {
//                    System.out.println("=====>>>> : TYPE_TEXT " + typeValue);
//                    if (typeValue == Barcode.TYPE_TEXT) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.icon_plaintext);
//                    } else if (typeValue == Barcode.TYPE_CALENDAR_EVENT) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.after_calendar);
//                    } else if (typeValue == Barcode.TYPE_CONTACT_INFO) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.contact);
//                    } else if (typeValue == Barcode.TYPE_EMAIL) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.email);
//                    } else if (typeValue == Barcode.TYPE_GEO) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.ic_location);
//                    } else if (typeValue == Barcode.TYPE_PHONE) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.ic_phone);
//                    } else if (typeValue == Barcode.TYPE_SMS) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.ic_sms);
//                    } else if (typeValue == Barcode.TYPE_WIFI) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.wifi);
//                    } else if (typeValue == Barcode.TYPE_URL) {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.icon_weblink);
//                    } else {
//                        itemFavBinding.ivFormatIcon.setImageResource(R.drawable.icon_plaintext);
//                    }
//                }
//            }
//        }
//
//
//        @Override
//        public int getItemCount() {
//            return barcodeModelListSort.size();
//        }
//
//        @Override
//        public void onItemDismiss(int position) {
//            barcodeModelListSort.remove(position);
//            notifyItemRemoved(position);
//            Log.e("TAG", "onItemDismiss: ");
//        }
//
//        @Override
//        public void onRowSelected(EmiViewHolder myViewHolder) {
//            Log.e("TAG", "onRowSelected: ");
//        }
//
//        @Override
//        public void onRowClear(EmiViewHolder myViewHolder) {
//            Log.e("TAG", "onRowClear: ");
//            notifyDataSetChanged();
//        }
//
//        @Override
//        public void onItemMove(int fromPosition, int toPosition) {
//            Collections.swap(barcodeModelListSort, fromPosition, toPosition);
//            notifyItemMoved(fromPosition, toPosition);
//            Log.e("TAG", toPosition + " toPosition: " + barcodeModelListSort.get(toPosition).getId());
//            Log.e("TAG", fromPosition + " fromPosition: " + barcodeModelListSort.get(fromPosition).getId());
//
//            dbHandler.updateItemOrder(barcodeModelListSort);
//        }
//
//        public class EmiViewHolder extends RecyclerView.ViewHolder {
//            public EmiViewHolder(ItemFavBinding binding) {
//                super(binding.getRoot());
//            }
//        }
//
//        final ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0,
//                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
//
//            @Override
//            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
//                return false;
//            }
//
//            /** @noinspection deprecation*/
//            @Override
//            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int swipeDir) {
//                try {
//                    int position = viewHolder.getAdapterPosition();
//                    if (position > -1) {
//                        BarcodeModel removedItem = barcodeModelListSort.remove(position);
//                        barcodeItemClick.barcodeClickUnfav(removedItem, position);
//                        Toast.makeText(context, "Favourite Removed", Toast.LENGTH_SHORT).show();
//                    }
//                } catch (Exception e) {
//                }
//                FillData();
//            }
//
//            @Override
//            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
//                return super.getMovementFlags(recyclerView, viewHolder);
//            }
//
//            @Override
//            public boolean isItemViewSwipeEnabled() {
//                return true;
//            }
//
//            @Override
//            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
//                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
//                TypedValue typedValue = new TypedValue();
//                Resources.Theme theme = context.getTheme();
//                theme.resolveAttribute(R.attr.bg_item, typedValue, true);
//                @ColorInt
//                int color = typedValue.data;
//                new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
//                        .addSwipeLeftBackgroundColor(color)
//                        .addSwipeLeftActionIcon(R.drawable.ic_delete2)
//                        .addSwipeRightBackgroundColor(color)
//                        .addSwipeRightActionIcon(R.drawable.ic_delete2)
//                        .create()
//                        .decorate();
//                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
//            }
//        };
//    }
//}