package com.myQRApp.ui.fragment;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.databinding.FragmentGenerateBarcodeBinding;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.SpUtil;

import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class GenerateBarcodeFragment extends Fragment implements View.OnClickListener {
    public BarcodeScanner barcodeScanner;
    protected Configuration mPrevConfig;
    int startYear, startMonth, startDay, startHour, startMinute;
    int endYear, endMonth, endDay, endHour, endMinute;
    private FragmentGenerateBarcodeBinding binding;
    private int selectedPos = 0;
    private boolean isQrcode = true;
    private DatePickerDialog datePickerDialogStart, datePickerDialogEnd;
    private String startDateTime;
    private String endDateTime;
    private TimePickerDialog timePickerDialogStart;
    private TimePickerDialog timePickerDialogEnd;
    private boolean isEditModel;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            selectedPos = getArguments().getInt(AppConstant.SELECTED_CODE_POS);
            isQrcode = getArguments().getBoolean(AppConstant.SELECTED_CODE_IS_QR);
            isEditModel = getArguments().getBoolean(AppConstant.IS_EDIT_MODEL);
        }
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }


    @SuppressLint("DefaultLocale")
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("");
        binding = FragmentGenerateBarcodeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.clTop.setBackgroundColor(Color.parseColor(colorChange));
        Window window = requireActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        binding.tvBack.setText(R.string.back);
        binding.clWebsite.setVisibility(View.GONE);
        binding.clText.setVisibility(View.GONE);
        binding.clWIFI.setVisibility(View.GONE);
        binding.clEvent.setVisibility(View.GONE);
        binding.clContact.setVisibility(View.GONE);
        binding.clSMS.setVisibility(View.GONE);
        binding.clPhone.setVisibility(View.GONE);
        binding.clEmail.setVisibility(View.GONE);
        binding.clCode128.setVisibility(View.GONE);
        binding.clCode39.setVisibility(View.GONE);
        binding.clCode93.setVisibility(View.GONE);
        binding.clCodeEAN13.setVisibility(View.GONE);
        binding.clCodeEAN8.setVisibility(View.GONE);
        binding.clCodePDF.setVisibility(View.GONE);
        binding.clCode14.setVisibility(View.GONE);
        binding.clCodeAztec.setVisibility(View.GONE);

        binding.tvHttps.setOnClickListener(this);
        binding.tvWWW.setOnClickListener(this);
        binding.tvCom.setOnClickListener(this);
        binding.tvTimeStartEvent.setOnClickListener(this);
        binding.tvTimeEndEvent.setOnClickListener(this);
        binding.tvTitleStartEvent.setOnClickListener(this);
        binding.tvTitleEndEvent.setOnClickListener(this);
        binding.tvGenerateWebsite.setOnClickListener(this);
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
        binding.tvBack.setOnClickListener(this);

        //WIFI
        String[] wifiSecList = {"WPA/WPA2", "WEB", "-"};
        ArrayAdapter ad = new ArrayAdapter(requireContext(), R.layout.item_wifi_spinner, wifiSecList);
        binding.spinnerWifi.setAdapter(ad);

        binding.ivWifiHidePwd.setOnClickListener(view -> {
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
        datePickerDialogStart = new DatePickerDialog(requireContext(), (datePicker, year12, month12, dayOfMonth) -> {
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

            binding.tvTimeStartEvent.setText(String.format("%s:%s", startHourstr12, startMinutestr12));

            binding.tvTitleStartEvent.setText(String.format("%s/%s/%d", startDaystr12, startMonthstr12, startYear));

        }, year, month, day);

        timePickerDialogStart = new TimePickerDialog(requireContext(), (timePicker, hourOfDay, minute12) -> {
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
            binding.tvTimeStartEvent.setText(String.format("%s:%s", startHourstr1, startMinutestr1));
        }, hour, minute, DateFormat.is24HourFormat(requireContext()));


        datePickerDialogEnd = new DatePickerDialog(requireContext(), (datePicker, year1, month1, dayOfMonth) -> {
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
            binding.tvTitleEndEvent.setText(String.format("%s/%s/%d", endDaystr, endMonthstr, endYear));
//                timePickerDialogEnd.show();
        }, year, month, day);

        timePickerDialogEnd = new TimePickerDialog(requireContext(), (timePicker, hourOfDay, minute1) -> {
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

            binding.tvTimeEndEvent.setText(String.format("%s:%s", endHourstr, endMinutestr));
        }, hour, minute, DateFormat.is24HourFormat(requireContext()));


        if (isEditModel) {
            binding.llEditName.setVisibility(View.GONE);
            binding.tvGenerateWebsite.setText(getString(R.string.update_edit));
            binding.tvGenerateText.setText(getString(R.string.update_edit));
            binding.tvGenerateWIFI.setText(getString(R.string.update_edit));
            binding.tvGenerateEvent.setText(getString(R.string.update_edit));
            binding.tvGenerateContact.setText(getString(R.string.update_edit));
            binding.tvGenerateSMS.setText(getString(R.string.update_edit));
            binding.tvGeneratePhone.setText(getString(R.string.update_edit));
            binding.tvGenerateEmail.setText(getString(R.string.update_edit));
            binding.tvGenerateCode128.setText(getString(R.string.update_edit));
            binding.tvGenerateCode39.setText(getString(R.string.update_edit));
            binding.tvGenerateCode93.setText(getString(R.string.update_edit));
            binding.tvGenerateCodeEAN13.setText(getString(R.string.update_edit));
            binding.tvGenerateCodeEAN8.setText(getString(R.string.update_edit));
            binding.tvGenerateCodePDF.setText(getString(R.string.update_edit));
            binding.tvGenerateCode14.setText(getString(R.string.update_edit));
            binding.tvGenerateCode1Aztec.setText(getString(R.string.update_edit));

            barcodeScanner = BarcodeScanning.getClient();
            Bitmap bitmap = null;
            //todo bitmap

            //website
//            binding.editWebsite.setText();

        } else {
            binding.llEditName.setVisibility(View.GONE);

            if (isQrcode) {
                switch (selectedPos) {
                    case AppConstant.WEBSITE:
                        binding.clWebsite.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.website);
                        break;
                    case AppConstant.COPY:
                        binding.clCopyClip.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.copy);

                        break;
                    case AppConstant.TEXT:
                        binding.clText.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.text);
                        break;
                    case AppConstant.WIFI:
                        binding.clWIFI.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.wifi);
                        break;
                    case AppConstant.EVENT:
                        binding.clEvent.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.event);
                        break;
                    case AppConstant.CONTACT:
                        binding.clContact.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.Contact);
                        break;
                    case AppConstant.SMS:
                        binding.clSMS.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.SMS);
                        break;
                    case AppConstant.PHONE:
                        binding.clPhone.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.Phone);

                        break;
                    case AppConstant.EMAIL:
                        binding.tvTitle.setText(R.string.Email);
                        binding.clEmail.setVisibility(View.VISIBLE);

                        break;

                    default:
                        binding.tvTitle.setText(R.string.text);
                        binding.clText.setVisibility(View.VISIBLE);
                        break;
                }
            } else {
                switch (selectedPos) {
                    case AppConstant.CODE128:
                        binding.clCode128.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE128);
                        break;
                    case AppConstant.CODE39:
                        binding.clCode39.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE39);
                        break;
                    case AppConstant.CODE93:
                        binding.clCode93.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_CODE93);
                        break;
                    case AppConstant.EAN13:
                        binding.clCodeEAN13.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_EAN13);
                        break;
                    case AppConstant.EAN8:
                        binding.clCodeEAN8.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_EAN8);
                        break;
                    case AppConstant.PDF417:
                        binding.clCodePDF.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_PDF417);
                        break;
                    case AppConstant.ITF14:
                        binding.clCode14.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_ITF14);
                        break;
                    case AppConstant.AZTEC:
                        binding.clCodeAztec.setVisibility(View.VISIBLE);
                        binding.tvTitle.setText(R.string.code_Aztec);
                        break;
                    default:
                        binding.tvTitle.setText(R.string.text);
                        binding.clText.setVisibility(View.VISIBLE);
                        break;
                }
            }
        }


        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == binding.tvGenerateWebsite.getId()) {
            if (binding.editWebsite.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyTextField, Toast.LENGTH_SHORT).show();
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
            binding.editWebsite.setText(String.format("%shttps://", binding.editWebsite.getText().toString()));
            binding.editWebsite.setSelection(binding.editWebsite.getText().length());
        } else if (view.getId() == binding.tvWWW.getId()) {
            binding.editWebsite.setText(String.format("%swww.", binding.editWebsite.getText().toString()));
            binding.editWebsite.setSelection(binding.editWebsite.getText().length());
        } else if (view.getId() == binding.tvCom.getId()) {
            binding.editWebsite.setText(String.format("%s.com", binding.editWebsite.getText().toString()));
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
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_TEXT, binding.editText.getText().toString());
            }
        } else if (view.getId() == binding.tvGenerateWIFI.getId()) {
            if (binding.editSSID.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String[] wifiSecList2 = {"WPA", "WEB", "OPEN"};
                String ssid = binding.editSSID.getText().toString();
                String sec = wifiSecList2[binding.spinnerWifi.getSelectedItemPosition()];
                String pwd = binding.editPassword.getText().toString();

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_WIFI, "Network Name :" + ssid + "Type:" + sec + "Password" + pwd);
            }
        } else if (view.getId() == binding.tvGenerateEvent.getId()) {
            if (binding.editEventTitle.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), "Please enter title", Toast.LENGTH_SHORT).show();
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

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_CALENDAR_EVENT, builder);
            }
        } else if (view.getId() == binding.tvGenerateContact.getId()) {
            if (binding.editFullNAme.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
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


                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_CONTACT_INFO, builder);
            }
        } else if (view.getId() == binding.tvGenerateSMS.getId()) {
            if (binding.editSMSPhone.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String phone = binding.editSMSPhone.getText().toString();
                String sms = binding.editSMS.getText().toString();

                String builder = "SMSTO:" + phone + ":" + sms;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_SMS, builder);
            }
        } else if (view.getId() == binding.tvGeneratePhone.getId()) {
            if (binding.editTelPhone.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String phone = binding.editTelPhone.getText().toString();

                String builder = "tel:" + phone;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_PHONE, builder);
            }
        } else if (view.getId() == binding.tvGenerateEmail.getId()) {
            if (binding.editEmail.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterTextEmail, Toast.LENGTH_SHORT).show();
            } else {
                String email = binding.editEmail.getText().toString();
                String subject = binding.editSubject.getText().toString();
                String body = binding.editBody.getText().toString();

                String builder = "mailto:" + email + "?subject=" + subject + "&body=" + body;

                System.out.println(">>>>>>>start ss end" + startDateTime);
                System.out.println(">>>>>>>start dd end" + endDateTime);

                insertBarcode(Barcode.FORMAT_QR_CODE, Barcode.TYPE_EMAIL, builder);
            }
        } else if (view.getId() == binding.tvGenerateCode128.getId()) {
            if (binding.editCode128.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                Pattern p = Pattern.compile("[^a-z0-9 ]", Pattern.CASE_INSENSITIVE);
                Matcher str = p.matcher(binding.editCode128.getText().toString());
                boolean b = str.find();

                if (b) {
                    Toast.makeText(requireContext(), "Special character not allowed.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String codeStr = binding.editCode128.getText().toString();
                insertBarcode(Barcode.FORMAT_CODE_128, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCode39.getId()) {
            if (binding.editCode39.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String codeStr = binding.editCode39.getText().toString();

                boolean b = codeStr.matches("[A-Z0-9-/. $+%*]*");

                if (!b) {
                    Toast.makeText(requireContext(), "Special character not allowed.", Toast.LENGTH_SHORT).show();
                    return;
                }
                insertBarcode(Barcode.FORMAT_CODE_39, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCode93.getId()) {
            if (binding.editCode93.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                String codeStr = binding.editCode93.getText().toString();

                boolean b = codeStr.matches("[A-Z0-9-/. $+%*]*");

                if (!b) {
                    Toast.makeText(requireContext(), "Special character not allowed.", Toast.LENGTH_SHORT).show();
                    return;
                }
                insertBarcode(Barcode.FORMAT_CODE_93, Barcode.TYPE_TEXT, codeStr);
            }
        } else if (view.getId() == binding.tvGenerateCodeEAN13.getId()) {
            if (binding.editCodeEAN13.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                if (binding.editCodeEAN13.getText().toString().length() == 13) {

                    String str13 = binding.editCodeEAN13.getText().toString();

                    String char133 = String.valueOf(str13.charAt(str13.length() - 1));
                    String char00 = String.valueOf(str13.charAt(0));
                    if (char133.equals(char00)) {

                        String str133 = str13.substring(0, str13.length() - 1);

                        System.out.println(">>>>>>>>str13str13 : " + str133);

                        insertBarcode(Barcode.FORMAT_EAN_13, Barcode.TYPE_TEXT, str133);
                    } else {
                        Toast.makeText(requireContext(), "Check number should be " + char00 + ".", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "Content should be 13 characters.", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCodeEAN8.getId()) {
            if (binding.editCodeEAN8.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {

                if (binding.editCodeEAN8.getText().toString().length() == 8) {

                    String str8 = binding.editCodeEAN8.getText().toString();

                    String char8 = String.valueOf(str8.charAt(str8.length() - 1));
                    if (char8.equals("0")) {

                        String str88 = str8.substring(0, str8.length() - 1);

                        System.out.println(">>>>>>>>str88str88 : " + str88);

                        insertBarcode(Barcode.FORMAT_EAN_8, Barcode.TYPE_TEXT, str88);
                    } else {
                        Toast.makeText(requireContext(), "Check number should be 0", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "Content should be 8 characters.", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCodePDF.getId()) {
            if (binding.editCodePDF.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_PDF417, Barcode.TYPE_TEXT, binding.editCodePDF.getText().toString());
            }
        } else if (view.getId() == binding.tvGenerateCode14.getId()) {
            if (binding.editCode14.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                if (binding.editCode14.getText().toString().length() == 14) {
                    insertBarcode(Barcode.FORMAT_ITF, Barcode.TYPE_TEXT, binding.editCode14.getText().toString());
                } else {
                    Toast.makeText(requireContext(), "Entered valid ITF14", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (view.getId() == binding.tvGenerateCode1Aztec.getId()) {
            if (binding.editCodeAztec.getText().toString().isEmpty()) {
                Toast.makeText(requireContext(), R.string.emptyEnterText, Toast.LENGTH_SHORT).show();
            } else {
                insertBarcode(Barcode.FORMAT_AZTEC, Barcode.TYPE_TEXT, binding.editCodeAztec.getText().toString());
            }
        } else if (view.getId() == binding.tvBack.getId()) {
            requireActivity().onBackPressed();
        }
    }

    void insertBarcode(int resultFormat, int resultValueType, String resultRawValue) {

    }

}