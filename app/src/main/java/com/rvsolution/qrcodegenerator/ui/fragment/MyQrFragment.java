package com.rvsolution.qrcodegenerator.ui.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;
import com.rvsolution.qrcodegenerator.R;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.databinding.FragmentMyQrBinding;
import com.rvsolution.qrcodegenerator.ui.activity.Contact_Show_QR;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.DetailsDialog;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.List;

import pub.devrel.easypermissions.EasyPermissions;

public class MyQrFragment extends Fragment {
    private FragmentMyQrBinding binding;
    int size = 660;
    int size_width = 660;
    int size_height = 264;

    FragmentActivity activity = getActivity();
    public BarcodeScanner barcodeScanner;
    public Context context;
    private static final int CONTACT_PICKER_REQUEST = 1;
    private String contactNumber;
    private String contactEmail;
    private String contactName;
    String contactID;

    boolean b;
    String contactOrganization;
    String contactNotes;
    String contactAddress;
    private Bitmap qrCodeBitmap;

    BarcodeModel editBarcodeModel;
    Boolean flag = false;
    //    private Task model;
    protected Configuration mPrevConfig;

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomUIColor();
        mPrevConfig = new Configuration(newConfig);
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    private void getTasks() {
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("myqr");
        mPrevConfig = new Configuration(getResources().getConfiguration());
        binding = FragmentMyQrBinding.inflate(inflater, container, false);
        String colorChange = SpUtil.getInstance().getString("HeaderColor");
//        checkToTheme();
        Bundle bundle = getArguments();
        boolean value = bundle != null && bundle.getBoolean("key", false);
        Log.e("TAG", "Boolean dara:>>>>>>>>>>>>>>>> " + value);
        if (value) {
            try {

                boolean isEditModel = bundle.getBoolean(AppConstant.IS_EDIT_MODEL, false);
                Log.e("TAG", "onCreate: " + isEditModel);
                BarcodeModel barcodeModel = new BarcodeModel();
                barcodeModel = AppConstant.BarcodeModelResult;
                bundle.putSerializable(AppConstant.EDIT_MODEL, barcodeModel);
                bundle.getSerializable(AppConstant.EDIT_MODEL);
                String str = bundle.getString(AppConstant.RENAME_TITLE);
                b = bundle.getBoolean(AppConstant.IS_EDIT_MODEL);
                String s;
                s = bundle.getString(AppConstant.RENAME_MODEL);
                binding.editNameText.setText(str);
                String s1 = bundle.getString("mno");
                binding.editPhone.setText(s1);
                //  insertBarcode(barcodeModel.getResultFormat(),barcodeModel.getResultType(),s);
                Log.e("TAG", ">>>>>Rename: " + str);
                Log.e("TAG", "onCreateView: " + b);
                Log.e("TAG", "onCreateView: " + s);

                //    binding.includeHeader.clHeader.setVisibility(View.GONE);
                binding.includeHeader.imgBack.setVisibility(View.GONE);
                binding.includeHeader.imgDone.setVisibility(View.VISIBLE);
                // binding.includeHeader.imgContact.setVisibility(View.GONE);
                binding.txt1.setVisibility(View.GONE);
                binding.txt2.setVisibility(View.GONE);
                BarcodeModel finalBarcodeModel = barcodeModel;
                finalBarcodeModel = AppConstant.BarcodeModelResult;
                BarcodeModel finalBarcodeModel1 = finalBarcodeModel;
                binding.includeHeader.imgDone.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(requireContext(), "done", Toast.LENGTH_SHORT).show();
                        DBHandler dbHandler = new DBHandler(requireContext());
                        Date myDate = new Date();
                        dbHandler.updateMyQr(binding.editNameText.getText().toString(), myDate);
                        //      Intent i=new Intent(requireContext(), Contact_Show_QR.class);
//                        startActivity(i);
                        // dbHandler.update_Course(s,myDate);
                    }
                });
            } catch (Exception e) {
                Log.e("TAG", "onCreateView: " + e);
            }
        } else {
            binding.includeHeader.clHeader.setBackgroundColor(Color.parseColor(colorChange));
            Window window = getActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor(colorChange));
            binding.includeHeader.imgBack.setVisibility(View.GONE);
            binding.includeHeader.imgContact.setVisibility(View.VISIBLE);
            binding.includeHeader.imgDone.setVisibility(View.VISIBLE);
            getTasks();
            initClick();

        }

        return binding.getRoot();
    }

    private void initClick() {
        binding.includeHeader.imgContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openContactGallery();
            }
        });

        binding.includeHeader.imgDone.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                if (binding.editNameText.getText().toString().isEmpty()) {
                    binding.editNameText.setError("Please Fill Full Name");
                } else {
                    CreateBitmap();
                }
            }
        });

    }

    private void CreateBitmap() {
        if (binding.editNameText.getText().toString().isEmpty()) {
            binding.editNameText.setError("Please Fill Full Name");
        } else contactName = binding.editNameText.getText().toString();

        contactOrganization = binding.editOrganization.getText().toString();
        contactAddress = binding.editAddress.getText().toString();
        contactNumber = binding.editPhone.getText().toString();
        contactEmail = binding.editEmail.getText().toString();
        contactNotes = binding.editNote.getText().toString();

        String builder = "BEGIN:VCARD" + "\n" +
                "N:" + contactName + "\n" +
                "TEL;TYPE=home,VOICE:" + contactNumber + "\n" +
                "EMAIL:" + contactEmail + "\n" +
                "ORG:" + contactOrganization + "\n" +
                "ADR;TYPE=WORK,PREF:;;" + contactAddress + "\n" +
                "NOTE:" + contactNotes + "\n" +
                "VERSION:3.0" + "\n" +
                "END:VCARD";
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            qrCodeBitmap = barcodeEncoder.encodeBitmap(builder.toString(), BarcodeFormat.QR_CODE, 400, 400);
            Log.e("qrCodeBitmap", "Generated QR code bitmap: " + qrCodeBitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }

        Log.e("TAG", "CreateBitmap: "+ contactName);

        Intent i = new Intent(requireContext(), Contact_Show_QR.class);
        i.putExtra("contactName", contactName);
        i.putExtra("contactOrganization", contactOrganization);
        i.putExtra("contactAddress", contactAddress);
        i.putExtra("contactNumber", contactNumber);
        i.putExtra("contactEmail", contactEmail);
        i.putExtra("contactNotes", contactNotes);

        Bitmap bitmap = qrCodeBitmap;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        i.putExtra("bitmapData", byteArray);
        startActivity(i);
    }

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        // BitMatrix bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
        if (type == Barcode.FORMAT_QR_CODE) {
            bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("myqr");
        setCustomUIColor();
    }

    private void setCustomUIColor() {
        context = requireContext();
        String themeValue = PrefUtils.INSTANCE.getString(requireActivity(), Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                binding.txtMyQr.setTextColor(getContext().getColor(R.color.gray));
                binding.txt1.setTextColor(getContext().getColor(R.color.gray));
                binding.txt2.setTextColor(getContext().getColor(R.color.gray));
                binding.editNameText.setTextColor(getContext().getColor(R.color.gray));
                binding.editNameText.setHintTextColor(getContext().getColor(R.color.gray));
                binding.editOrganization.setTextColor(getContext().getColor(R.color.gray));
                binding.editOrganization.setHintTextColor(getContext().getColor(R.color.gray));
                binding.editAddress.setTextColor(getContext().getColor(R.color.gray));
                binding.editAddress.setHintTextColor(getContext().getColor(R.color.gray));
                binding.editEmail.setTextColor(getContext().getColor(R.color.gray));
                binding.editEmail.setHintTextColor(getContext().getColor(R.color.gray));
                binding.editNote.setTextColor(getContext().getColor(R.color.gray));
                binding.editNote.setHintTextColor(getContext().getColor(R.color.gray));
                binding.editPhone.setTextColor(getContext().getColor(R.color.gray));
                binding.editPhone.setHintTextColor(getContext().getColor(R.color.gray));
                binding.clMain.setBackgroundColor(getContext().getColor(R.color.gray4));
                binding.ivIcon.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_dark)));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.txtMyQr.setTextColor(getContext().getColor(R.color.gray12));
                        binding.txt1.setTextColor(getContext().getColor(R.color.gray12));
                        binding.txt2.setTextColor(getContext().getColor(R.color.gray));
                        binding.editNameText.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editNameText.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.editOrganization.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editOrganization.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.editAddress.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editAddress.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.editEmail.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editEmail.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.editNote.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editNote.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.editPhone.setTextColor(getContext().getColor(R.color.gray12));
                        binding.editPhone.setHintTextColor(getContext().getColor(R.color.gray12));
                        binding.clMain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                        binding.ivIcon.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_white)));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.txtMyQr.setTextColor(getContext().getColor(R.color.gray));
                        binding.txt1.setTextColor(getContext().getColor(R.color.gray));
                        binding.txt2.setTextColor(getContext().getColor(R.color.gray));
                        binding.editNameText.setTextColor(getContext().getColor(R.color.gray));
                        binding.editNameText.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.editOrganization.setTextColor(getContext().getColor(R.color.gray));
                        binding.editOrganization.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.editAddress.setTextColor(getContext().getColor(R.color.gray));
                        binding.editAddress.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.editEmail.setTextColor(getContext().getColor(R.color.gray));
                        binding.editEmail.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.editNote.setTextColor(getContext().getColor(R.color.gray));
                        binding.editNote.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.editPhone.setTextColor(getContext().getColor(R.color.gray));
                        binding.editPhone.setHintTextColor(getContext().getColor(R.color.gray));
                        binding.clMain.setBackgroundColor(getContext().getColor(R.color.gray4));
                        binding.ivIcon.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_dark)));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.txtMyQr.setTextColor(getContext().getColor(R.color.gray12));
                binding.txt1.setTextColor(getContext().getColor(R.color.gray12));
                binding.txt2.setTextColor(getContext().getColor(R.color.gray));
                binding.editNameText.setTextColor(getContext().getColor(R.color.gray12));
                binding.editNameText.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.editOrganization.setTextColor(getContext().getColor(R.color.gray12));
                binding.editOrganization.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.editAddress.setTextColor(getContext().getColor(R.color.gray12));
                binding.editAddress.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.editEmail.setTextColor(getContext().getColor(R.color.gray12));
                binding.editEmail.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.editNote.setTextColor(getContext().getColor(R.color.gray12));
                binding.editNote.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.editPhone.setTextColor(getContext().getColor(R.color.gray12));
                binding.editPhone.setHintTextColor(getContext().getColor(R.color.gray12));
                binding.clMain.setBackgroundColor(getContext().getColor(R.color.bg_main_dark));
                binding.ivIcon.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.bg_main_white)));
        }
    }

    private boolean hasStoragePermission() {
        return EasyPermissions.hasPermissions(requireContext(), Manifest.permission.READ_CONTACTS);
    }

    @SuppressLint("Range")
    private void retrieveContactDetails(Uri contactUri) {
        Cursor cursor = getActivity().getContentResolver().query(contactUri, null, null, null, null);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    // Retrieve contact name
                    contactName = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                    binding.editNameText.setText(contactName);

                    // Retrieve contact ID
                    contactID = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));

                    // Retrieve contact phone number
                    Cursor phoneCursor = getActivity().getContentResolver().query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            new String[]{contactID},
                            null
                    );

                    if (phoneCursor != null) {
                        if (phoneCursor.moveToFirst()) {
                            contactNumber = phoneCursor.getString(phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                            binding.editPhone.setText(contactNumber);
                        }
                        phoneCursor.close();
                    }

                    // Retrieve contact email
                    Cursor emailCursor = getActivity().getContentResolver().query(
                            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Email.CONTACT_ID + " = ?",
                            new String[]{contactID},
                            null
                    );

                    if (emailCursor != null) {
                        if (emailCursor.moveToFirst()) {
                            contactEmail = emailCursor.getString(emailCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS));
                            binding.editEmail.setText(contactEmail);
                        }
                        emailCursor.close();
                    }
                }
            } finally {
                cursor.close();
            }
        }
    }


    public void openContactGallery() {
        if (hasStoragePermission()) {
            Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
            startActivityForResult(intent, CONTACT_PICKER_REQUEST); // Use the same request code for both permission and contact picker
        } else {

            PermissionX.init(requireActivity())
                    .permissions(Manifest.permission.READ_CONTACTS, Manifest.permission.CAMERA, Manifest.permission.CALL_PHONE)
                    .request(new RequestCallback() {
                        @Override
                        public void onResult(boolean allGranted, @NonNull List<String> grantedList, @NonNull List<String> deniedList) {
                            if (allGranted) {
                                Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                                startActivityForResult(intent, CONTACT_PICKER_REQUEST); // Use the same request code for both permission and contact picker
                            } else {
                                if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                                    DetailsDialog.showDetailsDialog(requireActivity());
                                }
                            }
                        }
                    });
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CONTACT_PICKER_REQUEST && resultCode == Activity.RESULT_OK) {
            if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.READ_CONTACTS}, 200);
            } else {
                if (data != null) {
                    Uri contactUri = data.getData();
                    retrieveContactDetails(contactUri);
                }
            }
        }else {
            if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                DetailsDialog.showDetailsDialog(requireActivity());
            }
        }
    }
}