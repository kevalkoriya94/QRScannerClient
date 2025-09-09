package com.myQRApp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.myQRApp.database.model.BarcodeModel;
import com.myQRApp.utils.AppConstant;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class DBHandler extends SQLiteOpenHelper {

    // Database configuration
    private static final String DB_NAME = "VP_QRCODE_DB";
    private static final int DB_VERSION = 1;
    private final Context context;

    // Table and column names
    private static final String TABLE_NAME   = "QR_CODE";
    private static final String ID_COL       = "ID";
    private static final String IMG_BLOB     = "imgBLOB";
    private static final String RAW_VALUE    = "rawValue";
    private static final String TYPING_NAME  = "typingName";
    private static final String SORTING_NAME = "sortingName";
    private static final String VALUE_TYPE   = "valueType";
    private static final String FORMAT       = "format";
    private static final String CURRENT_TIME = "currentTime";
    private static final String IS_SCANNED   = "isSanned";
    private static final String IS_FAVOURITE = "isFavourite";

    // Date format constants
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
    private static final SimpleDateFormat OUTPUT_DATE_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa", Locale.US);

    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + IMG_BLOB + " BLOB, "
                + RAW_VALUE + " TEXT, "
                + TYPING_NAME + " TEXT, "
                + SORTING_NAME + " TEXT, "
                + VALUE_TYPE + " TEXT, "
                + FORMAT + " TEXT, "
                + CURRENT_TIME + " date, "
                + IS_SCANNED + " INTEGER DEFAULT 0, "
                + IS_FAVOURITE + " INTEGER DEFAULT 0)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ──────────────────────────────── INSERT METHODS ────────────────────────────────

    public boolean addNewDuplicate(String rawValue) {
        try (SQLiteDatabase db = this.getWritableDatabase();
             Cursor cursor = db.rawQuery(
                     "SELECT * FROM " + TABLE_NAME + " WHERE " + RAW_VALUE + " = ? ORDER BY " + ID_COL + " DESC",
                     new String[]{rawValue})) {
            // Return true only if no duplicate exists.
            return !cursor.moveToFirst();
        }
    }
    public void addNew(byte[] image, String rawValue, String type, String sort,
                       int valueType, int format, Date time, boolean isScanned, boolean isFav) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(IMG_BLOB, image);
            values.put(RAW_VALUE, rawValue);
            values.put(TYPING_NAME, type);
            values.put(SORTING_NAME, sort);
            values.put(VALUE_TYPE, valueType);
            values.put(FORMAT, format);
            values.put(CURRENT_TIME, DATE_FORMAT.format(time));
            values.put(IS_SCANNED, isScanned ? 1 : 0);
            values.put(IS_FAVOURITE, isFav ? 1 : 0);
            db.insert(TABLE_NAME, null, values);
        }
    }

    // ──────────────────────────────── DELETE METHODS ────────────────────────────────

    public void deleteRecord(int id) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, ID_COL + "=?", new String[]{String.valueOf(id)});
        }
    }
    public void deleteHistory() {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, null, null);
        }
    }
    public void deleteCourse(String courseName) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, RAW_VALUE + "=?", new String[]{courseName});
        }
    }
    public void deleteNew(String dateString) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, CURRENT_TIME + "=?", new String[]{dateString});
        }
    }
    public void deleteByID(int id) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, ID_COL + "=?", new String[]{String.valueOf(id)});
        }
    }
    public void deleteByDate(Date date) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String formattedDate = DATE_FORMAT.format(date);
            db.delete(TABLE_NAME, CURRENT_TIME + "=?", new String[]{formattedDate});
        }
    }

    // ──────────────────────────────── UPDATE METHODS ────────────────────────────────

    public void updateFavourite(int recordId, boolean isFav) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(IS_FAVOURITE, isFav ? 1 : 0);
            Log.d("DBHandler", "updateFavourite for ID: " + recordId);
            db.update(TABLE_NAME, values, ID_COL + "=?", new String[]{String.valueOf(recordId)});
        }
    }
    public void updateFavouriteWithDate(Date date, boolean isFav) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(IS_FAVOURITE, isFav ? 1 : 0);
            String formattedDate = DATE_FORMAT.format(date);
            db.update(TABLE_NAME, values, CURRENT_TIME + "=?", new String[]{formattedDate});
        }
    }
    public void updateHistory(String typingName, int id) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(TYPING_NAME, typingName);
            db.update(TABLE_NAME, values, ID_COL + "=?", new String[]{String.valueOf(id)});
        }
    }
    public void updateHistoryWithDate(String typingName, Date date) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(TYPING_NAME, typingName);
            String formattedDate = DATE_FORMAT.format(date);
            Log.d("DBHandler", "updateHistoryWithDate: " + formattedDate);
            db.update(TABLE_NAME, values, CURRENT_TIME + "=?", new String[]{formattedDate});
        }
    }
    public void updateMyQR(String typingName, Date date) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(TYPING_NAME, typingName);
            String formattedDate = DATE_FORMAT.format(date);
            db.update(TABLE_NAME, values, CURRENT_TIME + "=?", new String[]{formattedDate});
        }
    }

    // ──────────────────────────────── QUERY METHODS ────────────────────────────────


    public ArrayList<BarcodeModel> shortHistory(ArrayList<String> arrSorted) {
        ArrayList<BarcodeModel> historyList = new ArrayList<>();
        // Clear the global history list once.
        AppConstant.NNHISTORY = new ArrayList<>();

        if (arrSorted != null && !arrSorted.isEmpty()) {
            SQLiteDatabase db = this.getReadableDatabase();
            for (String sortKey : arrSorted) {
                String query = "SELECT * FROM " + TABLE_NAME
                        + " WHERE " + SORTING_NAME + "=? ORDER BY " + ID_COL + " DESC";
                try (Cursor cursor = db.rawQuery(query, new String[]{sortKey})) {
                    if (cursor.moveToFirst()) {
                        do {
                            BarcodeModel model = new BarcodeModel();
                            model.setId(cursor.getInt(cursor.getColumnIndex(ID_COL)));
                            model.setImage(cursor.getBlob(cursor.getColumnIndex(IMG_BLOB)));
                            model.setResultValue(cursor.getString(cursor.getColumnIndex(RAW_VALUE)));
                            model.setBarcodeTypeName(cursor.getString(cursor.getColumnIndex(TYPING_NAME)));
                            model.setBarcodeSortName(cursor.getString(cursor.getColumnIndex(SORTING_NAME)));
                            model.setResultType(cursor.getInt(cursor.getColumnIndex(VALUE_TYPE)));
                            model.setResultFormat(cursor.getInt(cursor.getColumnIndex(FORMAT)));
                            model.setFav(cursor.getInt(cursor.getColumnIndex(IS_FAVOURITE)) > 0);

                            // Parse date using DATE_FORMAT and OUTPUT_DATE_FORMAT
                            Date finalDate = null;
                            String timeString = cursor.getString(cursor.getColumnIndex(CURRENT_TIME));
                            if (timeString != null && !timeString.isEmpty()) {
                                try {
                                    Date parsedDate = DATE_FORMAT.parse(timeString);
                                    finalDate = OUTPUT_DATE_FORMAT.parse(OUTPUT_DATE_FORMAT.format(parsedDate));
                                } catch (ParseException e) {
                                    Log.e("DBHandler", "shortHistory date parse error: " + e.getMessage());
                                }
                            }
                            model.setScanDate(finalDate);
                            historyList.add(model);
                        } while (cursor.moveToNext());
                    }
                }
            }
            // Optionally update the global history list.
            AppConstant.NNHISTORY.addAll(historyList);
        }
        return historyList;
    }
    public ArrayList<BarcodeModel> readFileFromSQLite(int limit) {
        ArrayList<BarcodeModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + ID_COL + " DESC LIMIT ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)})) {
            if (cursor.moveToFirst()) {
                do {
                    BarcodeModel model = new BarcodeModel();
                    model.setId(cursor.getInt(cursor.getColumnIndex(ID_COL)));
                    model.setResultValue(cursor.getString(cursor.getColumnIndex(RAW_VALUE)));
                    model.setBarcodeSortName(cursor.getString(cursor.getColumnIndex(SORTING_NAME)));
                    model.setBarcodeTypeName(cursor.getString(cursor.getColumnIndex(TYPING_NAME)));
                    model.setImage(cursor.getBlob(cursor.getColumnIndex(IMG_BLOB)));
                    model.setResultType(cursor.getInt(cursor.getColumnIndex(VALUE_TYPE)));
                    model.setResultFormat(cursor.getInt(cursor.getColumnIndex(FORMAT)));

                    Date finalDate = null;
                    String timeString = cursor.getString(cursor.getColumnIndex(CURRENT_TIME));
                    if (timeString != null && !timeString.isEmpty()) {
                        try {
                            Date parsedDate = DATE_FORMAT.parse(timeString);
                            finalDate = OUTPUT_DATE_FORMAT.parse(OUTPUT_DATE_FORMAT.format(parsedDate));
                        } catch (ParseException e) {
                            Log.e("DBHandler", "readFileFromSQLite date parse error: " + e.getMessage());
                        }
                    }
                    model.setScanDate(finalDate);
                    model.setScanned(false);
                    model.setFav(cursor.getInt(cursor.getColumnIndex(IS_FAVOURITE)) > 0);
                    list.add(model);
                } while (cursor.moveToNext());
            }
        }
        return list;
    }
    public ArrayList<BarcodeModel> readSortFileFromSQLite(int limit, ArrayList<String> arrSorted) {
        ArrayList<BarcodeModel> list = new ArrayList<>();
        if (arrSorted != null && !arrSorted.isEmpty()) {
            SQLiteDatabase db = this.getReadableDatabase();
            for (String sortKey : arrSorted) {
                String query = "SELECT * FROM " + TABLE_NAME
                        + " WHERE " + SORTING_NAME + "=? ORDER BY " + ID_COL + " DESC LIMIT ?";
                try (Cursor cursor = db.rawQuery(query, new String[]{sortKey, String.valueOf(limit)})) {
                    if (cursor.moveToFirst()) {
                        do {
                            BarcodeModel model = new BarcodeModel();
                            model.setResultValue(cursor.getString(cursor.getColumnIndex(RAW_VALUE)));
                            model.setBarcodeSortName(cursor.getString(cursor.getColumnIndex(SORTING_NAME)));
                            model.setBarcodeTypeName(cursor.getString(cursor.getColumnIndex(TYPING_NAME)));
                            model.setImage(cursor.getBlob(cursor.getColumnIndex(IMG_BLOB)));
                            model.setResultType(cursor.getInt(cursor.getColumnIndex(VALUE_TYPE)));
                            model.setResultFormat(cursor.getInt(cursor.getColumnIndex(FORMAT)));

                            Date finalDate = null;
                            String timeString = cursor.getString(cursor.getColumnIndex(CURRENT_TIME));
                            if (timeString != null && !timeString.isEmpty()) {
                                try {
                                    Date parsedDate = DATE_FORMAT.parse(timeString);
                                    finalDate = OUTPUT_DATE_FORMAT.parse(OUTPUT_DATE_FORMAT.format(parsedDate));
                                } catch (ParseException e) {
                                    Log.e("DBHandler", "readSortFileFromSQLite date parse error: " + e.getMessage());
                                }
                            }
                            model.setScanDate(finalDate);
                            model.setScanned(false);
                            model.setFav(cursor.getInt(cursor.getColumnIndex(IS_FAVOURITE)) > 0);
                            list.add(model);
                        } while (cursor.moveToNext());
                    }
                }
            }
        }
        return list;
    }
    public ArrayList<BarcodeModel> readFile() {
        ArrayList<BarcodeModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + ID_COL + ", " + CURRENT_TIME + ", " + SORTING_NAME + ", "
                + RAW_VALUE + ", " + IS_FAVOURITE + " FROM " + TABLE_NAME + " ORDER BY " + ID_COL + " DESC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    BarcodeModel model = new BarcodeModel();
                    model.setId(cursor.getInt(cursor.getColumnIndex(ID_COL)));
                    model.setResultValue(cursor.getString(cursor.getColumnIndex(RAW_VALUE)));
                    model.setBarcodeSortName(cursor.getString(cursor.getColumnIndex(SORTING_NAME)));
                    int favValue = cursor.getInt(cursor.getColumnIndex(IS_FAVOURITE));
                    model.setFav(favValue > 0);
                    Date date = null;
                    try {
                        date = DATE_FORMAT.parse(cursor.getString(cursor.getColumnIndex(CURRENT_TIME)));
                    } catch (ParseException e) {
                        Log.e("DBHandler", "readFile date parse error: " + e.getMessage());
                    }
                    model.setScanDate(date);
                    model.setScanned(false);
                    list.add(model);
                } while (cursor.moveToNext());
            }
        }
        return list;
    }
    public ArrayList<BarcodeModel> hisAllDate(String datePrefixFilter) {
        ArrayList<BarcodeModel> list = new ArrayList<>();
        AppConstant.NNHISTORY = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + ID_COL + " DESC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            // Get column indices once
            int idxFav = cursor.getColumnIndex(IS_FAVOURITE);
            int idxId = cursor.getColumnIndex(ID_COL);
            int idxSortName = cursor.getColumnIndex(SORTING_NAME);
            int idxTypeName = cursor.getColumnIndex(TYPING_NAME);
            int idxValueType = cursor.getColumnIndex(VALUE_TYPE);
            int idxFormat = cursor.getColumnIndex(FORMAT);
            int idxTime = cursor.getColumnIndex(CURRENT_TIME);
            int idxResultValue = cursor.getColumnIndex(RAW_VALUE);
            int idxImage = cursor.getColumnIndex(IMG_BLOB);

            if (cursor.moveToFirst()) {
                do {
                    String fullDate = cursor.getString(idxTime);
                    // Remove the last word (e.g. seconds) to get the prefix
                    int lastSpaceIndex = fullDate.lastIndexOf(" ");
                    String datePrefix = (lastSpaceIndex != -1) ? fullDate.substring(0, lastSpaceIndex) : fullDate;
                    if (datePrefixFilter.equals(datePrefix.trim())) {
                        BarcodeModel model = new BarcodeModel();
                        model.setId(cursor.getInt(idxId));
                        model.setResultValue(cursor.getString(idxResultValue));
                        model.setBarcodeSortName(cursor.getString(idxSortName));
                        model.setBarcodeTypeName(cursor.getString(idxTypeName));
                        model.setImage(cursor.getBlob(idxImage));
                        model.setResultType(cursor.getInt(idxValueType));
                        model.setResultFormat(cursor.getInt(idxFormat));
                        model.setFav(cursor.getInt(idxFav) > 0);
                        model.setScanned(false);
                        try {
                            model.setScanDate(DATE_FORMAT.parse(fullDate));
                        } catch (ParseException e) {
                            Log.e("DBHandler", "hisAllDate parse error: " + e.getMessage());
                            model.setScanDate(null);
                        }
                        list.add(model);
                    }
                } while (cursor.moveToNext());
            }
        }
        AppConstant.NNHISTORY.addAll(list);
        return AppConstant.NNHISTORY;
    }
    public ArrayList<BarcodeModel> batchAllDate(String datePrefixFilter, int limit) {
        ArrayList<BarcodeModel> list = new ArrayList<>();
        AppConstant.NNHISTORY = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + ID_COL + " DESC LIMIT ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)})) {
            if (cursor.moveToFirst()) {
                do {
                    String fullDate = cursor.getString(cursor.getColumnIndex(CURRENT_TIME));
                    String[] words = fullDate.split(" ");
                    String beforeCursor = fullDate.replace(words[words.length - 1], "").trim();
                    if (datePrefixFilter.equals(beforeCursor)) {
                        BarcodeModel model = new BarcodeModel();
                        model.setId(cursor.getInt(cursor.getColumnIndex(ID_COL)));
                        model.setFav(cursor.getInt(cursor.getColumnIndex(IS_FAVOURITE)) > 0);
                        model.setResultValue(cursor.getString(cursor.getColumnIndex(RAW_VALUE)));
                        model.setBarcodeSortName(cursor.getString(cursor.getColumnIndex(SORTING_NAME)));
                        model.setBarcodeTypeName(cursor.getString(cursor.getColumnIndex(TYPING_NAME)));
                        model.setImage(cursor.getBlob(cursor.getColumnIndex(IMG_BLOB)));
                        model.setResultType(cursor.getInt(cursor.getColumnIndex(VALUE_TYPE)));
                        model.setResultFormat(cursor.getInt(cursor.getColumnIndex(FORMAT)));

                        Date date = null;
                        try {
                            date = DATE_FORMAT.parse(cursor.getString(cursor.getColumnIndex(CURRENT_TIME)));
                        } catch (ParseException e) {
                            Log.e("DBHandler", "batchAllDate parse error: " + e.getMessage());
                        }
                        model.setScanDate(date);
                        model.setScanned(false);
                        list.add(model);
                    }
                } while (cursor.moveToNext());
            }
        }
        AppConstant.NNHISTORY.addAll(list);
        return AppConstant.NNHISTORY;
    }
}


