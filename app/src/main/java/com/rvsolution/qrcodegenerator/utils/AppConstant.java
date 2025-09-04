package com.rvsolution.qrcodegenerator.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.rvsolution.qrcodegenerator.App;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.roomdb.myqr.Task;
//import com.rvsolution.qrcodegenerator.roomdb.barcode.BarcodeModel;
//import com.rvsolution.qrcodegenerator.roomdb.myqr.Task;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AppConstant {
    //    public static final String FILE_PROVIDER_AUTHORITY = BuildConfig.APPLICATION_ID + ".provider";
    public static final String SELECTED_CODE_POS = "SELECTED_CODE_POS";
    public static final String SELECTED_CODE_IS_QR = "SELECTED_CODE_IS_QR";
    public static final String WEV_URL = "WEV_URL";
    public static final String WEBVIEW_TITLE = "WEBVIEW_TITLE";
    public static final String IS_FROM_HISTORY = "IS_FROM_HISTORY";
    public static final String IS_FROM_GENERATED_EDIT = "IS_FROM_GENERATED_EDIT";
    public static boolean IS_FROM_GENERATED_EDIT_ = false;
    public static final String ISFAV = "ISFAV";
    public static final String RENAME_TITLE = "RENAME_TITLE";
    public static final String RENAME_MODEL = "RENAME_MODEL";
    public static final String IS_EDIT_MODEL = "IS_EDIT_MODEL";
    public static final String EDIT_MODEL = "EDIT_MODEL";
    public static final int MORE_SHARE_0 = 0;
    public static final int MORE_RATE_1 = 1;
    public static final int MORE_FEEDBACK_2 = 2;
    public static final int MORE_PRIVACY_POLICY_3 = 3;
    public static final int SCAN_EFFECT_0 = 0;
    public static final int SCAN_VIBRATE_1 = 1;
    public static final int SCAN_SOUND_2 = 2;
    public static final int OPEN_SITE_3 = 3;
    public static final int AUTO_COPY_4 = 4;
    public static final int AUTO_PASTE_5 = 5;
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
    public static Barcode BarcodeResult;
    public static BarcodeModel BarcodeModelResult;
    public static Task BarcodeTaskResult;
    public static boolean isFromScanned = false;
    public static List<Barcode> multiScanList;
    public static ArrayList<BarcodeModel> HISTORY=  new ArrayList<>();
    public static ArrayList<BarcodeModel> HISTORY1=  new ArrayList<>();
    public static ArrayList<BarcodeModel> NNHISTORY=  new ArrayList<>();
    public static ArrayList<BarcodeModel> NewNHISTORY=  new ArrayList<>();
    public static ArrayList<BarcodeModel> NewBarHISTORY=  new ArrayList<>();
    public static ArrayList<BarcodeModel> NewBarCodeHISTORY =  new ArrayList<>();
    public static ArrayList<BarcodeModel> visiNewBarCodeHISTORY=  new ArrayList<>();
    //    public static List<BarcodeModel> barcodeModels;
//    public static List<BarcodeModel> listbarcodeModels;
    public static final String[] qrCodeList = new String[]{"Content from clipboard", "Website", "Text", "Wifi", "Event", "Contact", "SMS", "Phone", "Email"};
    public static final int[] qrCodeIconList = new int[]{R.drawable.clipboard_paste, R.drawable.icon_weblink, R.drawable.icon_plaintext, R.drawable.wifi, R.drawable.after_calendar, R.drawable.contact,
            R.drawable.ic_sms, R.drawable.ic_phone, R.drawable.email};
    public static final String[] BarCodeList = new String[]{"Code128", "Code39", "Code93",
            "EAN13", "EAN8", "PDF417", "ITF14", "Aztec"};


    public static final int[] qrCodeIconSortList = new int[]{R.drawable.clipboard_paste, R.drawable.icon_weblink, R.drawable.icon_plaintext, R.drawable.wifi, R.drawable.after_calendar, R.drawable.contact,
            R.drawable.ic_sms, R.drawable.ic_phone, R.drawable.email, R.drawable.codeqr, R.drawable.codeqr, R.drawable.codeqr, R.drawable.codeqr, R.drawable.codeqr,
            R.drawable.codeqr, R.drawable.codeqr, R.drawable.codeqr};

    public static ArrayList<String> strfav;

    public static final String[] qrCodeSortList = new String[]{"Content from clipboard", "Website", "Text", "Wifi", "Event",
            "Contact", "SMS", "Phone", "Email", "Code128", "Code39", "Code93",
            "EAN13", "EAN8", "PDF417", "ITF14", "Aztec"};


    public static final Boolean[] qrCodeSortLBooleanList = new Boolean[]{true, true
            , true, true
            , true, true, true, true, true, true, true
            , true, true, true, true, true};


    public static final int WEBSITE = 1;
    public static final int COPY = 0;
    public static final int TEXT = 2;
    public static final int WIFI = 3;
    public static final int EVENT = 4;
    public static final int CONTACT = 5;
    public static final int SMS = 6;
    public static final int PHONE = 7;
    public static final int EMAIL = 8;
    public static final int CODE128 = 0;
    public static final int CODE39 = 1;
    public static final int CODE93 = 2;
    public static final int EAN13 = 3;
    public static final int EAN8 = 4;
    public static final int PDF417 = 5;
    public static final int ITF14 = 6;
    public static final int AZTEC = 7;

    public static void showDialog(Context context, String msg) {

        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();

//        new AlertDialog.Builder(context).setMessage(msg).setPositiveButton("OK", new DialogInterface.OnClickListener() {
//            @Override
//            public void onClick(DialogInterface dialogInterface, int i) {
//                dialogInterface.dismiss();
//            }
//        }).show();
    }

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
                        new MediaScannerConnection.OnScanCompletedListener() {
                            public void onScanCompleted(String path, Uri uri) {
                                Log.i("ExternalStorage", "Scanned " + path + ":");
                                Log.i("ExternalStorage", "-> uri=" + uri);
                            }
                        });

                return imageFileName.toString();
            } catch (Exception e2) {
                e = e2;
                e.printStackTrace();
                return "";
            }
        } catch (Exception e3) {
            e = e3;
            e.printStackTrace();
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
                e = e2;
                e.printStackTrace();
                return "";
            }
        } catch (Exception e3) {
            e = e3;
            e.printStackTrace();
            return "";
        }
    }

    public static byte[] convertBitmapToByteArray(Bitmap bitmap) {
//        ByteBuffer byteBuffer = ByteBuffer.allocate(bitmap.getByteCount());
//        bitmap.copyPixelsToBuffer(byteBuffer);
//        byteBuffer.rewind();
//        return byteBuffer.array();


//        Bitmap bmp = intent.getExtras().get("data");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
//        bmp.recycle();
        return byteArray;
    }

    public static String getDateStr(Date myDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");
        return dateFormat.format(myDate);
    }

    public static String getTimeStr(Date myDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm");
        return dateFormat.format(myDate);
    }

    public static Bitmap convertCompressedByteArrayToBitmap(byte[] src) {
        return BitmapFactory.decodeByteArray(src, 0, src.length);
//        Bitmap  bitmap = BitmapFactory.decodeByteArray(blob, 0, blob.length);
    }


    public static String getBarcodeType(int resultType) {
        if (resultType == Barcode.FORMAT_AZTEC) {
            return "Aztec";

//        } else if (hmsScan.getValueType() == HmsScan.DATAMATRIX_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_DATA_MATRIX) {
            return "DATAMATRIX";

//        } else if (hmsScan.getValueType() == HmsScan.PDF417_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_PDF417) {
            return "PDF417";

//        } else if (hmsScan.getValueType() == HmsScan.CODE93_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_CODE_93) {
            return "CODE-93";

//        } else if (hmsScan.getValueType() == HmsScan.CODE39_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_CODE_39) {
            return "CODE-39";

//        } else if (hmsScan.getValueType() == HmsScan.CODE128_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_CODE_128) {
            return "CODE-128";

//        } else if (hmsScan.getValueType() == HmsScan.EAN13_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_EAN_13) {
            return "EAN-13";

//        } else if (hmsScan.getValueType() == HmsScan.EAN8_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_EAN_8) {
            return "EAN-8";

//        } else if (hmsScan.getValueType() == HmsScan.ITF14_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_ITF) {
            return "ITF";

//        } else if (hmsScan.getValueType() == HmsScan.UPCCODE_A_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_UPC_A) {
            return "UPCA";

//        } else if (hmsScan.getValueType() == HmsScan.UPCCODE_E_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_UPC_E) {
            return "UPCE";

//        } else if (hmsScan.getValueType() == HmsScan.CODABAR_SCAN_TYPE) {
        } else if (resultType == Barcode.FORMAT_CODABAR) {
            return "CODABAR";


        } else {
            return "";
        }
    }

    public static boolean isNetworkConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected();
    }

    public static void openAppRating(Context context) {
        // you can also use BuildConfig.APPLICATION_ID
        String appId = context.getPackageName();
        Intent rateIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + appId));
        boolean marketFound = false;

        // find all applications able to handle our rateIntent
        final List<ResolveInfo> otherApps = context.getPackageManager()
                .queryIntentActivities(rateIntent, 0);
        for (ResolveInfo otherApp : otherApps) {
            // look for Google Play application
            if (otherApp.activityInfo.applicationInfo.packageName
                    .equals("com.android.vending")) {

                ActivityInfo otherAppActivity = otherApp.activityInfo;
                ComponentName componentName = new ComponentName(
                        otherAppActivity.applicationInfo.packageName,
                        otherAppActivity.name
                );
                // make sure it does NOT open in the stack of your activity
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                // task reparenting if needed
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                // if the Google Play was already open in a search result
                //  this make sure it still go to the app page you requested
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                // this make sure only the Google Play app is allowed to
                // intercept the intent
                rateIntent.setComponent(componentName);
                context.startActivity(rateIntent);
                marketFound = true;
                break;

            }
        }

        // if GP not present on device, open web browser
        if (!marketFound) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + appId));
            context.startActivity(webIntent);
        }
    }
}
