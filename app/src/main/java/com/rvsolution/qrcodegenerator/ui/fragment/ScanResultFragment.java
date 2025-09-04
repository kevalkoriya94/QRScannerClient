package com.rvsolution.qrcodegenerator.ui.fragment;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.icu.util.Calendar;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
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
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.action.CalendarEventAction;
import com.rvsolution.qrcodegenerator.action.ContactInfoAction;
import com.rvsolution.qrcodegenerator.action.DialAction;
import com.rvsolution.qrcodegenerator.action.EmailAction;
import com.rvsolution.qrcodegenerator.action.LocationAction;
import com.rvsolution.qrcodegenerator.action.SMSAction;
import com.rvsolution.qrcodegenerator.action.wifi.WifiConfigManager;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.databinding.FragmentScanResultBinding;
//import com.rvsolution.qrcodegenerator.roomdb.barcode.BarcodeModel;
//import com.rvsolution.qrcodegenerator.roomdb.barcode.BarcodeViewModel;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

public class ScanResultFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final SparseArray<Integer> addressMap = new SparseArray();
    private static final SparseArray<Integer> phoneMap = new SparseArray<>();
    private static final SparseArray<Integer> emailMap = new SparseArray<>();

    static {
//        addressMap.put(HmsScan.AddressInfo.OTHER_USE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
        addressMap.put(Barcode.Address.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
//        addressMap.put(HmsScan.AddressInfo.OFFICE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK);
        addressMap.put(Barcode.Address.TYPE_WORK, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK);
//        addressMap.put(HmsScan.AddressInfo.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME);
        addressMap.put(Barcode.Address.TYPE_HOME, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME);

        phoneMap.put(Barcode.Phone.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
//        phoneMap.put(HmsScan.TelPhoneNumber.OFFICE_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
        phoneMap.put(Barcode.Phone.TYPE_WORK, ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
//        phoneMap.put(HmsScan.TelPhoneNumber.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_HOME, ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_FAX, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER_FAX);
//        phoneMap.put(HmsScan.TelPhoneNumber.FAX_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER_FAX);
//        phoneMap.put(HmsScan.TelPhoneNumber.CELLPHONE_NUMBER_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        phoneMap.put(Barcode.Phone.TYPE_MOBILE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);

//        emailMap.put(HmsScan.EmailContent.OTHER_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
        emailMap.put(Barcode.Email.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
//        emailMap.put(HmsScan.EmailContent.OFFICE_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_WORK);
        emailMap.put(Barcode.Email.TYPE_WORK, ContactsContract.CommonDataKinds.Email.TYPE_WORK);
//        emailMap.put(HmsScan.EmailContent.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_HOME);
        emailMap.put(Barcode.Email.TYPE_HOME, ContactsContract.CommonDataKinds.Email.TYPE_HOME);

    }

    final int CalendarEvent = 0x3300;
    private final int size = 660;
    private final int size_width = 660;
    private final int size_height = 264;
    Barcode hmsScan;
//    BarcodeViewModel barcodeViewModel;
    FragmentScanResultBinding binding;
    private String mParam1;
    private String mParam2;
//    private BarcodeModel barcodeModel;
    private boolean isFromHistory = false;
    private boolean isFromGeneratedEdit = false;
    private Barcode.WiFi wiFiConnectionInfo;

    public ScanResultFragment() {
        // Required empty public constructor
    }

    public static ScanResultFragment newInstance(String param1, String param2) {
        ScanResultFragment fragment = new ScanResultFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    private static ArrayList<ContentValues> getPhones(Barcode.ContactInfo contactInfo) {
        ArrayList<ContentValues> data = new ArrayList<>();
        if ((contactInfo.getPhones() != null)) {
            for (Barcode.Phone phone : contactInfo.getPhones()) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE);
                contentValues.put(ContactsContract.CommonDataKinds.Phone.NUMBER, phone.getNumber());
                Integer type = phoneMap.get(phone.getType());
                contentValues.put(ContactsContract.CommonDataKinds.Phone.TYPE, type != null ? type : ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
                data.add(contentValues);
            }
        }
        return data;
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
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
            System.out.println(">>>>>>>>>MPARAM1: "+mParam1);
            isFromHistory = getArguments().getBoolean(AppConstant.IS_FROM_HISTORY);
            isFromGeneratedEdit = getArguments().getBoolean(AppConstant.IS_FROM_GENERATED_EDIT);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("scanresult");
        binding = FragmentScanResultBinding.inflate(inflater, container, false);


//        barcodeViewModel = new ViewModelProvider(this).get(BarcodeViewModel.class); //init
        binding.tvBack.setText("Back");
        binding.tvBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requireActivity().onBackPressed();
            }
        });

        hmsScan = AppConstant.BarcodeResult;
//        barcodeModel = AppConstant.BarcodeModelResult;

        binding.tvEditRename.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                if (isFromGeneratedEdit) {
//
//                    System.out.println(">>>>>>. isFromGeneratedEdit if : " + isFromGeneratedEdit);
//
//                    Bundle bundle = new Bundle();
//                    bundle.putString(AppConstant.RENAME_TITLE, binding.tvTitle.getText().toString());
//                    bundle.putSerializable(AppConstant.EDIT_MODEL, barcodeModel);
//                    bundle.putBoolean(AppConstant.IS_EDIT_MODEL, true);
//                    Toast.makeText(requireContext(), "Generate", Toast.LENGTH_SHORT).show();
////                    Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_generate_barcode, bundle);
//                } else {
//                    System.out.println(">>>>>>. isFromGeneratedEdit else : " + isFromGeneratedEdit);
//
//                    Bundle bundle = new Bundle();
//                    bundle.putString(AppConstant.RENAME_TITLE, binding.tvTitle.getText().toString());
//                    bundle.putSerializable(AppConstant.RENAME_MODEL, barcodeModel);
//                    Toast.makeText(requireContext(), "Rename", Toast.LENGTH_SHORT).show();
//
////                    Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_rename, bundle);
//                }
            }
        });

        valueFillIn(hmsScan);

        binding.clNotes.setVisibility(View.GONE);
        binding.tvAddNote.setText("Add Note");
//        if (!barcodeModel.getNotes().equals("")) {
//            binding.clNotes.setVisibility(View.VISIBLE);
//            binding.tvNoteDetail.setText(barcodeModel.getNotes());
//            binding.tvAddNote.setText("Your Note");
//        }

        binding.tvShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());
//
//                String barcodePath = AppConstant.saveBitmapToShare(bitmap);
//                Uri uri = FileProvider.getUriForFile(requireContext(), BuildConfig.APPLICATION_ID + ".provider", new File(barcodePath));
//
//                AppConstant.shareImageWithAllApp(uri, requireContext());
            }
        });
        binding.tvAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

//                AlertDialogNote(barcodeModel);

            }
        });
        binding.tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Bitmap bitmap = AppConstant.convertCompressedByteArrayToBitmap(barcodeModel.getImage());
//                String barcodePath = AppConstant.saveBitmapToGallery(requireContext(),bitmap);
//                Toast.makeText(requireContext(), "QRCode saved in gallery!", Toast.LENGTH_SHORT).show();
//
//                Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
//                File f = new File(barcodePath);
//                Uri contentUri = Uri.fromFile(f);
//                mediaScanIntent.setData(contentUri);
//                requireContext().sendBroadcast(mediaScanIntent);
            }
        });
        return binding.getRoot();
    }

    private void valueFillIn(final Barcode hmsScan) {
        if (isFromHistory) {
            binding.tvTitle.setText("History");
        }
//        else {
//            binding.tvBack.setText("Back");
//        }

        if (isFromGeneratedEdit) {
            binding.tvEditRename.setText("Edit");
        } else {
            binding.tvEditRename.setText("Rename");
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
        } catch (WriterException e) {
            e.printStackTrace();
        }

        if (hmsScan.getFormat() == Barcode.FORMAT_AZTEC) {
            binding.tvIconName0.setText("Aztec");
            binding.tvTitle.setText("Aztec");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("Aztec");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.DATAMATRIX_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_DATA_MATRIX) {
            binding.tvIconName0.setText("DATAMATRIX");
            binding.tvTitle.setText("DATAMATRIX");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("DATAMATRIX");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.PDF417_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_PDF417) {
            binding.tvIconName0.setText("PDF417");
            binding.tvTitle.setText("PDF417");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("PDF417");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.CODE93_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_93) {
            binding.tvIconName0.setText("CODE93");
            binding.tvTitle.setText("CODE93");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("CODE-93");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.CODE39_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_39) {
            binding.tvIconName0.setText("CODE39");
            binding.tvTitle.setText("CODE39");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("CODE-39");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.CODE128_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODE_128) {
            binding.tvIconName0.setText("CODE128");
            binding.tvTitle.setText("CODE128");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("CODE-128");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.EAN13_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {
            binding.tvIconName0.setText("EAN13");
            binding.tvTitle.setText("EAN13");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("EAN-13");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.EAN8_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
            binding.tvIconName0.setText("EAN8");
            binding.tvTitle.setText("EAN8");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("EAN-8");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.ITF14_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_ITF) {
            binding.tvIconName0.setText("ITF14");
            binding.tvTitle.setText("ITF14");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("ITF");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.UPCCODE_A_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
            binding.tvIconName0.setText("UPCA");
            binding.tvTitle.setText("UPCA");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("UPCA");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.UPCCODE_E_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
            binding.tvIconName0.setText("UPCE");
            binding.tvTitle.setText("UPCE");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("UPCE");
            displayBarcode();
//        } else if (hmsScan.getValueType() == HmsScan.CODABAR_SCAN_TYPE) {
        } else if (hmsScan.getFormat() == Barcode.FORMAT_CODABAR) {
            binding.tvIconName0.setText("CODABAR");
            binding.tvTitle.setText("CODABAR");
//            if (!AppConstant.isFromScanned)
//                binding.tvBack.setText("CODABAR");
            displayBarcode();

        } else {

            //Show the barcode result.
//        if (hmsScan.getValueType() == HmsScan.QRCODE_SCAN_TYPE) {
            if (hmsScan.getFormat() == Barcode.FORMAT_QR_CODE) {

                binding.llQrcode.setVisibility(View.VISIBLE);

                ////resultType.setVisibility(View.VISIBLE);
                ////resultTypeTitle.setVisibility(View.VISIBLE);
//            if (hmsScan.getFormat() == HmsScan.PURE_TEXT_FORM) {
                if (hmsScan.getValueType() == Barcode.TYPE_TEXT) {
                    System.out.println("=====>>>> : TYPE_TEXT " + hmsScan.getValueType());
                    binding.ivIconType.setImageResource(R.drawable.icon_plaintext);
                    binding.tvTitle.setText("Text");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Text");

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvResultCode.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon, hmsScan.getRawValue());
                    copyResult(binding.ivIconType, hmsScan.getRawValue());
                    copyResult(binding.tvCopy, hmsScan.getRawValue());

                    binding.tvCopy.setVisibility(View.GONE);

                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (binding.tvResultCode != null && !TextUtils.isEmpty(binding.tvResultCode.getText())) {

//                                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                                ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                                cm.setPrimaryClip(mClipData);
//                                Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();

                                String url = binding.tvResultCode.getText().toString();
//                                String url =  binding.tvResultCode.getText().toString();

                                Bundle bundle = new Bundle();
                                bundle.putString(AppConstant.WEV_URL, url);
                                bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                                Toast.makeText(requireContext(), "Webview", Toast.LENGTH_SHORT).show();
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

                        if (calEvent.getDescription() == null || calEvent.getDescription().isEmpty()) {
                            binding.tvResultCode2.setText("Details not available.");
                        } else {
                            binding.tvResultCode2.setText(calEvent.getDescription());
                        }

                        binding.tvResultCode3.setText(calEvent.getLocation());

                        long startLong = getTime(calEvent.getStart());
                        String dateString = new SimpleDateFormat("dd/MM/yy \u2022 HH:mm")
                                .format(new Date(startLong));

                        long endLong = getTime(calEvent.getEnd());
                        String endDateString = new SimpleDateFormat("dd/MM/yy \u2022 HH:mm")
                                .format(new Date(endLong));

                        binding.tvResultCode4.setText(dateString + " - " + endDateString);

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
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(CalendarEventAction.getCalendarEventIntent(hmsScan.getCalendarEvent()));
                                requireActivity().finish();
                            }
                        });

                    }
//            } else if (hmsScan.getFormat() == HmsScan.CONTACT_DETAIL_FORM) {
                }
                else if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
                    System.out.println("=====>>>> : TYPE_CONTACT_INFO " + hmsScan.getValueType());
                    binding.tvTitle.setText("Contact");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Contact");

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


//                            binding.tvResultCode.setText(builder.toString());
                            binding.tvResultCode.setText(strAdd);
                        } else {
                            binding.tvResultCode.setText("Location not available.");
                        }

                        if (contactEvent.getName() == null) {
                            binding.tvResultCode2.setText("Details not available.");
                        } else {
                            binding.tvResultCode2.setText(contactEvent.getName().getFormattedName());
                        }

                        if (contactEvent.getOrganization() == null || contactEvent.getOrganization().isEmpty()) {
                            binding.tvResultCode3.setText("Company not available");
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
                            binding.tvResultCode4.setText("Phone not available");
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
                            binding.tvResultCode5.setText("Email not available");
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
                            binding.tvResultCode6.setText("Website not available");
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
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getContactInfo()));
                            }
                        });
                        binding.ivIconType4.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                //call
//                                startActivity(ContactInfoAction.getContactInfoIntent(hmsScan.getContactInfo()));
                                try {
                                    Uri uri = Uri.parse("tel:" + binding.tvResultCode4.getText().toString());
                                    Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                                    startActivity(intent);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        binding.ivIconType5.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                //mail
                                startActivity(Intent.createChooser(EmailAction.getEmailInfo(binding.tvResultCode5.getText().toString(),
                                        "", ""), "Select email application."));
                            }
                        });
                        binding.ivIconType6.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                //TODO webpage link
                                String url = binding.tvResultCode6.getText().toString();
                                Bundle bundle = new Bundle();
                                bundle.putString(AppConstant.WEV_URL, url);
                                bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                                Toast.makeText(requireContext(), "WEB", Toast.LENGTH_SHORT).show();
//                                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);
                            }
                        });
                    }
//            } else if (hmsScan.getFormat() == HmsScan.DRIVER_INFO_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_EMAIL) {
                    binding.ivIconType.setImageResource(R.drawable.email);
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
                        if (emailObj.getSubject() == null || emailObj.getSubject().isEmpty()) {
                            binding.tvResultCode2.setText("Subject not available.");
                        } else {
                            binding.tvResultCode2.setText(emailObj.getSubject());
                        }
                        if (emailObj.getBody() == null || emailObj.getBody().isEmpty()) {
                            binding.tvResultCode3.setText("Email body not available.");
                        } else {
                            binding.tvResultCode3.setText(emailObj.getBody());
                        }
//                        binding.tvResultCode2.setText(emailObj.getSubject());
//                        binding.tvResultCode3.setText(emailObj.getBody());

                        binding.ivIconType.setImageResource(R.drawable.email);
                        binding.ivIconType2.setImageResource(R.drawable.ic_subject);
                        binding.ivIconType3.setImageResource(R.drawable.ic_body);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);
                        binding.clDisplay3.setVisibility(View.VISIBLE);

//                        copyResult(binding.tvCopy, hmsScan.getRawValue());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivCopyIcon3, binding.tvResultCode3.getText().toString());

                        copyResult(binding.tvResultCode2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.tvResultCode3, binding.tvResultCode3.getText().toString());

                        copyResult(binding.ivIconType2, binding.tvResultCode2.getText().toString());
                        copyResult(binding.ivIconType3, binding.tvResultCode3.getText().toString());

                        binding.tvCopy.setVisibility(View.GONE);

                        binding.tvSearch.setText(getText(R.string.send_email));
                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(Intent.createChooser(EmailAction.getEmailInfo(hmsScan.getEmail()), "Select email application."));
                                //startActivity(EmailAction.getContactInfoIntent(result.getEmailContent()));
                            }
                        });
                        binding.ivIconType.setOnClickListener(new View.OnClickListener() {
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
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                        binding.ivIconType.setImageResource(R.drawable.ic_location);
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        if (LocationAction.checkMapAppExist(requireContext())) {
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
                            Toast.makeText(requireContext(), "App not found!", Toast.LENGTH_SHORT).show();
                        }
                    }

//            } else if (hmsScan.getFormat() == HmsScan.TEL_PHONE_NUMBER_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_PHONE) {
                    binding.ivIconType.setImageResource(R.drawable.ic_phone);
                    binding.tvTitle.setText("Phone");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Phone");

                    Barcode.Phone phone = hmsScan.getPhone();

                    if (phone != null)  {
                        binding.tvResultCode.setText(phone.getNumber());
                        binding.tvSearch.setText(getText(R.string.call));
                        binding.clDisplay1.setVisibility(View.VISIBLE);

                        copyResult(binding.tvCopy, hmsScan.getRawValue());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                        binding.tvCopy.setText(getText(R.string.call));
                        binding.tvSearch.setText(getText(R.string.add_contact));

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

                        binding.ivIconType.setOnClickListener(new View.OnClickListener() {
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
                        binding.tvResultCode2.setText(sms.getMessage());

                        binding.ivIconType.setImageResource(R.drawable.ic_phone);
                        binding.ivIconType2.setImageResource(R.drawable.ic_sms);

                        binding.clDisplay1.setVisibility(View.VISIBLE);
                        binding.clDisplay2.setVisibility(View.VISIBLE);

//                        copyResult(binding.tvCopy, hmsScan.getRawValue());
                        copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                        copyResult(binding.ivCopyIcon2, binding.tvResultCode2.getText().toString());

                        binding.tvCopy.setText(getText(R.string.send_sms));
                        binding.tvSearch.setText(getText(R.string.add_contact));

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

                        binding.ivIconType.setOnClickListener(new View.OnClickListener() {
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
                        binding.ivIconType2.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(SMSAction.getSMSInfo(hmsScan.getSms()));
                            }
                        });
                        binding.tvResultCode2.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                startActivity(SMSAction.getSMSInfo(hmsScan.getSms()));
                            }
                        });
                    }

//            } else if (hmsScan.getFormat() == HmsScan.WIFI_CONNECT_INFO_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_WIFI) {

                    System.out.println("=====>>>> : TYPE_WIFI " + hmsScan.getValueType());

                    binding.ivIconType.setImageResource(R.drawable.ic_wifi_router);
                    binding.ivCopyIcon.setImageResource(R.drawable.ic_copy);
                    binding.ivIconType3.setImageResource(R.drawable.ic_lock);
                    binding.ivCopyIcon3.setImageResource(R.drawable.ic_copy);
                    binding.tvTitle.setText("Wifi");

//                      if (!AppConstant.isFromScanned)
////                        binding.tvBack.setText("Wi-Fi");
                    //resultType.setText("Wi-Fi");

                    binding.tvSearch.setText(getText(R.string.connect_network));
                    wiFiConnectionInfo = hmsScan.getWifi();

                    if (wiFiConnectionInfo != null) {
                        binding.tvResultCode.setText(wiFiConnectionInfo.getSsid());
                        switch (wiFiConnectionInfo.getEncryptionType()) {
                            case Barcode.WiFi.TYPE_WPA:
                                binding.tvResultCode2.setText("WPA/WPA2");
                                break;
                            case Barcode.WiFi.TYPE_OPEN:
                                binding.tvResultCode2.setText("OPEN");
                                break;
                            case Barcode.WiFi.TYPE_WEP:
                                binding.tvResultCode2.setText("WEP");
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
                        binding.tvSearch.setText("Connect");

//                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View view) {
//                                String permissionWifi = Manifest.permission.ACCESS_FINE_LOCATION;
//                                ActivityCompat.requestPermissions(requireActivity(), new String[]{permissionWifi}, CalendarEvent);
//                                String[] permission = new String[]{permissionWifi};
//                                ActivityCompat.requestPermissions(
//                                        requireActivity(),
//                                        permission,
//                                        555
//                                );
//
//
//                                boolean boolCon = new WifiAdmin(requireContext()).Connect(wiFiConnectionInfo.getSsid(),
//                                        wiFiConnectionInfo.getPassword(), wiFiConnectionInfo.getEncryptionType());
//
//                                Toast.makeText(requireContext(), "con - " + boolCon, Toast.LENGTH_SHORT).show();
//

//                                System.out.println(">>>>>>SSID ::::::: onclick");
//
//                                String networkSSID = wiFiConnectionInfo.getSsid();
//                                String networkPass = wiFiConnectionInfo.getPassword();
//
//                                WifiConfiguration conf = new WifiConfiguration();
//                                conf.SSID = "\"" + networkSSID + "\"";
//                                System.out.println(">>>>>>SSID ::::::: onclick 2");
//
//                                conf.wepKeys[0] = "\"" + networkPass + "\"";
//                                conf.wepTxKeyIndex = 0;
//                                conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//                                conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
//
//                                System.out.println(">>>>>>SSID ::::::: onclick 3");
//                                int encryptionType = wiFiConnectionInfo.getEncryptionType();
//                                if (encryptionType == Barcode.WiFi.TYPE_WPA) {
//                                    conf.preSharedKey = "\"" + networkPass + "\"";
//                                } else if (encryptionType == Barcode.WiFi.TYPE_OPEN) {
//                                    conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//                                } else if (encryptionType == Barcode.WiFi.TYPE_WEP) {
//                                    conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//                                }
//
//                                System.out.println(">>>>>>SSID ::::::: onclick 4");
//                                conf.preSharedKey = "\"" + networkPass + "\"";
//                                WifiManager wifiManager = (WifiManager) requireContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//                                int networkID = wifiManager.addNetwork(conf);
//                                wifiManager.setWifiEnabled(true);
//                                System.out.println(">>>>>>SSID ::::::: onclick 5");
//                                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                                    // TODO: Consider calling
//                                    //    ActivityCompat#requestPermissions
//                                    System.out.println(">>>>>>SSID ::::::: onclick 6");
//                                    // here to request the missing permissions, and then overriding
//                                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                                    //                                          int[] grantResults)
//                                    // to handle the case where the user grants the permission. See the documentation
//                                    // for ActivityCompat#requestPermissions for more details.
//                                    return;
//                                }
//
//                                System.out.println(">>>>>>SSID ::::::: onclick 77");
//                                List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
//                                List<ScanResult> ssslist = wifiManager.getScanResults();
//                                System.out.println(">>SSID >>>>>>>>::::: : - " + list.size());
//                                System.out.println(">>SSID >>>>>>>>::::: : - " + list.toString());
//
//                                System.out.println(">>SSID >>>>>>>>::::: : -222 " + ssslist.size());
//                                System.out.println(">>SSID >>>>>>>>::::: : -222 " + ssslist.toString());
//
////                                for (WifiConfiguration i : list) {
////
////                                    System.out.println(">>>>>>>i.SSID " + i.SSID);
////                                    System.out.println(">>>>>>>i.SSID \"\\\"\" + networkSSID + \"\\\"\" " + "\"" + networkSSID + "\"");
////
////                                    if (i.SSID != null && i.SSID.equals("\"" + networkSSID + "\"")) {
////                                        wifiManager.disconnect();
////                                        wifiManager.enableNetwork(i.networkId, true);
////                                        wifiManager.reconnect();
////
////                                        break;
////                                    }
////                                }
//
//                                for (ScanResult i : ssslist) {
//
//                                    System.out.println(">>>>>>>i.SSID " + i.SSID);
//                                    System.out.println(">>>>>>>i.SSID \"\\\"\" + networkSSID + \"\\\"\" " + "\"" + networkSSID + "\"");
//
//                                    if (i.SSID != null && i.SSID.equals("\"" + networkSSID + "\"")) {
//                                    System.out.println(">>>>>>>i.SSID match " + i.SSID);
//                                        wifiManager.disconnect();
//                                        wifiManager.enableNetwork(networkID, true);
//                                        wifiManager.reconnect();
//
//                                        break;
//                                    }
//                                }

//                            }
//                        });

//                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//
//
//                                String permissionWifi = Manifest.permission.ACCESS_FINE_LOCATION;
//
//                                ActivityCompat.requestPermissions(requireActivity(), new String[]{permissionWifi}, CalendarEvent);
//                                String[] permission = new String[]{permissionWifi};
//                                ActivityCompat.requestPermissions(
//                                        requireActivity(),
//                                        permission,
//                                        555
//                                );
//
//                                System.out.println(
//                                        ">>>>> > " + wiFiConnectionInfo.getSsid() + "-----" + wiFiConnectionInfo.getEncryptionType() + " - " + wiFiConnectionInfo.getPassword()
//                                );
//
//                                WifiUtils.enableLog(true);
//
//                                WifiUtils.withContext(requireContext())
//                                        .connectWith(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword())
//                                        .setTimeout(40000)
//                                        .onConnectionResult(new ConnectionSuccessListener() {
//                                            @Override
//                                            public void success() {
//                                                Toast.makeText(requireContext(), "Wifi Connected!", Toast.LENGTH_SHORT).show();
//                                            }
//
//                                            @Override
//                                            public void failed(@NonNull ConnectionErrorCode errorCode) {
//                                                WifiUtils.enableLog(true);
//                                                WifiUtils.withContext(requireContext())
//                                                        .connectWith(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword())
//                                                        .setTimeout(40000)
//                                                        .onConnectionResult(new ConnectionSuccessListener() {
//                                                            @Override
//                                                            public void success() {
//                                                                Toast.makeText(requireContext(), "Wifi Connected!", Toast.LENGTH_SHORT).show();
//                                                            }
//
//                                                            @Override
//                                                            public void failed(@NonNull ConnectionErrorCode errorCode) {
//
//                                                            }
//                                                        })
//                                                        .start();
//                                            }
//                                        })
//                                        .start();
//
//
//                            }
//                        });


                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
//                              WifiParsedResult wifiResult = (WifiParsedResult) getResult();

                                WifiManager wifiManager = (WifiManager) getActivity().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                                if (wifiManager == null) {
//                                    Log.w(TAG, "No WifiManager available from device");
                                    return;
                                }
//                                final Activity activity = getActivity();
                                requireActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
//                                        Toast.makeText(requireContext(), "Connecting..", Toast.LENGTH_SHORT).show();
                                    }
                                });
                                new WifiConfigManager(wifiManager).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, wiFiConnectionInfo);

//                                connectToWifi(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword());

//                                connectToAp();
//                                connectToAccessPoint();


//                                WifiNetworkSpecifier.Builder builder = new WifiNetworkSpecifier.Builder();
//                                builder.setSsid(wiFiConnectionInfo.getSsid());
//                                builder.setWpa2Passphrase(wiFiConnectionInfo.getPassword());
//
//                                WifiNetworkSpecifier wifiNetworkSpecifier = builder.build();
//
//                                NetworkRequest.Builder networkRequestBuilder1 = new NetworkRequest.Builder();
//                                networkRequestBuilder1.addTransportType(NetworkCapabilities.TRANSPORT_WIFI);
//                                networkRequestBuilder1.setNetworkSpecifier(wifiNetworkSpecifier);
//
//                                NetworkRequest nr = networkRequestBuilder1.build();
//                                ConnectivityManager cm = (ConnectivityManager)
//                                        requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
//                                ConnectivityManager.NetworkCallback networkCallback = new
//                                        ConnectivityManager.NetworkCallback() {
//                                            @Override
//                                            public void onAvailable(Network network) {
//                                                super.onAvailable(network);
//                                                Log.d(">>WIFIF", "onAvailable:" + network);
//                                                cm.bindProcessToNetwork(network);
//                                            }
//                                        };
//                                cm.requestNetwork(nr, networkCallback);
//
//
//                                connectToAP(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword());

                            }
                        });

                    }


//            } else if (hmsScan.getFormat() == HmsScan.URL_FORM) {
                }
//                else if (hmsScan.getValueType() == Barcode.TYPE_WIFI) {
//                    System.out.println("=====>>>> : TYPE_WIFI " + hmsScan.getValueType());
//
//                    binding.ivIconType.setImageResource(R.drawable.ic_wifi_router);
//                    binding.ivCopyIcon.setImageResource(R.drawable.ic_copy);
//                    binding.ivIconType3.setImageResource(R.drawable.ic_lock);
//                    binding.ivCopyIcon3.setImageResource(R.drawable.ic_copy);
//                    binding.tvTitle.setText("Wi-Fi");
//
////                      if (!AppConstant.isFromScanned)
//////                        binding.tvBack.setText("Wi-Fi");
//                    //resultType.setText("Wi-Fi");
//
//                    binding.tvSearch.setText(getText(R.string.connect_network));
//                    wiFiConnectionInfo = hmsScan.getWifi();
//
//                    if (wiFiConnectionInfo != null) {
//                        binding.tvResultCode.setText(wiFiConnectionInfo.getSsid());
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
//
//                        binding.clDisplay1.setVisibility(View.VISIBLE);
//                        binding.clDisplay2.setVisibility(View.VISIBLE);
//                        binding.clDisplay3.setVisibility(View.VISIBLE);
//
//                        binding.ivCopyIcon2.setVisibility(View.INVISIBLE);
//                        binding.ivIconType2.setVisibility(View.GONE);
//                        copyResult(binding.ivCopyIcon, wiFiConnectionInfo.getSsid());
//                        copyResult(binding.ivCopyIcon3, wiFiConnectionInfo.getPassword());
//                        binding.tvCopy.setVisibility(View.GONE);
//                        binding.tvSearch.setText("Connect");
//                        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//
//                                String permissionWifi = Manifest.permission.ACCESS_FINE_LOCATION;
//
//                                ActivityCompat.requestPermissions(requireActivity(), new String[]{permissionWifi}, CalendarEvent);
//                                String[] permission = new String[]{permissionWifi};
//                                ActivityCompat.requestPermissions(
//                                        requireActivity(),
//                                        permission,
//                                        555
//                                );
//
//
////                                WifiUtils.forwardLog { _, tag, message ->
////                                        val customTag = "${tag}.${this::class.simpleName}"
////                                    Log.i(customTag, message)
////                                }
//
//                                System.out.println(
//                                        ">>>>> > " + wiFiConnectionInfo.getSsid() + " - " + wiFiConnectionInfo.getPassword()
//                                );
//
//                                ConnectWithoutInternetGist connectWithoutInternetGist = new ConnectWithoutInternetGist();
//                                connectWithoutInternetGist.init(requireContext());
//                                connectWithoutInternetGist.connectToWifi(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword(), requireContext());
//
////                                WifiUtils.enableLog(true);
////                                WifiUtils.withContext(requireContext())
////                                        .connectWith(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword())
////                                        .setTimeout(40000)
////                                        .onConnectionResult(new ConnectionSuccessListener() {
////                                            @Override
////                                            public void success() {
////                                                Toast.makeText(requireContext(), "Wifi Connected!", Toast.LENGTH_SHORT).show();
////                                            }
////
////                                            @Override
////                                            public void failed(@NonNull ConnectionErrorCode errorCode) {
////                                                WifiUtils.enableLog(true);
////                                                WifiUtils.withContext(requireContext())
////                                                        .connectWith(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword())
////                                                        .setTimeout(40000)
////                                                        .onConnectionResult(new ConnectionSuccessListener() {
////                                                            @Override
////                                                            public void success() {
////                                                                Toast.makeText(requireContext(), "Wifi Connected!", Toast.LENGTH_SHORT).show();
////                                                            }
////
////                                                            @Override
////                                                            public void failed(@NonNull ConnectionErrorCode errorCode) {
////
////                                                            }
////                                                        })
////                                                        .start();
////                                            }
////                                        })
////                                        .start();
//
////                                Toast.makeText(requireContext(), "clicked", Toast.LENGTH_SHORT).show();
////                                String permissionWifi = Manifest.permission.ACCESS_WIFI_STATE;
////                                String permissionWifi2 = Manifest.permission.CHANGE_WIFI_STATE;
////                                String[] permission = new String[]{permissionWifi, permissionWifi2};
////                                ActivityCompat.requestPermissions(requireActivity(), permission, CalendarEvent);
//
//
////                                System.out.println("---===== : sahasjdh ");
////                                if (wiFiConnectionInfo != null) {
////
////                                    System.out.println("---===== : iff ");
////                                    new WifiAdmin(requireActivity()).Connect(wiFiConnectionInfo.getSsid(),
////                                            wiFiConnectionInfo.getPassword(), wiFiConnectionInfo.getEncryptionType());
////                                    startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
////                                    Toast.makeText(requireContext(), "On activity result", Toast.LENGTH_SHORT).show();
////                                } else {
////                                    System.out.println("---===== : iff ");
////                                    Toast.makeText(requireContext(), "Can't Connect to WiFi", Toast.LENGTH_SHORT).show();
////                                }
//
////                                WifiConfiguration wifiConfig = new WifiConfiguration();
////                                wifiConfig.SSID = String.format("\"%s\"", wiFiConnectionInfo.getSsid());
////                                wifiConfig.preSharedKey = String.format("\"%s\"", wiFiConnectionInfo.getPassword());
////
////                                WifiManager wifiManager = (WifiManager)requireActivity().getSystemService(Context.WIFI_SERVICE);
//////remember id
////                                int netId = wifiManager.addNetwork(wifiConfig);
////                                wifiManager.disconnect();
////                                wifiManager.enableNetwork(netId, true);
////                                wifiManager.reconnect();
//
////                                try {
////
//////                                    Log.v("rht", "Item clicked, SSID " + scanResult.SSID + " Security : " + scanResult.capabilities);
////
////                                    String networkSSID = wiFiConnectionInfo.getSsid();
////                                    String networkPass = wiFiConnectionInfo.getPassword();
////
////                                    WifiConfiguration conf = new WifiConfiguration();
////                                    conf.SSID = "\"" + networkSSID + "\"";   // Please note the quotes. String should contain ssid in quotes
////                                    conf.status = WifiConfiguration.Status.ENABLED;
////                                    conf.priority = 40;
////
////
////                                    switch (wiFiConnectionInfo.getEncryptionType()) {
////                                        case Barcode.WiFi.TYPE_WPA:
////                                            Log.v("rht", "Configuring WPA");
////
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
////                                            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
////
////                                            conf.preSharedKey = "\"" + networkPass + "\"";
////                                            break;
////                                        case Barcode.WiFi.TYPE_OPEN:
////                                            Log.v("rht", "Configuring OPEN network");
////                                            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
////                                            conf.allowedAuthAlgorithms.clear();
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
////                                            break;
////                                        case Barcode.WiFi.TYPE_WEP:
////                                            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
////                                            conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
////                                            conf.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
////                                            conf.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.SHARED);
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
////                                            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
////                                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
////
////                                            if (networkPass.matches("^[0-9a-fA-F]+$")) {
////                                                conf.wepKeys[0] = networkPass;
////                                            } else {
////                                                conf.wepKeys[0] = "\"".concat(networkPass).concat("\"");
////                                            }
////
////                                            conf.wepTxKeyIndex = 0;
////                                            break;
////                                    }
////
//////                                    if (scanResult.capabilities.toUpperCase().contains("WEP")) {
//////                                        Log.v("rht", "Configuring WEP");
//////                                        conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
//////                                        conf.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
//////                                        conf.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.SHARED);
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
//////
//////                                        if (networkPass.matches("^[0-9a-fA-F]+$")) {
//////                                            conf.wepKeys[0] = networkPass;
//////                                        } else {
//////                                            conf.wepKeys[0] = "\"".concat(networkPass).concat("\"");
//////                                        }
//////
//////                                        conf.wepTxKeyIndex = 0;
//////
//////                                    } else if (scanResult.capabilities.toUpperCase().contains("WPA")) {
//////                                        Log.v("rht", "Configuring WPA");
//////
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
//////                                        conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
//////
//////                                        conf.preSharedKey = "\"" + networkPass + "\"";
//////
//////                                    } else {
//////                                        Log.v("rht", "Configuring OPEN network");
//////                                        conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
//////                                        conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
//////                                        conf.allowedAuthAlgorithms.clear();
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
//////                                        conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
//////                                        conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
//////                                    }
////
////                                    WifiManager wifiManager = (WifiManager) requireActivity().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
////                                    int networkId = wifiManager.addNetwork(conf);
////
////                                    Log.v("rht", "Add result " + networkId);
////
////                                    if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
////                                        // TODO: Consider calling
////                                        //    ActivityCompat#requestPermissions
////                                        // here to request the missing permissions, and then overriding
////                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
////                                        //                                          int[] grantResults)
////                                        // to handle the case where the user grants the permission. See the documentation
////                                        // for ActivityCompat#requestPermissions for more details.
////                                        return;
////                                    }
////                                    List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
////                                    for (WifiConfiguration i : list) {
////                                        if (i.SSID != null && i.SSID.equals("\"" + networkSSID + "\"")) {
////                                            Log.v("rht", "WifiConfiguration SSID " + i.SSID);
////
////                                            boolean isDisconnected = wifiManager.disconnect();
////                                            Log.v("rht", "isDisconnected : " + isDisconnected);
////
////                                            boolean isEnabled = wifiManager.enableNetwork(i.networkId, true);
////                                            Log.v("rht", "isEnabled : " + isEnabled);
////
////                                            boolean isReconnected = wifiManager.reconnect();
////                                            Log.v("rht", "isReconnected : " + isReconnected);
////
////                                            break;
////                                        }
////                                    }
////
////                                } catch (Exception e) {
////                                    e.printStackTrace();
////                                }
//
////                            if(!wifiManager.isWifiEnabled()) {
////                                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
////                                    startActivity(new Intent(Settings.Panel.ACTION_WIFI));
////                                } else {
////                                    // Use a full page activity - if Wifi is critcal for your app
////                                    startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
////                                    // Or use the deprecated method
////                                    wifiManager.setWifiEnabled(true);
////                                }
////                            }
////
////
////                            String networkSSID = wiFiConnectionInfo.getSsid();
////                            String networkPass = wiFiConnectionInfo.getPassword();
////
////                            WifiConfiguration conf = new WifiConfiguration();
////                            conf.SSID = "\"" + networkSSID + "\"";   // Please note the quotes. String should contain ssid in quotes
////
////                            conf.wepKeys[0] = "\"" + networkPass + "\"";
////                            conf.wepTxKeyIndex = 0;
////                            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
////                            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
////
////                            conf.preSharedKey = "\"" + networkPass + "\"";
////
//////                          conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
////
////                            WifiManager wifiManager = (WifiManager) requireActivity().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
////                            wifiManager.addNetwork(conf);
////
////                            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
////
////                                return;
////                            }
////                            List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
////                            for (WifiConfiguration i : list) {
////                                if (i.SSID != null && i.SSID.equals("\"" + networkSSID + "\"")) {
////                                    wifiManager.disconnect();
////                                    wifiManager.enableNetwork(i.networkId, true);
////                                    wifiManager.reconnect();
////                                    break;
////                                }
////
//                            }
//                        });
//                    }
//
//
////            } else if (hmsScan.getFormat() == HmsScan.URL_FORM) {
//                }
                else if (hmsScan.getValueType() == Barcode.TYPE_URL) {


                    binding.tvTitle.setText("Website");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Website");

                    binding.tvResultCode.setText(hmsScan.getRawValue());
                    binding.ivIconType.setImageResource(R.drawable.icon_weblink);

                    copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvCopy.setVisibility(View.GONE);
                    binding.tvSearch.setText(getText(R.string.open_link));
                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
//                            Uri webpage = Uri.parse(hmsScan.getRawValue());
//                            Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
//                            if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
//                                startActivity(intent);
//                            }

                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                            Toast.makeText(requireContext(), "ICONWEB========", Toast.LENGTH_SHORT).show();

//                            Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);


                        }
                    });
                    binding.ivIconType.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
                            Toast.makeText(requireContext(), "ICONWEB", Toast.LENGTH_SHORT).show();
//                            Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

                        }
                    });

                    if (!isFromGeneratedEdit && !isFromHistory)
                        if (SpUtil.getInstance().getBoolean(AppConstant.OPEN_SITE)) {
                            String url = binding.tvResultCode.getText().toString();
                            Uri webpage = Uri.parse(url);
                            Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
                            if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                                startActivity(intent);
                            }
//                            Bundle bundle = new Bundle();
//                            bundle.putString(AppConstant.WEV_URL, url);
//                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Web");
//                            Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

                        }
                } else {
                    binding.tvTitle.setText("Text");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("Text");
                    //resultType.setText("Text");

                    binding.tvResultCode.setText(hmsScan.getRawValue());
                    binding.ivIconType.setImageResource(R.drawable.icon_plaintext);

                    copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                    binding.clDisplay1.setVisibility(View.VISIBLE);
                    binding.tvCopy.setVisibility(View.GONE);
                    binding.tvSearch.setText(getText(R.string.copy));
                    binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                                String url = binding.tvResultCode.getText().toString();

                                Bundle bundle = new Bundle();
                                bundle.putString(AppConstant.WEV_URL, url);
                                bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                                Toast.makeText(requireContext(), "Search_WEB", Toast.LENGTH_SHORT).show();

//                                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

//                                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                                ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                                cm.setPrimaryClip(mClipData);
//                                Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();

                            }
                        }
                    });
                }
//        } else if (hmsScan.getValueType() == HmsScan.EAN13_SCAN_TYPE) {
            } else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_13) {

                binding.tvTitle.setText("EAN13");
//                if (!AppConstant.isFromScanned)
//                    binding.tvBack.setText("EAN13");
                binding.llBarcode.setVisibility(View.VISIBLE);

//            if (hmsScan.getFormat() == HmsScan.ISBN_NUMBER_FORM) {
                if (hmsScan.getValueType() == Barcode.TYPE_ISBN) {

//                    binding.tvTitle.setText("ISBN");

                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);


//            } else if (hmsScan.getFormat() == HmsScan.ARTICLE_NUMBER_FORM) {
                } else if (hmsScan.getValueType() == Barcode.TYPE_PRODUCT) {

//                    binding.tvTitle.setText("Product");


                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);


                    //resultType.setVisibility(View.VISIBLE);
                    //resultTypeTitle.setVisibility(View.VISIBLE);
                    //resultType.setText("Product");
                } else {

//                    binding.tvTitle.setText("Text");


                    binding.tvResultCode0.setText(hmsScan.getRawValue());

                    copyResult(binding.ivCopyIcon0, binding.tvResultCode0.getText().toString());
                    copyResult(binding.tvCopy, binding.tvResultCode0.getText().toString());

                    binding.clDisplay0.setVisibility(View.VISIBLE);


                    //resultType.setVisibility(View.GONE);
                    //resultTypeTitle.setVisibility(View.GONE);
                }

                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search_buy));
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //TODO webpage link
                        String url = binding.tvResultCode0.getText().toString();
                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                        Toast.makeText(requireContext(), "ICONWEB^^^", Toast.LENGTH_SHORT).show();

//                        Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);
                    }
                });

//                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {
//                            //Obtain the clipboard manager.
//                            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                            ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                            cm.setPrimaryClip(mClipData);
//                            Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
            }

//        else if (hmsScan.getValueType() == HmsScan.EAN8_SCAN_TYPE || hmsScan.getValueType() == HmsScan.UPCCODE_A_SCAN_TYPE
//                || hmsScan.getValueType() == HmsScan.UPCCODE_E_SCAN_TYPE) {

            else if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8 ||
                    hmsScan.getFormat() == Barcode.FORMAT_UPC_A
                    || hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {

                if (hmsScan.getFormat() == Barcode.FORMAT_EAN_8) {
                    binding.tvTitle.setText("EAN8");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("EAN8");
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_A) {
                    binding.tvTitle.setText("UPC_A");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("UPC_A");
                } else if (hmsScan.getFormat() == Barcode.FORMAT_UPC_E) {
                    binding.tvTitle.setText("UPC_E");
//                    if (!AppConstant.isFromScanned)
//                        binding.tvBack.setText("UPC_E");
                }
                binding.llBarcode.setVisibility(View.VISIBLE);
//            if (hmsScan.getFormat() == HmsScan.ARTICLE_NUMBER_FORM) {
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
//                binding.tvSearch.setText(getText(R.string.copy));
//                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {
//                            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                            ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                            cm.setPrimaryClip(mClipData);
//                            Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });

                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search_buy));
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //TODO webpage link
                        String url = binding.tvResultCode0.getText().toString();
                        Bundle bundle = new Bundle();
                        bundle.putString(AppConstant.WEV_URL, url);
                        bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                        Toast.makeText(requireContext(), "ICONWEB55555", Toast.LENGTH_SHORT).show();

//                        Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);
                    }
                });
            } else {
                binding.llQrcode.setVisibility(View.VISIBLE);
                binding.tvTitle.setText("Text");
//                if (!AppConstant.isFromScanned)
//                    binding.tvBack.setText("Text");
                //resultType.setText("Text");

                binding.tvResultCode.setText(hmsScan.getRawValue());
                binding.ivIconType.setImageResource(R.drawable.text);

                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());
                copyResult(binding.tvCopy, binding.tvResultCode.getText().toString());

                binding.clDisplay1.setVisibility(View.VISIBLE);
                binding.tvCopy.setVisibility(View.GONE);
                binding.tvSearch.setText(getText(R.string.search));
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                            Toast.makeText(requireContext(), "ICONWEB-----", Toast.LENGTH_SHORT).show();

//                            Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

//                            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                            ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                            cm.setPrimaryClip(mClipData);
//                            Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                //resultType.setVisibility(View.GONE);
                //resultTypeTitle.setVisibility(View.GONE);
            }

            if (hmsScan.getValueType() == Barcode.TYPE_DRIVER_LICENSE) {

                binding.llQrcode.setVisibility(View.VISIBLE);
                System.out.println("=====>>>> : TYPE_DRIVER_LICENSE " + hmsScan.getValueType());

                System.out.println();
                binding.ivIconType.setImageResource(R.drawable.text);
                binding.tvTitle.setText("Driver License");
//                if (!AppConstant.isFromScanned)
//                    binding.tvBack.setText("Driver License");
                ////resultType.setText("License");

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
                binding.tvSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!TextUtils.isEmpty(binding.tvResultCode.getText())) {

                            String url = binding.tvResultCode.getText().toString();

                            Bundle bundle = new Bundle();
                            bundle.putString(AppConstant.WEV_URL, url);
                            bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                            Toast.makeText(requireContext(), "ICONWEB11111", Toast.LENGTH_SHORT).show();

//                            Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);

//                            ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                            ClipData mClipData = ClipData.newPlainText("Label", binding.tvResultCode.getText());
//                            cm.setPrimaryClip(mClipData);
//                            Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();
                        }

                    }
                });

                copyResult(binding.ivCopyIcon, binding.tvResultCode.getText().toString());

                binding.tvCopy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                        ClipData clip = ClipData.newPlainText("Website", hmsScan.getRawValue());
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();

                    }
                });

//            binding.ivCopyIcon.setOnClickListener(new View.OnClickListener() {
//                @RequiresApi(api = Build.VERSION_CODES.N)
//                @Override
//                public void onClick(View v) {
//                    ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
//                    ClipData clip = ClipData.newPlainText("Website", hmsScan.getRawValue());
//                    clipboard.setPrimaryClip(clip);
//                    Toast.makeText(requireActivity(), getText(R.string.copy_toast), Toast.LENGTH_SHORT).show();
//                }
//            });


//            } else if (hmsScan.getFormat() == HmsScan.EMAIL_CONTENT_FORM) {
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
        binding.tvSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO webpage link
                String url = binding.tvResultCode0.getText().toString();
                Bundle bundle = new Bundle();
                bundle.putString(AppConstant.WEV_URL, url);
                bundle.putString(AppConstant.WEBVIEW_TITLE, "Text");
                Toast.makeText(requireContext(), "ICONWEB*****", Toast.LENGTH_SHORT).show();

//                Navigation.findNavController(binding.fmResult).navigate(R.id.action_navigation_scan_result_to_navigation_webview, bundle);
            }
        });
    }

    private void copyResult(ImageButton ivCopyIcon, String msg) {
        ivCopyIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager cm = (ClipboardManager) requireActivity().getSystemService(CLIPBOARD_SERVICE);
                ClipData mClipData = ClipData.newPlainText("Label", msg);
                cm.setPrimaryClip(mClipData);
                AppConstant.showDialog(requireContext(), "Copied to clipboard!");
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
                AppConstant.showDialog(requireContext(), "Copied to clipboard!");
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case CalendarEvent: {
                System.out.println("---===== : up ");
//                if (grantResults.length > 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
//                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
//
//                    System.out.println("---===== : sahasjdh ");
//                    if (wiFiConnectionInfo != null) {
//
//                        System.out.println("---===== : iff ");
//                        new WifiAdmin(requireActivity()).Connect(wiFiConnectionInfo.getSsid(),
//                                wiFiConnectionInfo.getPassword(), wiFiConnectionInfo.getEncryptionType());
//                        startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
//                        Toast.makeText(requireContext(), "On activity result", Toast.LENGTH_SHORT).show();
//                    } else {
//                        System.out.println("---===== : iff ");
//                        Toast.makeText(requireContext(), "Can't Connect to WiFi", Toast.LENGTH_SHORT).show();
//                    }
//                }
            }
            break;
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
        // BitMatrix bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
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

//        Bitmap newBitmap = Bitmap.createBitmap(sourceBitmap, minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
//        Canvas canvas = new Canvas(newBitmap);
//        canvas.drawColor(Color.WHITE);
//        canvas.drawBitmap(newBitmap, 0F, 0F, null);
//
//        return sourceBitmap;

    }

//    void AlertDialogNote(BarcodeModel barcodeModel) {
//
//        LayoutInflater factory = LayoutInflater.from(requireContext());
//        final View viewNote = factory.inflate(R.layout.dialog_note, null);
//        final AlertDialog deleteDialog = new AlertDialog.Builder(requireContext()).create();
//        deleteDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//        deleteDialog.setView(viewNote);
//
//        EditText editNote = viewNote.findViewById(R.id.editNote);
//        TextView tvAddNote = viewNote.findViewById(R.id.tvAddNote);
//        TextView tvCancelNote = viewNote.findViewById(R.id.tvCancelNote);
//
//        if (!barcodeModel.getNotes().isEmpty())
//            editNote.setText(barcodeModel.getNotes());
//
//        tvAddNote.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (!editNote.getText().toString().isEmpty()) {
//                    barcodeModel.setNotes(editNote.getText().toString());
//                    barcodeViewModel.update(barcodeModel);
//                    binding.clNotes.setVisibility(View.VISIBLE);
//                    binding.tvNoteDetail.setText(editNote.getText().toString());
//                    binding.tvAddNote.setText("Your Note");
//                    deleteDialog.dismiss();
//                }
////                else {
////                    binding.clNotes.setVisibility(View.GONE);
////                    binding.tvNoteDetail.setText("");
////                    binding.tvAddNote.setText("Add Note");
////                }
//
//            }
//        });
//        tvCancelNote.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                deleteDialog.dismiss();
//            }
//        });
//        deleteDialog.show();
//    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == 555) {
//            WifiUtils.enableLog(true);
//            WifiUtils.withContext(requireContext())
//                    .connectWith(wiFiConnectionInfo.getSsid(), wiFiConnectionInfo.getPassword())
//                    .setTimeout(40000)
//                    .onConnectionResult(new ConnectionSuccessListener() {
//                        @Override
//                        public void success() {
//                            Toast.makeText(requireContext(), "Wifi Connected!!", Toast.LENGTH_SHORT).show();
//                        }
//
//                        @Override
//                        public void failed(@NonNull ConnectionErrorCode errorCode) {
//                            Toast.makeText(requireContext(), "Wifi Failed!" + errorCode.toString(), Toast.LENGTH_SHORT).show();
//                        }
//                    })
//                    .start();
//        }
    }

//    public WifiConfiguration buildWifiConfig() {
//
//        String networkSSID = wiFiConnectionInfo.getSsid(), networkPassword = wiFiConnectionInfo.getPassword();
//        WifiConfiguration config = new WifiConfiguration();
//        config.SSID = "\"" + networkSSID + "\"";
//        config.wepKeys[0] = "\"" + networkPassword + "\"";
//        // have to set a very high number in order to ensure that          //Android doesn't immediately drop this connection and reconnect to //the a different AP.
//        config.priority = 999999;
//        return config;
//    }

//    private WifiManager wifiManager;
//    private ConnectivityManager connectivityManager;
//    private WifiChangeBroadcastReceiver wifiStateChangeReceiver;


//    @Override
//    public void onWifiChangeBroadcastReceived(Context context,
//                                              Intent intent) {
//        WifiConfiguration wifiConfig = buildWifiConfig();
//        WifiInfo wifiInfo = intent.getParcelableExtra(WifiManager.EXTRA_WIFI_INFO);
//        if (wifiInfo == null || wifiInfo.getSSID() == null) {
//            // no WifiInfo or SSID means we're not interested.
//            return;
//        }
//        String newlyConnectedSSID = wifiInfo.getSSID();
//        if (newlyConnectedSSID.equals(wifiConfig.SSID)) {
//            bindProcessToNetwork();
//        }
//    }


//    @Override
//    public void onStart() {
//        super.onStart();
//
//        wifiStateChangeReceiver = new WifiChangeBroadcastReceiver(this);
//        requireActivity().registerReceiver(wifiStateChangeReceiver,
//                new IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION));
//
//    }

//    public void connectToAp() {
//        WifiConfiguration wifiConfig = buildWifiConfig();
//        String targetNetworkSSID = wifiConfig.SSID;
//        //Check we already connected to specific wifi
//        WifiInfo currentConnectionInfo = wifiManager.getConnectionInfo();
//        if (currentConnectionInfo.getSSID().equals(targetNetworkSSID)) {
//            // we're already connected to this AP, nothing to do.
//        } else {
//            //If network is configured we can obtain the network ID from the WifiConfiguration object.
////            int networkId = getIdForConfiguredNetwork("networkSSID");
//            int networkId = getIdForConfiguredNetwork(wiFiConnectionInfo.getSsid());
//            if (networkId == -1) {
//                // Add network to configured network list.
//                networkId = wifiManager.addNetwork(wifiConfig);
//            }
//            // after enableNetwork call we will receive network broadcast.
//            wifiManager.enableNetwork(networkId, true);
//        }
//    }

    //    private WifiChangeBroadcastReceiver wifiStateChangeReceiver;

    //    @Override
//    public void onStart() {
//        super.onStart();
//        wifiStateChangeReceiver = new WifiChangeBroadcastReceiver(this);
//        requireActivity().registerReceiver(wifiStateChangeReceiver,
//                new IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION));
//    }
//
//    @Override
//    public void onStop() {
//        super.onStop();
//        requireActivity().unregisterReceiver(wifiStateChangeReceiver);
//    }


//    public int getIdForConfiguredNetwork(String ssid) {
//        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            // TODO: Consider calling
//            //    ActivityCompat#requestPermissions
//            // here to request the missing permissions, and then overriding
//            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//            //                                          int[] grantResults)
//            // to handle the case where the user grants the permission. See the documentation
//            // for ActivityCompat#requestPermissions for more details.
//            return 0;
//        }
//        List<WifiConfiguration> configuredNetworks = wifiManager.getConfiguredNetworks();
//        for (WifiConfiguration configNetwork : configuredNetworks) {
//            if (configNetwork.SSID.equals(ssid)) {
//                return configNetwork.networkId;
//            }
//        }
//        return -1;
//    }

//    public void bindProcessToNetwork() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            Network network = getNetworkObjectForCurrentWifiConnection();
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                connectivityManager.bindProcessToNetwork(network);
//            } else {
//                ConnectivityManager.setProcessDefaultNetwork(network);
//            }
//        }
//    }

//    @Nullable
//    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
//    public Network getNetworkObjectForCurrentWifiConnection() {
//        List<Network> networks = Arrays.asList(connectivityManager.getAllNetworks());
//        for (Network network : networks) {
//            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
//            if (capabilities.hasTransport
//                    (NetworkCapabilities.TRANSPORT_WIFI)) {
//                return network;
//            }
//        }
//        return null;
//    }

//    public void connectToAP(String ssid, String passkey) {
//        Log.i("TAG", "* connectToAP");
//
//        WifiConfiguration wifiConfiguration = new WifiConfiguration();
//
//        String networkSSID = ssid;
//        String networkPass = passkey;
//
//
//        Log.d("TAG", "# password " + networkPass);
//
//
//        WifiManager wifiManager = (WifiManager) requireContext().getApplicationContext().getSystemService(WIFI_SERVICE);
//        int networkID = wifiManager.addNetwork(wifiConfiguration);
//        wifiManager.setWifiEnabled(true);
//        System.out.println(">>>>>>SSID ::::::: onclick 5");
//        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            // TODO: Consider calling
//            //    ActivityCompat#requestPermissions
//            System.out.println(">>>>>>SSID ::::::: onclick 6");
//            // here to request the missing permissions, and then overriding
//            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//            //                                          int[] grantResults)
//            // to handle the case where the user grants the permission. See the documentation
//            // for ActivityCompat#requestPermissions for more details.
//            return;
//        }
//
//        System.out.println(">>>>>>SSID ::::::: onclick 77");
//        List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
//        List<ScanResult> scanResultLists = wifiManager.getScanResults();
////
//
//
//        for (ScanResult result : scanResultLists) {
//            if (result.SSID.equals(networkSSID)) {
//
//                String securityMode = getScanResultSecurity(result);
//
//                if (securityMode.equalsIgnoreCase("OPEN")) {
//
//                    wifiConfiguration.SSID = "\"" + networkSSID + "\"";
//                    wifiConfiguration.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//                    int res = wifiManager.addNetwork(wifiConfiguration);
//                    Log.d("TAG", "# add Network returned " + res);
//
//                    boolean b = wifiManager.enableNetwork(res, true);
//                    Log.d("TAG", "# enableNetwork returned " + b);
//
//                    wifiManager.setWifiEnabled(true);
//
//                } else if (securityMode.equalsIgnoreCase("WEP")) {
//
//                    wifiConfiguration.SSID = "\"" + networkSSID + "\"";
//                    wifiConfiguration.wepKeys[0] = "\"" + networkPass + "\"";
//                    wifiConfiguration.wepTxKeyIndex = 0;
//                    wifiConfiguration.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
//                    wifiConfiguration.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
//                    int res = wifiManager.addNetwork(wifiConfiguration);
//                    Log.d("TAG", "### 1 ### add Network returned " + res);
//
//                    boolean b = wifiManager.enableNetwork(res, true);
//                    Log.d("TAG", "# enableNetwork returned " + b);
//
//                    wifiManager.setWifiEnabled(true);
//                }
//
//                wifiConfiguration.SSID = "\"" + networkSSID + "\"";
//                wifiConfiguration.preSharedKey = "\"" + networkPass + "\"";
//                wifiConfiguration.hiddenSSID = true;
//                wifiConfiguration.status = WifiConfiguration.Status.ENABLED;
//                wifiConfiguration.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
//                wifiConfiguration.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
//                wifiConfiguration.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
//                wifiConfiguration.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
//                wifiConfiguration.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
//                wifiConfiguration.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
//                wifiConfiguration.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
//
//                int res = wifiManager.addNetwork(wifiConfiguration);
//                Log.d("TAG", "### 2 ### add Network returned " + res);
//
//                wifiManager.enableNetwork(res, true);
//
//                wifiManager.disconnect();
//                wifiManager.enableNetwork(wifiConfiguration.networkId, true);
//                wifiManager.reconnect();
//
//                boolean changeHappen = wifiManager.saveConfiguration();
//
//                if (res != -1 && changeHappen) {
//                    Log.d("TAG", "### Change happen");
//
//                    String connectedSsidName = networkSSID;
//
//
//                } else {
//                    Log.d("TAG", "*** Change NOT happen");
//                }
//
//                wifiManager.setWifiEnabled(true);
//            }
//        }
//    }

//    public String getScanResultSecurity(ScanResult scanResult) {
//        Log.i("TAG", "* getScanResultSecurity");
//
//        final String cap = scanResult.capabilities;
//        final String[] securityModes = {"WEP", "PSK", "EAP"};
//
//        for (int i = securityModes.length - 1; i >= 0; i--) {
//            if (cap.contains(securityModes[i])) {
//                return securityModes[i];
//            }
//        }
//
//        return "OPEN";
//    }

//    private void connectToWifi(String ssid, String password) {
//        WifiManager wifiManager = (WifiManager) requireContext().getSystemService(WIFI_SERVICE);
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
//            try {
//                Log.e("TAG", "connection wifi pre Q");
//                WifiConfiguration wifiConfig = new WifiConfiguration();
//                wifiConfig.SSID = "\"" + ssid + "\"";
//                wifiConfig.preSharedKey = "\"" + password + "\"";
//                int netId = wifiManager.addNetwork(wifiConfig);
//                wifiManager.disconnect();
//                wifiManager.enableNetwork(netId, true);
//                wifiManager.reconnect();
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        } else {
//            Log.e("TAG", "connection wifi  Q");
//
//            WifiNetworkSpecifier wifiNetworkSpecifier = new WifiNetworkSpecifier.Builder()
//                    .setSsid(ssid)
//                    .setWpa2Passphrase(password)
//                    .build();
//
//            NetworkRequest networkRequest = new NetworkRequest.Builder()
//                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
//                    .setNetworkSpecifier(wifiNetworkSpecifier)
//                    .build();
//
//            connectivityManager = (ConnectivityManager) requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
//
//
//            ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
//                @Override
//                public void onAvailable(Network network) {
//                    super.onAvailable(network);
//
//                    connectivityManager.bindProcessToNetwork(network);
//                    Log.e("TAG", "onAvailable");
//                }
//
//                @Override
//                public void onLosing(@NonNull Network network, int maxMsToLive) {
//                    super.onLosing(network, maxMsToLive);
//                    Log.e("TAG", "onLosing");
//                }
//
//                @Override
//                public void onLost(Network network) {
//                    super.onLost(network);
//                    Log.e("TAG", "losing active connection");
//                }
//
//                @Override
//                public void onUnavailable() {
//                    super.onUnavailable();
//                    Log.e("TAG", "onUnavailable");
//                }
//            };
//            connectivityManager.requestNetwork(networkRequest, networkCallback);
//
//        }
//    }
}