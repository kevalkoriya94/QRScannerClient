package com.rvsolution.qrcodegenerator;

import static com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment.childItemList;

import android.Manifest;
import android.app.Activity;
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
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.rvsolution.qrcodegenerator.base.BaseActivity;
import com.rvsolution.qrcodegenerator.database.DBHandler;
import com.rvsolution.qrcodegenerator.database.model.NavigationItemModel;
import com.rvsolution.qrcodegenerator.databinding.ActivityMainBinding;
import com.rvsolution.qrcodegenerator.roomdb.myqr.DatabaseClient;
import com.rvsolution.qrcodegenerator.roomdb.myqr.Task;
import com.rvsolution.qrcodegenerator.ui.adapter.ClickListener;
import com.rvsolution.qrcodegenerator.ui.adapter.NavigationRVAdapter;
import com.rvsolution.qrcodegenerator.ui.adapter.RecyclerTouchListener;
import com.rvsolution.qrcodegenerator.ui.fragment.BarcodeGenerateListFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.BatchHistoryFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.FavFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.HistoryFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.MyQrFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.MyScanResultFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.ScanBarcodeFragment;
import com.rvsolution.qrcodegenerator.ui.fragment.SettingFragment;
import com.rvsolution.qrcodegenerator.utils.AppConstant;
import com.rvsolution.qrcodegenerator.utils.Const;
import com.rvsolution.qrcodegenerator.utils.MyPreferences;
import com.rvsolution.qrcodegenerator.utils.PrefUtils;
import com.rvsolution.qrcodegenerator.utils.SpUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import pub.devrel.easypermissions.AppSettingsDialog;
import pub.devrel.easypermissions.EasyPermissions;

public class MainActivity extends BaseActivity implements EasyPermissions.PermissionCallbacks {
    static ActivityMainBinding binding;
    private static final int RC_STORAGE_PERM = 111;
    Fragment fragment = null;
    private NavigationRVAdapter adapter;
    private ActionBarDrawerToggle mDrawerToggle;
    RecyclerView recyclerView;
    private final ArrayList<NavigationItemModel> items = new ArrayList<>();
    Class fragmentClass;
    public static int i = 0;
    private static final int PICK_IMAGE = 222;
    private int currentApiVersion;
    private Task model;
    public BarcodeScanner barcodeScanner;
    private Bitmap bitmap;
    private boolean flag = false;
    protected Configuration mPrevConfig;

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCustomTheme("main");
        setCustomUIColor();
        mPrevConfig = new Configuration(newConfig);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setCustomTheme("main");
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mPrevConfig = new Configuration(getResources().getConfiguration());

        openGallery();
        recyclerView = findViewById(R.id.navigation_rv);
        items.add(new NavigationItemModel(R.drawable.d_scan, "Scan"));
        items.add(new NavigationItemModel(R.drawable.d_scan_image, "Scan Image"));
        items.add(new NavigationItemModel(R.drawable.d_favorites, "Favorites"));
        items.add(new NavigationItemModel(R.drawable.d_history, "History"));
        items.add(new NavigationItemModel(R.drawable.d_my_qr, "My Qr"));
        items.add(new NavigationItemModel(R.drawable.d_create, "Create Qr"));
        items.add(new NavigationItemModel(R.drawable.d_settings, "Settings"));
        items.add(new NavigationItemModel(R.drawable.d_share, "Share"));
        recyclerView.addOnItemTouchListener(new RecyclerTouchListener(this, new ClickListener() {
            @Override
            public void onClick(View view, int position) {
                UtilsFile.longClick = false;
                switch (position) {
                    case 0:
                        binding.navigationLayout.setBackgroundResource(R.drawable.dawerbackground);
                        fragmentClass = ScanBarcodeFragment.class;
                        break;
                    case 1:
                        openGallery();
                        if (i == 0) {
                            fragmentClass = ScanBarcodeFragment.class;
                        } else if (i == 1) {
                            fragmentClass = HistoryFragment.class;
                        } else if (i == 2) {
                            fragmentClass = BarcodeGenerateListFragment.class;
                        } else if (i == 3) {
                            fragmentClass = SettingFragment.class;
                        } else if (i == 4) {
                            fragmentClass = FavFragment.class;
                        } else if (i == 5) {
                            getTasks();
                            if (flag) {
                                fragmentClass = MyScanResultFragment.class;
                            } else {
                                fragmentClass = MyQrFragment.class;
                            }
                        }

                        Intent intent = new Intent(Intent.ACTION_PICK);
                        intent.setType("image/*");
                        startActivityForResult(intent, PICK_IMAGE);
                        break;
                    case 2:
                        i = 4;
                        fragmentClass = FavFragment.class;
                        break;
                    case 3:
                        i = 1;
                        fragmentClass = HistoryFragment.class;
                        break;
                    case 4:
                        i = 5;
                        if (flag) {
                            fragmentClass = MyScanResultFragment.class;
                        } else {
                            fragmentClass = MyQrFragment.class;
                        }
                        break;
                    case 7:
                        if (i == 0) {
                            fragmentClass = ScanBarcodeFragment.class;
                        } else if (i == 1) {
                            fragmentClass = HistoryFragment.class;
                        } else if (i == 2) {
                            fragmentClass = BarcodeGenerateListFragment.class;
                        } else if (i == 3) {
                            fragmentClass = SettingFragment.class;
                        } else if (i == 4) {
                            fragmentClass = FavFragment.class;
                        } else if (i == 5) {
                            fragmentClass = MyQrFragment.class;
                        }
                        try {
                            Intent shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name");
                            String shareMessage = "\nLet me recommend you this application\n\n";
                            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n";
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                            startActivity(Intent.createChooser(shareIntent, "choose one"));
                        } catch (Exception e) {
                            //e.toString();
                        }
                        break;
                    case 5:
                        i = 2;
                        fragmentClass = BarcodeGenerateListFragment.class;
                        break;
                    case 6:
                        i = 3;
                        fragmentClass = SettingFragment.class;
                        break;
                }
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                binding.drawerLayout.closeDrawers();
            }
        }));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NavigationRVAdapter(items, 0);
        recyclerView.setAdapter(adapter);
        adapter.selectedPosition = 0;
        adapter.notifyDataSetChanged();

        String color = SpUtil.getInstance().getString("HeaderColor");
        if (color.isEmpty() && color.isBlank()) {
            SpUtil.getInstance().putString("HeaderColor", "#007aff");
        }
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.BLACK);
        openGallery();
        getTasks();
        fragmentClass = ScanBarcodeFragment.class;
        try {
            fragment = (Fragment) fragmentClass.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }

        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();


        binding.imgMenu.setOnClickListener(view -> {
            binding.drawerLayout.openDrawer(GravityCompat.START);
            int nightModeFlags = getResources().getConfiguration().uiMode &
                    Configuration.UI_MODE_NIGHT_MASK;

            String themeValue = PrefUtils.INSTANCE.getString(MainActivity.this, Const.THEME_VALUE);
            switch (themeValue) {
                case "Light":
                    Log.e("TAG", "onClick: " + themeValue);
                    binding.navigationLayout.setBackgroundColor(getColor(R.color.whitebg));
                    binding.navigationRv.setBackgroundColor(getColor(R.color.whitebg));
                    break;
                case "System default":
                    switch (nightModeFlags) {
                        case Configuration.UI_MODE_NIGHT_YES:
                            binding.navigationLayout.setBackgroundColor(getColor(R.color.bg_main_dark));
                            binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_dark));
                            break;
                        case Configuration.UI_MODE_NIGHT_NO:
                            binding.navigationLayout.setBackgroundColor(getColor(R.color.whitebg));
                            binding.navigationRv.setBackgroundColor(getColor(R.color.whitebg));
                            break;
                        case Configuration.UI_MODE_NIGHT_UNDEFINED:
                        default:
                            break;
                    }
                    break;
                case "Dark":
                    Log.e("TAG", "darkMode: " + themeValue);
                    binding.navigationLayout.setBackgroundColor(getColor(R.color.bg_main_dark));
                    binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_dark));
                    break;
                default:
                    Log.e("TAG", "onClick: " + themeValue);
                    binding.navigationLayout.setBackgroundColor(getColor(R.color.bg_main_dark));
                    binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_dark));
            }

            adapter.notifyDataSetChanged();
        });

        binding.drawerLayout.setDrawerListener(new DrawerLayout.DrawerListener() {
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
                        e.printStackTrace();
                    }

                    FragmentManager fragmentManager = getSupportFragmentManager();
                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                }
            }

            @Override
            public void onDrawerStateChanged(int newState) {

            }
        });
    }

    public static void hideDrawer(boolean visible) {
        if (visible) {
            binding.imgMenu.setVisibility(View.GONE);
        } else {
            binding.imgMenu.setVisibility(View.VISIBLE);
        }
    }

    private boolean hasStoragePermission() {
        return EasyPermissions.hasPermissions(this, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA, Manifest.permission.READ_CONTACTS);
    }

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
                    e.printStackTrace();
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
                e.printStackTrace();
            }

        }
    }

    public void openGallery() {
        if (hasStoragePermission()) {
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, 111);
//            }
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA, android.Manifest.permission.WRITE_EXTERNAL_STORAGE, android.Manifest.permission.READ_EXTERNAL_STORAGE}, 111);
            //    EasyPermissions.requestPermissions(MainActivity.this, getString(R.string.rationale_storage), RC_STORAGE_PERM, android.Manifest.permission.WRITE_EXTERNAL_STORAGE, android.Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA);
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, 111);
//            }
        }
    }

    private void getTasks() {
        class GetTasks extends AsyncTask<Void, Void, List<Task>> {

            @Override
            protected List<Task> doInBackground(Void... voids) {
                List<Task> taskList = DatabaseClient
                        .getInstance(MainActivity.this)
                        .getAppDatabase()
                        .taskDao()
                        .getAll();
                return taskList;
            }

            @Override
            protected void onPostExecute(List<Task> tasks) {
                super.onPostExecute(tasks);
                if (tasks.size() != 0) {
                    model = tasks.get(0);
                    System.out.println(">>>>>>>>>>tasks: " + tasks.size());
                    if (model != null) {
                        flag = true;
                    }
                    if (model != null) {
                        bitmap = AppConstant.convertCompressedByteArrayToBitmap(model.getImage());
                        barcodeScanner = BarcodeScanning.getClient();
                        if (barcodeScanner != null) {

                            barcodeScanner.process(InputImage.fromBitmap(bitmap, 90)).addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                                @Override
                                public void onSuccess(List<Barcode> barcodes) {

                                    if (barcodes.size() > 0) {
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
                                }
                            });

                        } else {
                            System.out.println(">>>>>barcodeScanner nullll");
                        }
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

    @Override
    public void onBackPressed() {
        DBHandler dbHandler = new DBHandler(this);
        dbHandler.deleteEntriesWithIsDeleteOne();
        Log.e("TAG", "onBackPressed: " + i);
        if (i == 0) {
            SpUtil.getInstance().putInt(AppConstant.CAMERALENS, 1);
            System.exit(0);
            finish();
        } else if (i == 1) {
            if (UtilsFile.longClick) {
                UtilsFile.longClick = false;
                childItemList = new ArrayList<>();
                fragmentClass = HistoryFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            } else {
                i = 0;
                fragmentClass = ScanBarcodeFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                adapter.selectedPosition = 0;
                adapter.notifyDataSetChanged();
            }
        } else if (i == 6) {
            if (UtilsFile.longClick) {
                UtilsFile.longClick = false;
                childItemList = new ArrayList<>();
                fragmentClass = BatchHistoryFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            } else {
                i = 0;
                fragmentClass = ScanBarcodeFragment.class;
                try {
                    fragment = (Fragment) fragmentClass.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                FragmentManager fragmentManager = getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                adapter.selectedPosition = 0;
                adapter.notifyDataSetChanged();
            }
        } else if (i == 7) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            Log.e("TAG", "onBackPressed:1 " + fragmentManager.getBackStackEntryCount());
            if (fragmentManager.getBackStackEntryCount() > 0) {
                fragmentManager.popBackStack();
            } else {
                if (UtilsFile.longClick) {
                    UtilsFile.longClick = false;
                    childItemList = new ArrayList<>();
                    fragmentClass = HistoryFragment.class;
                    try {
                        fragment = (Fragment) fragmentClass.newInstance();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                    System.out.println(">>>>>>>>>>12I::>> " + i);
                } else {
                    i = 0;
                    fragmentClass = ScanBarcodeFragment.class;
                    try {
                        fragment = (Fragment) fragmentClass.newInstance();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
                    adapter.selectedPosition = 0;
                    adapter.notifyDataSetChanged();
                }
            }
        } else {
            i = 0;
            fragmentClass = ScanBarcodeFragment.class;
            try {
                fragment = (Fragment) fragmentClass.newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }

            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
            adapter.selectedPosition = 0;
            adapter.notifyDataSetChanged();
        }
        hideDrawer(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCustomTheme("main");
        setCustomUIColor();
    }

    private void setCustomUIColor() {
        adapter.notifyDataSetChanged();
        String themeValue = PrefUtils.INSTANCE.getString(this, Const.THEME_VALUE);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (themeValue) {
            case "Light":
                binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_white));
                break;
            case "System default":
                switch (nightModeFlags) {
                    case Configuration.UI_MODE_NIGHT_YES:
                        binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_dark));
                        break;
                    case Configuration.UI_MODE_NIGHT_NO:
                        binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_white));
                        break;
                    case Configuration.UI_MODE_NIGHT_UNDEFINED:
                    default:
                        // Do nothing or handle this case as needed.
                        break;
                }
                break;
            case "Dark":
            default:
                binding.navigationRv.setBackgroundColor(getColor(R.color.bg_main_dark));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        new MyPreferences(this).setIsbatchMode(false);
    }
}