package com.rvsolution.qrcodegenerator.ui.activity;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.Navigation;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.rvsolution.qrcodegenerator.BuildConfig;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.databinding.ActivityMyScanResultBinding;
import com.rvsolution.qrcodegenerator.roomdb.myqr.Task;
import com.rvsolution.qrcodegenerator.ui.fragment.MyQrFragment;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class MyScanResultActivity extends BaseActivity {
    private Barcode.WiFi wiFiConnectionInfo;
    ActivityMyScanResultBinding binding;
    String currentDateandTime = "";
    Barcode hmsScan;
    private DBHandler dbHandler;
    private Task barcodeModel;
    private boolean isFromGeneratedEdit = false;

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("myscanresult");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("myscanresult");
        super.onCreate(savedInstanceState);
        binding = ActivityMyScanResultBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        dbHandler = new DBHandler(this);

        isFromGeneratedEdit = getIntent().getBooleanExtra(AppConstant.IS_FROM_GENERATED_EDIT, false);
        boolean menu = getIntent().getBooleanExtra("Menu", false);

        binding.tvBack.setText("Back");
        binding.tvBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        if(menu){
            binding.imgMenu.setVisibility(View.VISIBLE);
        }else{
            binding.imgMenu.setVisibility(View.GONE);
        }
        hmsScan = AppConstant.BarcodeResult;

        binding.imgMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(MyScanResultActivity.this, view);
                popupMenu.getMenuInflater().inflate(R.menu.popup_my_qr, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        int itemId = item.getItemId();
                        if (itemId == R.id.item_delete) {
                            dbHandler.deleteCourse(hmsScan.getRawValue());
                        } else if (itemId == R.id.item_share) {
                            Intent intent_12 = new Intent(Intent.ACTION_SEND);
                            String shareBody = binding.tvResultCode.getText().toString();
                            intent_12.setType("text/plain");
                            intent_12.putExtra(Intent.EXTRA_TEXT, shareBody);
                            startActivity(Intent.createChooser(intent_12, "Share"));
                        } else if (itemId == R.id.item_edit) {
                            FragmentManager fragmentManager = getSupportFragmentManager();
                            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                            fragmentTransaction.replace(R.id.frameLayout, new MyQrFragment()).commit();

                            File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                            if (!file_.exists()) {
                                file_.mkdirs();
                            }
                            File fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");
                            try {
                                fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");
                                FileOutputStream stream = new FileOutputStream(fileLocation);
                                stream.write(binding.tvResultCode.getText().toString().getBytes());
                                stream.close();
                                if (fileLocation.exists()) {
                                    Uri uri = FileProvider.getUriForFile(
                                            MyScanResultActivity.this,
                                            BuildConfig.APPLICATION_ID + ".provider",
                                            fileLocation);
                                    Intent intent = new Intent(Intent.ACTION_SEND);
                                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    intent.setType("*/*");
                                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                }

                            } catch (Exception e) {
                                System.out.println(e);
                            }
                        } else if (itemId == R.id.menu_share) {
                            File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                            if (!file_.exists()) {
                                file_.mkdirs();
                            }
                            File fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");
                            try {
                                fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");
                                FileOutputStream stream = new FileOutputStream(fileLocation);
                                stream.write(binding.tvResultCode.getText().toString().getBytes());
                                stream.close();
                                if (fileLocation.exists()) {
                                    Uri uri = FileProvider.getUriForFile(
                                            MyScanResultActivity.this,
                                            BuildConfig.APPLICATION_ID + ".provider",
                                            fileLocation);
                                    Intent intent = new Intent(Intent.ACTION_SEND);
                                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    intent.setType("*/*");
                                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                }

                            } catch (Exception e) {
                                System.out.println(e);
                            }
                        } else if (itemId == R.id.menu_save) {
                            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                            if (!file.exists()) {
                                file.mkdirs();
                            }

                            File fileL = new File(file, "History_" + System.currentTimeMillis() + ".csv");

                            try {
                                FileOutputStream stream = new FileOutputStream(fileL);
                                stream.write(binding.tvResultCode.getText().toString().getBytes());
                                stream.close();
                                Toast.makeText(MyScanResultActivity.this, "Success fully saved.", Toast.LENGTH_SHORT).show();

                            } catch (Exception e) {
                                System.out.println(e);
                            }
                        } else if (itemId == R.id.item_share) {
                            File file_1 = new File(MyScanResultActivity.this.getFilesDir() + File.separator + getResources().getString(R.string.app_name));
                            if (!file_1.exists()) {
                                file_1.mkdirs();
                            }

                            File file_p = new File(file_1.getAbsolutePath(), "History_" + System.currentTimeMillis() + ".txt");
                            try {
                                FileOutputStream stream = new FileOutputStream(file_p);
                                stream.write(binding.tvResultCode.getText().toString().getBytes());
                                stream.close();

                                if (file_p.exists()) {
                                    Uri uri = FileProvider.getUriForFile(
                                            MyScanResultActivity.this,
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
                                e.printStackTrace();
                            }
                        } else if (itemId == R.id.item_save) {
                            File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                            if (!files.exists()) {
                                files.mkdirs();
                            }
                            File filess = new File(files.getAbsolutePath(), "History_" + System.currentTimeMillis() + ".txt");
                            try {
                                FileOutputStream stream = new FileOutputStream(filess);
                                stream.write(binding.tvResultCode.getText().toString().getBytes());
                                stream.close();
                                Toast.makeText(MyScanResultActivity.this, "Success fully saved.", Toast.LENGTH_SHORT).show();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        return true;
                    }
                });
                // Showing the popup menu
                popupMenu.show();
            }
        });

        barcodeModel = AppConstant.BarcodeTaskResult;

        binding.tvEditRename.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (isFromGeneratedEdit) {

                    System.out.println(">>>>>>. AppConstant.IS_FROM_GENERATED_EDIT if : " + AppConstant.IS_FROM_GENERATED_EDIT);
                    Bundle bundle = new Bundle();
                    bundle.putString(AppConstant.RENAME_TITLE, binding.tvTitle.getText().toString());
                    bundle.putSerializable(AppConstant.EDIT_MODEL, barcodeModel);
                    bundle.putBoolean(AppConstant.IS_EDIT_MODEL, true);
                    Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_generate_barcode, bundle);
                } else {
                    System.out.println(">>>>>>. AppConstant.IS_FROM_GENERATED_EDIT else : " + AppConstant.IS_FROM_GENERATED_EDIT);
                    Bundle bundle = new Bundle();
                    bundle.putString(AppConstant.RENAME_TITLE, binding.tvTitle.getText().toString());
                    bundle.putSerializable(AppConstant.RENAME_MODEL, barcodeModel);
                    Toast.makeText(MyScanResultActivity.this, "Rename", Toast.LENGTH_SHORT).show();
                }
            }
        });

        valueFillIn(hmsScan);

        binding.ivFav.setVisibility(View.GONE);


        binding.tvShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());

                String barcodePath = AppConstant.saveBitmapToShare(bitmap);
                Uri uri = FileProvider.getUriForFile(MyScanResultActivity.this, BuildConfig.APPLICATION_ID + ".provider", new File(barcodePath));

                AppConstant.shareImageWithAllApp(uri, MyScanResultActivity.this);
            }
        });

        binding.tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());
                String barcodePath = AppConstant.saveBitmapToGallery(MyScanResultActivity.this,bitmap);
                Toast.makeText(MyScanResultActivity.this, "QRCode saved in gallery!", Toast.LENGTH_SHORT).show();

                Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                File f = new File(barcodePath);
                Uri contentUri = Uri.fromFile(f);
                mediaScanIntent.setData(contentUri);
                sendBroadcast(mediaScanIntent);
            }
        });

    }

    private void valueFillIn(final Barcode hmsScan) {
        boolean isFromHistory = false;
        if (isFromHistory) {
            binding.tvTitle.setText("History");
        }

        binding.llBarcode.setVisibility(View.VISIBLE);

        binding.clDisplay0.setVisibility(View.VISIBLE);

        System.out.println("=====>>>> : hmsScan.getFormat() " + hmsScan.getFormat());
        System.out.println("=====>>>> : hmsScan.getValueType() " + hmsScan.getValueType());
        System.out.println("=====>>>> : hmsScan.getRawValue() " + hmsScan.getRawValue());

        binding.tvResultCode.setText(hmsScan.getRawValue());

        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_COPY)) {
            ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(MyScanResultActivity.this, "Copied to clipboard!");
        }
        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_PASTE)) {

            ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);

            ClipboardManager clipboard = (ClipboardManager) MyScanResultActivity.this.getSystemService(Context.CLIPBOARD_SERVICE);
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
            binding.tvIconName0.setText("Aztec");
            binding.tvTitle.setText("Aztec");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_DATA_MATRIX) {
            binding.tvIconName0.setText("DATAMATRIX");
            binding.tvTitle.setText("DATAMATRIX");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_PDF417) {
            binding.tvIconName0.setText("PDF417");
            binding.tvTitle.setText("PDF417");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_93) {
            binding.tvIconName0.setText("CODE93");
            binding.tvTitle.setText("CODE93");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_39) {
            binding.tvIconName0.setText("CODE39");
            binding.tvTitle.setText("CODE39");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_128) {
            binding.tvIconName0.setText("CODE128");
            binding.tvTitle.setText("CODE128");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {
            binding.tvIconName0.setText("EAN13");
            binding.tvTitle.setText("EAN13");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
            binding.tvIconName0.setText("EAN8");
            binding.tvTitle.setText("EAN8");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_ITF) {
            binding.tvIconName0.setText("ITF14");
            binding.tvTitle.setText("ITF14");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
            binding.tvIconName0.setText("UPCA");
            binding.tvTitle.setText("UPCA");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
            binding.tvIconName0.setText("UPCE");
            binding.tvTitle.setText("UPCE");
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODABAR) {
            binding.tvIconName0.setText("CODABAR");
            binding.tvTitle.setText("CODABAR");
            displayBarcode();

        } else {

            if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                System.out.println("=====>>>> : TYPE_CONTACT_INFO " + hmsScan.getValueType());
                binding.tvTitle.setText("Contact");

                Barcode.ContactInfo contactEvent = hmsScan.getContactInfo();

                if (contactEvent != null) {
                    if (contactEvent.getAddresses().size() > 0) {
                        StringBuilder builder = new StringBuilder();
                        for (int i = 0; i < contactEvent.getAddresses().size(); i++) {
                            builder.append(Arrays.toString(contactEvent.getAddresses().get(i).getAddressLines()));
                            if (i < contactEvent.getUrls().size())
                                builder.append(", ");
                        }

                        String strAdd = builder.toString().replace("[", "").replace("]", "")
                                .replace(",", "");

                        binding.tvResultCode.setText(strAdd);
                    } else {
                        binding.tvResultCode.setVisibility(View.GONE);
                    }

                    if (contactEvent.getName() == null) {
                        binding.tvResultCode2.setVisibility(View.GONE);
                    } else {
                        binding.tvResultCode2.setText(contactEvent.getName().getFormattedName());
                    }

                    if (contactEvent.getOrganization() == null || contactEvent.getOrganization().isEmpty()) {
                        binding.tvResultCode3.setVisibility(View.GONE);
                    } else {
                        binding.tvResultCode3.setText(contactEvent.getOrganization());
                    }

                    if (contactEvent.getPhones().size() > 0) {
                        StringBuilder builder = new StringBuilder();
                        for (int i = 0; i < contactEvent.getPhones().size(); i++) {
                            builder.append(contactEvent.getPhones().get(i).getNumber());
                            if (i < contactEvent.getPhones().size() - 1)
                                builder.append(", ");
                        }
                        binding.tvResultCode4.setText(builder.toString());
                    } else {
                        binding.tvResultCode4.setVisibility(View.GONE);
                    }

                    if (contactEvent.getEmails().size() > 0) {

                        StringBuilder builder = new StringBuilder();
                        for (int i = 0; i < contactEvent.getEmails().size(); i++) {
                            builder.append(contactEvent.getEmails().get(i).getAddress());
                            if (i < contactEvent.getEmails().size() - 1)
                                builder.append(", ");
                        }
                        binding.tvResultCode5.setText(builder.toString());
                    } else {
                        binding.tvResultCode5.setVisibility(View.GONE);
                    }

                    if (contactEvent.getUrls().size() > 0) {
                        StringBuilder builder = new StringBuilder();
                        for (int i = 0; i < contactEvent.getUrls().size(); i++) {
                            builder.append(contactEvent.getUrls().get(i));
                            if (i < contactEvent.getUrls().size() - 1)
                                builder.append(", ");
                        }
                        binding.tvResultCode6.setText(builder.toString());
                    } else {
                        binding.tvResultCode6.setVisibility(View.GONE);
                    }
                }
            }
        }
    }

    private long getTime(Barcode.CalendarDateTime calendarDateTime) {
        Calendar calendar = null;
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
        binding.tvResultCode.setText(hmsScan.getRawValue());
        binding.clDisplay0.setVisibility(View.VISIBLE);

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
                ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(MyScanResultActivity.this, "Copied to clipboard!");
            }
        });
    }

    private void copyResult(ImageView textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(MyScanResultActivity.this, "Copied to clipboard!");
            }
        });
    }

    private void copyResult(TextView textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(MyScanResultActivity.this, "Copied to clipboard!");
            }
        });
    }

    private void copyResult(ConstraintLayout textViewBtn, String msg) {
        textViewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) MyScanResultActivity.this.getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(MyScanResultActivity.this, "Copied to clipboard!");
            }
        });
    }
}
