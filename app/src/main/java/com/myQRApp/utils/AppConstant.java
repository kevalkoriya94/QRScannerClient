package com.myQRApp.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.myQRApp.App;
import com.myQRApp.R;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.roomdb.myqr.Task;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class AppConstant {
    public static final String SELECTED_CODE_POS = "SELECTED_CODE_POS";
    public static final String SELECTED_CODE_IS_QR = "SELECTED_CODE_IS_QR";
    public static final String WEV_URL = "WEV_URL";
    public static final String WEBVIEW_TITLE = "WEBVIEW_TITLE";
    public static final String IS_FROM_HISTORY = "IS_FROM_HISTORY";
    public static final String IS_FROM_GENERATED_EDIT = "IS_FROM_GENERATED_EDIT";
    public static final String ISFAV = "ISFAV";
    public static final String RENAME_TITLE = "RENAME_TITLE";
    public static final String RENAME_MODEL = "RENAME_MODEL";
    public static final String IS_EDIT_MODEL = "IS_EDIT_MODEL";
    public static final String EDIT_MODEL = "EDIT_MODEL";
    /**
     * @noinspection unused
     */
    public static final int MORE_SHARE_0 = 0;
    /**
     * @noinspection unused
     */
    public static final int MORE_RATE_1 = 1;
    /**
     * @noinspection unused
     */
    public static final int MORE_FEEDBACK_2 = 2;
    /**
     * @noinspection unused
     */
    public static final int MORE_PRIVACY_POLICY_3 = 3;
    /**
     * @noinspection unused
     */
    public static final int SCAN_EFFECT_0 = 0;
    /**
     * @noinspection unused
     */
    public static final int SCAN_VIBRATE_1 = 1;
    /**
     * @noinspection unused
     */
    public static final int SCAN_SOUND_2 = 2;
    /**
     * @noinspection unused
     */
    public static final int OPEN_SITE_3 = 3;
    /**
     * @noinspection unused
     */
    public static final int AUTO_COPY_4 = 4;
    /**
     * @noinspection unused
     */
    public static final int AUTO_PASTE_5 = 5;
    /**
     * @noinspection unused
     */
    public static final String SCAN_EFFECT = "SCAN_EFFECT";
    public static final String SCAN_VIBRATE = "SCAN_VIBRATE";
    public static final String SCAN_SOUND = "SCAN_SOUND";
    public static final String SCAN_COPY = "SCAN_COPY";
    public static final String CAMERALENS = "CAMERALENS";
    public static final String THEME = "THEME";
    public static final String Duplicate = "Duplicate";
    public static final String Batch = "Batch";
    public static final String UAutoFocus = "AUtoFocus";
    public static final String TouchFocus = "TouchFocus";
    public static final String AddScan = "AddScan";
    public static final String checkAuto = "checkAuto";
    public static final String OPEN_SITE = "OPEN_SITE";
    public static final String AUTO_COPY = "AUTO_COPY";
    public static final String AUTO_PASTE = "AUTO_PASTE";
    public static final String IS_FROM_GENERATED_PAST_HISTORY = "IS_FROM_GENERATED_PAST_HISTORY";

    public static final int[] qrCodeIconList = new int[]{
            R.drawable.clipboard_paste,
            R.drawable.icon_weblink,
            R.drawable.icon_plaintext,
            R.drawable.wifi,
            R.drawable.after_calendar,
            R.drawable.contact,
            R.drawable.ic_sms,
            R.drawable.ic_phone,
            R.drawable.email
    };

    public static String[] qrCodeList, BarCodeList, qrCodeSortList;

    public static void initialize(Context context) {
        qrCodeList = new String[]{
                context.getString(R.string.fromClipboard),
                context.getString(R.string.website),
                context.getString(R.string.text),
                context.getString(R.string.wifi),
                context.getString(R.string.event),
                context.getString(R.string.Contact),
                context.getString(R.string.SMS),
                context.getString(R.string.Phone),
                context.getString(R.string.Email)
        };

        BarCodeList = new String[]{
                context.getString(R.string.code_CODE128),
                context.getString(R.string.code_CODE39),
                context.getString(R.string.code_CODE93),
                context.getString(R.string.code_EAN13),
                context.getString(R.string.code_EAN8),
                context.getString(R.string.code_PDF417),
                context.getString(R.string.code_ITF14),
                context.getString(R.string.code_Aztec)
        };

        qrCodeSortList = new String[]{
                context.getString(R.string.fromClipboard),
                context.getString(R.string.website),
                context.getString(R.string.text),
                context.getString(R.string.wifi),
                context.getString(R.string.event),
                context.getString(R.string.Contact),
                context.getString(R.string.SMS),
                context.getString(R.string.Phone),
                context.getString(R.string.Email),
                context.getString(R.string.code_CODE128),
                context.getString(R.string.code_CODE39),
                context.getString(R.string.code_CODE93),
                context.getString(R.string.code_EAN13),
                context.getString(R.string.code_EAN8),
                context.getString(R.string.code_PDF417),
                context.getString(R.string.code_ITF14),
                context.getString(R.string.code_Aztec)
        };
    }


    /**
     * @noinspection unused
     */
    public static final int[] qrCodeIconSortList = new int[]{
            R.drawable.clipboard_paste,
            R.drawable.icon_weblink,
            R.drawable.icon_plaintext,
            R.drawable.wifi,
            R.drawable.after_calendar,
            R.drawable.contact,
            R.drawable.ic_sms,
            R.drawable.ic_phone,
            R.drawable.email,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr,
            R.drawable.codeqr
    };
    /**
     * @noinspection unused
     */


    public static final Boolean[] qrCodeSortLBooleanList = new Boolean[]{
            true, true, true, true,
            true, true, true, true,
            true, true, true, true,
            true, true, true, true
    };
    public static final int COPY    = 0;
    public static final int WEBSITE = 1;
    public static final int TEXT    = 2;
    public static final int WIFI    = 3;
    public static final int EVENT   = 4;
    public static final int CONTACT = 5;
    public static final int SMS     = 6;
    public static final int PHONE   = 7;
    public static final int EMAIL   = 8;

    public static final int CODE128 = 0;
    public static final int CODE39  = 1;
    public static final int CODE93  = 2;
    public static final int EAN13   = 3;
    public static final int EAN8    = 4;
    public static final int PDF417  = 5;
    public static final int ITF14   = 6;
    public static final int AZTEC   = 7;

    public static boolean IS_FROM_GENERATED_EDIT_ = false;
    public static Barcode BarcodeResult;
    public static BarcodeModel BarcodeModelResult;
    public static Task BarcodeTaskResult;
    /**
     * @noinspection unused
     */
    public static boolean isFromScanned = false;
    public static List<Barcode> multiScanList;
    public static ArrayList<BarcodeModel> HISTORY               = new ArrayList<>();
    public static ArrayList<BarcodeModel> HISTORY1              = new ArrayList<>();
    public static ArrayList<BarcodeModel> NNHISTORY             = new ArrayList<>();
    public static ArrayList<BarcodeModel> NewNHISTORY           = new ArrayList<>();
    public static ArrayList<BarcodeModel> NewBarHISTORY         = new ArrayList<>();
    public static ArrayList<BarcodeModel> NewBarCodeHISTORY     = new ArrayList<>();
    public static ArrayList<BarcodeModel> visiNewBarCodeHISTORY = new ArrayList<>();
    /**
     * @noinspection unused
     */
    public static ArrayList<String> strfav;

    public static void showDialog(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    /**
     * @noinspection ResultOfMethodCallIgnored, unused
     */
    static public String saveBitmapToGallery(Context context, Bitmap bmp) {
        Exception e;
        File imageFileName1 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                App.getInstance().getString(R.string.app_name));

        if (!imageFileName1.exists()) {
            imageFileName1.mkdirs();
        }


        File imageFileName = new File(imageFileName1, System.currentTimeMillis() + ".png");

        try {
            FileOutputStream out = new FileOutputStream(imageFileName);
            try {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.flush();
                out.close();

                MediaScannerConnection.scanFile(context,
                        new String[]{imageFileName.toString()}, null,
                        (path, uri) -> {
                            Log.i("ExternalStorage", "Scanned " + path + ":");
                            Log.i("ExternalStorage", "-> uri=" + uri);
                        });

                return imageFileName.toString();
            } catch (Exception e2) {
                return "";
            }
        } catch (Exception e3) {
            return "";
        }
    }

    public static void shareImageWithAllApp(Uri uri, Context context) {
        Intent ShareIntent = new Intent();
        ShareIntent.setAction(Intent.ACTION_SEND);
        ShareIntent.setType("image/*");
//    ShareIntent.putExtra(Intent.EXTRA_TEXT, AppConstant.APP_LINK);
        ShareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(String.valueOf(uri)));
        context.startActivity(Intent.createChooser(ShareIntent, "Share"));
    }

    /**
     * @noinspection ResultOfMethodCallIgnored, unused
     */
    static public String saveBitmapToShare(Bitmap bmp) {
        Exception e;
        File imageFileName1 = new File(App.getInstance().getFilesDir(), "TempSave");
        imageFileName1.mkdirs();
        File imageFileName = new File(imageFileName1, "TempSave.png");

        try {
            FileOutputStream out = new FileOutputStream(imageFileName);
            try {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.flush();
                out.close();
                return imageFileName.toString();
            } catch (Exception e2) {
                return "";
            }
        } catch (Exception e3) {
            return "";
        }
    }

    public static byte[] convertBitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    public static String getDateStr(Date myDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss", Locale.US);
        return dateFormat.format(myDate);
    }

    /**
     * @noinspection unused
     */
    public static String getTimeStr(Date myDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm", Locale.US);
        return dateFormat.format(myDate);
    }

    public static Bitmap convertCompressedByteArrayToBitmap(byte[] src) {
        return BitmapFactory.decodeByteArray(src, 0, src.length);
    }
}
