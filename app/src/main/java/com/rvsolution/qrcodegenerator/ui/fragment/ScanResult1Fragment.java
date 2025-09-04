package com.rvsolution.qrcodegenerator.ui.fragment;

import static android.content.Context.CLIPBOARD_SERVICE;

import static com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment.childItemList;

import android.app.Dialog;
import android.app.SearchManager;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.icu.util.Calendar;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.opencsv.CSVWriter;
import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.action.CalendarEventAction;
import com.rvsolution.qrcodegenerator.action.ContactInfoAction;
import com.rvsolution.qrcodegenerator.action.DialAction;
import com.rvsolution.qrcodegenerator.action.EmailAction;
import com.rvsolution.qrcodegenerator.action.LocationAction;
import com.rvsolution.qrcodegenerator.action.SMSAction;
import com.rvsolution.qrcodegenerator.action.wifi.WifiConfigManager;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.databinding.ActivityScanResultBinding;
import com.rvsolution.qrcodegenerator.ui.activity.GenerateBarcodeActivity;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

public class ScanResult1Fragment extends Fragment {
    private Barcode.WiFi wiFiConnectionInfo;
    ActivityScanResultBinding binding;
    String currentDateandTime = "";
    Barcode hmsScan;
    private BarcodeModel barcodeModel;
    private boolean isFromGeneratedEdit = false;
    private boolean isFAV;
    private DBHandler dbHandler;
    public static int selectedItemPositionReturn;
    protected Configuration mPrevConfig;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomUIColor();
        ((BaseActivity) requireActivity()).setCustomTheme("hist");
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }//

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("hist");
        binding = ActivityScanResultBinding.inflate(inflater, container, false);

        barcodeModel = AppConstant.BarcodeModelResult;

        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.rvHeader.setBackgroundColor(Color.parseColor(colorChange));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor(colorChange));
        }

        dbHandler = new DBHandler(requireActivity());

        Bundle bundle = getArguments();
        if (bundle != null) {
            isFromGeneratedEdit = bundle.getBoolean(AppConstant.IS_FROM_GENERATED_EDIT);
            bundle.getBoolean(AppConstant.ISFAV);
            if (bundle.getBoolean(AppConstant.ISFAV)) {
                isFAV = true;
            } else {
                isFAV = barcodeModel.isFav();
            }
        }

        binding.ivmore.setOnClickListener(view -> menuItemClicked(view));


        hmsScan = AppConstant.BarcodeResult;
        barcodeModel = AppConstant.BarcodeModelResult;
        Log.e("TAG", "ogid>>>>>>>>>>> " + isFromGeneratedEdit);
        Log.e("TAG", "ogid>>>>>>>>>>> " + barcodeModel.getId());
        Log.e("TAG", "ogid>>>>>>>>>>> " + barcodeModel.getScanDate());
        binding.txtUrlDetails.setText("" + barcodeModel.getScanDate());
        binding.txtLblUrl.setText(barcodeModel.getBarcodeTypeName());

        binding.tvEditRename.setOnClickListener(view -> {
            if (AppConstant.IS_FROM_GENERATED_EDIT_) {
                System.out.println(">>>>>>. AppConstant.IS_FROM_GENERATED_EDIT if : " + AppConstant.IS_FROM_GENERATED_EDIT);
                Bundle bundle1 = new Bundle();
                bundle1.putString(AppConstant.RENAME_TITLE, binding.tvTitle.getText().toString());
                bundle1.putSerializable(AppConstant.EDIT_MODEL, barcodeModel);
                bundle1.putBoolean(AppConstant.IS_EDIT_MODEL, true);
                Toast.makeText(requireActivity(), "Generate", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_generate_barcode, bundle1);
            } else {
                Dialog dialog = new Dialog(requireActivity());
                dialog.setContentView(R.layout.dialog_rename);
                dialog.setCancelable(false);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dialog.show();
                TextView tvdone = dialog.findViewById(R.id.tvDone);
                TextView tvCancel = dialog.findViewById(R.id.tvCancel);
                EditText editName = dialog.findViewById(R.id.editName);
                editName.setText(barcodeModel.getBarcodeTypeName());

                tvdone.setOnClickListener(view1 -> {
                    if (editName.getText().toString().isEmpty()) {
                        barcodeModel.setBarcodeTypeName(barcodeModel.getBarcodeTypeName());
                    } else {
                        barcodeModel.setBarcodeTypeName(editName.getText().toString());
                    }
                    dbHandler.updateHistorywithDate(editName.getText().toString(), barcodeModel.getScanDate());

                    dialog.dismiss();
                    binding.txtLblUrl.setText(barcodeModel.getBarcodeTypeName());
                });
                tvCancel.setOnClickListener(view12 -> dialog.dismiss());
            }
        });

        valueFillIn(hmsScan);

        if (isFAV) {
            binding.ivFav.setSelected(true);
            binding.ivFav.setImageResource(R.drawable.d_favorites_add);
        } else {
            binding.ivFav.setSelected(false);
            binding.ivFav.setImageResource(R.drawable.d_favorites);
        }

        binding.ivFav.setOnClickListener(view -> {
            if (isFAV) {
                dbHandler.updateCoursewithDate(barcodeModel.getScanDate(), false);
                dbHandler.deletefavbydate(barcodeModel.getScanDate());
                binding.ivFav.setSelected(false);
                binding.ivFav.setImageResource(R.drawable.d_favorites);
            } else {
                dbHandler.updateCoursewithDate(barcodeModel.getScanDate(), true);
                dbHandler.updateCourse(barcodeModel.getId(), barcodeModel.getImage(), barcodeModel.getResultValue(), barcodeModel.getBarcodeTypeName(),
                        barcodeModel.getBarcodeSortName(), barcodeModel.getResultType(), barcodeModel.getResultFormat(),
                        barcodeModel.getScanDate(), barcodeModel.isScanned(), true);
                binding.ivFav.setSelected(true);
                binding.ivFav.setImageResource(R.drawable.d_favorites_add);
            }
        });

        binding.tvShare.setOnClickListener(view -> {
            Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());
            String barcodePath = AppConstant.saveBitmapToShare(bitmap);
            Uri uri = FileProvider.getUriForFile(requireActivity(), BuildConfig.APPLICATION_ID + ".provider", new File(barcodePath));
            AppConstant.shareImageWithAllApp(uri, requireActivity());
        });

        binding.tvSave.setOnClickListener(view -> {
            Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());
            String barcodePath = AppConstant.saveBitmapToGallery(requireActivity(), bitmap);
            Toast.makeText(requireActivity(), "QRCode saved in gallery!", Toast.LENGTH_SHORT).show();
            Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            File f = new File(barcodePath);
            Uri contentUri = Uri.fromFile(f);
            mediaScanIntent.setData(contentUri);
            requireActivity().sendBroadcast(mediaScanIntent);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.popup_fav, menu);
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
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("hist");
        setCustomUIColor();

        Bundle bundle = getArguments();
        if (bundle != null) {
            isFromGeneratedEdit = bundle.getBoolean(AppConstant.IS_FROM_GENERATED_EDIT);
            bundle.getBoolean(AppConstant.ISFAV);
            if (bundle.getBoolean(AppConstant.ISFAV)) {
                isFAV = true;
            } else {
                isFAV = barcodeModel.isFav();
            }
        }
        Log.e("TAG", " isFromGeneratedEdit: " + AppConstant.IS_FROM_GENERATED_EDIT_);
    }

    private void setCustomUIColor() {
        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        Log.e("TAG", nightModeFlags + " setCustomUIColor: " + themeValue);
        switch (themeValue) {
            case "Light":
                binding.llmain.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                binding.ivLink.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.black)));
                binding.tvIconName0.setTextColor(getContext().getColor(R.color.black));
                binding.txtLblUrl.setTextColor(getContext().getColor(R.color.black));
                binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.black));
                binding.tvEditRename.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.gray15)));
                binding.ivFav.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.gray15)));
                binding.llBarcode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.black));
                binding.clDisplay1.setBackgroundColor(getContext().getColor(R.color.whitebg));
                binding.tvResultCode.setTextColor(getContext().getColor(R.color.black));
                binding.txtOpen.setTextColor(getContext().getColor(R.color.black));
                binding.txtShare.setTextColor(getContext().getColor(R.color.black));
                binding.txtCopy.setTextColor(getContext().getColor(R.color.black));
                binding.ivBarCode.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.black)));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.llmain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.ivLink.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                        binding.tvIconName0.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.txtLblUrl.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.tvEditRename.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                        binding.ivFav.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                        binding.llBarcode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                        binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.clDisplay1.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                        binding.tvResultCode.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.txtOpen.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.txtShare.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.txtCopy.setTextColor(getContext().getColor(R.color.whitebg));
                        binding.ivBarCode.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.llmain.setBackgroundColor(getContext().getColor(R.color.bg_main_white));
                        binding.ivLink.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.black)));
                        binding.tvIconName0.setTextColor(getContext().getColor(R.color.black));
                        binding.txtLblUrl.setTextColor(getContext().getColor(R.color.black));
                        binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.black));
                        binding.tvEditRename.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.gray15)));
                        binding.ivFav.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.gray15)));
                        binding.llBarcode.setBackgroundColor(getContext().getColor(R.color.whitebg));
                        binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.black));
                        binding.clDisplay1.setBackgroundColor(getContext().getColor(R.color.whitebg));
                        binding.tvResultCode.setTextColor(getContext().getColor(R.color.black));
                        binding.txtOpen.setTextColor(getContext().getColor(R.color.black));
                        binding.txtShare.setTextColor(getContext().getColor(R.color.black));
                        binding.txtCopy.setTextColor(getContext().getColor(R.color.black));
                        binding.ivBarCode.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.black)));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.llmain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.ivLink.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                binding.tvIconName0.setTextColor(getContext().getColor(R.color.whitebg));
                binding.txtLblUrl.setTextColor(getContext().getColor(R.color.whitebg));
                binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.whitebg));
                binding.tvEditRename.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                binding.ivFav.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
                binding.llBarcode.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                binding.txtUrlDetails.setTextColor(getContext().getColor(R.color.whitebg));
                binding.clDisplay1.setBackgroundColor(getContext().getColor(R.color.bg_item_dark));
                binding.tvResultCode.setTextColor(getContext().getColor(R.color.whitebg));
                binding.txtOpen.setTextColor(getContext().getColor(R.color.whitebg));
                binding.txtShare.setTextColor(getContext().getColor(R.color.whitebg));
                binding.txtCopy.setTextColor(getContext().getColor(R.color.whitebg));
                binding.ivBarCode.setImageTintList(ColorStateList.valueOf(getContext().getColor(R.color.whitebg)));
        }
    }


    private void menuItemClicked(View view) {
        View mView = LayoutInflater.from(requireActivity()).inflate(R.layout.drop_down_layout,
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
        mView.findViewById(R.id.ivshare).setVisibility(View.GONE);
        mView.findViewById(R.id.ivRename).setVisibility(View.GONE);
        ImageView ivEdit = mView.findViewById(R.id.ivEdit);
        ivEdit.setVisibility(View.VISIBLE);
        ivEdit.setOnClickListener(v12 -> {
            popUp.dismiss();
            Intent intent = new Intent(requireActivity(), GenerateBarcodeActivity.class);
            intent.putExtra(AppConstant.IS_EDIT_MODEL, true);
            intent.putExtra(AppConstant.EDIT_MODEL, barcodeModel);
            intent.putExtra(AppConstant.RENAME_TITLE, barcodeModel.getBarcodeSortName());
            startActivity(intent);
        });

        ivDelete.setOnClickListener(v13 -> {
            popUp.dismiss();

            Dialog dialog = new Dialog(requireActivity());
            dialog.setContentView(R.layout.dialog_remove_fav);
            dialog.setCancelable(false);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            TextView tvDone = dialog.findViewById(R.id.tvDone);
            TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
            TextView tvCancel = dialog.findViewById(R.id.tvCancel);

            tvTypeName.setText("Are you sure you want to delete?");

            tvDone.setOnClickListener(v131 -> {
                dialog.dismiss();
                if (isFAV) {
                    dbHandler.updateCoursewithDate(barcodeModel.getScanDate(), false);
                    dbHandler.deletefavbydate(barcodeModel.getScanDate());
                } else {
                    dbHandler.deleteByDate(barcodeModel.getScanDate());
                }
                requireActivity().onBackPressed();
            });
            tvCancel.setOnClickListener(v1312 -> dialog.dismiss());
            dialog.show();
        });

        ivExportTxt.setOnClickListener(v -> subPopupMenu(v, popUp, 0));
        ivExportCsv.setOnClickListener(v -> subPopupMenu(v, popUp, 1));

    }

    private File fileLocation;
    ArrayList<String> textList = new ArrayList<>();
    String textToShare;

    private void subPopupMenu(View v, PopupWindow popUp, int type) {
        View mView = LayoutInflater.from(requireActivity()).inflate(R.layout.drop_down_submenu_layout,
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
            File file_1 = new File(requireActivity().getFilesDir() + File.separator + requireActivity().getResources().getString(R.string.app_name));
            if (type == 0) {
                if (!file_1.exists()) {
                    file_1.mkdirs();
                }

                File file_p = new File(file_1.getAbsolutePath(), barcodeModel.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                try {
                    FileOutputStream stream = new FileOutputStream(file_p);
                    stream.write(barcodeModel.getResultValue().getBytes());
                    stream.close();

                    if (file_p.exists()) {
                        Uri uri = FileProvider.getUriForFile(
                                requireActivity(),
                                BuildConfig.APPLICATION_ID + ".provider",
                                file_p);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        requireActivity().startActivity(intent);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    fileLocation = new File(file_1, barcodeModel.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");
                    outputStream = new FileOutputStream(fileLocation, true);
                    String timeZone = TimeZone.getDefault().getDisplayName();
                    Log.e("TAG", "tz: " + timeZone);

                    String Type = "Qr Code";
                    ArrayList<String> dt = new ArrayList();
                    dt.add(barcodeModel.getResultValue());
                    Log.e("TAG", "dt>>>>>>>>>: " + dt);

                    Date a = barcodeModel.getScanDate();
                    java.util.Calendar calendar = java.util.Calendar.getInstance();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    String currentDate = sdf.format(a);
                    Log.e("TAG", "cd: " + currentDate);
                    SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss");
                    String currentTime = sdf1.format(a);
                    Log.e("TAG", "onClick:currentTime " + currentTime);

                    int i1 = 0;
                    if (barcodeModel.isFav() == true) {
                        i1 = 1;
                    } else {
                        i1 = 0;
                    }

                    outputStream.write(("date" + "," + "time" + "," + "TimeZone" + "," + "text" + "," + "favourite" + "," + "date_utc" + "," + "time_utc" + "," + "notes" + "," + "details" + "\n").getBytes());

                    StringBuilder sb = new StringBuilder();
                    sb.append(barcodeModel.getResultValue());
                    Log.e("TAG", "sb: " + sb);
                    String ste = sb.toString();
                    ste = ste.replace("\n", "");
                    Log.e("TAG", "onClick:ste " + ste);
                    String st = ste;
                    st = st.replace(",", "");
                    Log.e("TAG", "st: " + st);

                    textList.add(currentDate + "," + currentTime + "," + timeZone + "," + st + "," + i1 + "," + currentDate + "," + currentTime + "," + barcodeModel.getNotes() + "," + barcodeModel.getNotes());
//                                                                                  }
                    Log.e("TAG", "textlist: " + textList);
                    textToShare = TextUtils.join("\n", textList);
                    outputStream.write(textToShare.getBytes());

                    outputStream.close();
                    if (fileLocation.exists()) {
                        Uri uri = FileProvider.getUriForFile(requireActivity(), BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        requireActivity().startActivity(intent);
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
            File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireActivity().getResources().getString(R.string.app_name));
            if (!files.exists()) {
                files.mkdirs();
            }
            if (type == 0) {
                File filess = new File(files.getAbsolutePath(), barcodeModel.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".txt");
                try {
                    FileOutputStream stream = new FileOutputStream(filess);
                    stream.write(barcodeModel.getResultValue().getBytes());
                    stream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                Toast.makeText(requireActivity(), "Downloads/" + requireActivity().getResources().getString(R.string.app_name), Toast.LENGTH_SHORT).show();
            } else {
                saveToCSV(barcodeModel);
                childItemList.clear();
            }
            Toast.makeText(requireActivity(), "Success fully saved.", Toast.LENGTH_SHORT).show();
            popUp.dismiss();
            subpopUp.dismiss();
        });
    }

    String[] data1;

    public void saveToCSV(BarcodeModel historylistShare) {
        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + requireActivity().getResources().getString(R.string.app_name));
        if (!file_.exists()) {
            file_.mkdirs();
        }
        File csvFile = new File(file_, historylistShare.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");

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

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void valueFillIn(final Barcode hmsScan) {
        boolean isFromHistory = false;
        if (isFromHistory) {
            binding.tvTitle.setText("History");
        }

        binding.llBarcode.setVisibility(View.GONE);

        binding.clDisplay1.setVisibility(View.GONE);
        binding.ivLink.setVisibility(View.VISIBLE);

        binding.ivLink.setImageResource(R.drawable.contact);

        binding.clDisplay0.setVisibility(View.VISIBLE);
        binding.ivCopyIcon0.setVisibility(View.VISIBLE);

        System.out.println("=====>>>> : hmsScan.getFormat() " + hmsScan.getFormat());
        System.out.println("=====>>>> : hmsScan.getValueType() " + hmsScan.getValueType());

        binding.tvResultCode.setText(hmsScan.getRawValue());

        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_COPY)) {
            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(requireActivity(), "Copied to clipboard!");
        }
        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_PASTE)) {

            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);

            ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            String pasteData = "";
            if (!(clipboard.hasPrimaryClip())) {
            } else if (!(clipboard.getPrimaryClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN))) {
            } else {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                pasteData = item.getText().toString();
            }
        }

        try {
            Bitmap barcodeBitmap = CreateImage(hmsScan.getRawValue(), hmsScan.getFormat());
            binding.ivBarCode.setImageBitmap(barcodeBitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }

        if (hmsScan.getFormat() == Barcode.FORMAT_AZTEC) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("Aztec");
            binding.tvTitle.setText("Aztec");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_DATA_MATRIX) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("DATAMATRIX");
            binding.tvTitle.setText("DATAMATRIX");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_PDF417) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("PDF417");
            binding.tvTitle.setText("PDF417");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_93) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("CODE93");
            binding.tvTitle.setText("CODE93");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_39) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("CODE39");
            binding.tvTitle.setText("CODE39");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_128) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("CODE128");
            binding.tvTitle.setText("CODE128");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("EAN13");
            binding.tvTitle.setText("EAN13");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("EAN8");
            binding.tvTitle.setText("EAN8");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_ITF) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("ITF14");
            binding.tvTitle.setText("ITF14");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("UPCA");
            binding.tvTitle.setText("UPCA");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("UPCE");
            binding.tvTitle.setText("UPCE");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODABAR) {
            binding.tvIconName0.setVisibility(View.VISIBLE);
            binding.tvIconName0.setText("CODABAR");
            binding.tvTitle.setText("CODABAR");
            displayBarcode();

        } else {

            if (hmsScan.getFormat() == Barcode.FORMAT_QR_CODE) {

                ////resultType.setVisibility(View.VISIBLE);
                ////resultTypeTitle.setVisibility(View.VISIBLE);
//            if (hmsScan.getFormat() == HmsScan.PURE_TEXT_FORM) {
                if (hmsScan.getValueType() == Barcode.TYPE_TEXT) {
                    System.out.println("=====>>>> : TYPE_TEXT " + hmsScan.getValueType());
                    binding.ivLink.setImageResource(R.drawable.icon_plaintext);
                    binding.tvTitle.setText("Text");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Text");

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvResultCode.setText(hmsScan.getRawValue());

//                    copyResult(binding.ivCopyIcon, hmsScan.getRawValue());
                    copyResult(binding.ivLink, hmsScan.getRawValue());
                    copyResult(binding.tvCopy, hmsScan.getRawValue());

//                    binding.tvCopy.setVisibility(View.GONE);


                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (binding.tvResultCode != null && !TextUtils.isEmpty(binding.tvResultCode.getText())) {

//                                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                                ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                                cm.setPrimaryClip(mClipData);
//                                Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();


                                try {
                                    String url = binding.tvResultCode.getText().toString();
                                    System.out.println(">>>>>>>>>>>>>>>>>>" + url);
//                                String url =  binding.tvResultCode.getText().toString();
                                    Intent i = new Intent(Intent.ACTION_VIEW);
                                    i.setData(Uri.parse(url));
                                    startActivity(i);
                                } catch (Exception e) {
                                    Log.e("TAG", "onClick:" + e);
                                    String url = binding.tvResultCode.getText().toString();
                                    System.out.println(">>>>>>>>>>>>>>>>>>" + url);
                                    Intent intent = new Intent(Intent.ACTION_WEB_SEARCH);
                                    intent.putExtra(SearchManager.QUERY, url); // query contains search string
                                    startActivity(intent);
                                }
//                                Bundle bundle = new Bundle();
//                                bundle.putString(AppConstant.WEV_URL, url);
//                                bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
//                                Toast.makeText(requireActivity(), "Webview", Toast.LENGTH_SHORT).show();
//                                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

                            }
                        }
                    });
//            } else if (hmsScan.getFormat() == HmsScan.EVENT_INFO_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_CALENDAR_EVENT) {
                    System.out.println("=====>>>> : TYPE_CALENDAR_EVENT " + hmsScan.getValueType());
                    binding.tvTitle.setText("Event");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Event");

                    Barcode.CalendarEvent calEvent = hmsScan.getCalendarEvent();

                    if (calEvent != null) {
                        binding.tvResultCode.setText(calEvent.getSummary());

//                        if (calEvent.getDescription() == null || calEvent.getDescription().isEmpty()) {
//                            binding.tvResultCode2.setText("Details not available.");
//                        } else {
//                            binding.tvResultCode2.setText(calEvent.getDescription());
//                        }
//
//                        binding.tvResultCode3.setText(calEvent.getLocation());

                        long startLong = getTime(calEvent.getStart());
                        String dateString = new java.text.SimpleDateFormat("dd/MM/yy \u2022 HH:mm")
                                .format(new Date(startLong));

                        long endLong = getTime(calEvent.getEnd());
                        String endDateString = new SimpleDateFormat("dd/MM/yy \u2022 HH:mm")
                                .format(new Date(endLong));

//                        binding.tvResultCode4.setText(dateString + " - " + endDateString);

                        binding.ivLink.setImageResource(R.drawable.icon_plaintext);
//                        binding.ivIconType2.setImageResource(R.drawable.text);
//                        binding.ivIconType3.setImageResource(R.drawable.location);
//                        binding.ivIconType4.setImageResource(R.drawable.ic_history);
//
//                        binding.ivCopyIcon4.setVisibility(View.GONE);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
//                        binding.clDisplay2.setVisibility(View.VISIBLE);
//                        binding.clDisplay3.setVisibility(View.VISIBLE);
//                        binding.clDisplay4.setVisibility(View.VISIBLE);

                        copyResult(binding.ivLink, binding.tvResultCode.getText().toString());
//                        copyResult(binding.ivIconType2, binding.tvResultCode.getText().toString());
//                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
//                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
//                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());
//                        copyResult(binding.ivCopyIcon4, binding.tvResultCode4.getText().toString());

//                        binding.tvCopy.setVisibility(View.GONE);
//                        binding.tvSearch.setText(getText(R.string.add_event));
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(CalendarEventAction.getCalendarEventIntent(hmsScan.getCalendarEvent()));
                                requireActivity().finish();
                            }
                        });

                    }
//            } else if (hmsScan.getFormat() == HmsScan.CONTACT_DETAIL_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                    System.out.println("=====>>>> : TYPE_CONTACT_INFO " + hmsScan.getValueType());
                    binding.tvTitle.setText("Contact");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Contact");
                    StringBuilder builder = new StringBuilder();
                    Barcode.ContactInfo contactEvent = hmsScan.getContactInfo();

                    if (contactEvent != null) {
//
                        if (Objects.requireNonNull(contactEvent.getOrganization()).length() > 0) {
                            builder.append("\n");
                            builder.append(contactEvent.getOrganization());
                            System.out.println(">>>>>>>STRddddi::" + contactEvent.getOrganization());

//                            binding.tvResultCode3.setText(contactEvent.getOrganization());
                        }

                        if (contactEvent.getName() != null) {
                            builder.append("\n");
                            builder.append(contactEvent.getName().getLast());
                            builder.append("\n");
                            builder.append(contactEvent.getName().getFirst().trim());
                        }


                        if (contactEvent.getAddresses().size() > 0) {
//
                            for (int i = 0; i < contactEvent.getAddresses().size(); i++) {

                                for (int j = 0; j < contactEvent.getAddresses().get(i).getAddressLines().length; j++) {
                                    builder.append(contactEvent.getAddresses().get(i).getAddressLines()[j]);
                                }

                            }

                            String strAdd = builder.toString().replace("", "").replace("", "")
                                    .replace(",", "");

//                            builder.append(strAdd);
                            System.out.println(">>>>>>>STR:: " + strAdd);
                            System.out.println(">>>>>>>builder:: " + builder);
//                            binding.tvResultCode.setText(builder.toString());
                        }


                        if (contactEvent.getPhones().size() > 0) {
                            for (int i = 0; i < contactEvent.getPhones().size(); i++) {
                                builder.append("\n" + contactEvent.getPhones().get(i).getNumber());
                                if (i < contactEvent.getPhones().size() - 1)
                                    builder.append("\n");
                            }
//                            builder.append(builder.toString());
                        }
                        if (contactEvent.getEmails().size() > 0) {
                            builder.append("\n");
                            for (int i = 0; i < contactEvent.getEmails().size(); i++) {
                                builder.append(contactEvent.getEmails().get(i).getAddress());
                                if (i < contactEvent.getEmails().size() - 1)
                                    builder.append("\n");
                            }
//                            builder.append(builder.toString());
//                            binding.tvResultCode5.setText(builder.toString());
                        }

                        if (contactEvent.getUrls().size() > 0) {
                            builder.append("\n");
                            for (int i = 0; i < contactEvent.getUrls().size(); i++) {
                                builder.append(contactEvent.getUrls().get(i));
                                if (i < contactEvent.getUrls().size() - 1)
                                    builder.append("\n");
                            }
//                            builder.append(builder.toString());
//                            binding.tvResultCode6.setText(builder.toString());
                        }
                        System.out.println(">>>>>>>>Bu+:" + builder);
                        binding.llBarcode.setVisibility(View.VISIBLE);
                        binding.clDisplay0.setVisibility(View.VISIBLE);
                        binding.tvResultCode.setText(builder.toString());

                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        copyResult(binding.ivCopyIcon0, binding.tvResultCode.getText().toString());


                        binding.txtOpen.setText(getText(R.string.add_contact));
                        binding.ivOpen.setImageResource(R.drawable.ic_contact_add);
                        binding.txtOpen.setText(getText(R.string.add_contact));
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getContactInfo()));
                            }
                        });

                    }
//            } else if (hmsScan.getFormat() == HmsScan.DRIVER_INFO_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_EMAIL) {
                    binding.ivLink.setImageResource(R.drawable.email);
                    binding.tvTitle.setText("Email");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Email");

                    Barcode.Email emailObj = hmsScan.getEmail();

                    if (emailObj != null) {

                        if (emailObj.getAddress() == null || emailObj.getAddress().isEmpty()) {
                            binding.tvResultCode.setText("Email address not available.");
                        } else {
                            binding.tvResultCode.setText(emailObj.getAddress());
                        }
//                        if (emailObj.getSubject() == null || emailObj.getSubject().isEmpty()) {
//                            binding.tvResultCode2.setText("Subject not available.");
//                        } else {
//                            binding.tvResultCode2.setText(emailObj.getSubject());
//                        }
//                        if (emailObj.getBody() == null || emailObj.getBody().isEmpty()) {
//                            binding.tvResultCode3.setText("Email body not available.");
//                        } else {
//                            binding.tvResultCode3.setText(emailObj.getBody());
//                        }
//                        binding.tvResultCode2.setText(emailObj.getSubject());
//                        binding.tvResultCode3.setText(emailObj.getBody());

                        binding.ivLink.setImageResource(R.drawable.email);
//                        binding.ivIconType2.setImageResource(R.drawable.ic_subject);
//                        binding.ivIconType3.setImageResource(R.drawable.ic_body);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
//                        binding.clDisplay2.setVisibility(View.VISIBLE);
//                        binding.clDisplay3.setVisibility(View.VISIBLE);

//                        copyResult(binding.tvCopy, hmsScan.getRawValue());
//                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
//                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
//                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());
//
//                        copyResult(binding.tvResultCode2, binding.tvResultCode2.getText().toString());
//                        copyResult(binding.tvResultCode3, binding.tvResultCode3.getText().toString());
//
//                        copyResult(binding.ivIconType2, binding.tvResultCode2.getText().toString());
//                        copyResult(binding.ivIconType3, binding.tvResultCode3.getText().toString());

//                        binding.tvCopy.setVisibility(View.GONE);

//                        binding.tvSearch.setText(getText(R.string.send_email));
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(Intent.createChooser(EmailAction.getEmailInfo(hmsScan.getEmail()), "Select email application."));
                                //startActivity(EmailAction.getContactInfoIntent(result.getEmailContent()));
                            }
                        });
                        binding.ivLink.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(Intent.createChooser(EmailAction.getEmailInfo(hmsScan.getEmail()), "Select email application."));
                                //startActivity(EmailAction.getContactInfoIntent(result.getEmailContent()));
                            }
                        });
                    }


//            } else if (hmsScan.getFormat() == HmsScan.LOCATION_COORDINATE_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_GEO) {
                    binding.tvTitle.setText("Location");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Location");
                    ////resultType.setText("Location");

                    Barcode.GeoPoint geoPoint = hmsScan.getGeoPoint();

                    if (geoPoint != null) {
                        binding.tvResultCode.setText("Geo : " + geoPoint.getLat() + " , " + geoPoint.getLng());

                        copyResult(binding.tvCopy, hmsScan.getRawValue());
//                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                        binding.ivLink.setImageResource(R.drawable.ic_location);
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        if (LocationAction.checkMapAppExist(requireActivity())) {
                            binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    try {
                                        startActivity(LocationAction.getLoactionInfo(hmsScan.getGeoPoint()));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        } else {
                            Toast.makeText(requireActivity(), "App not found!", Toast.LENGTH_SHORT).show();
                        }
                    }

//            } else if (hmsScan.getFormat() == HmsScan.TEL_PHONE_NUMBER_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_PHONE) {
                    binding.ivLink.setImageResource(R.drawable.ic_phone);
                    binding.tvTitle.setText("Phone");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Phone");

                    Barcode.Phone phone = hmsScan.getPhone();

                    if (phone != null) {
                        binding.tvResultCode.setText(phone.getNumber());
//                        binding.tvSearch.setText(getText(R.string.call));
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        copyResult(binding.tvCopy, hmsScan.getRawValue());
//                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

//                        binding.tvCopy.setText(getText(R.string.call));
//                        binding.tvSearch.setText(getText(R.string.add_contact));

                        binding.tvCopy.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getPhone().getNumber()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });

                        binding.ivLink.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        binding.tvResultCode.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }

//            } else if (hmsScan.getFormat() == HmsScan.SMS_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_SMS) {
                    binding.tvTitle.setText("SMS");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("SMS");
                    //resultType.setText("SMS");

                    Barcode.Sms sms = hmsScan.getSms();

                    if (sms != null) {
                        binding.tvResultCode.setText(sms.getPhoneNumber());
//                        binding.tvResultCode2.setText(sms.getMessage());

                        binding.ivLink.setImageResource(R.drawable.ic_phone);
//                        binding.ivIconType2.setImageResource(R.drawable.ic_sms);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
//                        binding.clDisplay2.setVisibility(View.VISIBLE);

//                        copyResult(binding.tvCopy, hmsScan.getRawValue());
//                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
//                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());

//                        binding.tvCopy.setText(getText(R.string.send_sms));
//                        binding.tvSearch.setText(getText(R.string.add_contact));

                        binding.tvCopy.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(SMSAction.getSMSInfo(hmsScan.getSms()));
                            }
                        });

                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getSms().getPhoneNumber()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });

                        binding.ivLink.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    Uri uri = Uri.parse("tel:" + binding.tvResultCode.getText().toString());
                                    Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                    startActivity(intent);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });

                        binding.tvResultCode.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    Uri uri = Uri.parse("tel:" + binding.tvResultCode.getText().toString());
                                    Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                    startActivity(intent);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
//                        binding.ivIconType2.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//                                startActivity(SMSAction.getSMSInfo(hmsScan.getSms()));
//                            }
//                        });
//                        binding.tvResultCode2.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//                                startActivity(SMSAction.getSMSInfo(hmsScan.getSms()));
//                            }
//                        });
                    }

//            } else if (hmsScan.getFormat() == HmsScan.WIFI_CONNECT_INFO_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_WIFI) {
                    System.out.println("=====>>>> : TYPE_WIFI " + hmsScan.getValueType());
                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.ivLink.setImageResource(R.drawable.ic_wifi_router);
//                    binding.ivCopyIcon.setImageResource(R.drawable.ic_copy);
//                    binding.ivIconType3.setImageResource(R.drawable.ic_lock);
//                    binding.ivCopyIcon3.setImageResource(R.drawable.ic_copy);
                    binding.tvTitle.setText("Wifi");

                    wiFiConnectionInfo = hmsScan.getWifi();
                    String data = "";
                    if (wiFiConnectionInfo != null) {
                        if (wiFiConnectionInfo.getEncryptionType() == 1) {
                            data = "OPEN";
                        } else if (wiFiConnectionInfo.getEncryptionType() == 2) {
                            data = "WPA";
                        } else if (wiFiConnectionInfo.getEncryptionType() == 3) {
                            data = "WPE";
                        }
                        binding.tvResultCode.setText("Network Name : " + wiFiConnectionInfo.getSsid() + "\nPassword : " + wiFiConnectionInfo.getPassword() + "\nType : " + data);
//                        switch (wiFiConnectionInfo.getEncryptionType()) {
//                            case Barcode.WiFi.TYPE_WPA:
//                                binding.tvResultCode2.setText("WPA/WPA2");
//                                break;
//                            case Barcode.WiFi.TYPE_OPEN:
//                                binding.tvResultCode2.setText("OPEN");
//                                break;
//                            case Barcode.WiFi.TYPE_WEP:
//                                binding.tvResultCode2.setText("WEP");
//                                break;
//                        }
//                        binding.tvResultCode3.setText(wiFiConnectionInfo.getPassword());

                        binding.clDisplay1.setVisibility(View.VISIBLE);
//                        binding.clDisplay2.setVisibility(View.VISIBLE);
//                        binding.clDisplay3.setVisibility(View.VISIBLE);
//
//                        binding.ivCopyIcon2.setVisibility(View.INVISIBLE);
//                        binding.ivIconType2.setVisibility(View.GONE);
//                        copyResult(binding.ivCopyIcon, wiFiConnectionInfo.getSsid());
//                        copyResult(binding.ivCopyIcon3, wiFiConnectionInfo.getPassword());
//                        binding.tvCopy.setVisibility(View.GONE);


                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
//                              WifiParsedResult wifiResult = (WifiParsedResult) getResult();

                                WifiManager wifiManager = (WifiManager) requireActivity().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                                if (wifiManager == null) {
//                                    Log.w(TAG, "No WifiManager available from device");
                                    return;
                                }
//                                final Activity activity = requireActivity();
                                requireActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
//                                        Toast.makeText(requireActivity(), "Connecting..", Toast.LENGTH_SHORT).show();
                                    }
                                });
                                new WifiConfigManager(wifiManager).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, wiFiConnectionInfo);


                            }
                        });

                    }
                } else if (hmsScan.getValueType() == Barcode.TYPE_URL) {


                    binding.tvTitle.setText("Website");
                    binding.llBarcode.setVisibility(View.VISIBLE);
                    binding.clDisplay0.setVisibility(View.VISIBLE);
                    binding.tvResultCode0.setText(hmsScan.getRawValue());
                    binding.ivLink.setImageResource(R.drawable.icon_weblink);

                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
//                    binding.tvCopy.setVisibility(View.VISIBLE);
                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {


                            String url = binding.tvResultCode.getText().toString();

                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);


                        }
                    });
                    binding.ivLink.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String url = binding.tvResultCode.getText().toString();
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);

                        }
                    });

                    if (!AppConstant.IS_FROM_GENERATED_EDIT_ && !isFromHistory)
                        if (SpUtil.getInstance().getBoolean(AppConstant.OPEN_SITE)) {
                            String url = binding.tvResultCode.getText().toString();
                            Uri webpage = Uri.parse(url);
                            Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
                            if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                                startActivity(intent);
                            }


                        }
                } else {
                    binding.tvTitle.setText("Text");
                    binding.tvResultCode.setText(hmsScan.getRawValue());
                    binding.ivLink.setImageResource(R.drawable.icon_plaintext);

//                    copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
//                    binding.tvCopy.setVisibility(View.GONE);
                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                                String url = binding.tvResultCode.getText().toString();
                                Intent i = new Intent(Intent.ACTION_VIEW);
                                i.setData(Uri.parse(url));
                                startActivity(i);


                            }
                        }
                    });
                }
            } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {

                binding.tvTitle.setText("EAN13");
                binding.llBarcode.setVisibility(View.VISIBLE);
                if (hmsScan.getValueType() == Barcode.TYPE_ISBN) {


                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);


                } else if (hmsScan.getValueType() == Barcode.TYPE_PRODUCT) {


                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);

                } else {

                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);

                }

//                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //TODO webpage link
                        String url = binding.tvResultCode0.getText().toString();
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setData(Uri.parse(url));
                        startActivity(i);

                    }
                });

            } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8 ||
                    hmsScan.getFormat() == Barcode.FORMAT_UPC_A
                    || hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {

                if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
                    binding.tvTitle.setText("EAN8");
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
                    binding.tvTitle.setText("UPC_A");
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
                    binding.tvTitle.setText("UPC_E");
                }
                binding.llBarcode.setVisibility(View.VISIBLE);
                if (hmsScan.getValueType() == Barcode.TYPE_PRODUCT) {

                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);

                } else {

                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);
                }


//                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //TODO webpage link
                        String url = binding.tvResultCode0.getText().toString();
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setData(Uri.parse(url));
                        startActivity(i);
                    }
                });
            } else {
                binding.clDisplay1.setVisibility(View.VISIBLE);
                binding.tvTitle.setText("Text");

                binding.tvResultCode.setText(hmsScan.getRawValue());
                binding.ivLink.setImageResource(R.drawable.text);

//                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

//                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);
                        }
                    }
                });
            }

            if (hmsScan.getValueType() == Barcode.TYPE_DRIVER_LICENSE) {
                System.out.println("=====>>>> : TYPE_DRIVER_LICENSE " + hmsScan.getValueType());

                System.out.println();
                binding.ivLink.setImageResource(R.drawable.text);
                binding.tvTitle.setText("Driver License");

                StringBuilder builder = new StringBuilder();

                builder.append("Name - " + Objects.requireNonNull(hmsScan.getDriverLicense()).getFirstName() +
                        " " + hmsScan.getDriverLicense().getMiddleName() + " " + hmsScan.getDriverLicense().getLastName());
                builder.append("\nLicense Number - " + hmsScan.getDriverLicense().getLicenseNumber());
                builder.append("\nAddress - " + hmsScan.getDriverLicense().getAddressStreet() + ","
                        + hmsScan.getDriverLicense().getAddressCity() + " " +
                        hmsScan.getDriverLicense().getAddressState() + " " +
                        hmsScan.getDriverLicense().getAddressZip());
                builder.append("\nBirth Date - " + hmsScan.getDriverLicense().getBirthDate());
                builder.append("\nGender - " + hmsScan.getDriverLicense().getGender());
                builder.append("\nExpiry Date - " + hmsScan.getDriverLicense().getExpiryDate());
                builder.append("\nIssuing Country - " + hmsScan.getDriverLicense().getIssuingCountry());
                builder.append("\nDocument Type - " + hmsScan.getDriverLicense().getDocumentType());

                binding.tvResultCode.setText(builder);

                binding.clDisplay1.setVisibility(View.VISIBLE);

//                binding.tvSearch.setText(getText(R.string.copy));
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);

                        }

                    }
                });

//                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                binding.tvCopy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                        ClipData clip = ClipData.newPlainText("Website", hmsScan.getRawValue());
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();

                    }
                });

            }
        }


    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private long getTime(Barcode.CalendarDateTime calendarDateTime) {
        android.icu.util.Calendar calendar = null;
        calendar = Calendar.getInstance();
        calendar.set(calendarDateTime.getYear(), calendarDateTime.getMonth() - 1, calendarDateTime.getDay(),
                calendarDateTime.getHours(), calendarDateTime.getMinutes(), calendarDateTime.getSeconds());
        return calendar.getTime().getTime();

    }

    public boolean isURL(String text) {
        return text.length() > 3 && text.contains(".") && text.toCharArray()[text.length() - 1] != '.' && text.toCharArray()[text.length() - 2] != '.' && !text.contains(" ") && !text.contains("\n");
    }

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        // BitMatrix bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
        int size = 660;
        int size_width = 660;
        int size_height = 264;
        switch (type) {
            case Barcode.FORMAT_QR_CODE:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
                break;
            case Barcode.FORMAT_AZTEC:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.AZTEC, size, size);
                break;
            case Barcode.FORMAT_CODE_128:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_128, size_width, size_height);
                break;
            case Barcode.FORMAT_DATA_MATRIX:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.DATA_MATRIX, size, size);
                break;
            case Barcode.FORMAT_PDF417:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.PDF_417, size_width, size_height);
                break;
            case Barcode.FORMAT_CODE_39:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_39, size_width, size_height);
                break;
            case Barcode.FORMAT_CODE_93:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_93, size_width, size_height);
                break;
            case Barcode.FORMAT_CODABAR:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODABAR, size_width, size_height);
                break;
            case Barcode.FORMAT_EAN_8:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.EAN_8, size_width, size_height);
                break;
            case Barcode.FORMAT_EAN_13:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.EAN_13, size_width, size_height);
                break;
            case Barcode.FORMAT_ITF:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.ITF, size_width, size_height);
                break;
            case Barcode.FORMAT_UPC_A:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.UPC_A, size_width, size_height);
                break;
            case Barcode.FORMAT_UPC_E:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.UPC_E, size_width, size_height);
                break;
            default:
                bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
                break;
        }
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        int[] pixels = new int[width * height];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (bitMatrix.get(j, i)) {
                    pixels[i * width + j] = 0xff000000;
                } else {
//                    pixels[i * width + j] = 0xffffffff;
                    pixels[i * width + j] = 0x00000000;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return CropBitmapTransparency(bitmap);
    }

    private void displayBarcode() {

        binding.llBarcode.setVisibility(View.VISIBLE);
        binding.tvResultCode0.setText(hmsScan.getRawValue());

        copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
        copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

        binding.clDisplay0.setVisibility(View.VISIBLE);
        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO webpage link
                String url = binding.tvResultCode0.getText().toString();
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse("https://www.google.com/search?q=" + url));
                startActivity(i);

            }
        });
    }

    Bitmap CropBitmapTransparency(Bitmap sourceBitmap) {
        int minX = sourceBitmap.getWidth();
        int minY = sourceBitmap.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < sourceBitmap.getHeight(); y++) {
            for (int x = 0; x < sourceBitmap.getWidth(); x++) {
                int alpha = (sourceBitmap.getPixel(x, y) >> 24) & 255;
                if (alpha > 0)   // pixel is not 100% transparent
                {
                    if (x < minX)
                        minX = x;
                    if (x > maxX)
                        maxX = x;
                    if (y < minY)
                        minY = y;
                    if (y > maxY)
                        maxY = y;
                }
            }
        }
        if ((maxX < minX) || (maxY < minY))
            return null; // Bitmap is entirely transparent

        // crop bitmap to non-transparent area and return:
        return Bitmap.createBitmap(sourceBitmap, minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);


    }


    private void copyResult(ImageButton ivCopyIcon, String msg) {
        ivCopyIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(requireActivity(), "Copied to clipboard!");
            }
        });
    }

    private void copyResult(ImageView textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(requireActivity(), "Copied to clipboard!");
            }
        });
    }

    private void copyResult(TextView textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(requireActivity(), "Copied to clipboard!");
            }
        });
    }

    private void copyResult(ConstraintLayout textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(requireActivity(), "Copied to clipboard!");
            }
        });
    }


}