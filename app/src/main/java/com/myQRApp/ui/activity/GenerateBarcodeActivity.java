package com.myQRApp.ui.activity;

import static android.content.ClipDescription.MIMETYPE_TEXT_PLAIN;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.databinding.ActivityGenerateBarcodeBinding;
import com.myQRApp.ui.fragment.ScanResult1Fragment;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.SpUtil;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @noinspection ALL, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, rawtypes, rawtypes
 */
public class GenerateBarcodeActivity extends BaseActivity implements View.OnClickListener {
    public BarcodeScanner barcodeScanner;
    ActivityGenerateBarcodeBinding binding;
    int startYear, startMonth, startDay, startHour, startMinute;
    int endYear, endMonth, endDay, endHour, endMinute;
    private DatePickerDialog datePickerDialogStart, datePickerDialogEnd;
    private String startDateTime;
    private String endDateTime;
    private TimePickerDialog timePickerDialogStart;
    private TimePickerDialog timePickerDialogEnd;
    private boolean isEditModel;
    private BarcodeModel editBarcodeModel;

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("genebarcode");
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("genebarcode");
        super.onCreate(savedInstanceState);
        binding = ActivityGenerateBarcodeBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.clTop.setBackgroundColor(Color.parseColor(colorChange));
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        int selectedPos = getIntent().getIntExtra(AppConstant.SELECTED_CODE_POS, 0);
        Log.e("TAG", "onCreate:>>>>> " + selectedPos);
        boolean isQrcode = getIntent().getBooleanExtra(AppConstant.SELECTED_CODE_IS_QR, false);
        Log.e("TAG", "onCreate: " + isQrcode);
        isEditModel = getIntent().getBooleanExtra(AppConstant.IS_EDIT_MODEL, false);
        Log.e("TAG", "onCreate: " + isEditModel);
        editBarcodeModel = (BarcodeModel) getIntent().getSerializableExtra(AppConstant.EDIT_MODEL);
        Log.e("TAG", "onCreate: " + editBarcodeModel);

        binding.clWebsite.setVisibility(View.GONE);
        binding.tvGenerateWebsite.setVisibility(View.GONE);
        binding.clCopyClip.setVisibility(View.GONE);
        binding.tvGenerateCopy.setVisibility(View.GONE);
        binding.clText.setVisibility(View.GONE);
        binding.tvGenerateText.setVisibility(View.GONE);
        binding.clWIFI.setVisibility(View.GONE);
        binding.tvGenerateWIFI.setVisibility(View.GONE);
        binding.clEvent.setVisibility(View.GONE);
        binding.tvGenerateEvent.setVisibility(View.GONE);
        binding.clContact.setVisibility(View.GONE);
        binding.tvGenerateContact.setVisibility(View.GONE);
        binding.clSMS.setVisibility(View.GONE);
        binding.tvGenerateSMS.setVisibility(View.GONE);
        binding.clPhone.setVisibility(View.GONE);
        binding.tvGeneratePhone.setVisibility(View.GONE);
        binding.clEmail.setVisibility(View.GONE);
        binding.tvGenerateEmail.setVisibility(View.GONE);
        binding.clCode128.setVisibility(View.GONE);
        binding.tvGenerateCode128.setVisibility(View.GONE);
        binding.clCode39.setVisibility(View.GONE);
        binding.tvGenerateCode39.setVisibility(View.GONE);
        binding.clCode93.setVisibility(View.GONE);
        binding.tvGenerateCode93.setVisibility(View.GONE);
        binding.clCodeEAN13.setVisibility(View.GONE);
        binding.tvGenerateCodeEAN13.setVisibility(View.GONE);
        binding.clCodeEAN8.setVisibility(View.GONE);
        binding.tvGenerateCodeEAN8.setVisibility(View.GONE);
        binding.clCodePDF.setVisibility(View.GONE);
        binding.tvGenerateCodePDF.setVisibility(View.GONE);
        binding.clCode14.setVisibility(View.GONE);
        binding.tvGenerateCode14.setVisibility(View.GONE);
        binding.clCodeAztec.setVisibility(View.GONE);
        binding.tvGenerateCode1Aztec.setVisibility(View.GONE);

        binding.tvHttps.setOnClickListener(this);
        binding.tvWWW.setOnClickListener(this);
        binding.tvCom.setOnClickListener(this);
        binding.tvTimeStartEvent.setOnClickListener(this);
        binding.tvTimeEndEvent.setOnClickListener(this);
        binding.tvTitleStartEvent.setOnClickListener(this);
        binding.tvTitleEndEvent.setOnClickListener(this);
        binding.tvGenerateWebsite.setOnClickListener(this);
        binding.tvGenerateCopy.setOnClickListener(this);
        binding.tvGenerateText.setOnClickListener(this);
        binding.tvGenerateWIFI.setOnClickListener(this);
        binding.tvGenerateEvent.setOnClickListener(this);
        binding.tvGenerateContact.setOnClickListener(this);
        binding.tvGenerateSMS.setOnClickListener(this);
        binding.tvGeneratePhone.setOnClickListener(this);
        binding.tvGenerateEmail.setOnClickListener(this);
        binding.tvGenerateCode128.setOnClickListener(this);
        binding.tvGenerateCode39.setOnClickListener(this);
        binding.tvGenerateCode93.setOnClickListener(this);
        binding.tvGenerateCodeEAN13.setOnClickListener(this);
        binding.tvGenerateCodeEAN8.setOnClickListener(this);
        binding.tvGenerateCodePDF.setOnClickListener(this);
        binding.tvGenerateCode14.setOnClickListener(this);
        binding.tvGenerateCode1Aztec.setOnClickListener(this);
        binding.tvGenerateCopy.setOnClickListener(this);
        binding.tvBack.setOnClickListener(this);

        //WIFI
        String[] wifiSecList = {"WPA/WPA2", "WEB", "-"};
        ArrayAdapter ad = new ArrayAdapter(GenerateBarcodeActivity.this, R.layout.item_wifi_spinner, wifiSecList);
        binding.spinnerWifi.setAdapter(ad);

        binding.ivWifiHidePwd.setOnClickListener(view1 -> {
            binding.ivWifiHidePwd.setSelected(!binding.ivWifiHidePwd.isSelected());
            if (binding.ivWifiHidePwd.isSelected()) {
                binding.editPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                binding.editPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            binding.editPassword.setSelection(binding.editPassword.getText().toString().length());
        });

        //Event

        binding.checkAllDayEvent.setOnCheckedChangeListener((compoundButton, b) -> {
            if (b) {
                binding.tvTimeStartEvent.setVisibility(View.GONE);
                binding.tvTimeEndEvent.setVisibility(View.GONE);
            } else {
                binding.tvTimeStartEvent.setVisibility(View.VISIBLE);
                binding.tvTimeEndEvent.setVisibility(View.VISIBLE);
            }
        });

        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR);
        int minute = calendar.get(Calendar.MINUTE);

        String startMonthstr = String.valueOf(month),
                startDaystr = String.valueOf(day),
                startHourstr = String.valueOf(hour),
                startMinutestr = String.valueOf(minute);

        if (month < 10) {
            startMonthstr = "0" + month;
        }
        if (day < 10) {
            startDaystr = "0" + day;
        }

        if (hour < 10) {
            startHourstr = "0" + hour;
        }
        if (minute < 10) {
            startMinutestr = "0" + minute;
        }

        startDateTime = year + "" + startMonthstr + "" + startDaystr + "T" + startHourstr + startMinutestr + "00Z";
        endDateTime = year + "" + startMonthstr + "" + startDaystr + "T" + startHourstr + startMinutestr + "00Z";
        //Select Start Date Time
        datePickerDialogStart = new DatePickerDialog(GenerateBarcodeActivity.this, (datePicker, year12, month12, dayOfMonth) -> {
            startYear = year12;
            startDay = dayOfMonth;
            startMonth = month12 + 1;

            String startMonthstr12 = String.valueOf(startMonth),
                    startDaystr12 = String.valueOf(startDay),
                    startHourstr12 = String.valueOf(startHour),
                    startMinutestr12 = String.valueOf(startMinute);

            if (startMonth < 10) {
                startMonthstr12 = "0" + startMonth;
            }
            if (startDay < 10) {
                startDaystr12 = "0" + startDay;
            }
            if (startHour < 10) {
                startHourstr12 = "0" + startHour;
            }
            if (startMinute < 10) {
                startMinutestr12 = "0" + startMinute;
            }

            startDateTime = startYear + "" + startMonthstr12 + "" + startDaystr12 + "T" + startHourstr12 + "" + startMinutestr12 + "00Z";

            binding.tvTimeStartEvent.setText(startHourstr12 + ":" + startMinutestr12);

            binding.tvTitleStartEvent.setText(startDaystr12 + "/" + startMonthstr12 + "/" + startYear);

//                timePickerDialogStart.show();
        }, year, month, day);

        timePickerDialogStart = new TimePickerDialog(GenerateBarcodeActivity.this, (timePicker, hourOfDay, minute12) -> {
            startHour = hourOfDay;
            startMinute = minute12;

            String startMonthstr1 = String.valueOf(startMonth),
                    startDaystr1 = String.valueOf(startDay),
                    startHourstr1 = String.valueOf(startHour),
                    startMinutestr1 = String.valueOf(startMinute);
            if (startMonth < 10) {
                startMonthstr1 = "0" + startMonth;
            }
            if (startDay < 10) {
                startDaystr1 = "0" + startDay;
            }
            if (startHour < 10) {
                startHourstr1 = "0" + startHour;
            }
            if (startMinute < 10) {
                startMinutestr1 = "0" + startMinute;
            }
            startDateTime = startYear + "" + startMonthstr1 + "" + startDaystr1 + "T" + startHourstr1 + "" + startMinutestr1 + "00Z";
            binding.tvTimeStartEvent.setText(startHourstr1 + ":" + startMinutestr1);
        }, hour, minute, DateFormat.is24HourFormat(GenerateBarcodeActivity.this));


        datePickerDialogEnd = new DatePickerDialog(GenerateBarcodeActivity.this, (datePicker, year1, month1, dayOfMonth) -> {
            endYear = year1;
            endDay = dayOfMonth;
            endMonth = month1 + 1;

            String endMonthstr = String.valueOf(endMonth),
                    endDaystr = String.valueOf(endDay),
                    endHourstr = String.valueOf(endHour),
                    endMinutestr = String.valueOf(endMinute);

            if (endMonth < 10) {
                endMonthstr = "0" + endMonth;
            }
            if (endDay < 10) {
                endDaystr = "0" + endDay;
            }
            if (endHour < 10) {
                endHourstr = "0" + endHour;
            }
            if (endMinute < 10) {
                endMinutestr = "0" + endMinute;
            }
            endDateTime = endYear + "" + endMonthstr + "" + endDaystr + "T" + endHourstr + "" + endMinutestr + "00Z";
            binding.tvTitleEndEvent.setText(endDaystr + "/" + endMonthstr + "/" + endYear);
//                timePickerDialogEnd.show();
        }, year, month, day);

        timePickerDialogEnd = new TimePickerDialog(GenerateBarcodeActivity.this, (timePicker, hourOfDay, minute1) -> {
            endHour = hourOfDay;
            endMinute = minute1;

            String endMonthstr = String.valueOf(endMonth),
                    endDaystr = String.valueOf(endDay),
                    endHourstr = String.valueOf(endHour),
                    endMinutestr = String.valueOf(endMinute);

            if (endMonth < 10) {
                endMonthstr = "0" + endMonth;
            }
            if (endDay < 10) {
                endDaystr = "0" + endDay;
            }
            if (endHour < 10) {
                endHourstr = "0" + endHour;
            }
            if (endMinute < 10) {
                endMinutestr = "0" + endMinute;
            }

            endDateTime = endYear + "" + endMonthstr + "" + endDaystr + "T" + endHourstr + "" + endMinutestr + "00Z";

            binding.tvTimeEndEvent.setText(endHourstr + ":" + endMinutestr);
        }, hour, minute, DateFormat.is24HourFormat(GenerateBarcodeActivity.this));


        if (isEditModel) {
            binding.llEditName.setVisibility(View.GONE);

            barcodeScanner = BarcodeScanning.getClient();
            Bitmap bitmap = null;
            if (editBarcodeModel != null) {

                bitmap = AppConstant.convertCompressedByteArrayToBitmap(editBarcodeModel.getImage());

                if (barcodeScanner != null) {

                    barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(new OnSuccessListener<>() {
                        @Override
                        public void onSuccess(List<Barcode> barcodes) {

                            if (!barcodes.isEmpty()) {
                                if (barcodes.get(0) != null) {
                                    AppConstant.BarcodeResult = barcodes.get(0);
                                    AppConstant.BarcodeModelResult = editBarcodeModel;
                                    AppConstant.BarcodeTaskResult = null;
                                    AppConstant.isFromScanned = true;

                                    valueFillIn(barcodes.get(0));

                                    System.out.println(">>>>>>>>>>>><<<<<<LLLL LL LL : " + AppConstant.BarcodeResult.getRawValue());
                                }
                            }
                        }
                    });

                } else {
                    System.out.println(">>>>>barcodeScanner nullll");
                }
            }

            //website
//            binding.editWebsite.setText();

        } else {
            binding.llEditName.setVisibility(View.GONE);


            if (isQrcode) {
                switch (selectedPos) {
                    case AppConstant.COPY:
                        binding.clCopyClip.setVisibility(View.VISIBLE);
                        binding.tvGenerateCopy.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.copy);

                        if (SpUtil.getInstance().getBoolean(AppConstant.SCAN_COPY, false)) {
                            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

                            if (clipboard.hasPrimaryClip()) {
                                ClipData clip = clipboard.getPrimaryClip();

                                // if you need text data only, use:
                                String textToPaste;
                                if (clip.getDescription().hasMimeType(MIMETYPE_TEXT_PLAIN))
                                    // WARNING: The item could cantain URI that points to the text data.
                                    // In this case the getText() returns null and this code fails!
                                    textToPaste = clip.getItemAt(0).getText().toString();

                                // or you may coerce the data to the text representation:
                                textToPaste = clip.getItemAt(0).coerceToText(this).toString();
                                binding.editCopyText.setText(textToPaste);
                            }
                        }
                        break;
                    case AppConstant.WEBSITE:
                        binding.clWebsite.setVisibility(View.VISIBLE);
                        binding.tvGenerateWebsite.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.website);
                        break;
                    case AppConstant.TEXT:
                        binding.clText.setVisibility(View.VISIBLE);
                        binding.tvGenerateText.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.text);
                        break;
                    case AppConstant.WIFI:
                        binding.clWIFI.setVisibility(View.VISIBLE);
                        binding.tvGenerateWIFI.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.wifi);
                        break;
                    case AppConstant.EVENT:
                        binding.clEvent.setVisibility(View.VISIBLE);
                        binding.tvGenerateEvent.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.event);
                        break;
                    case AppConstant.CONTACT:
                        binding.clContact.setVisibility(View.VISIBLE);
                        binding.tvGenerateContact.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.Contact);
                        break;
                    case AppConstant.SMS:
                        binding.clSMS.setVisibility(View.VISIBLE);
                        binding.tvGenerateSMS.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.SMS);
                        break;
                    case AppConstant.PHONE:
                        binding.clPhone.setVisibility(View.VISIBLE);
                        binding.tvGeneratePhone.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.Phone);

                        break;
                    case AppConstant.EMAIL:
                        binding.tvTitle.setText(R.string.Email);
                        binding.clEmail.setVisibility(View.VISIBLE);
                        binding.tvGenerateEmail.setVisibility(View.VISIBLE);

                        break;

                    default:
                        binding.clCopyClip.setVisibility(View.VISIBLE);
                        binding.tvGenerateCopy.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.copy);
                        break;
                }
            } else {
                switch (selectedPos) {
                    case AppConstant.CODE128:
                        binding.clCode128.setVisibility(View.VISIBLE);
                        binding.tvGenerateCode128.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE128);
                        break;
                    case AppConstant.CODE39:
                        binding.clCode39.setVisibility(View.VISIBLE);
                        binding.tvGenerateCode39.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE39);
                        break;
                    case AppConstant.CODE93:
                        binding.clCode93.setVisibility(View.VISIBLE);
                        binding.tvGenerateCode93.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE93);
                        break;
                    case AppConstant.EAN13:
                        binding.clCodeEAN13.setVisibility(View.VISIBLE);
                        binding.tvGenerateCodeEAN13.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_EAN13);
                        break;
                    case AppConstant.EAN8:
                        binding.clCodeEAN8.setVisibility(View.VISIBLE);
                        binding.tvGenerateCodeEAN8.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_EAN8);
                        break;
                    case AppConstant.PDF417:
                        binding.clCodePDF.setVisibility(View.VISIBLE);
                        binding.tvGenerateCodePDF.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_PDF417);
                        break;
                    case AppConstant.ITF14:
                        binding.clCode14.setVisibility(View.VISIBLE);
                        binding.tvGenerateCode14.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_ITF14);
                        break;
                    case AppConstant.AZTEC:
                        binding.clCodeAztec.setVisibility(View.VISIBLE);
                        binding.tvGenerateCode1Aztec.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_Aztec);
                        break;
                    default:
                        binding.tvTitle.setText(R.string.text);
                        binding.clText.setVisibility(View.VISIBLE);
                        binding.tvGenerateText.setVisibility(View.VISIBLE);
                        break;
                }
            }
        }


    }

    @Override
    public void onClick(View view) {
        if (view.getId() == binding.tvGenerateCopy.getId()) {
            if (binding.editCopyText.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyTextField, Toast.LENGTH_SHORT).show();
            } else {
                String str1 = binding.editCopyText.getText().toString();
                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_UNKNOWN, str1);
            }
        } else if (view.getId() == binding.tvGenerateWebsite.getId()) {
            if (binding.editWebsite.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyTextField, Toast.LENGTH_SHORT).show();
            } else {
                String str = binding.editWebsite.getText().toString().substring(0, 8);
                String str1 = binding.editWebsite.getText().toString();

                System.out.println(">>>>>>strstrstrstr>>" + str);

                if (!str.equals("https://")) {
                    str1 = "https://" + binding.editWebsite.getText().toString();
                }
                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_URL, str1);
            }
        } else if (view.getId() == binding.tvHttps.getId()) {
            binding.editWebsite.setText(binding.editWebsite.getText().toString() + "https://");
            binding.editWebsite.setSelection(binding.editWebsite.getText().length());
        } else if (view.getId() == binding.tvWWW.getId()) {
            binding.editWebsite.setText(binding.editWebsite.getText().toString() + "www.");
            binding.editWebsite.setSelection(binding.editWebsite.getText().length());
        } else if (view.getId() == binding.tvCom.getId()) {
            binding.editWebsite.setText(binding.editWebsite.getText().toString() + ".com");
            binding.editWebsite.setSelection(binding.editWebsite.getText().length());
        } else if (view.getId() == binding.tvTitleStartEvent.getId()) {
            datePickerDialogStart.show();
        } else if (view.getId() == binding.tvTitleEndEvent.getId()) {
            datePickerDialogEnd.show();
        } else if (view.getId() == binding.tvTimeStartEvent.getId()) {
            timePickerDialogStart.show();
        } else if (view.getId() == binding.tvTimeEndEvent.getId()) {
            timePickerDialogEnd.show();
        } else if (view.getId() == binding.tvGenerateText.getId()) {
            if (binding.editText.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_TEXT, binding.editText.getText().toString());
            }
        } else if (view.getId() == binding.tvGenerateWIFI.getId()) {
            if (binding.editSSID.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String[] wifiSecList2 = {"WPA", "WEB", "OPEN"};
                String ssid = binding.editSSID.getText().toString();
                String sec = wifiSecList2[binding.spinnerWifi.getSelectedItemPosition()];
                String pwd = binding.editPassword.getText().toString();

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_WIFI, "SSID : " + ssid + "\nType : " + sec + "\nPassword : " + pwd);
            }
        } else if (view.getId() == binding.tvGenerateEvent.getId()) {
            if (binding.editEventTitle.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, getString(R.string.enter_title), Toast.LENGTH_SHORT).show();
            } else {
                String eventTitle = binding.editEventTitle.getText().toString();
                String location = binding.editLocation.getText().toString();
                String des = binding.editDescription.getText().toString();

                String builder = "BEGIN:VEVENT" + "\n" +
                        "SUMMARY:" + eventTitle + "\n" +
                        "LOCATION:" + location + "\n" +
                        "DTSTART:" + startDateTime + "\n" +
                        "DTEND:" + endDateTime + "\n" +
                        "DESCRIPTION:" + des + "\n" +
                        "END:VEVENT";

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

//                BEGIN:VEVENTendMinute
//                SUMMARY:My Event Name
//                LOCATION:Event Location
//                DTSTART:20110505T160000Z
//                DTEND:20110505T170000Z
//                END:VEVENT

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_CALENDAR_EVENT, builder);
            }
        } else if (view.getId() == binding.tvGenerateContact.getId()) {
            if (binding.editFullNAme.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String fullName = binding.editFullNAme.getText().toString();
                String phone = binding.editPhone.getText().toString();
                String email = binding.editConatctEmail.getText().toString();
                String company = binding.editCompany.getText().toString();
                String address = binding.editAddress.getText().toString();
                String website = binding.editContactLink.getText().toString();

                String builder = "BEGIN:VCARD" + "\n" +
                        "N:" + fullName + "\n" +
                        "FN:" + fullName + "\n" +
                        "TEL;TYPE=home,VOICE:" + phone + "\n" +
                        "EMAIL:" + email + "\n" +
                        "ORG:" + company + "\n" +
                        "TITLE:" + fullName + "\n" +
                        "ADR;TYPE=WORK,PREF:;;" + address + "\n" +
                        "URL:" + website + "\n" +
                        "VERSION:3.0" + "\n" +
                        "END:VCARD";


//                BEGIN:VCARD
//                N:Smith;John;
//                TEL;TYPE=work,VOICE:(111) 555-1212
//                TEL;TYPE=home,VOICE:(404) 386-1017
//                TEL;TYPE=fax:(866) 408-1212
//                EMAIL:smith.j@smithdesigns.com
//                ORG:Smith Designs LLC
//                TITLE:Lead Designer
//                ADR;TYPE=WORK,PREF:;;151 Moore Avenue;Grand Rapids;MI;49503;United States of America
//                URL:https://www.smithdesigns.com
//                VERSION:3.0
//                END:VCARD

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_CONTACT_INFO, builder);
            }
        } else if (view.getId() == binding.tvGenerateSMS.getId()) {
            if (binding.editSMSPhone.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String phone = binding.editSMSPhone.getText().toString();
                String sms = binding.editSMS.getText().toString();

                String builder = "SMSTO:" + phone + ":" + sms;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

//                SMSTO:+31613033743:Demo SMS QR code scanned. Thank you.

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_SMS, builder);
            }
        } else if (view.getId() == binding.tvGeneratePhone.getId()) {
            if (binding.editTelPhone.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String phone = binding.editTelPhone.getText().toString();

                String builder = "tel:" + phone;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

//                 tel:2536985635

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_PHONE, builder);
            }
        } else if (view.getId() == binding.tvGenerateEmail.getId()) {
            if (binding.editEmail.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterTextEmail, Toast.LENGTH_SHORT).show();
            } else {
                String email = binding.editEmail.getText().toString();
                String subject = binding.editSubject.getText().toString();
                String body = binding.editBody.getText().toString();

                String builder = "mailto:" + email + "?subject=" + subject + "&body=" + body;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

//                 mailto:account@server.com?subject=Hello from QrCodeGo&body=...

//                mailto:chhetahrutu@gmail.com?subject=&body=good morning ow are

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_EMAIL, builder);
            }
        } else if (view.getId() == binding.tvGenerateCode128.getId()) {
            if (binding.editCode128.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                Pattern p = Pattern.compile("[^a-z0-9 ]", Pattern.CASE_INSENSITIVE);
                Matcher str = p.matcher(binding.editCode128.getText().toString());
                boolean b = str.find();

                if (b) {
                    Toast.makeText(GenerateBarcodeActivity.this, GenerateBarcodeActivity.this.getString(R.string.special_characters_notallowed), Toast.LENGTH_SHORT).show();
                    return;
                }
                String codeStr = binding.editCode128.getText().toString();
                insertBarcode(Barcode.FORMAT_CODE_128, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCode39.getId()) {
            if (binding.editCode39.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String codeStr = binding.editCode39.getText().toString();

                boolean b = codeStr.matches("[A-Z0-9-/. $+%*]*");

                if (!b) {
                    Toast.makeText(GenerateBarcodeActivity.this, "Special character not allowed.", Toast.LENGTH_SHORT).show();
                    return;
                }
                insertBarcode(Barcode.FORMAT_CODE_39, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCode93.getId()) {
            if (binding.editCode93.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String codeStr = binding.editCode93.getText().toString();

                boolean b = codeStr.matches("[A-Z0-9-/. $+%*]*");

                if (!b) {
                    Toast.makeText(GenerateBarcodeActivity.this, "Special character not allowed.", Toast.LENGTH_SHORT).show();
                    return;
                }
                insertBarcode(Barcode.FORMAT_CODE_93, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCodeEAN13.getId()) {
            if (binding.editCodeEAN13.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                if (binding.editCodeEAN13.getText().toString().length() == 13) {

                    String str13 = binding.editCodeEAN13.getText().toString();

                    String char133 = String.valueOf(str13.charAt(str13.length() - 1));
                    String char00 = String.valueOf(str13.charAt(0));
                    if (char133.equals(char00)) {

                        String str133 = str13.substring(0, str13.length() - 1);

                        System.out.println(">>>>>>>>str13str13 : " + str133);

//                        insertBarcode(Barcode.FORMAT_EAN_8, Barcode.TYPE_TEXT, str133);
                        insertBarcode(Barcode.FORMAT_EAN_13, Barcode.TYPE_TEXT, str133);
                    } else {
                        Toast.makeText(GenerateBarcodeActivity.this, "Check number should be " + char00 + ".", Toast.LENGTH_SHORT).show();
                    }

                } else {

                    Toast.makeText(GenerateBarcodeActivity.this, "Content should be 13 characters.", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCodeEAN8.getId()) {
            if (binding.editCodeEAN8.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                if (binding.editCodeEAN8.getText().toString().length() == 8) {

                    String str8 = binding.editCodeEAN8.getText().toString();

                    String char8 = String.valueOf(str8.charAt(str8.length() - 1));
                    if (char8.equals("0")) {

                        String str88 = str8.substring(0, str8.length() - 1);

                        System.out.println(">>>>>>>>str88str88 : " + str88);

                        insertBarcode(Barcode.FORMAT_EAN_8, Barcode.TYPE_TEXT, str88);
                    } else {
                        Toast.makeText(GenerateBarcodeActivity.this, "Check number should be 0", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(GenerateBarcodeActivity.this, "Content should be 8 characters.", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCodePDF.getId()) {
            if (binding.editCodePDF.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_PDF417, Barcode.TYPE_TEXT, binding.editCodePDF.getText().toString());
            }
        } else if (view.getId() == binding.tvGenerateCode14.getId()) {
            if (binding.editCode14.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                if (binding.editCode14.getText().toString().length() == 14) {
                    insertBarcode(Barcode.FORMAT_ITF, Barcode.TYPE_TEXT, binding.editCode14.getText().toString());
                } else {
                    Toast.makeText(GenerateBarcodeActivity.this, "Entered valid ITF14", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCode1Aztec.getId()) {
            if (binding.editCodeAztec.getText().toString().isEmpty()) {
                Toast.makeText(GenerateBarcodeActivity.this, R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_AZTEC, Barcode.TYPE_TEXT, binding.editCodeAztec.getText().toString());
            }
        } else if (view.getId() == binding.tvBack.getId()) {
            onBackPressed();
        }
    }

    void insertBarcode(int resultFormat, int resultValueType, String resultRawValue) {
        if (isEditModel) {
            BarcodeModel model = editBarcodeModel;

            if (binding.editName.getText().toString().isEmpty()) {

                model.setBarcodeTypeName(getBarcode(resultFormat));
                model.setBarcodeSortName(getBarcode(resultFormat));


            } else {
                model.setBarcodeTypeName(binding.editName.getText().toString());
            }

            model.setResultFormat(resultFormat);
            model.setResultType(resultValueType);
            model.setResultValue(resultRawValue);
            Date currentTime = Calendar.getInstance().getTime();
            model.setScanDate(currentTime);
            try {
                Bitmap barcodeBitmap = CreateImage(resultRawValue, resultFormat);
                model.setImage(AppConstant.convertBitmapToByteArray(barcodeBitmap));
            } catch (WriterException e) {
            }
            AppConstant.BarcodeModelResult = model;
            barcodeScanner = BarcodeScanning.getClient();
            Bitmap bitmap = null;
            bitmap = AppConstant.convertCompressedByteArrayToBitmap(model.getImage());
            if (barcodeScanner != null) {
                barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(barcodes -> {
                    if (!barcodes.isEmpty()) {
                        if (barcodes.get(0) != null) {
                            AppConstant.BarcodeResult = barcodes.get(0);
                            AppConstant.BarcodeModelResult = model;
                            AppConstant.isFromScanned = false;

                            AppConstant.IS_FROM_GENERATED_EDIT_ = true;
                            Bundle bundle = new Bundle();
                            bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, true);
                            ScanResult1Fragment fragobj = new ScanResult1Fragment();
                            fragobj.setArguments(bundle);

                            finish();
                        }
                    }
                });
            } else {
                System.out.println(">>>>>barcodeScanner nullll");
            }

        } else {
            BarcodeModel model = new BarcodeModel();

            model.setScanned(false);
            model.setNotes("");

            model.setBarcodeTypeName(getBarcode(resultFormat));
            model.setBarcodeSortName(getBarcode(resultFormat));


            model.setResultFormat(resultFormat);
            model.setResultType(resultValueType);
            model.setResultValue(resultRawValue);
            Date currentTime = Calendar.getInstance().getTime();
            model.setScanDate(currentTime);
            try {
                Bitmap barcodeBitmap = CreateImage(resultRawValue, resultFormat);
                model.setImage(AppConstant.convertBitmapToByteArray(barcodeBitmap));
            } catch (WriterException e) {
            }

            AppConstant.BarcodeModelResult = model;
            barcodeScanner = BarcodeScanning.getClient();
            Bitmap bitmap = null;
            bitmap = AppConstant.convertCompressedByteArrayToBitmap(model.getImage());

            if (barcodeScanner != null) {

                barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(barcodes -> {

                    if (!barcodes.isEmpty()) {
                        if (barcodes.get(0) != null) {
                            AppConstant.BarcodeResult = barcodes.get(0);
                            AppConstant.BarcodeModelResult = model;
                            AppConstant.isFromScanned = false;
                            AppConstant.IS_FROM_GENERATED_EDIT_ = true;

                            Bundle bundle = new Bundle();
                            bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, true);

                            ScanResult1Fragment fragobj = new ScanResult1Fragment();
                            fragobj.setArguments(bundle);
                            finish();
                        }
                    }
                });

            } else {
                System.out.println(">>>>>barcodeScanner nullll");
            }

        }
    }

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        int size = 660;
        int size_width = 660;
        int size_height = 264;
        switch (type) {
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
                    pixels[i * width + j] = 0xffffffff;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }


    private void valueFillIn(final Barcode hmsScan) {
        binding.editName.setText(editBarcodeModel.getBarcodeTypeName());


        System.out.println("=====>>>> : hmsScan.getFormat() " + hmsScan.getFormat());
        System.out.println("=====>>>> : hmsScan.getValueType() " + hmsScan.getValueType());


        try {
            Bitmap barcodeBitmap = CreateImage(hmsScan.getRawValue(), hmsScan.getFormat());
        } catch (WriterException e) {}

        if (hmsScan.getFormat() == Barcode.FORMAT_AZTEC) {

            binding.editCodeAztec.setText(hmsScan.getRawValue());
            binding.clCodeAztec.setVisibility(View.VISIBLE);
            binding.tvGenerateCode1Aztec.setVisibility(View.VISIBLE);

            binding.tvTitle.setText(R.string.code_Aztec);

        } else if (hmsScan.getFormat() == Barcode.FORMAT_DATA_MATRIX) {

            binding.editText.setText(hmsScan.getRawValue());
            binding.clText.setVisibility(View.VISIBLE);
            binding.tvGenerateText.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.text);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_PDF417) {

            binding.editCodePDF.setText(hmsScan.getRawValue());
            binding.clCodePDF.setVisibility(View.VISIBLE);
            binding.tvGenerateCodePDF.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.code_PDF417);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_93) {

            binding.editCode93.setText(hmsScan.getRawValue());
            binding.clCode93.setVisibility(View.VISIBLE);
            binding.tvGenerateCode93.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.code_CODE93);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_39) {
            binding.tvTitle.setText(R.string.code_CODE39);
            binding.editCode39.setText(hmsScan.getRawValue());
            binding.clCode39.setVisibility(View.VISIBLE);
            binding.tvGenerateCode39.setVisibility(View.VISIBLE);

        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_128) {

            binding.editCode128.setText(hmsScan.getRawValue());
            binding.clCode128.setVisibility(View.VISIBLE);
            binding.tvGenerateCode128.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.code_CODE128);

        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {

            binding.editCodeEAN13.setText(hmsScan.getRawValue());
            binding.clCodeEAN13.setVisibility(View.VISIBLE);
            binding.tvGenerateCodeEAN13.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.code_EAN13);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
            binding.editCodeEAN8.setText(hmsScan.getRawValue());
            binding.clCodeEAN8.setVisibility(View.VISIBLE);
            binding.tvGenerateCodeEAN8.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.code_EAN8);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_ITF) {
            binding.editCode14.setText(hmsScan.getRawValue());
            binding.clCode14.setVisibility(View.VISIBLE);
            binding.tvGenerateCode14.setVisibility(View.VISIBLE);

            binding.tvTitle.setText(R.string.code_ITF14);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {

            binding.editText.setText(hmsScan.getRawValue());
            binding.clText.setVisibility(View.VISIBLE);
            binding.tvGenerateText.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.text);
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {

            binding.editText.setText(hmsScan.getRawValue());
            binding.clText.setVisibility(View.VISIBLE);
            binding.tvGenerateText.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.text);
       } else if (hmsScan.getFormat() == Barcode.FORMAT_CODABAR) {

            binding.editText.setText(hmsScan.getRawValue());
            binding.clText.setVisibility(View.VISIBLE);
            binding.tvGenerateText.setVisibility(View.VISIBLE);
            binding.tvTitle.setText(R.string.text);

        } else {
            if (hmsScan.getFormat() == Barcode.FORMAT_QR_CODE) {

                if (hmsScan.getValueType() == Barcode.TYPE_TEXT) {


                    binding.tvTitle.setText(R.string.text);
                    binding.editText.setText(hmsScan.getRawValue());
                    binding.clText.setVisibility(View.VISIBLE);
                    binding.tvGenerateText.setVisibility(View.VISIBLE);


                } else if (hmsScan.getValueType() == Barcode.TYPE_CALENDAR_EVENT) {
                    System.out.println("=====>>>> : TYPE_CALENDAR_EVENT " + hmsScan.getValueType());
                    binding.tvTitle.setText(R.string.event);

                    binding.clEvent.setVisibility(View.VISIBLE);
                    binding.tvGenerateEvent.setVisibility(View.VISIBLE);
                    Barcode.CalendarEvent calEvent = hmsScan.getCalendarEvent();

                    if (calEvent != null) {
                        binding.editEventTitle.setText(calEvent.getSummary());

                        if (calEvent.getDescription() == null || calEvent.getDescription().isEmpty()) {
                            binding.editDescription.setText("");
                        } else {
                            binding.editDescription.setText(calEvent.getDescription());
                        }

                        binding.editLocation.setText(calEvent.getLocation());

                        long startLong = getTime(calEvent.getStart());
                        String dateStrStart = new SimpleDateFormat("MM/dd/yy", Locale.US)
                                .format(new Date(startLong));
                        String timeStrStart = new SimpleDateFormat("HH:mm", Locale.US)
                                .format(new Date(startLong));

                        long endLong = getTime(calEvent.getEnd());
                        String dateStrEnd = new SimpleDateFormat("MM/dd/yy", Locale.US)
                                .format(new Date(endLong));
                        String timeStrEnd = new SimpleDateFormat("HH:mm", Locale.US)
                                .format(new Date(endLong));

                        binding.tvTitleStartEvent.setText(dateStrStart);
                        binding.tvTimeStartEvent.setText(timeStrStart);
                        binding.tvTitleEndEvent.setText(dateStrEnd);
                        binding.tvTimeEndEvent.setText(timeStrEnd);


                    }
                } else if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                    System.out.println("=====>>>> : TYPE_CONTACT_INFO " + hmsScan.getValueType());
                    binding.tvTitle.setText(R.string.Contact);

                    binding.clContact.setVisibility(View.VISIBLE);
                    binding.tvGenerateContact.setVisibility(View.VISIBLE);
                    Barcode.ContactInfo contactEvent = hmsScan.getContactInfo();

                    if (contactEvent != null) {
                        if (!contactEvent.getAddresses().isEmpty()) {
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getAddresses().size(); i++) {
                                builder.append(Arrays.toString(contactEvent.getAddresses().get(i).getAddressLines()));
                                if (i < contactEvent.getUrls().size())
                                    builder.append(", ");
                            }

                            String strAdd = builder.toString().replace("[", "").replace("]", "")
                                    .replace(",", "");

                            binding.editAddress.setText(strAdd);
                        } else {
                            binding.editAddress.setText("");
                        }

                        if (contactEvent.getName() == null) {
                            binding.editFullNAme.setText("");
                        } else {
                            binding.editFullNAme.setText(contactEvent.getName().getFormattedName());
                        }

                        if (contactEvent.getOrganization() == null || contactEvent.getOrganization().isEmpty()) {
                            binding.editCompany.setText("");
                        } else {
                            binding.editCompany.setText(contactEvent.getOrganization());
                        }

                        if (!contactEvent.getPhones().isEmpty()) {
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getPhones().size(); i++) {
                                builder.append(contactEvent.getPhones().get(i).getNumber());
                                if (i < contactEvent.getPhones().size() - 1)
                                    builder.append(", ");
                            }
                            binding.editPhone.setText(builder.toString());
                        } else {
                            binding.editPhone.setText("");
                        }

                        if (!contactEvent.getEmails().isEmpty()) {

                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getEmails().size(); i++) {
                                builder.append(contactEvent.getEmails().get(i).getAddress());
                                if (i < contactEvent.getEmails().size() - 1)
                                    builder.append(", ");
                            }
                            binding.editConatctEmail.setText(builder.toString());
                        } else {
                            binding.editConatctEmail.setText("");
                        }

                        if (!contactEvent.getUrls().isEmpty()) {
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getUrls().size(); i++) {
                                builder.append(contactEvent.getUrls().get(i));
                                if (i < contactEvent.getUrls().size() - 1)
                                    builder.append(", ");
                            }
                            binding.editContactLink.setText(builder.toString());
                        } else {
                            binding.editContactLink.setText("");
                        }

                    }

                } else if (hmsScan.getValueType() == Barcode.TYPE_EMAIL) {

                    binding.clEmail.setVisibility(View.VISIBLE);
                    binding.tvGenerateEmail.setVisibility(View.VISIBLE);
                    binding.tvTitle.setText(R.string.Email);

                    Barcode.Email emailObj = hmsScan.getEmail();

                    if (emailObj != null) {

                        if (emailObj.getAddress() == null || emailObj.getAddress().isEmpty()) {
                            binding.editEmail.setText("");
                        } else {
                            binding.editEmail.setText(emailObj.getAddress());
                        }
                        if (emailObj.getSubject() == null || emailObj.getSubject().isEmpty()) {
                            binding.editSubject.setText("");
                        } else {
                            binding.editSubject.setText(emailObj.getSubject());
                        }
                        if (emailObj.getBody() == null || emailObj.getBody().isEmpty()) {
                            binding.editBody.setText("");
                        } else {
                            binding.editBody.setText(emailObj.getBody());
                        }
                    }


                } else if (hmsScan.getValueType() == Barcode.TYPE_GEO) {


                } else if (hmsScan.getValueType() == Barcode.TYPE_PHONE) {
                    binding.clPhone.setVisibility(View.VISIBLE);
                    binding.tvGeneratePhone.setVisibility(View.VISIBLE);
                    binding.tvTitle.setText(R.string.Phone);

                    Barcode.Phone phone = hmsScan.getPhone();

                    if (phone != null) {
                        System.out.println(">???????????? :" + phone.getNumber());
                        binding.editTelPhone.setText(phone.getNumber());

                    }

                } else if (hmsScan.getValueType() == Barcode.TYPE_SMS) {

                    binding.clSMS.setVisibility(View.VISIBLE);
                    binding.tvGenerateSMS.setVisibility(View.VISIBLE);
                    binding.tvTitle.setText(R.string.SMS);

                    Barcode.Sms sms = hmsScan.getSms();

                    if (sms != null) {
                        binding.editSMSPhone.setText(sms.getPhoneNumber());
                        binding.editSMS.setText(sms.getMessage());


                    }


                } else if (hmsScan.getValueType() == Barcode.TYPE_WIFI) {
                    System.out.println("=====>>>> : TYPE_WIFI " + hmsScan.getValueType());

                    binding.tvTitle.setText(R.string.wifi);

                    binding.clWIFI.setVisibility(View.VISIBLE);
                    binding.tvGenerateWIFI.setVisibility(View.VISIBLE);
                    Barcode.WiFi wiFiConnectionInfo = hmsScan.getWifi();

                    if (wiFiConnectionInfo != null) {
                        binding.editSSID.setText(wiFiConnectionInfo.getSsid());
                        switch (wiFiConnectionInfo.getEncryptionType()) {
                            case Barcode.WiFi.TYPE_WPA:
                                binding.spinnerWifi.setSelection(0);
                                break;
                            case Barcode.WiFi.TYPE_OPEN:
                                binding.spinnerWifi.setSelection(1);
                                break;
                            case Barcode.WiFi.TYPE_WEP:
                                binding.spinnerWifi.setSelection(2);
                                break;
                        }
                        binding.editPassword.setText(wiFiConnectionInfo.getPassword());


                    }
                } else if (hmsScan.getValueType() == Barcode.TYPE_URL) {

                    binding.tvTitle.setText(R.string.website);

                    binding.editWebsite.setText(hmsScan.getRawValue());

                    binding.clWebsite.setVisibility(View.VISIBLE);
                    binding.tvGenerateWebsite.setVisibility(View.VISIBLE);


                } else {
                    binding.clText.setVisibility(View.VISIBLE);
                    binding.tvGenerateText.setVisibility(View.VISIBLE);
                    binding.editText.setText(R.string.text);
                    binding.tvTitle.setText(R.string.text);
                }
            }

            else if (hmsScan.getValueType() == Barcode.TYPE_DRIVER_LICENSE) {

                binding.editText.setVisibility(View.VISIBLE);
                binding.clText.setVisibility(View.VISIBLE);
                binding.tvGenerateText.setVisibility(View.VISIBLE);
                binding.tvTitle.setText(R.string.text);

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
            } else {
                binding.editText.setVisibility(View.VISIBLE);
                binding.clText.setVisibility(View.VISIBLE);
                binding.tvGenerateText.setVisibility(View.VISIBLE);
                binding.tvTitle.setText(R.string.text);
            }
        }
    }

    private long getTime(Barcode.CalendarDateTime calendarDateTime) {
        android.icu.util.Calendar calendar = null;
        calendar = android.icu.util.Calendar.getInstance();
        calendar.set(calendarDateTime.getYear(), calendarDateTime.getMonth() - 1, calendarDateTime.getDay(),
                calendarDateTime.getHours(), calendarDateTime.getMinutes(), calendarDateTime.getSeconds());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return calendar.getTime().getTime();
        }
        return 0;
    }

    String getBarcode(int barcodes){
        String type = getString(R.string.text);
        if (barcodes == Barcode.FORMAT_QR_CODE) {
            switch (barcodes) {
                case Barcode.TYPE_URL:
                    type = getString(R.string.website);
                    break;
                case Barcode.TYPE_WIFI:
                    type = getString(R.string.wifi);
                    break;
                case Barcode.TYPE_CALENDAR_EVENT:
                    type = getString(R.string.event);
                    break;
                case Barcode.TYPE_CONTACT_INFO:
                    type = getString(R.string.Contact);
                    break;
                case Barcode.TYPE_SMS:
                    type = getString(R.string.SMS);
                    break;
                case Barcode.TYPE_PHONE:
                    type = getString(R.string.Phone);
                    break;
                case Barcode.TYPE_EMAIL:
                    type = getString(R.string.email);
                    break;
                default:
                    type = getString(R.string.text);
                    break;
            }
        } else {
            switch (barcodes) {
                case Barcode.FORMAT_CODE_128:
                    type = getString(R.string.code_CODE128);
                    break;
                case Barcode.FORMAT_CODE_93:
                    type = getString(R.string.code_CODE93);
                    break;
                case Barcode.FORMAT_CODE_39:
                    type = getString(R.string.code_CODE39);
                    break;
                case Barcode.FORMAT_EAN_13:
                    type = getString(R.string.code_EAN13);
                    break;
                case Barcode.FORMAT_EAN_8:
                    type = getString(R.string.code_EAN8);
                    break;
                case Barcode.FORMAT_PDF417:
                    type = getString(R.string.code_PDF417);
                    break;
                case Barcode.FORMAT_ITF:
                    type = getString(R.string.code_ITF14);
                    break;
                case Barcode.FORMAT_AZTEC:
                    type = getString(R.string.code_Aztec);
                    break;
                default:
                    type = getString(R.string.text);
                    break;
            }
        }
        return type;
    }

}