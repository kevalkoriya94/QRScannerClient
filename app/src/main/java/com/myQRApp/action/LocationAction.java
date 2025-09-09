package com.myQRApp.action;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.util.Log;

import com.google.mlkit.vision.barcode.common.Barcode;

public class LocationAction {

    public final static String GAODE_PKG = "com.autonavi.minimap";

    public static boolean checkMapAppExist(Context context) {
        PackageInfo packageInfo = null;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(GAODE_PKG, 0);
        } catch (Exception e) {
            String TAG = "LocationAction";
            Log.w(TAG, e);
        }
        return packageInfo != null;

    }


    public static Intent getLoactionInfo(Barcode.GeoPoint locationCoordinate) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse("androidamap://viewMap?lat=" + locationCoordinate.getLat() + "&lon=" + locationCoordinate.getLng()));
    }
}
