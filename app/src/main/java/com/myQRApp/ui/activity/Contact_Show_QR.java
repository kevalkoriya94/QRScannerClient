package com.myQRApp.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.myQRApp.BuildConfig;
import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.database.DBHandler;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.databinding.ActivityContactShowQrBinding;
import com.myQRApp.ui.fragment.HistoryFragment;
import com.myQRApp.ui.fragment.MyQrFragment;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.SpUtil;
import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
/**
 * @noinspection ALL, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException
 */
public class Contact_Show_QR extends BaseActivity {
    static ArrayList<String> arr_sort = new ArrayList<>();
    final ArrayList<String> textList = new ArrayList<>();
    private final ArrayList<BarcodeModel> str = new ArrayList<>();
    protected Configuration mPrevConfig;
    String textToShare;
    String[] data1;
    private ActivityContactShowQrBinding binding;
    private String contactNumber;
    private String contactEmail;
    private String contactName;
    private String contactOrganization;
    private String contactNotes;
    private String contactAddress;
    private Bitmap bitmapQr;
    private DBHandler dbHandler;
    private BarcodeModel barcodeModel;
    private File fileLocation;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomTheme("showqr");
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("showqr");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("showqr");
        super.onCreate(savedInstanceState);
        binding = ActivityContactShowQrBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        initClick();
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }

    private void initClick() {
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.clTop.setBackgroundColor(Color.parseColor(colorChange));
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        getData();
        binding.nameTxt.setText(contactName);
        binding.origanizationTxt.setText(contactOrganization);
        binding.addressTxt.setText(contactAddress);
        binding.numberTxt.setText(contactNumber);
        binding.emailTxt.setText(contactEmail);
        binding.notesTxt.setText(contactNotes);
        binding.ivBarCode.setImageBitmap(bitmapQr);

        binding.ivSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBitmapToStorage(Contact_Show_QR.this, bitmapQr);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    saveBitmapToStorage(Contact_Show_QR.this, bitmapQr);
                    Toast.makeText(Contact_Show_QR.this, "Saved " + generateRandomFileName(), Toast.LENGTH_SHORT).show();
                } else {
                    saveBitmapToExternalStorageLegacy(bitmapQr);
                }
            }


            private void saveBitmapToExternalStorageLegacy(Bitmap bitmap) {
                String fileName = "QR_" + System.currentTimeMillis() + ".png";
                File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                File file = new File(directory, fileName);

                try {
                    FileOutputStream fos = new FileOutputStream(file);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    fos.flush();
                    fos.close();
                    Toast.makeText(getApplicationContext(), "Saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(getApplicationContext(), "Error saving image", Toast.LENGTH_SHORT).show();
                }
            }


        });



        dbHandler = new DBHandler(this);

        barcodeModel = new BarcodeModel();

        binding.ivFav.setOnClickListener(view -> {
//            Date currentTime = Calendar.getInstance().getTime();
//            if (binding.ivFav.isSelected()) {
//                binding.ivFav.setSelected(false);
//                binding.ivFav.setImageResource(R.drawable.d_favorites);
//            } else {
//                dbHandler.addNew(AppConstant.convertBitmapToByteArray(bitmapQr), "", "Contact", "My QR", 1, 1, currentTime, true, false);
//                binding.ivFav.setSelected(true);
//                binding.ivFav.setImageResource(R.drawable.d_favorites_add);
//            }
        });
        binding.ivMore.setOnClickListener(this::menuItemClicked);

        binding.tvBack.setOnClickListener(view -> onBackPressed());

        binding.ivShare.setOnClickListener(view -> {
            String bitmapPath = MediaStore.Images.Media.insertImage(getContentResolver(), bitmapQr, "title", null);
            Uri bitmapUri = Uri.parse(bitmapPath);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);
            startActivity(Intent.createChooser(intent, "Share"));
        });

    }



    /**
     * @noinspection DataFlowIssue
     */ // custome dialog
    public void showDialog(Activity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.custom_dailog_edit_rename);
        dialog.getWindow().getAttributes().windowAnimations = R.style.animation;
        EditText edit_rename_text = dialog.findViewById(R.id.edit_rename_text);
        TextView pos = dialog.findViewById(R.id.dialog_pos_btn);
        TextView nag = dialog.findViewById(R.id.dialog_nag_btn);

        pos.setOnClickListener(v -> {
            contactName = edit_rename_text.getText().toString();
            binding.MyQrName.setText(contactName);
            Log.e("name", "onClick: " + contactName);
            dialog.dismiss();
        });

        nag.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public String generateRandomFileName() {
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString();
        return "QR_CODE" + timestamp + "_" + uuid + ".png";
    }

    /**
     * @noinspection ResultOfMethodCallIgnored
     */ /*Save Image Bitmap*/
    public void saveBitmapToStorage(Context context, Bitmap bitmap) {
        File storageDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() + File.separator);
        File appDir = new File(storageDir, "QR Code Scanner");
        if (!appDir.exists()) {
            appDir.mkdir();
        }
        File imageFile = new File(appDir, generateRandomFileName());
        try {
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
            outputStream.flush();
            outputStream.close();
            MediaScannerConnection.scanFile(context, new String[]{imageFile.getAbsolutePath()}, null, null);
        } catch (IOException e) {
        }
    }

    //share code
    public void shareBitmapAsFile(Context context, Bitmap bitmap) {
        try {
            File file = new File(context.getCacheDir(), "images");
            //noinspection ResultOfMethodCallIgnored
            file.mkdirs();
            // Save the Bitmap to a temporary file.
            Log.e("GVGDFGDADSGH", "bitmap==0" + bitmap);
            File tempFile = new File(file, "temp.png");
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.close();
            Log.e("GVGDFGDADSGH", "bitmap==1" + bitmap);

            // Get the content URI for the temporary file.
            Uri imageUri = Uri.fromFile(tempFile);
            // Create the intent to share the image as a file.
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.setType("image/png");

            Log.e("GVGDFGDADSGH", "bitmap==2" + bitmap);
            // Start the sharing process.
            context.startActivity(Intent.createChooser(shareIntent, "Share Image"));
        } catch (IOException e) {
            Toast.makeText(context, "Error sharing image", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * @noinspection DataFlowIssue
     */
    void getData() {
        Intent intent = getIntent();
        contactName = intent.getStringExtra("contactName");
        contactOrganization = intent.getStringExtra("contactOrganization");
        contactAddress = intent.getStringExtra("contactAddress");
        contactNumber = intent.getStringExtra("contactNumber");
        contactEmail = intent.getStringExtra("contactEmail");
        contactNotes = intent.getStringExtra("contactNotes");
        byte[] byteArray = intent.getByteArrayExtra("bitmapData");
        bitmapQr = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }


    private void menuItemClicked(View view) {
        barcodeModel = AppConstant.BarcodeModelResult;
        View mView = LayoutInflater.from(this).inflate(R.layout.drop_down_layout,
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
        mView.findViewById(R.id.ivshare).setVisibility(View.GONE);
        mView.findViewById(R.id.ivRename).setVisibility(View.GONE);
        ImageView ivEdit = mView.findViewById(R.id.ivEdit);
        ivEdit.setVisibility(View.VISIBLE);

        ivEdit.setOnClickListener(v -> {
            popUp.dismiss();
            binding.clTop.setVisibility(View.GONE);
            barcodeModel = AppConstant.BarcodeModelResult;
            final androidx.fragment.app.FragmentManager mFragmentManager = getSupportFragmentManager();
            final androidx.fragment.app.FragmentTransaction mFragmentTransaction = mFragmentManager.beginTransaction();
            MyQrFragment myQrFragment = new MyQrFragment();
            Bundle mBundle = new Bundle();
            mBundle.putSerializable(AppConstant.EDIT_MODEL, (Serializable) barcodeModel);
            mBundle.putString(AppConstant.RENAME_TITLE, binding.nameTxt.getText().toString());
            mBundle.putBoolean(AppConstant.IS_EDIT_MODEL, true);
            mBundle.putString(AppConstant.RENAME_MODEL, binding.tvTitle.getText().toString());
            mBundle.putString("mno", binding.numberTxt.getText().toString());
            mBundle.putBoolean("key", true);

            myQrFragment.setArguments(mBundle);
            mFragmentTransaction.add(R.id.ll, myQrFragment).commit();
        });

        ivDelete.setOnClickListener(v1 -> {
            popUp.dismiss();

            Dialog dialog = new Dialog(Contact_Show_QR.this);
            dialog.setContentView(R.layout.dialog_remove_fav);
            dialog.setCancelable(false);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            TextView tvDone = dialog.findViewById(R.id.tvDone);
            TextView tvTypeName = dialog.findViewById(R.id.tvTypeName);
            TextView tvCancel = dialog.findViewById(R.id.tvCancel);
            tvTypeName.setText(R.string.delete_question_single);
            SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            dialog.show();

            tvDone.setOnClickListener(v11 -> {
                dialog.dismiss();
                Date currentTime = Calendar.getInstance().getTime();
                String date = dateFormat2.format(currentTime);
                dbHandler.deleteNew(date);
                finish();
            });
            tvCancel.setOnClickListener(v112 -> dialog.dismiss());

        });
        ivExportTxt.setOnClickListener(v1 -> subPopupMenu(v1, popUp, 0));
        ivExportCsv.setOnClickListener(v2 -> subPopupMenu(v2, popUp, 1));
    }

    /**
     * @noinspection DataFlowIssue, ResultOfMethodCallIgnored, ResultOfMethodCallIgnored, RedundantSuppression
     */
    private void subPopupMenu(View v, PopupWindow popUp, int type) {
        View mView = LayoutInflater.from(this).inflate(R.layout.drop_down_submenu_layout,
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
            File file_1 = new File(getFilesDir() + File.separator + getResources().getString(R.string.app_name));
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
                                this,
                                BuildConfig.APPLICATION_ID + ".provider",
                                file_p);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    }

                } catch (IOException e) {
                }
            } else {
                try {
                    fileLocation = new File(file_1, barcodeModel.getBarcodeSortName() + "_" + System.currentTimeMillis() + ".csv");
                    outputStream = new FileOutputStream(fileLocation, true);
                    String timeZone = TimeZone.getDefault().getDisplayName();
                    Log.e("TAG", "tz: " + timeZone);

                    String Type = "Qr Code";
                    ArrayList<String> dt = new ArrayList<>();
                    dt.add(barcodeModel.getResultValue());
                    Log.e("TAG", "dt>>>>>>>>>: " + dt);

                    Date a = barcodeModel.getScanDate();
                    java.util.Calendar calendar = java.util.Calendar.getInstance();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    String currentDate = sdf.format(a);
                    Log.e("TAG", "cd: " + currentDate);
                    SimpleDateFormat sdf1 = new SimpleDateFormat("hh:mm:ss", Locale.US);
                    String currentTime = sdf1.format(a);
                    Log.e("TAG", "onClick:currentTime " + currentTime);

                    int i1 = 0;
                    if (barcodeModel.isFav()) {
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
                    Log.e("TAG", "textlist: " + textList);
                    textToShare = TextUtils.join("\n", textList);
                    outputStream.write(textToShare.getBytes());

                    outputStream.close();
                    if (fileLocation.exists()) {
                        Uri uri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".provider", fileLocation);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                HistoryFragment.childItemList.clear();
            }
            popUp.dismiss();
            subpopUp.dismiss();
        });
        mView.findViewById(R.id.ivSave).setOnClickListener(view -> {
            File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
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
                }
                Toast.makeText(this, "Downloads/" + getResources().getString(R.string.app_name), Toast.LENGTH_SHORT).show();
            } else {
                saveToCSV(barcodeModel);
                HistoryFragment.childItemList.clear();
            }
            Toast.makeText(this, getApplicationContext().getString(R.string.saved), Toast.LENGTH_SHORT).show();
            popUp.dismiss();
            subpopUp.dismiss();
        });
    }

    /**
     * @noinspection ResultOfMethodCallIgnored
     */
    public void saveToCSV(BarcodeModel historylistShare) {
        File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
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
        }
    }

}