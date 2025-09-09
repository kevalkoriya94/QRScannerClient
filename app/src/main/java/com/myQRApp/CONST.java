package com.myQRApp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import java.util.ArrayList;

public class CONST {

    public final static int AdShowCntAfterRate = 6;
//    public static int AdShowCnt = 25;
//    public static int AdCurrentCnt = 0;
//
//    public final static int rateShowCnt = 8;
//    public static int rateCurrentCount = 0;

    public static int AdShowCnt = 12;
    public static int AdCurrentCnt = 0;

    public final static int rateShowCnt = 5;
    public static int rateCurrentCount = 0;

    public static boolean isNetworkAvailable(Context _ctx) {
        ConnectivityManager connectivityManager = (ConnectivityManager) _ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }


}
