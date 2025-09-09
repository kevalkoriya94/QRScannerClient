package com.myQRApp.ui.fragment;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.icu.util.Calendar;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.myQRApp.R;
import com.myQRApp.action.CalendarEventAction;
import com.myQRApp.action.ContactInfoAction;
import com.myQRApp.action.DialAction;
import com.myQRApp.action.EmailAction;
import com.myQRApp.action.LocationAction;
import com.myQRApp.action.SMSAction;
import com.myQRApp.action.wifi.WifiConfigManager;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.databinding.FragmentScanResultBinding;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.SpUtil;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;


public class ScanResultFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final SparseArray<Integer> addressMap = new SparseArray<>();
    private static final SparseArray<Integer> phoneMap = new SparseArray<>();
    private static final SparseArray<Integer> emailMap = new SparseArray<>();

    static {
        addressMap.put(Barcode.Address.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
        addressMap.put(Barcode.Address.TYPE_WORK, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK);
        addressMap.put(Barcode.Address.TYPE_HOME, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
        phoneMap.put(Barcode.Phone.TYPE_WORK, ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
        phoneMap.put(Barcode.Phone.TYPE_HOME, ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_FAX, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER_FAX);
        phoneMap.put(Barcode.Phone.TYPE_MOBILE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        emailMap.put(Barcode.Email.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
        emailMap.put(Barcode.Email.TYPE_WORK, ContactsContract.CommonDataKinds.Email.TYPE_WORK);
        emailMap.put(Barcode.Email.TYPE_HOME, ContactsContract.CommonDataKinds.Email.TYPE_HOME);

    }

    final int CalendarEvent = 0x3300;
    Barcode hmsScan;
    FragmentScanResultBinding binding;
    private boolean isFromHistory = false;
    private boolean isFromGeneratedEdit = false;
    private Barcode.WiFi wiFiConnectionInfo;

    public ScanResultFragment() {
        // Required empty public constructor
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("scanresult");
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String mParam1 = getArguments().getString(ARG_PARAM1);
            String mParam2 = getArguments().getString(ARG_PARAM2);
            System.out.println(">>>>>>>>>MPARAM1: " + mParam1);
            isFromHistory = getArguments().getBoolean(AppConstant.IS_FROM_HISTORY);
            isFromGeneratedEdit = getArguments().getBoolean(AppConstant.IS_FROM_GENERATED_EDIT);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("scanresult");
        binding = FragmentScanResultBinding.inflate(inflater, container, false);


        binding.tvBack.setText(R.string.back);
        binding.tvBack.setOnClickListener(view -> requireActivity().onBackPressed());

        hmsScan = AppConstant.BarcodeResult;

        binding.tvEditRename.setOnClickListener(view -> {
        });

        valueFillIn(hmsScan);

        binding.clNotes.setVisibility(View.GONE);
        binding.tvAddNote.setText(R.string.Add_Note);

        binding.tvShare.setOnClickListener(view -> {
        });
        binding.tvAddNote.setOnClickListener(view -> {
        });
        binding.tvSave.setOnClickListener(view -> {
        });
        return binding.getRoot();
    }


    @SuppressLint("DefaultLocale")
    private void valueFillIn(final Barcode hmsScan) {
        if (isFromHistory) {
            binding.tvTitle.setText(R.string.history);
        }

        if (isFromGeneratedEdit) {
            binding.tvEditRename.setText(R.string.edit);
        } else {
            binding.tvEditRename.setText(R.string.rename);
        }

        binding.llQrcode.setVisibility(View.GONE);
        binding.llBarcode.setVisibility(View.GONE);

        binding.clDisplay1.setVisibility(View.GONE);
        binding.clDisplay2.setVisibility(View.GONE);
        binding.clDisplay3.setVisibility(View.GONE);
        binding.clDisplay4.setVisibility(View.GONE);
        binding.clDisplay5.setVisibility(View.GONE);
        binding.clDisplay6.setVisibility(View.GONE);

        binding.ivCopyIcon.setVisibility(View.VISIBLE);
        binding.ivIconType.setVisibility(View.VISIBLE);
        binding.ivCopyIcon2.setVisibility(View.VISIBLE);
        binding.ivIconType2.setVisibility(View.VISIBLE);
        binding.ivCopyIcon3.setVisibility(View.VISIBLE);
        binding.ivIconType3.setVisibility(View.VISIBLE);
        binding.ivCopyIcon4.setVisibility(View.VISIBLE);
        binding.ivIconType4.setVisibility(View.VISIBLE);
        binding.ivCopyIcon5.setVisibility(View.VISIBLE);
        binding.ivIconType5.setVisibility(View.VISIBLE);
        binding.ivCopyIcon6.setVisibility(View.VISIBLE);
        binding.ivIconType6.setVisibility(View.VISIBLE);

        binding.ivIconType.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon.setImageResource(R.drawable.ic_copy);
        binding.ivIconType2.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon2.setImageResource(R.drawable.ic_copy);
        binding.ivIconType3.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon3.setImageResource(R.drawable.ic_copy);
        binding.ivIconType4.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon4.setImageResource(R.drawable.ic_copy);
        binding.ivIconType5.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon5.setImageResource(R.drawable.ic_copy);
        binding.ivIconType6.setImageResource(R.drawable.icon_plaintext);
        binding.ivCopyIcon6.setImageResource(R.drawable.ic_copy);

        binding.clDisplay0.setVisibility(View.GONE);
        binding.ivCopyIcon0.setVisibility(View.VISIBLE);
        binding.ivCopyIcon0.setImageResource(R.drawable.ic_copy);

        System.out.println("=====>>>> : hmsScan.getFormat() " + hmsScan.getFormat());
        System.out.println("=====>>>> : hmsScan.getValueType() " + hmsScan.getValueType());

        binding.tvResultCode.setText(hmsScan.getRawValue());

        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_COPY)) {
            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(requireContext(), "Copied to clipboard!");
        }
        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_PASTE)) {

            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);

            ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
            String pasteData = "";
            // If it does contain data, decide if you can handle the data.
            if (!(clipboard.hasPrimaryClip())) {
            } else if (!(clipboard.getPrimaryClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN))) {
                // since the clipboard has data but it is not plain text
            } else {
                //since the clipboard contains plain text.
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                // Gets the clipboard as text.
                pasteData = item.getText().toString();
            }
        }

        try {
            Bitmap barcodeBitmap = CreateImage(hmsScan.getRawValue(), hmsScan.getFormat());
            binding.ivBarCode.setImageBitmap(barcodeBitmap);
        } catch (WriterException ignored) {
        }

        if (hmsScan.getFormat() == Barcode.FORMAT_AZTEC) {
            binding.tvIconName0.setText(R.string.code_Aztec);
            binding.tvTitle.setText(R.string.code_Aztec);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_DATA_MATRIX) {
            binding.tvIconName0.setText(R.string.code_DATAMATRIX);
            binding.tvTitle.setText(R.string.code_DATAMATRIX);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_PDF417) {
            binding.tvIconName0.setText(R.string.code_DATAMATRIX);
            binding.tvTitle.setText(R.string.code_DATAMATRIX);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_93) {
            binding.tvIconName0.setText(R.string.code_CODE93);
            binding.tvTitle.setText(R.string.code_CODE93);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_39) {
            binding.tvIconName0.setText(R.string.code_CODE39);
            binding.tvTitle.setText(R.string.code_CODE39);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_128) {
            binding.tvIconName0.setText(R.string.code_CODE128);
            binding.tvTitle.setText(R.string.code_CODE128);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {
            binding.tvIconName0.setText(R.string.code_EAN13);
            binding.tvTitle.setText(R.string.code_EAN13);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
            binding.tvIconName0.setText(R.string.code_EAN8);
            binding.tvTitle.setText(R.string.code_EAN8);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_ITF) {
            binding.tvIconName0.setText(R.string.code_ITF14);
            binding.tvTitle.setText(R.string.code_ITF14);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
            binding.tvIconName0.setText(R.string.code_UPCA);
            binding.tvTitle.setText(R.string.code_UPCA);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
            binding.tvIconName0.setText(R.string.code_UPCE);
            binding.tvTitle.setText(R.string.code_UPCE);
            displayBarcode();
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODABAR) {
            binding.tvIconName0.setText(R.string.code_CODABAR);
            binding.tvTitle.setText(R.string.code_CODABAR);
            displayBarcode();

        } else {

            //Show the barcode result.
            if (hmsScan.getFormat() == Barcode.FORMAT_QR_CODE) {

                binding.llQrcode.setVisibility(View.VISIBLE);

                if (hmsScan.getValueType() == Barcode.TYPE_TEXT) {
                    System.out.println("=====>>>> : TYPE_TEXT " + hmsScan.getValueType());
                    binding.ivIconType.setImageResource(R.drawable.icon_plaintext);
                    binding.tvTitle.setText(R.string.text);

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvResultCode.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon, hmsScan.getRawValue());
                    copyResult(binding.ivIconType, hmsScan.getRawValue());
                    copyResult(binding.tvCopy, hmsScan.getRawValue());

                    binding.tvCopy.setVisibility(View.GONE);

                    binding.tvSearch.setOnClickListener(v -> {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                            Toast.makeText(requireContext(), "Webview", Toast.LENGTH_SHORT).show();

                        }
                    });
                } else if (hmsScan.getValueType() == Barcode.TYPE_CALENDAR_EVENT) {
                    System.out.println("=====>>>> : TYPE_CALENDAR_EVENT " + hmsScan.getValueType());
                    binding.tvTitle.setText(R.string.event);

                    Barcode.CalendarEvent calEvent = hmsScan.getCalendarEvent();

                    if (calEvent != null) {
                        binding.tvResultCode.setText(calEvent.getSummary());

                        if (calEvent.getDescription() == null || calEvent.getDescription().isEmpty()) {
                            binding.tvResultCode2.setText(R.string.no_detail_found);
                        } else {
                            binding.tvResultCode2.setText(calEvent.getDescription());
                        }

                        binding.tvResultCode3.setText(calEvent.getLocation());

                        long startLong = getTime(calEvent.getStart());
                        String dateString = new SimpleDateFormat("dd/MM/yy • HH:mm", Locale.US)
                                .format(new Date(startLong));

                        long endLong = getTime(calEvent.getEnd());
                        String endDateString = new SimpleDateFormat("dd/MM/yy • HH:mm", Locale.US)
                                .format(new Date(endLong));

                        binding.tvResultCode4.setText(String.format("%s - %s", dateString, endDateString));

                        binding.ivIconType.setImageResource(R.drawable.icon_plaintext);
                        binding.ivIconType2.setImageResource(R.drawable.text);
                        binding.ivIconType3.setImageResource(R.drawable.location);
                        binding.ivIconType4.setImageResource(R.drawable.ic_history);

                        binding.ivCopyIcon4.setVisibility(View.GONE);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);
                        binding.clDisplay3.setVisibility(View.VISIBLE);
                        binding.clDisplay4.setVisibility(View.VISIBLE);

                        copyResult(binding.ivIconType, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivIconType2, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());
                        copyResult(binding.ivCopyIcon4, binding.tvResultCode4.getText().toString());

                        binding.tvCopy.setVisibility(View.GONE);
                        binding.tvSearch.setText(getText(R.string.add_event));
                        binding.tvSearch.setOnClickListener(v -> {
                            startActivity(CalendarEventAction.getCalendarEventIntent(hmsScan.getCalendarEvent()));
                            requireActivity().finish();
                        });

                    }
                } else if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                    System.out.println("=====>>>> : TYPE_CONTACT_INFO " + hmsScan.getValueType());
                    binding.tvTitle.setText(R.string.Contact);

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


                            binding.tvResultCode.setText(strAdd);
                        } else {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.Location, R.string.unavailable));
                        }

                        if (contactEvent.getName() == null) {
                            binding.tvResultCode4.setText(R.string.no_detail_found);
                        } else {
                            binding.tvResultCode2.setText(contactEvent.getName().getFormattedName());
                        }

                        if (contactEvent.getOrganization() == null || contactEvent.getOrganization().isEmpty()) {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.Company, R.string.unavailable));
                        } else {
                            binding.tvResultCode3.setText(contactEvent.getOrganization());
                        }

                        if (!contactEvent.getPhones().isEmpty()) {
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getPhones().size(); i++) {
                                builder.append(contactEvent.getPhones().get(i).getNumber());
                                if (i < contactEvent.getPhones().size() - 1)
                                    builder.append(", ");
                            }
                            binding.tvResultCode4.setText(builder.toString());
                        } else {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.Phone, R.string.unavailable));
                        }

                        if (!contactEvent.getEmails().isEmpty()) {

                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getEmails().size(); i++) {
                                builder.append(contactEvent.getEmails().get(i).getAddress());
                                if (i < contactEvent.getEmails().size() - 1)
                                    builder.append(", ");
                            }
                            binding.tvResultCode5.setText(builder.toString());
                        } else {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.email, R.string.unavailable));
                        }

                        if (!contactEvent.getUrls().isEmpty()) {
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < contactEvent.getUrls().size(); i++) {
                                builder.append(contactEvent.getUrls().get(i));
                                if (i < contactEvent.getUrls().size() - 1)
                                    builder.append(", ");
                            }
                            binding.tvResultCode6.setText(builder.toString());
                        } else {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.website, R.string.unavailable));
                        }

                        binding.ivIconType.setImageResource(R.drawable.location);
                        binding.ivIconType2.setImageResource(R.drawable.contact);
                        binding.ivIconType3.setImageResource(R.drawable.ic_company);
                        binding.ivIconType4.setImageResource(R.drawable.ic_phone);
                        binding.ivIconType5.setImageResource(R.drawable.email);
                        binding.ivIconType6.setImageResource(R.drawable.icon_weblink);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);
                        binding.clDisplay3.setVisibility(View.VISIBLE);
                        binding.clDisplay4.setVisibility(View.VISIBLE);
                        binding.clDisplay5.setVisibility(View.VISIBLE);
                        binding.clDisplay6.setVisibility(View.VISIBLE);

                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());
                        copyResult(binding.ivCopyIcon4, binding.tvResultCode4.getText().toString());
                        copyResult(binding.ivCopyIcon5, binding.tvResultCode5.getText().toString());
                        copyResult(binding.ivCopyIcon6, binding.tvResultCode6.getText().toString());

                        binding.tvCopy.setVisibility(View.GONE);

                        binding.tvSearch.setText(getText(R.string.add_contact));
                        binding.tvSearch.setOnClickListener(v -> startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getContactInfo())));
                        binding.ivIconType4.setOnClickListener(v -> {
                            //call
                            try {
                                Uri uri = Uri.parse("tel:" + binding.tvResultCode4.getText().toString());
                                Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                startActivity(intent);
                            } catch (Exception e) {
                            }
                        });
                        binding.ivIconType5.setOnClickListener(v -> {
                            //mail
                            startActivity(Intent.createChooser(EmailAction.getEmailInfo(binding.tvResultCode5.getText().toString(), "", ""), "Select email application."));
                        });
                        binding.ivIconType6.setOnClickListener(v -> {
                            //TODO webpage link
                            String url = binding.tvResultCode6.getText().toString();
                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                            Toast.makeText(requireContext(), "WEB", Toast.LENGTH_SHORT).show();
                        });
                    }
                } else if (hmsScan.getValueType() == Barcode.TYPE_EMAIL) {
                    binding.ivIconType.setImageResource(R.drawable.email);
                    binding.tvTitle.setText(R.string.Email);

                    Barcode.Email emailObj = hmsScan.getEmail();

                    if (emailObj != null) {

                        if (emailObj.getAddress() == null || emailObj.getAddress().isEmpty()) {
                            binding.tvResultCode.setText(R.string.no_email_found);
                        } else {
                            binding.tvResultCode.setText(emailObj.getAddress());
                        }
                        if (emailObj.getSubject() == null || emailObj.getSubject().isEmpty()) {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.subject, R.string.unavailable));
                        } else {
                            binding.tvResultCode2.setText(emailObj.getSubject());
                        }
                        if (emailObj.getBody() == null || emailObj.getBody().isEmpty()) {
                            binding.tvResultCode4.setText(String.format("%d %d", R.string.email_body, R.string.unavailable));
                        } else {
                            binding.tvResultCode3.setText(emailObj.getBody());
                        }

                        binding.ivIconType.setImageResource(R.drawable.email);
                        binding.ivIconType2.setImageResource(R.drawable.ic_subject);
                        binding.ivIconType3.setImageResource(R.drawable.ic_body);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);
                        binding.clDisplay3.setVisibility(View.VISIBLE);

                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());

                        copyResult(binding.tvResultCode2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.tvResultCode3, binding.tvResultCode3.getText().toString());

                        copyResult(binding.ivIconType2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivIconType3, binding.tvResultCode3.getText().toString());

                        binding.tvCopy.setVisibility(View.GONE);

                        binding.tvSearch.setText(getText(R.string.send_email));
                        binding.tvSearch.setOnClickListener(v -> {
                            startActivity(Intent.createChooser(EmailAction.getEmailInfo(hmsScan.getEmail()), "Select email application."));
                            //startActivity(EmailAction.getContactInfoIntent(result.getEmailContent()));
                        });
                        binding.ivIconType.setOnClickListener(v -> {
                            startActivity(Intent.createChooser(EmailAction.getEmailInfo(hmsScan.getEmail()), "Select email application."));
                            //startActivity(EmailAction.getContactInfoIntent(result.getEmailContent()));
                        });
                    }


                } else if (hmsScan.getValueType() == Barcode.TYPE_GEO) {
                    binding.tvTitle.setText(R.string.Location);

                    Barcode.GeoPoint geoPoint = hmsScan.getGeoPoint();

                    if (geoPoint != null) {
                        binding.tvResultCode.setText(String.format("%s : %s , %s", getString(R.string.Location), geoPoint.getLat(), geoPoint.getLng()));

                        copyResult(binding.tvCopy, hmsScan.getRawValue());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                        binding.ivIconType.setImageResource(R.drawable.ic_location);
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        if (LocationAction.checkMapAppExist(requireContext())) {
                            binding.tvSearch.setOnClickListener(v -> {
                                try {
                                    startActivity(LocationAction.getLoactionInfo(hmsScan.getGeoPoint()));
                                } catch (Exception e) {
                                }
                            });
                        } else {
                            Toast.makeText(requireContext(), "App not found!", Toast.LENGTH_SHORT).show();
                        }
                    }

                } else if (hmsScan.getValueType() == Barcode.TYPE_PHONE) {
                    binding.ivIconType.setImageResource(R.drawable.ic_phone);
                    binding.tvTitle.setText(R.string.Phone);

                    Barcode.Phone phone = hmsScan.getPhone();

                    if (phone != null) {
                        binding.tvResultCode.setText(phone.getNumber());
                        binding.tvSearch.setText(getText(R.string.call));
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        copyResult(binding.tvCopy, hmsScan.getRawValue());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                        binding.tvCopy.setText(getText(R.string.call));
                        binding.tvSearch.setText(getText(R.string.add_contact));

                        binding.tvCopy.setOnClickListener(v -> {
                            try {
                                startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                            } catch (Exception e) {
                            }
                        });
                        binding.tvSearch.setOnClickListener(v -> {
                            try {
                                startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getPhone().getNumber()));
                            } catch (Exception e) {
                            }
                        });

                        binding.ivIconType.setOnClickListener(v -> {
                            try {
                                startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                            } catch (Exception e) {
                            }
                        });
                        binding.tvResultCode.setOnClickListener(v -> {
                            try {
                                startActivity(DialAction.getDialIntent(hmsScan.getPhone()));
                            } catch (Exception e) {
                            }
                        });
                    }

                } else if (hmsScan.getValueType() == Barcode.TYPE_SMS) {
                    binding.tvTitle.setText(R.string.SMS);

                    Barcode.Sms sms = hmsScan.getSms();

                    if (sms != null) {
                        binding.tvResultCode.setText(sms.getPhoneNumber());
                        binding.tvResultCode2.setText(sms.getMessage());

                        binding.ivIconType.setImageResource(R.drawable.ic_phone);
                        binding.ivIconType2.setImageResource(R.drawable.ic_sms);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);

                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());

                        binding.tvCopy.setText(getText(R.string.send_sms));
                        binding.tvSearch.setText(getText(R.string.add_contact));

                        binding.tvCopy.setOnClickListener(v -> startActivity(SMSAction.getSMSInfo(hmsScan.getSms())));

                        binding.tvSearch.setOnClickListener(v -> {
                            try {
                                startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getSms().getPhoneNumber()));
                            } catch (Exception e) {
                            }
                        });

                        binding.ivIconType.setOnClickListener(v -> {
                            try {
                                Uri uri = Uri.parse("tel:" + binding.tvResultCode.getText().toString());
                                Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                startActivity(intent);
                            } catch (Exception e) {
                            }
                        });

                        binding.tvResultCode.setOnClickListener(v -> {
                            try {
                                Uri uri = Uri.parse("tel:" + binding.tvResultCode.getText().toString());
                                Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                startActivity(intent);
                            } catch (Exception e) {
                            }
                        });
                        binding.ivIconType2.setOnClickListener(v -> startActivity(SMSAction.getSMSInfo(hmsScan.getSms())));
                        binding.tvResultCode2.setOnClickListener(v -> startActivity(SMSAction.getSMSInfo(hmsScan.getSms())));
                    }

                } else if (hmsScan.getValueType() == Barcode.TYPE_WIFI) {

                    System.out.println("=====>>>> : TYPE_WIFI " + hmsScan.getValueType());

                    binding.ivIconType.setImageResource(R.drawable.ic_wifi_router);
                    binding.ivCopyIcon.setImageResource(R.drawable.ic_copy);
                    binding.ivIconType3.setImageResource(R.drawable.ic_lock);
                    binding.ivCopyIcon3.setImageResource(R.drawable.ic_copy);
                    binding.tvTitle.setText(R.string.wifi);

                    binding.tvSearch.setText(getText(R.string.connect_network));
                    wiFiConnectionInfo = hmsScan.getWifi();

                    if (wiFiConnectionInfo != null) {
                        binding.tvResultCode.setText(wiFiConnectionInfo.getSsid());
                        switch (wiFiConnectionInfo.getEncryptionType()) {
                            case Barcode.WiFi.TYPE_WPA:
                                binding.tvResultCode2.setText(R.string.WPA);
                                break;
                            case Barcode.WiFi.TYPE_OPEN:
                                binding.tvResultCode2.setText(R.string.open_caps);
                                break;
                            case Barcode.WiFi.TYPE_WEP:
                                binding.tvResultCode2.setText(R.string.WEP);
                                break;
                        }
                        binding.tvResultCode3.setText(wiFiConnectionInfo.getPassword());

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);
                        binding.clDisplay3.setVisibility(View.VISIBLE);

                        binding.ivCopyIcon2.setVisibility(View.INVISIBLE);
                        binding.ivIconType2.setVisibility(View.GONE);
                        copyResult(binding.ivCopyIcon, wiFiConnectionInfo.getSsid());
                        copyResult(binding.ivCopyIcon3, wiFiConnectionInfo.getPassword());
                        binding.tvCopy.setVisibility(View.GONE);
                        binding.tvSearch.setText(R.string.connect);


                        binding.tvSearch.setOnClickListener(view -> {

                            WifiManager wifiManager = (WifiManager) getActivity().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                            if (wifiManager == null) {
                                return;
                            }
                            requireActivity().runOnUiThread(() -> {
                            });
                            new WifiConfigManager(wifiManager).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, wiFiConnectionInfo);


                        });

                    }


                } else if (hmsScan.getValueType() == Barcode.TYPE_URL) {


                    binding.tvTitle.setText(R.string.website);

                    binding.tvResultCode.setText(hmsScan.getRawValue());
                    binding.ivIconType.setImageResource(R.drawable.icon_weblink);

                    copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvCopy.setVisibility(View.GONE);
                    binding.tvSearch.setText(getText(R.string.open_link));
                    binding.tvSearch.setOnClickListener(v -> {

                        String url = binding.tvResultCode.getText().toString();

                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                        Toast.makeText(requireContext(), "ICONWEB========", Toast.LENGTH_SHORT).show();


                    });
                    binding.ivIconType.setOnClickListener(v -> {
                        String url = binding.tvResultCode.getText().toString();

                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                        Toast.makeText(requireContext(), "ICONWEB", Toast.LENGTH_SHORT).show();

                    });

                    if (!isFromGeneratedEdit && !isFromHistory)
                        if (SpUtil.getInstance().getBoolean(AppConstant.OPEN_SITE)) {
                            String url = binding.tvResultCode.getText().toString();
                            Uri webpage = Uri.parse(url);
                            Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
                            if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                                startActivity(intent);
                            }

                        }
                } else {
                    binding.tvTitle.setText(R.string.text);

                    binding.tvResultCode.setText(hmsScan.getRawValue());
                    binding.ivIconType.setImageResource(R.drawable.icon_plaintext);

                    copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvCopy.setVisibility(View.GONE);
                    binding.tvSearch.setText(getText(R.string.copy));
                    binding.tvSearch.setOnClickListener(v -> {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                            Toast.makeText(requireContext(), "Search_WEB", Toast.LENGTH_SHORT).show();

                        }
                    });
                }
            } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {

                binding.tvTitle.setText(R.string.code_EAN13);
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

                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search_buy));
                binding.tvSearch.setOnClickListener(v -> {
                    //TODO webpage link
                    String url = binding.tvResultCode0.getText().toString();
                    Bundle bundle = new Bundle();
                    bundle.putString(AppConstant.WEV_URL, url);
                    bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                    Toast.makeText(requireContext(), "ICONWEB^^^", Toast.LENGTH_SHORT).show();

                });

            } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8 ||
                    hmsScan.getFormat() == Barcode.FORMAT_UPC_A
                    || hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {

                if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
                    binding.tvTitle.setText(R.string.code_EAN8);
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
                    binding.tvTitle.setText(R.string.code_UPCA);
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
                    binding.tvTitle.setText(R.string.code_UPCE);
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

                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search_buy));
                binding.tvSearch.setOnClickListener(v -> {
                    //TODO webpage link
                    String url = binding.tvResultCode0.getText().toString();
                    Bundle bundle = new Bundle();
                    bundle.putString(AppConstant.WEV_URL, url);
                    bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                    Toast.makeText(requireContext(), "ICONWEB55555", Toast.LENGTH_SHORT).show();
                });
            } else {
                binding.llQrcode.setVisibility(View.VISIBLE);
                binding.tvTitle.setText(R.string.text);

                binding.tvResultCode.setText(hmsScan.getRawValue());
                binding.ivIconType.setImageResource(R.drawable.text);

                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                binding.clDisplay1.setVisibility(View.VISIBLE);
                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search));
                binding.tvSearch.setOnClickListener(v -> {
                    if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                        String url = binding.tvResultCode.getText().toString();

                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                        Toast.makeText(requireContext(), "ICONWEB-----", Toast.LENGTH_SHORT).show();

                    }
                });
            }

            if (hmsScan.getValueType() == Barcode.TYPE_DRIVER_LICENSE) {

                binding.llQrcode.setVisibility(View.VISIBLE);
                System.out.println("=====>>>> : TYPE_DRIVER_LICENSE " + hmsScan.getValueType());

                System.out.println();
                binding.ivIconType.setImageResource(R.drawable.text);
                binding.tvTitle.setText(R.string.driver_license);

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

                binding.tvSearch.setText(getText(R.string.copy));
                binding.tvSearch.setOnClickListener(v -> {
                    if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                        String url = binding.tvResultCode.getText().toString();

                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                        Toast.makeText(requireContext(), "ICONWEB11111", Toast.LENGTH_SHORT).show();

                    }

                });

                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                binding.tvCopy.setOnClickListener(v -> {
                    ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Website", hmsScan.getRawValue());
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();

                });

            }
        }


    }

    private void displayBarcode() {

        binding.llBarcode.setVisibility(View.VISIBLE);


        binding.tvResultCode0.setText(hmsScan.getRawValue());

        copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
        copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

        binding.clDisplay0.setVisibility(View.VISIBLE);
        binding.tvCopy.setVisibility(View.GONE);
        binding.tvSearch.setText(getText(R.string.search_buy));
        binding.tvSearch.setOnClickListener(v -> {
            //TODO webpage link
            String url = binding.tvResultCode0.getText().toString();
            Bundle bundle = new Bundle();
            bundle.putString(AppConstant.WEV_URL, url);
            bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
            Toast.makeText(requireContext(), "ICONWEB*****", Toast.LENGTH_SHORT).show();

//                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);
        });
    }

    private void copyResult(ImageButton ivCopyIcon, String msg) {
        ivCopyIcon.setOnClickListener(view -> {
            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", msg);
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(requireContext(), "Copied to clipboard!");
        });
    }

    private void copyResult(TextView textViewBtn, String msg) {
        textViewBtn.setOnClickListener(view -> {
            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", msg);
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(requireContext(), "Copied to clipboard!");
        });
    }

    /**
     * @noinspection deprecation, deprecation , RedundantSuppression
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CalendarEvent) {
            System.out.println("---===== : up ");
        }

    }

    private long getTime(Barcode.CalendarDateTime calendarDateTime) {
        Calendar calendar = null;
        calendar = Calendar.getInstance();
        calendar.set(calendarDateTime.getYear(), calendarDateTime.getMonth() - 1, calendarDateTime.getDay(),
                calendarDateTime.getHours(), calendarDateTime.getMinutes(), calendarDateTime.getSeconds());
        return calendar.getTime().getTime();

    }

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        int size_height = 264;
        int size_width = 660;
        int size = 660;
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
//                    pixels[i * width + j] = 0xffffffff;
                    pixels[i * width + j] = 0x00000000;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return CropBitmapTransparency(bitmap);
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

    /**
     * @noinspection deprecation, deprecation , RedundantSuppression
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }


}