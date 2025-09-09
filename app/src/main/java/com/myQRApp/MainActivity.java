package com.myQRApp;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.common.InputImage;
import com.myQRApp.base.BaseActivity;
import com.myQRApp.database.DBHandler;
import com.myQRApp.database.model.NavigationItemModel;
import com.myQRApp.databinding.ActivityMainBinding;
import com.myQRApp.roomdb.myqr.DatabaseClient;
import com.myQRApp.roomdb.myqr.Task;
import com.myQRApp.ui.adapter.NavigationRVAdapter;
import com.myQRApp.ui.adapter.RecyclerTouchListener;
import com.myQRApp.ui.fragment.BarcodeGenerateListFragment;
import com.myQRApp.ui.fragment.BatchHistoryFragment;
//import com.myQRApp.ui.fragment.FavFragment;
import com.myQRApp.ui.fragment.HistoryFragment;
import com.myQRApp.ui.fragment.MyQrFragment;
import com.myQRApp.ui.fragment.MyScanResultFragment;
import com.myQRApp.ui.fragment.ScanBarcodeFragment;
import com.myQRApp.ui.fragment.SettingFragment;
import com.myQRApp.utils.AppConstant;
import com.myQRApp.utils.Const;
import com.myQRApp.utils.MyPreferences;
import com.myQRApp.utils.PrefUtils;
import com.myQRApp.utils.SpUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import pub.devrel.easypermissions.AppSettingsDialog;
import pub.devrel.easypermissions.EasyPermissions;



/**
 * @noinspection ALL, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, CatchMayIgnoreException, rawtypes, DanglingJavadoc
 */
public class MainActivity extends BaseActivity implements EasyPermissions.PermissionCallbacks {
    private static final int RC_STORAGE_PERM = 111;
    private static final int PICK_IMAGE = 222;
    public static int i = 0;
    static ActivityMainBinding binding;
    private final ArrayList<NavigationItemModel> items = new ArrayList<>();
    public BarcodeScanner barcodeScanner;
    protected Configuration mPrevConfig;
    Fragment fragment = null;
    RecyclerView recyclerView;
    Class fragmentClass;
    private NavigationRVAdapter adapter;
    private Task model;
    private Bitmap bitmap;
    private boolean flag = false;

    public static void hideDrawer(boolean visible) {
        if (visible) {
            binding.imgMenu.setVisibility(View.GONE);
        } else {
            binding.imgMenu.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @noinspection EmptyMethod
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomTheme("main");
        updateUIBasedOnMode();
        mPrevConfig = new Configuration(newConfig);
    }

    /**
     * @noinspection DataFlowIssue, deprecation, deprecation, RedundantSuppression
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("main");
        initAd();
        super.onCreate(savedInstanceState);
        AppConstant.initialize(this);  // Initialize strings
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new RatingPreference(this);
        mPrevConfig = new Configuration(getResources().getConfiguration());
        openGallery();

        recyclerView = findViewById(R.id.navigation_rv);
        items.add(new NavigationItemModel(R.drawable.d_scan, getString(R.string.menu1)));
        items.add(new NavigationItemModel(R.drawable.d_scan_image, getString(R.string.menu2)));
//        items.add(new NavigationItemModel(R.drawable.d_favorites, getString(R.string.menu3)));
        items.add(new NavigationItemModel(R.drawable.d_history, getString(R.string.menu4)));
        items.add(new NavigationItemModel(R.drawable.d_my_qr, getString(R.string.menu5)));
//        items.add(new NavigationItemModel(R.drawable.d_create, getString(R.string.menu6)));
        items.add(new NavigationItemModel(R.drawable.d_settings, getString(R.string.menu7)));
        items.add(new NavigationItemModel(R.drawable.d_share, getString(R.string.menu8)));
        recyclerView.addOnItemTouchListener(new RecyclerTouchListener(this, (view, position) -> {
            UtilsFile.longClick = false;
            switch (position) {
                case 0:
                    binding.navigationLayout.setBackgroundResource(R.drawable.dawerbackground);
                    fragmentClass = ScanBarcodeFragment.class;
                    break;
                case 1:
                    openGallery();
                    if (i == 0) fragmentClass = ScanBarcodeFragment.class;
                    else if (i == 1) fragmentClass = HistoryFragment.class;
//                    else if (i == 2) fragmentClass = BarcodeGenerateListFragment.class;
                    else if (i == 2) fragmentClass = SettingFragment.class;
//                    else if (i == 4) fragmentClass = FavFragment.class;
                    else if (i == 3) {
                        getTasks();
                        fragmentClass = (flag) ? MyScanResultFragment.class : MyQrFragment.class;
                    }
                    Intent intent = new Intent(Intent.ACTION_PICK);
                    intent.setType("image/*");
                    startActivityForResult(intent, PICK_IMAGE);
                    break;
//                case 2:
//                    i = 4;
//                    fragmentClass = FavFragment.class;
//                    break;
                case 2:
                    i = 1;
                    fragmentClass = HistoryFragment.class;
                    break;
                case 3:
                    i = 5;
                    fragmentClass = (flag) ? MyScanResultFragment.class : MyQrFragment.class;
                    break;
                case 5:
                    if (i == 0) fragmentClass = ScanBarcodeFragment.class;
                    else if (i == 1) fragmentClass = HistoryFragment.class;
//                    else if (i == 2) fragmentClass = BarcodeGenerateListFragment.class;
                    else if (i == 2) fragmentClass = SettingFragment.class;
//                    else if (i == 4) fragmentClass = FavFragment.class;
                    else if (i == 3) fragmentClass = MyQrFragment.class;
                    try {
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "QR Code");
                        String shareMessage = "\nLet me recommend you this application\n\n";
                        shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n";
                        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                        startActivity(Intent.createChooser(shareIntent, "Choose one"));
                    } catch (Exception e) {
                        //e.toString();
                    }
                    break;
//                case 4:
//                    i = 2;
//                    fragmentClass = BarcodeGenerateListFragment.class;
//                    break;
                case 4:
                    i = 3;
                    fragmentClass = SettingFragment.class;
                    break;
            }

            try {
                showAd();
                fragment = (Fragment) fragmentClass.newInstance();
            } catch (Exception e) {
            }
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            binding.drawerLayout.closeDrawers();
        }));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NavigationRVAdapter(items, 0);
        recyclerView.setAdapter(adapter);
        adapter.selectedPosition = 0;
        refreshWholeRecyclerView();

        String color = SpUtil.getInstance().getString("HeaderColor");
        if (color.isEmpty() && color.isBlank()) {
            SpUtil.getInstance().putString("HeaderColor", "#007aff");
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.BLACK);
        }
        openGallery();
        getTasks();
        fragmentClass = ScanBarcodeFragment.class;
        try {
            fragment = (Fragment) fragmentClass.newInstance();
        } catch (Exception e) {}

        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();


        binding.imgMenu.setOnClickListener(view -> {
            updateUIBasedOnMode();
            binding.drawerLayout.openDrawer(GravityCompat.START);
            showAd();
        });

        binding.drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {
            }


            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                if (i == 0) {
                    ScanBarcodeFragment.cameraProvider.unbindAll();
                }
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                if (i == 0) {
                    fragmentClass = ScanBarcodeFragment.class;
                    try {
                        fragment = (Fragment) fragmentClass.newInstance();
                    } catch (Exception e) {
                    }
                    getSupportFragmentManager().beginTransaction().replace(R.id.flContent, fragment).commit();
                }
            }

            @Override
            public void onDrawerStateChanged(int newState) {
            }
        });

        updateUIBasedOnMode();
    }

    private boolean hasStoragePermission() {
        return EasyPermissions.hasPermissions(this, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA, Manifest.permission.READ_CONTACTS);
    }

    /**
     * @noinspection DataFlowIssue, DataFlowIssue, RedundantSuppression
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            if (data == null) {
                //Display an error
                return;
            }

            Uri selectedImage = data.getData();
            String[] filePathColumn = {MediaStore.Images.Media.DATA};

            Cursor cursor = getContentResolver().query(selectedImage, filePathColumn, null, null, null);
            cursor.moveToFirst();

            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
            String picturePath = cursor.getString(columnIndex);
            cursor.close();

//                Bitmap bitmap = BitmapFactory.decodeFile(picturePath);
            Bitmap bitmap = null;
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);

                fragmentClass = ScanBarcodeFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                }


                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                byte[] byteArray = stream.toByteArray();

                Bundle b = new Bundle();
                b.putByteArray("image", byteArray);


                // your fragment code
                fragment.setArguments(b);

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();

            } catch (IOException e) {
            }

        }
    }

    /**
     * @noinspection StatementWithEmptyBody
     */
    public void openGallery() {
        if (hasStoragePermission()) {
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA, android.Manifest.permission.WRITE_EXTERNAL_STORAGE, android.Manifest.permission.READ_EXTERNAL_STORAGE}, 111);
        }
    }

    /**
     * @noinspection deprecation, DanglingJavadoc
     */
    private void getTasks() {
        class GetTasks extends AsyncTask<Void, Void, List<Task>> {

            /** @noinspection deprecation*/
            @Override
            protected List<Task> doInBackground(Void... voids) {
                return DatabaseClient
                        .getInstance(MainActivity.this)
                        .getAppDatabase()
                        .taskDao()
                        .getAll();
            }

            /** @noinspection deprecation, deprecation, RedundantSuppression */
            @Override
            protected void onPostExecute(List<Task> tasks) {
                super.onPostExecute(tasks);
                if (!tasks.isEmpty()) {
                    model = tasks.get(0);
                    System.out.println(">>>>>>>>>>tasks: " + tasks.size());
                    if (model != null) {
                        flag = true;
                    }
                    if (model != null) {
                        bitmap = AppConstant.convertCompressedByteArrayToBitmap(model.getImage());
                        barcodeScanner = BarcodeScanning.getClient();
                        barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(barcodes -> {

                            if (!barcodes.isEmpty()) {
                                if (barcodes.get(0) != null) {
                                    AppConstant.BarcodeResult = barcodes.get(0);
                                    AppConstant.BarcodeTaskResult = model;
                                    AppConstant.BarcodeModelResult = null;
                                    AppConstant.isFromScanned = false;

                                    Bundle bundle = new Bundle();
                                    bundle.putBoolean(AppConstant.IS_FROM_GENERATED_EDIT, true);

                                    AppConstant.IS_FROM_GENERATED_EDIT_ = true;
                                }
                            }
                        });

                    }
                }
            }
        }

        GetTasks gt = new GetTasks();
        gt.execute();
    }


    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        if (requestCode == RC_STORAGE_PERM) {
            openGallery();
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
            new AppSettingsDialog.Builder(this).build().show();
        }
    }

    /**
     * @noinspection resource
     */
    @Override
    public void onBackPressed() {
        Log.e("TAG", "onBackPressed: " + i);
        if (i == 0) {
            SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 1);
            System.exit(0);
            finish();
        } else if (i == 1) {
            if (UtilsFile.longClick) {
                UtilsFile.longClick = false;
                HistoryFragment.childItemList = new ArrayList<>();
                fragmentClass = HistoryFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            } else {
                i = 0;
                fragmentClass = ScanBarcodeFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                adapter.selectedPosition = 0;
                refreshWholeRecyclerView();
            }
        } else if (i == 6) {
            if (UtilsFile.longClick) {
                UtilsFile.longClick = false;
                HistoryFragment.childItemList = new ArrayList<>();
                fragmentClass = BatchHistoryFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            } else {
                i = 0;
                fragmentClass = ScanBarcodeFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                adapter.selectedPosition = 0;
                refreshWholeRecyclerView();
            }
        } else if (i == 7) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            Log.e("TAG", "onBackPressed:1 " + fragmentManager.getBackStackEntryCount());
            if (fragmentManager.getBackStackEntryCount() > 0) {
                fragmentManager.popBackStack();
            } else {
                if (UtilsFile.longClick) {
                    UtilsFile.longClick = false;
                    HistoryFragment.childItemList = new ArrayList<>();
                    fragmentClass = HistoryFragment.class;
                    try {
                        fragment = (Fragment) fragmentClass.newInstance();
                    } catch (Exception e) {
                    }

                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                    System.out.println(">>>>>>>>>>12I::>> " + i);
                } else {
                    i = 0;
                    fragmentClass = ScanBarcodeFragment.class;
                    try {
                        fragment = (Fragment) fragmentClass.newInstance();
                    } catch (Exception e) {
                    }

                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                    adapter.selectedPosition = 0;

                    refreshWholeRecyclerView();
                }
            }
        } else {
            i = 0;
            fragmentClass = ScanBarcodeFragment.class;
            try {
                fragment = (Fragment) fragmentClass.newInstance();
            } catch (Exception e) {
            }

            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            adapter.selectedPosition = 0;
            refreshWholeRecyclerView();
        }
        hideDrawer(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("main");
        updateUIBasedOnMode();
    }


    private void updateUIBasedOnMode() {
        String themeValue = PrefUtils.INSTANCE.getString(this, Const.THEME_VALUE);
        int color = ContextCompat.getColor(this, R.color.bg_main_white);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.FROYO) {
            int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if ("Dark".equals(themeValue) || ("System default".equals(themeValue) && nightModeFlags == Configuration.UI_MODE_NIGHT_YES)) {
                color = ContextCompat.getColor(this, R.color.bg_main_dark);
            }
        }

        binding.navigationLayout.setBackgroundColor(color);
        binding.navigationRv.setBackgroundColor(color);
        refreshWholeRecyclerView();
    }


    @Override
    protected void onPause() {
        super.onPause();
        new MyPreferences(this).setIsbatchMode(false);
    }

    private void refreshWholeRecyclerView() {
        for (int i = 0; i < adapter.getItemCount(); i++) {// Efficient refresh
            adapter.notifyItemChanged(i);
        }
    }



    //----------------------------  THIS METHODS ARE FOR Ads ------------------------------------------------

    static InterstitialAd mInterstitialAd;
    static  RatingPreference prefs;

    void initAd(){

        MobileAds.initialize(this);

        //---- TEST ADs---
        List<String> testDeviceIds = Arrays.asList("7D03015283A32020C75D32646418DE45","");
        RequestConfiguration configuration = new RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build();
        MobileAds.setRequestConfiguration(configuration);

        loadInterstitialAd();
    }

    void visibleAndLoadAds(){
        loadInterstitialAd();
    }


    void loadInterstitialAd(){
        InterstitialAd.load(this,getApplicationContext().getString(R.string.interstitialId), new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;
                mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback(){
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        loadInterstitialAd();
                    }
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitialAd = null;
                loadInterstitialAd();
            }
        });
    }

    public boolean showAd() {
        if (!prefs.isGivenNot()){
            CONST.AdShowCnt = CONST.AdShowCntAfterRate;
        }

        if(!ratingDialog()) {
            if ((CONST.AdCurrentCnt >= CONST.AdShowCnt) && mInterstitialAd != null) {
                CONST.AdCurrentCnt = 0;
                mInterstitialAd.show(this);
                return true;
            }
        }
        CONST.AdCurrentCnt++;
        return false;
    }


    //----------------------------REQUEST TO USER FOR RATE AN APP IF NOT GIVEN FOR CURRENT VERSION----------------------------
    boolean ratingDialog() {
        if (CONST.rateCurrentCount >= CONST.rateShowCnt  && prefs.isGivenNot()) {
            CONST.rateCurrentCount = 0;
            requestForRatingReview(null);
            return true;
        }
        CONST.rateCurrentCount++;
        return false;
    }
    void requestForRatingReview(DialogInterface.OnClickListener negativeListener) {
        String title = getResources().getString(R.string.rate_title) + " " + getResources().getString(R.string.app_name);
        String msg = getResources().getString(R.string.rate_msg);
        String positiveMsg = getResources().getString(R.string.rate_ok);
        String negativeMsg = getResources().getString(R.string.rate_later);

        DialogInterface.OnClickListener positiveListener = (arg0, arg1) -> sendUserToRateTheApp();
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton(positiveMsg, positiveListener)
                .setNegativeButton(negativeMsg, negativeListener);

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();

    }
    void sendUserToRateTheApp() {
        if(CONST.isNetworkAvailable(this)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getApplicationContext().getResources().getString(R.string.share_link_typeB) + getApplicationContext().getPackageName())));
            } catch (android.content.ActivityNotFoundException ANFException) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getApplicationContext().getResources().getString(R.string.share_link_typeA) + getApplicationContext().getPackageName())));
            }
            prefs.rateGiven();
        }else{
            showNoNetworkAlert();
        }

    }
    void showNoNetworkAlert(){
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        String msg = getResources().getString(R.string.net_msg);
        String positiveMsg = getResources().getString(R.string.ok);


        alertDialogBuilder
                .setMessage(msg)
                .setPositiveButton(positiveMsg, null);
        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
    }

    //----------------------------------------------------------------------------------------------------------------
}




