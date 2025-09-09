package com.myQRApp.ui.fragment;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.myQRApp.BuildConfig;
import com.myQRApp.R;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.databinding.ActivityMyScanResultBinding;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.SpUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;


public class MyScanResultFragment extends Fragment {
    protected Configuration mPrevConfig;
    ActivityMyScanResultBinding binding;
    Barcode hmsScan;
    private boolean isFromHistory = false;

    public MyScanResultFragment() {
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ((BaseActivity) requireActivity()).setCustomTheme("scanres");
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((BaseActivity) requireActivity()).setCustomTheme("scanres");
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            isFromHistory = getArguments().getBoolean(AppConstant.IS_FROM_HISTORY);
        }
        mPrevConfig = new Configuration(getResources().getConfiguration());
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ((BaseActivity) requireActivity()).setCustomTheme("scanres");
        binding = ActivityMyScanResultBinding.inflate(inflater, container, false);

        String colorChange = SpUtil.getInstance().getString("HeaderColor");
        binding.clTop.setBackgroundColor(Color.parseColor(colorChange));
        Window window = requireActivity().getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor(colorChange));
        hmsScan = AppConstant.BarcodeResult;

        binding.tvEditRename.setOnClickListener(view -> {
        });

        valueFillIn(hmsScan);

        binding.ivFav.setVisibility(View.GONE);


        binding.tvShare.setOnClickListener(view -> {
        });

        binding.tvSave.setOnClickListener(view -> {
        });

        binding.imgMenu.setOnClickListener(view -> {
            PopupMenu popupMenu = new PopupMenu(requireActivity(), view);
            popupMenu.getMenuInflater().inflate(R.menu.popup_my_qr, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.item_delete) {
                } else if (itemId == R.id.item_share) {
                    Intent intent_12 = new Intent(Intent.ACTION_SEND);
                    String shareBody = binding.tvResultCode.getText().toString();
                    intent_12.setType("text/plain");
                    intent_12.putExtra(Intent.EXTRA_TEXT, shareBody);
                    startActivity(Intent.createChooser(intent_12, "Share"));
                } else if (itemId == R.id.item_edit) {
                    FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                    fragmentTransaction.replace(R.id.frameLayout, new MyQrFragment()).commit();


                    File file_ = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                    if (!file_.exists()) {
                        file_.mkdirs();
                    }

                    File fileLocation = new File(file_, "History_" + System.currentTimeMillis() + ".csv");

                    try {
                        FileOutputStream stream = new FileOutputStream(fileLocation);
                        stream.write(binding.tvResultCode.getText().toString().getBytes());
                        stream.close();
                        if (fileLocation.exists()) {
                            Uri uri = FileProvider.getUriForFile(
                                    requireActivity(),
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
                        FileOutputStream stream = new FileOutputStream(fileLocation);
                        stream.write(binding.tvResultCode.getText().toString().getBytes());
                        stream.close();
                        if (fileLocation.exists()) {
                            Uri uri = FileProvider.getUriForFile(
                                    requireActivity(),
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
                        Toast.makeText(requireActivity(), requireActivity().getString(R.string.saved), Toast.LENGTH_SHORT).show();


                    } catch (Exception e) {
                        System.out.println(e);
                    }
                } else if (itemId == R.id.item_save) {
                    File files = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + getResources().getString(R.string.app_name));
                    if (!files.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        files.mkdirs();
                    }

                    File filess = new File(files.getAbsolutePath(), "History_" + System.currentTimeMillis() + ".txt");
                    try {
                        FileOutputStream stream = new FileOutputStream(filess);
                        stream.write(binding.tvResultCode.getText().toString().getBytes());
                        stream.close();
                        Toast.makeText(requireActivity(), requireActivity().getString(R.string.saved), Toast.LENGTH_SHORT).show();
                    } catch (IOException ignored) {
                    }
                }
                return true;
            });
            popupMenu.show();
        });
        return binding.getRoot();
    }


    private void valueFillIn(final Barcode hmsScan) {
        if (isFromHistory) {
            binding.tvTitle.setText(R.string.history);
        }

        binding.llBarcode.setVisibility(View.GONE);

        binding.clDisplay0.setVisibility(View.VISIBLE);

        binding.tvResultCode.setText(hmsScan.getRawValue());

        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_COPY)) {
            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);
            AppConstant.showDialog(requireContext(), "Copied to clipboard!");
        }
        if (SpUtil.getInstance().getBoolean(AppConstant.AUTO_PASTE)) {

            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", hmsScan.getRawValue());
            cm.setPrimaryClip(mClipData);

            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            String pasteData = "";
            if (!(clipboard.hasPrimaryClip())) {
            } else if (!(Objects.requireNonNull(clipboard.getPrimaryClipDescription()).hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN))) {
            } else {
                ClipData.Item item = Objects.requireNonNull(clipboard.getPrimaryClip()).getItemAt(0);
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
            binding.tvIconName0.setText(R.string.code_PDF417);
            binding.tvTitle.setText(R.string.code_PDF417);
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

            if (hmsScan.getValueType() == Barcode.TYPE_CONTACT_INFO) {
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

                    if (!contactEvent.getPhones().isEmpty()) {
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

                    if (!contactEvent.getEmails().isEmpty()) {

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

                    if (!contactEvent.getUrls().isEmpty()) {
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

    public Bitmap CreateImage(String message, int type) throws WriterException {
        BitMatrix bitMatrix = null;
        int size = 660;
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

    private void displayBarcode() {
        binding.llBarcode.setVisibility(View.VISIBLE);
        binding.tvResultCode.setText(hmsScan.getRawValue());
        binding.clDisplay0.setVisibility(View.VISIBLE);
    }
}