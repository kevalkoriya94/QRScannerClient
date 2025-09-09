package com.myQRApp.ui.fragment;

import android.Manifest;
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

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.database.DBHandler;
import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.databinding.FragmentMyQrBinding;
import com.myQRApp.ui.activity.Contact_Show_QR;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.Const;
import com.myQRApp.utils.DetailsDialog;
import com.myQRApp.utils.PrefUtils;
import com.myQRApp.utils.SpUtil;
import com.permissionx.guolindev.PermissionX;

import java.io.ByteArrayOutputStream;
import java.util.Date;

import pub.devrel.easypermissions.EasyPermissions;


public class MyQrFragment extends Fragment {
    private static final int CONTACT_PICKER_REQUEST = 1;
    final int size = 660;
    public Context context;
    protected Configuration mPrevConfig;
    String contactID;
    boolean b;
    String contactOrganization;
    String contactNotes;
    String contactAddress;
    private FragmentMyQrBinding binding;
    private String contactNumber;
    private String contactEmail;
    private String contactName;
    private Bitmap qrCodeBitmap;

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

                binding.includeHeader.imgBack.setVisibility(View.GONE);
                binding.includeHeader.imgDone.setVisibility(View.VISIBLE);

                binding.txt1.setVisibility(View.GONE);
                binding.txt2.setVisibility(View.GONE);
                BarcodeModel finalBarcodeModel = barcodeModel;
                finalBarcodeModel = AppConstant.BarcodeModelResult;
                binding.includeHeader.imgDone.setOnClickListener(v -> {
                    Toast.makeText(requireContext(), "done", Toast.LENGTH_SHORT).show();
                    DBHandler dbHandler = new DBHandler(requireContext());
                    Date myDate = new Date();
                    dbHandler.updateMyQR(binding.editNameText.getText().toString(), myDate);
                });
            } catch (Exception e) {
                Log.e("TAG", "onCreateView: " + e);
            }
        } else {
            binding.includeHeader.clHeader.setBackgroundColor(Color.parseColor(colorChange));
            Window window = requireActivity().getWindow();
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
        binding.includeHeader.imgContact.setOnClickListener(view -> openContactGallery());

        binding.includeHeader.imgDone.setOnClickListener(view -> {
            if (binding.editNameText.getText().toString().isEmpty()) {
                binding.editNameText.setError("Please Fill Full Name");
            } else {
                CreateBitmap();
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
            qrCodeBitmap = barcodeEncoder.encodeBitmap(builder, BarcodeFormat.QR_CODE, 400, 400);
            Log.e("qrCodeBitmap", "Generated QR code bitmap: " + qrCodeBitmap);
        } catch (WriterException ignored) {
        }

        Log.e("TAG", "CreateBitmap: " + contactName);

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
                binding.txtMyQr.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.txt1.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.txt2.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editNameText.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editNameText.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editOrganization.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editOrganization.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editAddress.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editAddress.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editEmail.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editEmail.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editNote.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editNote.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editPhone.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editPhone.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
                binding.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_dark)));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.txtMyQr.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.txt1.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.txt2.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editNameText.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editNameText.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editOrganization.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editOrganization.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editAddress.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editAddress.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editEmail.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editEmail.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editNote.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editNote.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editPhone.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.editPhone.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
                        binding.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_white)));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.txtMyQr.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.txt1.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.txt2.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editNameText.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editNameText.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editOrganization.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editOrganization.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editAddress.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editAddress.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editEmail.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editEmail.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editNote.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editNote.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editPhone.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.editPhone.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                        binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.gray4));
                        binding.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_dark)));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        break;
                }
                break;
            case "Dark":
            default:
                binding.txtMyQr.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.txt1.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.txt2.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray));
                binding.editNameText.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editNameText.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editOrganization.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editOrganization.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editAddress.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editAddress.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editEmail.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editEmail.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editNote.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editNote.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editPhone.setTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.editPhone.setHintTextColor(ContextCompat.getColor(requireActivity(), R.color.gray12));
                binding.clMain.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.bg_main_dark));
                binding.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_main_white)));
        }
    }

    private boolean hasStoragePermission() {
        return EasyPermissions.hasPermissions(requireContext(), Manifest.permission.READ_CONTACTS);
    }


    private void retrieveContactDetails(Uri contactUri) {
        Cursor cursor = requireActivity().getContentResolver().query(contactUri, null, null, null, null);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    // Retrieve contact name
                    int nameColumnIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                    if (nameColumnIndex >= 0) {
                        contactName = cursor.getString(nameColumnIndex);
                        binding.editNameText.setText(contactName);
                    }

                    // Retrieve contact ID
                    int idColumnIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                    if (idColumnIndex >= 0) {
                        contactID = cursor.getString(idColumnIndex);
                    }

                    // Retrieve contact phone number
                    Cursor phoneCursor = requireActivity().getContentResolver().query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            new String[]{contactID},
                            null
                    );

                    if (phoneCursor != null) {
                        if (phoneCursor.moveToFirst()) {
                            int phoneColumnIndex = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                            if (phoneColumnIndex >= 0) {
                                contactNumber = phoneCursor.getString(phoneColumnIndex);
                                binding.editPhone.setText(contactNumber);
                            }
                        }
                        phoneCursor.close();
                    }

                    // Retrieve contact email
                    Cursor emailCursor = requireActivity().getContentResolver().query(
                            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Email.CONTACT_ID + " = ?",
                            new String[]{contactID},
                            null
                    );

                    if (emailCursor != null) {
                        if (emailCursor.moveToFirst()) {
                            int emailColumnIndex = emailCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS);
                            if (emailColumnIndex >= 0) {
                                contactEmail = emailCursor.getString(emailColumnIndex);
                                binding.editEmail.setText(contactEmail);
                            }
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
                    .request((allGranted, grantedList, deniedList) -> {
                        if (allGranted) {
                            Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                            startActivityForResult(intent, CONTACT_PICKER_REQUEST); // Use the same request code for both permission and contact picker
                        } else {
                            if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                                DetailsDialog.showDetailsDialog(requireActivity());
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
        } else {
            if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                DetailsDialog.showDetailsDialog(requireActivity());
            }
        }
    }
}