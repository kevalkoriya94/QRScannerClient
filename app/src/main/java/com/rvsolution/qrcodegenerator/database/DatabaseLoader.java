package com.rvsolution.qrcodegenerator.database;

import android.content.Context;
import android.icu.util.Calendar;

import androidx.loader.content.AsyncTaskLoader;

import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class DatabaseLoader extends AsyncTaskLoader<ArrayList<BarcodeModel>> {
    private final DBHandler dbHelper;
    String newdate;
    public DatabaseLoader(Context context, String newdate) {
        super(context);
        dbHelper = new DBHandler(context);
        this.newdate = newdate;
    }

    @Override
    protected void onStartLoading() {
        forceLoad();
    }

    @Override
    public ArrayList<BarcodeModel> loadInBackground() {
        return dbHelper.HisAllDate(newdate(this.newdate));
    }

    private String newdate(String s) {
        if (s.equals("today")) {
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            return dateFormat.format(cal.getTime());
        } else if (s.equals("yesterday")) {
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            cal.add(Calendar.DATE, -1);
            return dateFormat.format(cal.getTime());
        } else {
            return s;
        }
    }
}
