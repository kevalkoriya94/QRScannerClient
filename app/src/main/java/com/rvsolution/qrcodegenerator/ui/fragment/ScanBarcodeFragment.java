package com.rvsolution.qrcodegenerator.ui.fragment;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.util.Log;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.rvsolution.qrcodegenerator.BarcodeScannerProcessor;
import com.rvsolution.qrcodegenerator.MainActivity;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.databinding.FragmentScanBarcodeBinding;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.MyPreferences;
import com.rvsolution.qrcodegenerator.utils.SpUtil;
import com.rvsolution.qrcodegenerator.utils.VisionImageProcessor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ScanBarcodeFragment extends Fragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener, BarcodeScannerProcessor.InterfaceScanResult {
    private static final String TAG = "CameraXLivePreview";
    private DBHandler dbHandler;
    int count = 0;
    private static final String BARCODE_SCANNING = "Barcode Scanning";
    private static final String STATE_SELECTED_MODEL = "selected_model";
    private static final int PICK_IMAGE = 222;

    public static ProcessCameraProvider cameraProvider;
    @Nullable
    private Preview previewUseCase;
    @Nullable
    private ImageAnalysis analysisUseCase;
    @Nullable
    private VisionImageProcessor imageProcessor;
    private boolean needUpdateGraphicOverlayImageSourceInfo;

    public static int lensFacing;
    private CameraSelector cameraSelector;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    ObjectAnimator animator;
    public static List<Barcode> multiScanList = new ArrayList<>();
    public static FragmentScanBarcodeBinding fbinding;
    private int seekbarProgress;

    private Camera camera;
    private Bitmap bmp;
    protected Configuration mPrevConfig;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ((BaseActivity) requireActivity()).setCustomTheme("scanbar");
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

    }

    @Override
    public void onCodeScanned(List<Barcode> barcodes) {
        if (barcodes.isEmpty()) {
            Log.v("MANUAL_TESTING_LOG", "No barcode has been detected");
        } else {
            if (new MyPreferences(requireContext()).isIsbatchMode()) {
                if (barcodes.get(0) != null) {
                    fbinding.constUrl.setVisibility(View.VISIBLE);
                    fbinding.tvMultiScanCount.setVisibility(View.VISIBLE);
                    fbinding.constUrl.setVisibility(View.VISIBLE);
                    AppConstant.BarcodeResult = barcodes.get(0);
                    AppConstant.multiScanList.add(barcodes.get(0));
                    boolean isExist = false;

                    System.out.println("Barcode result : " + 12456 + " {{{-}}} " + barcodes.get(0).getRawValue());

                    if (barcodes.get(0).getRawValue() != null) {
                        if (multiScanList.size() > 0) {
                            for (int j = 0; j < multiScanList.size(); j++) {
                                if (multiScanList.get(j).getRawValue() != null) {
                                    if (barcodes.get(0).getRawValue().equalsIgnoreCase(multiScanList.get(j).getRawValue())) {
                                        isExist = true;
                                        break;
                                    } else {
                                        isExist = false;
                                    }
                                }
                            }
                            if (!isExist) {
                                multiScanList.add(barcodes.get(0));
                                Barcode barcode = barcodes.get(0);
                                System.out.println("====Barcode result : " + " {{{-}}} " + barcode.getRawValue());
                                fbinding.tvMultiScanCount.setText(String.valueOf(multiScanList.size()));
                                fbinding.txtScanResult.setText(barcode.getRawValue());
                                insertBarcode(barcodes.get(0));
                                Log.e("TAG", "onCodeScanned:1 " + barcodes.get(0).getRawValue());
                                Log.e("TAG", "onCodeScanned:2 " + barcodes.get(0).getFormat());
                                Bitmap barcodeBitmap = null;
                                try {
                                    barcodeBitmap = CreateImage(barcodes.get(0).getRawValue(), barcodes.get(0).getFormat());
                                } catch (WriterException e) {
                                    throw new RuntimeException(e);
                                }
                                String BarcodeTypeName, BarcodeSortName;

                                if (barcodes.get(0).getFormat() == Barcode.FORMAT_QR_CODE) {
                                    switch (barcodes.get(0).getValueType()) {
                                        case Barcode.TYPE_URL:
                                            BarcodeTypeName = "Website";
                                            BarcodeSortName = "Website";
                                            break;
                                        case Barcode.TYPE_TEXT:
                                            BarcodeTypeName = "Text";
                                            BarcodeSortName = "Text";
                                            break;
                                        case Barcode.TYPE_WIFI:
                                            BarcodeTypeName = "Wifi";
                                            BarcodeSortName = "Wifi";
                                            break;
                                        case Barcode.TYPE_CALENDAR_EVENT:
                                            BarcodeTypeName = "Event";
                                            BarcodeSortName = "Event";
                                            break;
                                        case Barcode.TYPE_CONTACT_INFO:
                                            BarcodeTypeName = "Contact";
                                            BarcodeSortName = "Contact";
                                            break;
                                        case Barcode.TYPE_SMS:
                                            BarcodeTypeName = "SMS";
                                            BarcodeSortName = "SMS";
                                            break;
                                        case Barcode.TYPE_PHONE:
                                            BarcodeTypeName = "Phone";
                                            BarcodeSortName = "Phone";
                                            break;
                                        case Barcode.TYPE_EMAIL:
                                            BarcodeTypeName = "Email";
                                            BarcodeSortName = "Email";
                                            break;
                                        default:
                                            BarcodeTypeName = "Text";
                                            BarcodeSortName = "Text";
                                            break;
                                    }
                                } else {
                                    switch (barcodes.get(0).getFormat()) {
                                        case Barcode.FORMAT_CODE_128:
                                            BarcodeTypeName = "Code128";
                                            BarcodeSortName = "Code128";
                                            break;
                                        case Barcode.FORMAT_CODE_93:
                                            BarcodeTypeName = "Code93";
                                            BarcodeSortName = "Code93";
                                            break;
                                        case Barcode.FORMAT_CODE_39:
                                            BarcodeTypeName = "Code39";
                                            BarcodeSortName = "Code39";
                                            break;
                                        case Barcode.FORMAT_EAN_13:
                                            BarcodeTypeName = "EAN13";
                                            BarcodeSortName = "EAN13";
                                            break;
                                        case Barcode.FORMAT_EAN_8:
                                            BarcodeTypeName = "EAN8";
                                            BarcodeSortName = "EAN8";
                                            break;
                                        case Barcode.FORMAT_PDF417:
                                            BarcodeTypeName = ("PDF417");
                                            BarcodeSortName = ("PDF417");
                                            break;
                                        case Barcode.FORMAT_ITF:
                                            BarcodeTypeName = ("ITF14");
                                            BarcodeSortName = ("ITF14");
                                            break;
                                        case Barcode.FORMAT_AZTEC:
                                            BarcodeTypeName = ("AZTEC");
                                            BarcodeSortName = ("AZTEC");
                                            break;
                                        default:
                                            BarcodeTypeName = ("Text");
                                            BarcodeSortName = ("Text");
                                            break;
                                    }
                                }
                                Date currentTime = Calendar.getInstance().getTime();


                                dbHandler = new DBHandler(requireContext());

                                Bitmap finalBarcodeBitmap = barcodeBitmap;
                                class AsyncCaller extends AsyncTask<Void, Void, Void> {
                                    @Override
                                    protected Void doInBackground(Void... voids) {

                                        dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap),
                                                barcodes.get(0).getRawValue(), BarcodeTypeName,
                                                BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(),
                                                currentTime, true, false);

                                        fbinding.seekBarZoom.setProgress(0);


                                        return null;
                                    }

                                    @Override
                                    protected void onPostExecute(Void unused) {
                                        super.onPostExecute(unused);


                                    }
                                }
                                System.out.println("==========HELLOPost---");

                                if (!SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                                    if (!dbHandler.addNewDuplicate(barcodes.get(0).getRawValue())) {
                                        dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                    }
                                } else {
                                    new AsyncCaller().execute();
                                }

                            } else {
                                System.out.println("====BarcodeREELSE: ");
                            }
                        } else {
                            multiScanList.add(barcodes.get(0));
                            Barcode barcode = barcodes.get(0);
                            System.out.println("======Barcodeelse : " + 0 + " ->><< " + barcode.getRawValue());
                            fbinding.tvMultiScanCount.setText(String.valueOf(multiScanList.size()));
                            fbinding.txtScanResult.setText(barcode.getRawValue());
                            insertBarcode(barcodes.get(0));
                            Bitmap barcodeBitmap = null;
                            try {
                                barcodeBitmap = CreateImage(barcodes.get(0).getRawValue(), barcodes.get(0).getFormat());
                            } catch (WriterException e) {
                                throw new RuntimeException(e);
                            }
                            String BarcodeTypeName, BarcodeSortName;

                            if (barcodes.get(0).getFormat() == Barcode.FORMAT_QR_CODE) {

                                switch (barcodes.get(0).getValueType()) {
                                    case Barcode.TYPE_URL:
                                        BarcodeTypeName = "Website";
                                        BarcodeSortName = "Website";
                                        break;
                                    case Barcode.TYPE_TEXT:
                                        BarcodeTypeName = "Text";
                                        BarcodeSortName = "Text";
                                        break;
                                    case Barcode.TYPE_WIFI:
                                        BarcodeTypeName = "Wifi";
                                        BarcodeSortName = "Wifi";
                                        break;
                                    case Barcode.TYPE_CALENDAR_EVENT:
                                        BarcodeTypeName = "Event";
                                        BarcodeSortName = "Event";
                                        break;
                                    case Barcode.TYPE_CONTACT_INFO:
                                        BarcodeTypeName = "Contact";
                                        BarcodeSortName = "Contact";
                                        break;
                                    case Barcode.TYPE_SMS:
                                        BarcodeTypeName = "SMS";
                                        BarcodeSortName = "SMS";
                                        break;
                                    case Barcode.TYPE_PHONE:
                                        BarcodeTypeName = "Phone";
                                        BarcodeSortName = "Phone";
                                        break;
                                    case Barcode.TYPE_EMAIL:
                                        BarcodeTypeName = "Email";
                                        BarcodeSortName = "Email";
                                        break;
                                    default:
                                        BarcodeTypeName = "Text";
                                        BarcodeSortName = "Text";
                                        break;
                                }
                            } else {
                                switch (barcodes.get(0).getFormat()) {
                                    case Barcode.FORMAT_CODE_128:
                                        BarcodeTypeName = "Code128";
                                        BarcodeSortName = "Code128";
                                        break;
                                    case Barcode.FORMAT_CODE_93:
                                        BarcodeTypeName = "Code93";
                                        BarcodeSortName = "Code93";
                                        break;
                                    case Barcode.FORMAT_CODE_39:
                                        BarcodeTypeName = "Code39";
                                        BarcodeSortName = "Code39";
                                        break;
                                    case Barcode.FORMAT_EAN_13:
                                        BarcodeTypeName = "EAN13";
                                        BarcodeSortName = "EAN13";
                                        break;
                                    case Barcode.FORMAT_EAN_8:
                                        BarcodeTypeName = "EAN8";
                                        BarcodeSortName = "EAN8";
                                        break;
                                    case Barcode.FORMAT_PDF417:
                                        BarcodeTypeName = ("PDF417");
                                        BarcodeSortName = ("PDF417");
                                        break;
                                    case Barcode.FORMAT_ITF:
                                        BarcodeTypeName = ("ITF14");
                                        BarcodeSortName = ("ITF14");
                                        break;
                                    case Barcode.FORMAT_AZTEC:
                                        BarcodeTypeName = ("AZTEC");
                                        BarcodeSortName = ("AZTEC");
                                        break;
                                    default:
                                        BarcodeTypeName = ("Text");
                                        BarcodeSortName = ("Text");
                                        break;
                                }
                            }
                            Date currentTime = Calendar.getInstance().getTime();

                            dbHandler = new DBHandler(requireContext());

                            Bitmap finalBarcodeBitmap = barcodeBitmap;
                            class AsyncCaller extends AsyncTask<Void, Void, Void> {
                                @Override
                                protected Void doInBackground(Void... voids) {
                                    dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                    fbinding.seekBarZoom.setProgress(0);
                                    return null;
                                }

                                @Override
                                protected void onPostExecute(Void unused) {
                                    super.onPostExecute(unused);
                                }
                            }
                            System.out.println("==========HELLOPost12");

                            if (!SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                                if (!dbHandler.addNewDuplicate(barcodes.get(0).getRawValue())) {
                                    dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                }
                            } else {
                                new AsyncCaller().execute();
                            }

                        }
                    }
                    dispalyData(barcodes.get(0));
                }
            } else {
                if (barcodes.get(0) != null) {
                    if (barcodes.get(0).getRawValue() != null) {
                        if (imageProcessor != null) {
                            imageProcessor.stop();

                            Bundle bundle = new Bundle();
                            AppConstant.BarcodeResult = barcodes.get(0);
                            insertBarcode(barcodes.get(0));
                            Bitmap barcodeBitmap;
                            try {
                                if (barcodes.get(0).getRawValue() != null) {
                                    barcodeBitmap = CreateImage(barcodes.get(0).getRawValue(), barcodes.get(0).getFormat());

                                    String BarcodeTypeName, BarcodeSortName;

                                    if (barcodes.get(0).getFormat() == Barcode.FORMAT_QR_CODE) {

                                        switch (barcodes.get(0).getValueType()) {
                                            case Barcode.TYPE_URL:
                                                BarcodeTypeName = "Website";
                                                BarcodeSortName = "Website";
                                                break;
                                            case Barcode.TYPE_TEXT:
                                                BarcodeTypeName = "Text";
                                                BarcodeSortName = "Text";
                                                break;
                                            case Barcode.TYPE_WIFI:
                                                BarcodeTypeName = "Wifi";
                                                BarcodeSortName = "Wifi";
                                                break;
                                            case Barcode.TYPE_CALENDAR_EVENT:
                                                BarcodeTypeName = "Event";
                                                BarcodeSortName = "Event";
                                                break;
                                            case Barcode.TYPE_CONTACT_INFO:
                                                BarcodeTypeName = "Contact";
                                                BarcodeSortName = "Contact";
                                                break;
                                            case Barcode.TYPE_SMS:
                                                BarcodeTypeName = "SMS";
                                                BarcodeSortName = "SMS";
                                                break;
                                            case Barcode.TYPE_PHONE:
                                                BarcodeTypeName = "Phone";
                                                BarcodeSortName = "Phone";
                                                break;
                                            case Barcode.TYPE_EMAIL:
                                                BarcodeTypeName = "Email";
                                                BarcodeSortName = "Email";
                                                break;
                                            default:
                                                BarcodeTypeName = "Text";
                                                BarcodeSortName = "Text";
                                                break;
                                        }
                                    } else {
                                        switch (barcodes.get(0).getFormat()) {
                                            case Barcode.FORMAT_CODE_128:
                                                BarcodeTypeName = "Code128";
                                                BarcodeSortName = "Code128";
                                                break;
                                            case Barcode.FORMAT_CODE_93:
                                                BarcodeTypeName = "Code93";
                                                BarcodeSortName = "Code93";
                                                break;
                                            case Barcode.FORMAT_CODE_39:
                                                BarcodeTypeName = "Code39";
                                                BarcodeSortName = "Code39";
                                                break;
                                            case Barcode.FORMAT_EAN_13:
                                                BarcodeTypeName = "EAN13";
                                                BarcodeSortName = "EAN13";
                                                break;
                                            case Barcode.FORMAT_EAN_8:
                                                BarcodeTypeName = "EAN8";
                                                BarcodeSortName = "EAN8";
                                                break;
                                            case Barcode.FORMAT_PDF417:
                                                BarcodeTypeName = ("PDF417");
                                                BarcodeSortName = ("PDF417");
                                                break;
                                            case Barcode.FORMAT_ITF:
                                                BarcodeTypeName = ("ITF14");
                                                BarcodeSortName = ("ITF14");
                                                break;
                                            case Barcode.FORMAT_AZTEC:
                                                BarcodeTypeName = ("AZTEC");
                                                BarcodeSortName = ("AZTEC");
                                                break;
                                            default:
                                                BarcodeTypeName = ("Text");
                                                BarcodeSortName = ("Text");
                                                break;
                                        }
                                    }
                                    Date currentTime = Calendar.getInstance().getTime();

                                    dbHandler = new DBHandler(requireContext());

                                    Bitmap finalBarcodeBitmap = barcodeBitmap;
                                    class AsyncCaller extends AsyncTask<Void, Void, Void> {
                                        @Override
                                        protected Void doInBackground(Void... voids) {
                                            System.out.println("==========count: " + count);

                                            if (count == 0) {

                                                dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                                count++;


                                            }
                                            fbinding.seekBarZoom.setProgress(0);


                                            return null;
                                        }

                                        @Override
                                        protected void onPostExecute(Void unused) {
                                            super.onPostExecute(unused);
                                            count = 0;
//                                startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                            Log.e("TAG", "onPostExecute: 1");
                                            MainActivity.i = 7;
                                            Fragment fragment = null;
                                            Class fragmentClass;
                                            fragmentClass = ScanResult1Fragment.class;
                                            try {
                                                fragment = (Fragment) fragmentClass.newInstance();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }

                                            FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                    .commit();
                                        }
                                    }
                                    System.out.println("==========HELLO1111");
                                    System.out.println("==========DUPLICATE: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate));

                                    if (!SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                                        try {
                                            if (!dbHandler.addNewDuplicate(barcodes.get(0).getRawValue())) {
                                                dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                                count++;
                                                //                                startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                                MainActivity.i = 7;
                                                Fragment fragment = null;
                                                Class fragmentClass;
                                                Log.e("TAG", "onPostExecute: 2");
                                                fragmentClass = ScanResult1Fragment.class;
                                                try {
                                                    fragment = (Fragment) fragmentClass.newInstance();
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }

                                                FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                        .commit();
                                            } else {
                                                //                                startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                                MainActivity.i = 7;
                                                Fragment fragment = null;
                                                Class fragmentClass;
                                                Log.e("TAG", "onPostExecute: 6");
                                                fragmentClass = ScanResult1Fragment.class;
                                                try {
                                                    fragment = (Fragment) fragmentClass.newInstance();
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }

                                                FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                        .commit();
                                            }
                                        } catch (Exception e) {
                                        }
                                    } else {
                                        System.out.println("==========couASSS: " + SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate));
                                        new AsyncCaller().execute();
                                    }
                                }

                            } catch (Exception e) {
                            }
//                        barcodeViewModel.insert(model);
                            System.out.println("Barcode result 0 >> : " + barcodes.get(0).getRawValue());
                            System.out.println(">>>>>>Barcode result 0 >> : " + barcodes.get(0).getRawValue());
                        }
                    }
                }
            }
        }


    }

    private void dispalyData(Barcode barcode) {

        System.out.println("========HELLOBARCODE: " + barcode);

        if (barcode.getFormat() == Barcode.FORMAT_QR_CODE) {
            if (barcode.getValueType() == Barcode.TYPE_TEXT) {
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_plaintext);
                fbinding.txtTitle.setText("Text");
            } else if (barcode.getValueType() == Barcode.TYPE_CALENDAR_EVENT) {
                fbinding.txtTitle.setText("Event");

                fbinding.ivScanIcon.setImageResource(R.drawable.icon_calendar);
            } else if (barcode.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                fbinding.txtTitle.setText("Contact");

                fbinding.ivScanIcon.setImageResource(R.drawable.icon_contact);
            } else if (barcode.getValueType() == Barcode.TYPE_EMAIL) {
                fbinding.txtTitle.setText("Email");

                fbinding.ivScanIcon.setImageResource(R.drawable.icon_email);
            } else if (barcode.getValueType() == Barcode.TYPE_PHONE) {
                fbinding.txtTitle.setText("Phone");

                fbinding.ivScanIcon.setImageResource(R.drawable.icon_phone);
            } else if (barcode.getValueType() == Barcode.TYPE_SMS) {
                fbinding.txtTitle.setText("SMS");

                fbinding.ivScanIcon.setImageResource(R.drawable.icon_sms);
            } else if (barcode.getValueType() == Barcode.TYPE_WIFI) {
                fbinding.txtTitle.setText("Wifi");
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_connect);
            } else if (barcode.getValueType() == Barcode.TYPE_URL) {
                fbinding.txtTitle.setText("URL");
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_weblink);
            } else if (barcode.getValueType() == Barcode.TYPE_GEO) {
                fbinding.txtTitle.setText("Location");
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_location);
            } else if (barcode.getValueType() == Barcode.TYPE_ISBN) {
                fbinding.txtTitle.setText("ISBN");
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_isbn);
            } else if (barcode.getValueType() == Barcode.TYPE_PRODUCT) {
                fbinding.txtTitle.setText("Product");
                fbinding.ivScanIcon.setImageResource(R.drawable.icon_product);
            }

        }
    }


    void vibrate() {
        Vibrator v = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
// Vibrate for 500 milliseconds
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            //deprecated in API 26
            v.vibrate(100);
        }
    }

    void insertBarcode(Barcode barcode) {
        if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_VIBRATE)) {
            vibrate();
        }
        if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_SOUND)) {
            playSound();
        }


        BarcodeModel model = new BarcodeModel();

        model.setScanned(true);
        model.setNotes("");

        if (barcode.getFormat() == Barcode.FORMAT_QR_CODE) {

            switch (barcode.getValueType()) {
                case Barcode.TYPE_URL:
                    model.setBarcodeTypeName("Website");
                    model.setBarcodeSortName("Website");
                    break;
                case Barcode.TYPE_TEXT:
                    model.setBarcodeTypeName("Text");
                    model.setBarcodeSortName("Text");
                    break;
                case Barcode.TYPE_WIFI:
                    model.setBarcodeTypeName("Wifi");
                    model.setBarcodeSortName("Wifi");
                    break;
                case Barcode.TYPE_CALENDAR_EVENT:
                    model.setBarcodeTypeName("Event");
                    model.setBarcodeSortName("Event");
                    break;
                case Barcode.TYPE_CONTACT_INFO:
                    model.setBarcodeTypeName("Contact");
                    model.setBarcodeSortName("Contact");
                    break;
                case Barcode.TYPE_SMS:
                    model.setBarcodeTypeName("SMS");
                    model.setBarcodeSortName("SMS");
                    break;
                case Barcode.TYPE_PHONE:
                    model.setBarcodeTypeName("Phone");
                    model.setBarcodeSortName("Phone");
                    break;
                case Barcode.TYPE_EMAIL:
                    model.setBarcodeTypeName("Email");
                    model.setBarcodeSortName("Email");
                    break;
                default:
                    model.setBarcodeTypeName("Text");
                    model.setBarcodeSortName("Text");
                    break;
            }
        } else {
            switch (barcode.getFormat()) {
                case Barcode.FORMAT_CODE_128:
                    model.setBarcodeTypeName("Code128");
                    model.setBarcodeSortName("Code128");
                    break;
                case Barcode.FORMAT_CODE_93:
                    model.setBarcodeTypeName("Code93");
                    model.setBarcodeSortName("Code93");
                    break;
                case Barcode.FORMAT_CODE_39:
                    model.setBarcodeTypeName("Code39");
                    model.setBarcodeSortName("Code39");
                    break;
                case Barcode.FORMAT_EAN_13:
                    model.setBarcodeTypeName("EAN13");
                    model.setBarcodeSortName("EAN13");
                    break;
                case Barcode.FORMAT_EAN_8:
                    model.setBarcodeTypeName("EAN8");
                    model.setBarcodeSortName("EAN8");
                    break;
                case Barcode.FORMAT_PDF417:
                    model.setBarcodeTypeName("PDF417");
                    model.setBarcodeSortName("PDF417");

                    break;
                case Barcode.FORMAT_ITF:
                    model.setBarcodeTypeName("ITF14");
                    model.setBarcodeSortName("ITF14");
                    break;
                case Barcode.FORMAT_AZTEC:
                    model.setBarcodeTypeName("AZTEC");
                    model.setBarcodeSortName("AZTEC");
                    break;
                default:
                    model.setBarcodeTypeName("Text");
                    model.setBarcodeSortName("Text");
                    break;
            }
        }

        model.setResultFormat(barcode.getFormat());
        model.setResultType(barcode.getValueType());
        model.setResultValue(barcode.getRawValue());
        model.setFav(false);
        Date currentTime = Calendar.getInstance().getTime();
        System.out.println(">>>>>>>>>: " + currentTime);
        model.setScanDate(currentTime);
        Log.e(TAG, "insertBarcode: " + barcode.getRawValue());
        try {
            if (barcode.getRawValue() != null) {
                Bitmap barcodeBitmap = CreateImage(barcode.getRawValue(), barcode.getFormat());
                model.setImage(AppConstant.convertBitmapToByteArray(barcodeBitmap));

                if (SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.TouchFocus)) {
                }
//        AppConstant.BarcodeTaskResult = null;
                AppConstant.BarcodeResult = barcode;
                AppConstant.BarcodeModelResult = model;
                AppConstant.isFromScanned = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void playSound() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                MediaPlayer player = MediaPlayer.create(requireContext(), R.raw.zxl_beep);
                player.start();
            }
        }, 100);
    }

    public ScanBarcodeFragment() {
        // Required empty public constructor
    }

    public static ScanBarcodeFragment newInstance(String param1, String param2) {
        ScanBarcodeFragment fragment = new ScanBarcodeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String mParam1 = getArguments().getString(ARG_PARAM1);
            String mParam2 = getArguments().getString(ARG_PARAM2);

            byte[] byteArray = getArguments().getByteArray("image");
            bmp = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);

        }
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("scanbar");
        fbinding = FragmentScanBarcodeBinding.inflate(inflater, container, false);

        multiScanList = new ArrayList<>();
        AppConstant.multiScanList = new ArrayList<>();

        animator = null;


        lensFacing = (int) SpUtil.getInstance().getInt(AppConstant.CAMERALENS, 1);
        System.out.println(">>>>>>>>>>>>LEN:: " + lensFacing);
        if (lensFacing == 0) {
            lensFacing = CameraSelector.LENS_FACING_FRONT;
        } else {
            lensFacing = CameraSelector.LENS_FACING_BACK;
        }

        ViewTreeObserver vto = fbinding.previewView.getViewTreeObserver();
        vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {

                fbinding.previewView.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
                    fbinding.previewView.getViewTreeObserver().removeGlobalOnLayoutListener(this);

                } else {
                    fbinding.previewView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }

                Animation myFadeInAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.tween);
                fbinding.scannerBar.startAnimation(myFadeInAnimation);

            }
        });
        setCamera();
        Log.e("TAG", "onCreateView: " + bmp);
        if (bmp != null) {
            if (barcodeScanner != null) {
                barcodeScanner.process(InputImage.fromBitmap(bmp, 90)).addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                    @Override
                    public void onSuccess(List<Barcode> barcodes) {
                        if (barcodes.size() > 0) {
                            if (barcodes.get(0) != null) {
                                AppConstant.BarcodeResult = barcodes.get(0);

                                insertBarcode(barcodes.get(0));
                                Bitmap barcodeBitmap = null;
                                try {
                                    barcodeBitmap = CreateImage(barcodes.get(0).getRawValue(), barcodes.get(0).getFormat());
                                } catch (WriterException e) {
                                    throw new RuntimeException(e);
                                }
                                String BarcodeTypeName, BarcodeSortName;

                                if (barcodes.get(0).getFormat() == Barcode.FORMAT_QR_CODE) {

                                    switch (barcodes.get(0).getValueType()) {
                                        case Barcode.TYPE_URL:
                                            BarcodeTypeName = "Website";
                                            BarcodeSortName = "Website";
                                            break;
                                        case Barcode.TYPE_TEXT:
                                            BarcodeTypeName = "Text";
                                            BarcodeSortName = "Text";
                                            break;
                                        case Barcode.TYPE_WIFI:
                                            BarcodeTypeName = "Wifi";
                                            BarcodeSortName = "Wifi";
                                            break;
                                        case Barcode.TYPE_CALENDAR_EVENT:
                                            BarcodeTypeName = "Event";
                                            BarcodeSortName = "Event";
                                            break;
                                        case Barcode.TYPE_CONTACT_INFO:
                                            BarcodeTypeName = "Contact";
                                            BarcodeSortName = "Contact";
                                            break;
                                        case Barcode.TYPE_SMS:
                                            BarcodeTypeName = "SMS";
                                            BarcodeSortName = "SMS";
                                            break;
                                        case Barcode.TYPE_PHONE:
                                            BarcodeTypeName = "Phone";
                                            BarcodeSortName = "Phone";
                                            break;
                                        case Barcode.TYPE_EMAIL:
                                            BarcodeTypeName = "Email";
                                            BarcodeSortName = "Email";
                                            break;
                                        default:
                                            BarcodeTypeName = "Text";
                                            BarcodeSortName = "Text";
                                            break;
                                    }
                                } else {
                                    switch (barcodes.get(0).getFormat()) {
                                        case Barcode.FORMAT_CODE_128:
                                            BarcodeTypeName = "Code128";
                                            BarcodeSortName = "Code128";
                                            break;
                                        case Barcode.FORMAT_CODE_93:
                                            BarcodeTypeName = "Code93";
                                            BarcodeSortName = "Code93";
                                            break;
                                        case Barcode.FORMAT_CODE_39:
                                            BarcodeTypeName = "Code39";
                                            BarcodeSortName = "Code39";
                                            break;
                                        case Barcode.FORMAT_EAN_13:
                                            BarcodeTypeName = "EAN13";
                                            BarcodeSortName = "EAN13";
                                            break;
                                        case Barcode.FORMAT_EAN_8:
                                            BarcodeTypeName = "EAN8";
                                            BarcodeSortName = "EAN8";
                                            break;
                                        case Barcode.FORMAT_PDF417:
                                            BarcodeTypeName = ("PDF417");
                                            BarcodeSortName = ("PDF417");
                                            break;
                                        case Barcode.FORMAT_ITF:
                                            BarcodeTypeName = ("ITF14");
                                            BarcodeSortName = ("ITF14");
                                            break;
                                        case Barcode.FORMAT_AZTEC:
                                            BarcodeTypeName = ("AZTEC");
                                            BarcodeSortName = ("AZTEC");
                                            break;
                                        default:
                                            BarcodeTypeName = ("Text");
                                            BarcodeSortName = ("Text");
                                            break;
                                    }
                                }
                                Date currentTime = Calendar.getInstance().getTime();

                                dbHandler = new DBHandler(requireContext());
                                Bitmap finalBarcodeBitmap = barcodeBitmap;
                                class AsyncCaller extends AsyncTask<Void, Void, Void> {
                                    @Override
                                    protected Void doInBackground(Void... voids) {
                                        if (count == 0) {
                                            dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                            count++;
                                        }
                                        fbinding.seekBarZoom.setProgress(0);
                                        return null;
                                    }

                                    @Override
                                    protected void onPostExecute(Void unused) {
                                        super.onPostExecute(unused);
//                                        startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                        MainActivity.i = 7;
                                        Fragment fragment = null;
                                        Class fragmentClass;
                                        Log.e("TAG", "onPostExecute: 3");
                                        fragmentClass = ScanResult1Fragment.class;
                                        try {
                                            fragment = (Fragment) fragmentClass.newInstance();
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        bmp = null;

                                        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                .commit();
                                    }
                                }

                                if (!SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                                    if (!dbHandler.addNewDuplicate(barcodes.get(0).getRawValue())) {
                                        dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                        count++;
                                    } else {
//                                        startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                        MainActivity.i = 7;
                                        Fragment fragment = null;
                                        Class fragmentClass;
                                        Log.e("TAG", "onPostExecute: 4");
                                        fragmentClass = ScanResult1Fragment.class;
                                        try {
                                            fragment = (Fragment) fragmentClass.newInstance();
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }

                                        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                .commit();

                                        bmp = null;
                                    }
                                } else {
                                    new AsyncCaller().execute();
                                }

//                                        Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_to_navigation_scan_result);
//                                        Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_dashboard_to_navigation_scan_result);
                            }
                        } else {
                            Toast.makeText(requireContext(), "No barcode found!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(requireContext(), "No barcode found!", Toast.LENGTH_SHORT).show();
                    }
                });

            } else {
                System.out.println(">>>>>barcodeScanner nullll");
            }
        }

        if (SpUtil.getInstance().getBoolean(AppConstant.Batch, false)) {
            fbinding.ivBatch.setVisibility(View.VISIBLE);
//            binding.ibMultiScanResult.setVisibility(View.GONE);
//            binding.tvMultiScanCount.setVisibility(View.GONE);
        } else {
            fbinding.ivBatch.setVisibility(View.GONE);
//            binding.ibMultiScanResult.setVisibility(View.GONE);
//            binding.tvMultiScanCount.setVisibility(View.GONE);
        }

        fbinding.ibMinus.setOnClickListener(this);
        fbinding.ibPlus.setOnClickListener(this);
//        binding.tvCancel.setOnClickListener(this);
//        binding.tvSubmit.setOnClickListener(this);
        fbinding.tvTorch.setOnClickListener(this);
        fbinding.tvHome1.setOnClickListener(this);
        fbinding.ivBatch.setOnClickListener(this);
        fbinding.ivCamera.setOnClickListener(this);
        fbinding.constUrl.setOnClickListener(this);

        fbinding.seekBarZoom.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                seekbarProgress = i;
                float scale = ((seekbarProgress / 100.0f));


                camera.getCameraControl().setLinearZoom(scale);

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        return fbinding.getRoot();

    }

    private void setCamera() {

//        barcodeViewModel = new ViewModelProvider(this).get(BarcodeViewModel.class); //init
        barcodeScanner = BarcodeScanning.getClient();
        final ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(requireActivity());

        cameraSelector = new CameraSelector.Builder().requireLensFacing(lensFacing).build();

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindAllCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "cameraProviderFuture.addListener Error", e);
            }
        }, ContextCompat.getMainExecutor(requireActivity()));
    }

    private void bindAllCameraUseCases() {
        if (cameraProvider != null) {
            // As required by CameraX API, unbinds all use cases before trying to re-bind any of them.
            cameraProvider.unbindAll();
            bindPreviewUseCase();
            bindAnalysisUseCase();
        }
    }

    private void bindPreviewUseCase() {


        if (cameraProvider == null) {
            return;
        }

        if (previewUseCase != null) {
            cameraProvider.unbind(previewUseCase);
        }

        Preview.Builder builder = new Preview.Builder();
        Size targetResolution = null;
        if (targetResolution != null) {
            builder.setTargetResolution(targetResolution);
        }

        previewUseCase = builder.build();
        previewUseCase.setSurfaceProvider(fbinding.previewView.getSurfaceProvider());

        try {
            camera = cameraProvider.bindToLifecycle(this, cameraSelector, previewUseCase);
            camera.getCameraControl().setZoomRatio(0.1f);
        } catch (Exception e) {
            Log.e(TAG, "Error when bind preview", e);
        }

    }

    private void bindAnalysisUseCase() {
        if (cameraProvider == null) {
            return;
        }
        if (analysisUseCase != null) {
            cameraProvider.unbind(analysisUseCase);
        }
        if (imageProcessor != null) {
            imageProcessor.stop();
        }

        String selectedModel = BARCODE_SCANNING;
        try {
            switch (selectedModel) {

                case BARCODE_SCANNING:
                    Log.i(TAG, "Using Barcode Detector Processor");
                    imageProcessor = new BarcodeScannerProcessor(requireContext(), ScanBarcodeFragment.this);
                    break;
                default:
                    throw new IllegalStateException("Invalid model name");
            }
        } catch (Exception e) {
            Log.e(TAG, "Can not create image processor: " + selectedModel, e);
            Toast.makeText(requireContext(), "Can not create image processor: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        ImageAnalysis.Builder builder = new ImageAnalysis.Builder();
        Size targetResolution = null;
        if (targetResolution != null) {
            builder.setTargetResolution(targetResolution);
        }
        analysisUseCase = builder.build();

        needUpdateGraphicOverlayImageSourceInfo = true;
        analysisUseCase.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), imageProxy -> {
            if (needUpdateGraphicOverlayImageSourceInfo) {
                boolean isImageFlipped = lensFacing == CameraSelector.LENS_FACING_FRONT;
                int rotationDegrees = imageProxy.getImageInfo().getRotationDegrees();
                if (rotationDegrees == 0 || rotationDegrees == 180) {
                    fbinding.graphicOverlay.setImageSourceInfo(imageProxy.getWidth(), imageProxy.getHeight(), isImageFlipped);
                } else {
                    fbinding.graphicOverlay.setImageSourceInfo(imageProxy.getHeight(), imageProxy.getWidth(), isImageFlipped);
                }
                needUpdateGraphicOverlayImageSourceInfo = false;
            }


            try {
                imageProcessor.processImageProxy(imageProxy, fbinding.graphicOverlay);
            } catch (MlKitException e) {
                Log.e(TAG, "Failed to process image. Error: " + e.getLocalizedMessage());
                Toast.makeText(requireContext(), e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        camera = cameraProvider.bindToLifecycle(this, cameraSelector, analysisUseCase);
    }


    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("scanbar");
        bindAllCameraUseCases();

        if (new MyPreferences(requireContext()).isIsbatchMode()) {
            fbinding.ivBatch.setColorFilter(getResources().getColor(R.color.blue));
        } else {
            fbinding.ivBatch.setColorFilter(getResources().getColor(R.color.whitebg));
        }

        if (getView() == null) {
            return;
        }


    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (imageProcessor != null) {
            imageProcessor.stop();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (imageProcessor != null) {
            imageProcessor.stop();
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == fbinding.ibPlus.getId()) {
            if (seekbarProgress <= 100) {
                seekbarProgress = seekbarProgress + 10;
                fbinding.seekBarZoom.setProgress(seekbarProgress);
            }
        } else if (view.getId() == fbinding.constUrl.getId()) {
            MainActivity.i = 6;
            Fragment fragment = null;
            Class fragmentClass;
            fragmentClass = BatchHistoryFragment.class;
            try {
                fragment = (Fragment) fragmentClass.newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }

            FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment)
                    .commit();
        } else if (view.getId() == fbinding.ibMinus.getId()) {
            if (seekbarProgress > 0) {
                seekbarProgress = seekbarProgress - 10;
                fbinding.seekBarZoom.setProgress(seekbarProgress);
            }
        } else if (view.getId() == fbinding.tvHome1.getId()) {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        } else if (view.getId() == fbinding.tvTorch.getId()) {
            fbinding.tvTorch.setSelected(!fbinding.tvTorch.isSelected());
            camera.getCameraControl().enableTorch(fbinding.tvTorch.isSelected());
            if (fbinding.tvTorch.isSelected()) {
                fbinding.tvTorch.setImageResource(R.drawable.flash_on);
            } else {
                fbinding.tvTorch.setImageResource(R.drawable.flash_off);
            }
        } else if (view.getId() == fbinding.ivCamera.getId()) {
            if (CameraSelector.LENS_FACING_FRONT == lensFacing) {
                MainActivity.i = 7;
                lensFacing = 1;
                SpUtil.getInstance().putInt(AppConstant.CAMERALENS, lensFacing);
                fbinding.tvTorch.setImageResource(R.drawable.flash_off);
                camera.getCameraControl().enableTorch(false);
            } else {
                MainActivity.i = 8;
                lensFacing = 0;
                SpUtil.getInstance().putInt(AppConstant.CAMERALENS, lensFacing);
                fbinding.tvTorch.setImageResource(R.drawable.flash_on);
                camera.getCameraControl().enableTorch(true);
            }
            setCamera();
        } else if (view.getId() == fbinding.ivBatch.getId()) {
            if (new MyPreferences(requireContext()).isIsbatchMode()) {
                new MyPreferences(requireContext()).setIsbatchMode(false);
                fbinding.ivBatch.setColorFilter(getResources().getColor(R.color.whitebg));
                fbinding.constUrl.setVisibility(View.INVISIBLE);
                fbinding.tvMultiScanCount.setVisibility(View.GONE);
            } else {
                Toast.makeText(requireActivity(), "Batch scan mode", Toast.LENGTH_SHORT).show();
                new MyPreferences(requireContext()).setIsbatchMode(true);
                fbinding.ivBatch.setColorFilter(getResources().getColor(R.color.blue));
                multiScanList.clear();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            if (data == null) {
                return;
            }

            Uri selectedImage = data.getData();
            String[] filePathColumn = {MediaStore.Images.Media.DATA};

            Cursor cursor = requireActivity().getContentResolver().query(selectedImage, filePathColumn, null, null, null);
            cursor.moveToFirst();

            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
            String picturePath = cursor.getString(columnIndex);
            cursor.close();

            Bitmap bitmap = null;
            try {
                bitmap = MediaStore.Images.Media.getBitmap(requireContext().getContentResolver(), selectedImage);

                if (barcodeScanner != null) {

                    barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                        @Override
                        public void onSuccess(List<Barcode> barcodes) {

                            if (barcodes.size() > 0) {
                                if (barcodes.get(0) != null) {
                                    AppConstant.BarcodeResult = barcodes.get(0);

                                    insertBarcode(barcodes.get(0));
                                    fbinding.seekBarZoom.setProgress(0);
                                    Bitmap barcodeBitmap = null;
                                    try {
                                        barcodeBitmap = CreateImage(barcodes.get(0).getRawValue(), barcodes.get(0).getFormat());
                                    } catch (WriterException e) {
                                        throw new RuntimeException(e);
                                    }
                                    String BarcodeTypeName, BarcodeSortName;

                                    if (barcodes.get(0).getFormat() == Barcode.FORMAT_QR_CODE) {

                                        switch (barcodes.get(0).getValueType()) {
                                            case Barcode.TYPE_URL:
                                                BarcodeTypeName = "Website";
                                                BarcodeSortName = "Website";
                                                break;
                                            case Barcode.TYPE_TEXT:
                                                BarcodeTypeName = "Text";
                                                BarcodeSortName = "Text";
                                                break;
                                            case Barcode.TYPE_WIFI:
                                                BarcodeTypeName = "Wifi";
                                                BarcodeSortName = "Wifi";
                                                break;
                                            case Barcode.TYPE_CALENDAR_EVENT:
                                                BarcodeTypeName = "Event";
                                                BarcodeSortName = "Event";
                                                break;
                                            case Barcode.TYPE_CONTACT_INFO:
                                                BarcodeTypeName = "Contact";
                                                BarcodeSortName = "Contact";
                                                break;
                                            case Barcode.TYPE_SMS:
                                                BarcodeTypeName = "SMS";
                                                BarcodeSortName = "SMS";
                                                break;
                                            case Barcode.TYPE_PHONE:
                                                BarcodeTypeName = "Phone";
                                                BarcodeSortName = "Phone";
                                                break;
                                            case Barcode.TYPE_EMAIL:
                                                BarcodeTypeName = "Email";
                                                BarcodeSortName = "Email";
                                                break;
                                            default:
                                                BarcodeTypeName = "Text";
                                                BarcodeSortName = "Text";
                                                break;
                                        }
                                    } else {
                                        switch (barcodes.get(0).getFormat()) {
                                            case Barcode.FORMAT_CODE_128:
                                                BarcodeTypeName = "Code128";
                                                BarcodeSortName = "Code128";
                                                break;
                                            case Barcode.FORMAT_CODE_93:
                                                BarcodeTypeName = "Code93";
                                                BarcodeSortName = "Code93";
                                                break;
                                            case Barcode.FORMAT_CODE_39:
                                                BarcodeTypeName = "Code39";
                                                BarcodeSortName = "Code39";
                                                break;
                                            case Barcode.FORMAT_EAN_13:
                                                BarcodeTypeName = "EAN13";
                                                BarcodeSortName = "EAN13";
                                                break;
                                            case Barcode.FORMAT_EAN_8:
                                                BarcodeTypeName = "EAN8";
                                                BarcodeSortName = "EAN8";
                                                break;
                                            case Barcode.FORMAT_PDF417:
                                                BarcodeTypeName = ("PDF417");
                                                BarcodeSortName = ("PDF417");
                                                break;
                                            case Barcode.FORMAT_ITF:
                                                BarcodeTypeName = ("ITF14");
                                                BarcodeSortName = ("ITF14");
                                                break;
                                            case Barcode.FORMAT_AZTEC:
                                                BarcodeTypeName = ("AZTEC");
                                                BarcodeSortName = ("AZTEC");
                                                break;
                                            default:
                                                BarcodeTypeName = ("Text");
                                                BarcodeSortName = ("Text");
                                                break;
                                        }
                                    }
                                    Date currentTime = Calendar.getInstance().getTime();


//            model.setImage(AppConstant.convertBitmapToByteArray(barcodeBitmap));
                                    dbHandler = new DBHandler(requireContext());

                                    Bitmap finalBarcodeBitmap = barcodeBitmap;
                                    class AsyncCaller extends AsyncTask<Void, Void, Void> {
                                        @Override
                                        protected Void doInBackground(Void... voids) {
                                            if (count == 0) {


                                                dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                                count++;
                                            }
                                            fbinding.seekBarZoom.setProgress(0);


                                            return null;
                                        }

                                        @Override
                                        protected void onPostExecute(Void unused) {
                                            super.onPostExecute(unused);
//                                            startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                            Log.e("TAG", "onPostExecute: 0");
                                            MainActivity.i = 7;
                                            Fragment fragment = null;
                                            Class fragmentClass;
                                            fragmentClass = ScanResult1Fragment.class;
                                            try {
                                                fragment = (Fragment) fragmentClass.newInstance();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }

                                            FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                    .commit();
                                        }
                                    }
                                    System.out.println("==========HELLO");

                                    if (!SpUtil.getInstance().getBooleanDefaultTrue(AppConstant.Duplicate)) {
                                        if (!dbHandler.addNewDuplicate(barcodes.get(0).getRawValue())) {
                                            dbHandler.addNewCourse(AppConstant.convertBitmapToByteArray(finalBarcodeBitmap), barcodes.get(0).getRawValue(), BarcodeTypeName, BarcodeSortName, barcodes.get(0).getValueType(), barcodes.get(0).getFormat(), currentTime, true, false);
                                            count++;
                                        } else {
//                                            startActivity(new Intent(requireContext(), ScanResultActivity.class));
                                            MainActivity.i = 7;
                                            Fragment fragment = null;
                                            Class fragmentClass;
                                            Log.e("TAG", "onPostExecute: 5");
                                            fragmentClass = ScanResult1Fragment.class;
                                            try {
                                                fragment = (Fragment) fragmentClass.newInstance();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }

                                            FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                                            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("" + fragment)
                                                    .commit();
                                        }
                                    } else {
                                        new AsyncCaller().execute();
                                    }

//                        barcodeViewModel.insert(model);


                                }
                            } else {
                                Toast.makeText(requireContext(), "No barcode found!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(requireContext(), "No barcode found!", Toast.LENGTH_SHORT).show();
                        }
                    });

                } else {
                    System.out.println(">>>>>barcodeScanner nullll");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public BarcodeScanner barcodeScanner;

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        Log.e(TAG, type + " CreateImage: " + message);
        //    BarcodeViewModel barcodeViewModel;
        int size = 660;
        int size_width = 660;
        int size_height = 264;
        if (type == Barcode.FORMAT_AZTEC) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.AZTEC, size, size);
        } else if (type == Barcode.FORMAT_CODE_128) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_128, size_width, size_height);
        } else if (type == Barcode.FORMAT_DATA_MATRIX) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.DATA_MATRIX, size, size);
        } else if (type == Barcode.FORMAT_PDF417) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.PDF_417, size_width, size_height);
        } else if (type == Barcode.FORMAT_CODE_39) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_39, size_width, size_height);
        } else if (type == Barcode.FORMAT_CODE_93) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODE_93, size_width, size_height);
        } else if (type == Barcode.FORMAT_CODABAR) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.CODABAR, size_width, size_height);
        } else if (type == Barcode.FORMAT_EAN_8) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.EAN_8, size_width, size_height);
        } else if (type == Barcode.FORMAT_EAN_13) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.EAN_13, size_width, size_height);
        } else if (type == Barcode.FORMAT_ITF) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.ITF, size_width, size_height);
        } else if (type == Barcode.FORMAT_UPC_A) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.UPC_A, size_width, size_height);
        } else if (type == Barcode.FORMAT_UPC_E) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.UPC_E, size_width, size_height);
        } else {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
        }

        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        int[] pixels = new int[width * height];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (bitMatrix.get(j, i)) {
                    pixels[i * width + j] = 0xff000000;
                } else {
                    pixels[i * width + j] = 0xffffffff;
//                    pixels[i * width + j] = 0x00000000;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
//        return CropBitmapTransparency(bitmap);
        return bitmap;
    }


}