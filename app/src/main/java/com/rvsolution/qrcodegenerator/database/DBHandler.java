package com.rvsolution.qrcodegenerator.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import com.rvsolution.qrcodegenerator.database.model.BarcodeModelCopy;
import com.rvsolution.qrcodegenerator.utils.AppConstant;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHandler extends SQLiteOpenHelper {

    Context context;
    private static final String DB_NAME = "coursedb";
    private static final int DB_VERSION = 3;
    private static final String TABLE_NAME = "mycourses";
    private static final String TABLE_NAME2 = "deleted";
    private static final String TABLE_NAME3 = "favourite";
    private static final String ID_COL = "id";
    private static final String ORDER_COL = "order_pos";
    //    private static final String NAME_COL = "name";
//    private static final String DURATION_COL = "duration";
//    private static final String DESCRIPTION_COL = "description";
//
//    private static final String TRACKS_COL = "tracks";
    private static final String convertBitmapToByteArray = "convertBitmapToByteArray";
    private static final String rawValue = "rawValue";
    private static final String barcodeTypeName = "barcodeTypeName";
    private static final String barcodeSortName = "barcodeSortName";
    private static final String valueType = "valueType";
    private static final String format = "format";
    private static final String currentTime = "currentTime";
    private static final String is_deleted = "is_deleted";
    private static final String b = "b";
    private static final String b1 = "b1";

    public ArrayList<BarcodeModel> barcodeModelslist = new ArrayList<>();

    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + convertBitmapToByteArray + " BLOB,"
                + rawValue + " TEXT,"
                + barcodeTypeName + " TEXT,"
                + barcodeSortName + " TEXT,"
                + valueType + " TEXT,"
                + format + " TEXT,"
                + currentTime + " date,"
                + is_deleted + " INTEGER DEFAULT 0,"
                + b + " INTEGER DEFAULT 0,"
                + b1 + " INTEGER DEFAULT 0)";

        String query2 = "CREATE TABLE " + TABLE_NAME2 + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + convertBitmapToByteArray + " BLOB,"
                + rawValue + " TEXT,"
                + barcodeTypeName + " TEXT,"
                + barcodeSortName + " TEXT,"
                + valueType + " TEXT,"
                + format + " TEXT,"
                + currentTime + " date,"
                + is_deleted + " INTEGER DEFAULT 0,"
                + b + " INTEGER DEFAULT 0,"
                + b1 + " INTEGER DEFAULT 0)";

        String query3 = "CREATE TABLE " + TABLE_NAME3 + " ("
                + ID_COL + " INTEGER PRIMARY KEY,"
                + convertBitmapToByteArray + " BLOB,"
                + rawValue + " TEXT,"
                + barcodeTypeName + " TEXT,"
                + barcodeSortName + " TEXT,"
                + valueType + " TEXT,"
                + format + " TEXT,"
                + currentTime + " date,"
                + is_deleted + " INTEGER DEFAULT 0,"
                + b + " INTEGER DEFAULT 0,"
                + b1 + " INTEGER DEFAULT 0,"
                + ORDER_COL + " INTEGER)";

        db.execSQL(query);
        db.execSQL(query2);
        db.execSQL(query3);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME2);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME3);
        onCreate(db);
    }

    public boolean addNewDuplicate(String str) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean flag;
        System.out.println("======----STR:: " + str);
//        Cursor c = db.rawQuery("SELECT * FROM "+TABLE_NAME+" WHERE rawValue='BEGIN:VCARD'", null);
        String select = "SELECT * FROM " + TABLE_NAME + " WHERE " + rawValue + " = ? " + " ORDER BY id DESC";

        Cursor c = db.rawQuery(select, new String[]{str});

        if (c.moveToFirst()) {
            System.out.println("======----true " + str);

            return true;
        } else {
            System.out.println("======----false " + str);

            return false;
            // Inserting record
        }
    }

    public void addNewCourse(byte[] convertBitmapToByteArray, String rawValue, String barcodeTypeName,
                             String barcodeSortName, int valueType, int format, Date currentTime,
                             boolean b, boolean b1) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBHandler.convertBitmapToByteArray, convertBitmapToByteArray);
        values.put(DBHandler.rawValue, rawValue);
        values.put(DBHandler.barcodeTypeName, barcodeTypeName);
        values.put(DBHandler.barcodeSortName, barcodeSortName);
        values.put(DBHandler.valueType, valueType);
        values.put(DBHandler.format, format);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        ContentValues contentValues = new ContentValues();
        values.put(DBHandler.currentTime, dateFormat.format(currentTime));
        int flag = (b) ? 1 : 0;
        int flag2 = (b1) ? 1 : 0;

        values.put(DBHandler.b, flag);
        values.put(DBHandler.b1, flag2);
        db.insert(TABLE_NAME, null, values);
        db.close();
    }


    public void updateDeleted(int id, boolean isDelete) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        int flag = (isDelete) ? 1 : 0;
        values.put(is_deleted, flag);
        db.update(TABLE_NAME, values, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateCourse1(int originalCourseName, boolean check_like) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        int flag = (check_like) ? 1 : 0;
        values.put(b1, flag);
        Log.e("TAG", "updateCourse1: "+ originalCourseName);
        db.update(TABLE_NAME, values, "id=?", new String[]{String.valueOf(originalCourseName)});
        db.close();
    }

    public void updateCoursewithDate(Date date1, boolean check_like) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        int flag = (check_like) ? 1 : 0;
        values.put(b1, flag);

        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);

        db.update(TABLE_NAME, values, "currentTime=?", new String[]{date});
        db.close();
    }

    public void updateCourse(int id, byte[] convertBitmapToByteArray, String rawValue, String barcodeTypeName,
                             String barcodeSortName, int valueType, int format, Date currentTime,
                             boolean b, boolean b1) {
        addFav(id,convertBitmapToByteArray, rawValue, barcodeTypeName,
                barcodeSortName, valueType, format, currentTime, b, b1);
    }

    int orders = 0;
    public void addFav(int id, byte[] convertBitmapToByteArray, String rawValue, String barcodeTypeName,
                       String barcodeSortName, int valueType, int format, Date currentTime,
                       boolean b, boolean b1) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBHandler.ID_COL, id);
        values.put(DBHandler.convertBitmapToByteArray, convertBitmapToByteArray);
        values.put(DBHandler.rawValue, rawValue);
        values.put(DBHandler.barcodeTypeName, barcodeTypeName);
        values.put(DBHandler.barcodeSortName, barcodeSortName);
        values.put(DBHandler.valueType, valueType);
        values.put(DBHandler.format, format);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        values.put(DBHandler.currentTime, dateFormat.format(currentTime));
        int flag = (b) ? 1 : 0;
        int flag2 = (b1) ? 1 : 0;

        values.put(DBHandler.b, flag);
        values.put(DBHandler.b1, flag2);
        values.put(DBHandler.ORDER_COL, orders++);
        db.insert(TABLE_NAME3, null, values);
        db.close();
    }


    public void updateHistory(String str, int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(barcodeTypeName, str);
        db.update(TABLE_NAME, values, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateHistorywithDate(String str, Date date1) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(barcodeTypeName, str);
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);
        System.out.println(">>>>>>>>>>==DATE: " + date);
        Log.e("TAG", "tvEditRename: " +date);
        db.update(TABLE_NAME, values, "currentTime=?", new String[]{date});
        db.close();
    }

    public void updateMyQr(String str, Date date1) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(barcodeTypeName, str);
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);
        System.out.println(">>>>>>>>>>==DATE: " + date);
        db.update(TABLE_NAME, values, "currentTime=?", new String[]{date});
        db.close();
    }

    public void update_Course(String str, Date date1) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(barcodeTypeName, str);
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);
        System.out.println(">>>>>>>>>>==DATE: " + date);
        db.update(TABLE_NAME3, values, "currentTime=?", new String[]{date});
        db.close();
    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> Fav_Short(ArrayList<String> arr_sorted) {

        ArrayList<BarcodeModel> arrayList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        if (arr_sorted.size() > 0) {
            for (int i = 0; i < arr_sorted.size(); i++) {

                String select = "SELECT * FROM " + TABLE_NAME3 + " WHERE " + barcodeSortName + " = ? AND " + b1 + " = ?" + " ORDER BY id DESC";

                Cursor cursorCourses = db.rawQuery(select, new String[]{arr_sorted.get(i), "1"});

                if (cursorCourses.moveToFirst()) {
                    do {
                        BarcodeModel barcodeModel = new BarcodeModel();

                        barcodeModel.setId(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(ID_COL))));

                        byte[] image = cursorCourses.getBlob(1);
                        barcodeModel.setImage(image);

                        barcodeModel.setResultValue(cursorCourses.getString(cursorCourses.getColumnIndex(rawValue)));
                        barcodeModel.setBarcodeTypeName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeTypeName)));
                        barcodeModel.setBarcodeSortName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeSortName)));
                        barcodeModel.setResultType(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(valueType))));
                        barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));
//                barcodeModel.setScanDate(cursorCourses.getString(cursorCourses.getColumnIndex(currentTime)));

                        barcodeModel.setFav(Boolean.parseBoolean(cursorCourses.getString(cursorCourses.getColumnIndex(b1))));
                        barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));

                        SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date convertedDate = new Date();
                        String date;
                        Date finalDate = new Date();

                        try {

                            convertedDate = dateForm.parse(cursorCourses.getString(cursorCourses.getColumnIndex(currentTime)));

                            SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                            date = dateFormat2.format(convertedDate);
                            finalDate = dateFormat2.parse(date);

                            System.out.println(">>>>>>>>>>finalDate:: " + finalDate);

                        } catch (ParseException e) {

                            Toast.makeText(context, "e" + e.getMessage(), Toast.LENGTH_SHORT).show();
                            // TODO Auto-generated catch block

                            e.printStackTrace();
                        }


                        barcodeModel.setScanDate(finalDate);
                        System.out.println(">>>>>>>>>>bool:: " + convertedDate);


                        arrayList.add(barcodeModel);


                    } while (cursorCourses.moveToNext());
                }
            }
        }

        return arrayList;

    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> readFileFromSQLite(int size) {
        ArrayList<BarcodeModel> strings = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC" + " LIMIT " + size, null);
        if (c.moveToFirst()) {
            do {
                BarcodeModel barcodeModel = new BarcodeModel();
                int isdeleted = Integer.parseInt(c.getString(c.getColumnIndex(is_deleted)));
                if (isdeleted == 0) {
                    barcodeModel.setId(Integer.parseInt(c.getString(c.getColumnIndex(ID_COL))));
                    @SuppressLint("Range") String column1 = c.getString(c.getColumnIndex(rawValue));
                    String column3 = c.getString(2);
                    barcodeModel.setResultValue(column3);
                    barcodeModel.setBarcodeSortName(c.getString(c.getColumnIndex(barcodeSortName)));
                    barcodeModel.setBarcodeTypeName(c.getString(c.getColumnIndex(barcodeTypeName)));
                    byte[] image = c.getBlob(1);

                    barcodeModel.setImage(image);
                    barcodeModel.setResultType(Integer.parseInt(c.getString(c.getColumnIndex(valueType))));
                    barcodeModel.setResultFormat(Integer.parseInt(c.getString(c.getColumnIndex(format))));

                    SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    Date convertedDate = new Date();
                    String date;
                    Date finalDate = new Date();

                    try {

                        convertedDate = dateForm.parse(c.getString(c.getColumnIndex(currentTime)));

                        SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                        date = dateFormat2.format(convertedDate);
                        finalDate = dateFormat2.parse(date);

                        System.out.println(">>>>>>>>>>finalDate:: " + finalDate);

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }


                    barcodeModel.setScanDate(finalDate);
                    System.out.println(">>>>>>>>>>bool:: " + convertedDate);

                    barcodeModel.setScanned(false);
                    barcodeModel.setFav(Boolean.parseBoolean(c.getString(c.getColumnIndex(b1))));

                    strings.add(barcodeModel);

//                barcodeModelslist.addAll(strings);

//                String column2 = c.getString(0);
                    System.out.println(">>>>>>>>>>column3:: " + column3);
                }

                // Do something Here with values
            } while (c.moveToNext());
        }

        System.out.println(">>>>>>>>>strings:: " + strings);
        return strings;
    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> readSortFileFromSQLite(int size, ArrayList<String> arr_sorted) {
        ArrayList<BarcodeModel> strings = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        if (arr_sorted.size() > 0) {
            for (int i = 0; i < arr_sorted.size(); i++) {
                String select = "SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC" + " LIMIT " + size;

                Cursor c = db.rawQuery(select, null);
                if (c.moveToFirst()) {
                    do {
                        BarcodeModel barcodeModel = new BarcodeModel();
                        int isdeleted = Integer.parseInt(c.getString(c.getColumnIndex(is_deleted)));
                        if (isdeleted == 0) {
                            @SuppressLint("Range") String column1 = c.getString(c.getColumnIndex(rawValue));
                            String column3 = c.getString(2);
                            barcodeModel.setResultValue(column3);
                            barcodeModel.setBarcodeSortName(c.getString(c.getColumnIndex(barcodeSortName)));
                            barcodeModel.setBarcodeTypeName(c.getString(c.getColumnIndex(barcodeTypeName)));
                            byte[] image = c.getBlob(1);

                            barcodeModel.setImage(image);
                            barcodeModel.setResultType(Integer.parseInt(c.getString(c.getColumnIndex(valueType))));
                            barcodeModel.setResultFormat(Integer.parseInt(c.getString(c.getColumnIndex(format))));

                            SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                            Date convertedDate = new Date();
                            String date;
                            Date finalDate = new Date();

                            try {

                                convertedDate = dateForm.parse(c.getString(c.getColumnIndex(currentTime)));

                                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                                date = dateFormat2.format(convertedDate);
                                finalDate = dateFormat2.parse(date);

                                System.out.println(">>>>>>>>>>finalDate:: " + finalDate);

                            } catch (ParseException e) {
                                e.printStackTrace();
                            }


                            barcodeModel.setScanDate(finalDate);
                            System.out.println(">>>>>>>>>>bool:: " + convertedDate);

                            barcodeModel.setScanned(false);
                            barcodeModel.setFav(Boolean.parseBoolean(c.getString(c.getColumnIndex(b1))));

//                        barcodeModel.setId(Integer.parseInt(c.getString(c.getColumnIndex(ID_COL))));
                            strings.add(barcodeModel);
                            System.out.println(">>>>>>>>>>column3:: " + column3);
                        }

                        // Do something Here with values
                    } while (c.moveToNext());
                }
            }
        }
        return strings;
    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> readFav() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursorCourses
                = db.rawQuery("SELECT * FROM " + TABLE_NAME3 + " ORDER BY order_pos ASC", null);

        ArrayList<BarcodeModel> courseModalArrayList
                = new ArrayList<>();

        if (cursorCourses.moveToFirst()) {
            do {
                String ch_fav = cursorCourses.getString(cursorCourses.getColumnIndex(b1));
                if (ch_fav.equals("1")) {

                    BarcodeModel barcodeModel = new BarcodeModel();

                    barcodeModel.setId(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(ID_COL))));

                    byte[] image = cursorCourses.getBlob(1);
                    barcodeModel.setImage(image);

                    barcodeModel.setResultValue(cursorCourses.getString(cursorCourses.getColumnIndex(rawValue)));
                    barcodeModel.setBarcodeTypeName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeTypeName)));
                    barcodeModel.setBarcodeSortName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeSortName)));
                    barcodeModel.setResultType(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(valueType))));
                    barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));
                    barcodeModel.setFav(Boolean.parseBoolean(cursorCourses.getString(cursorCourses.getColumnIndex(b1))));
                    barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));

                    SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date convertedDate = new Date();
                    String date;
                    Date finalDate = new Date();

                    try {

                        convertedDate = dateForm.parse(cursorCourses.getString(cursorCourses.getColumnIndex(currentTime)));

                        SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                        date = dateFormat2.format(convertedDate);
                        finalDate = dateFormat2.parse(date);

                        System.out.println(">>>>>>>>>>finalDate:: " + finalDate);

                    } catch (ParseException e) {

                        e.printStackTrace();
                    }


                    barcodeModel.setScanDate(finalDate);

                    courseModalArrayList.add(barcodeModel);


                }
            } while (cursorCourses.moveToNext());
            // moving our cursor to next.
        }
        // at last closing our cursor
        // and returning our array list.
        cursorCourses.close();
        return courseModalArrayList;
    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> readFile() {
        barcodeModelslist = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + ID_COL + ", " + currentTime + ", " + barcodeSortName + ", " + rawValue + ", " + b1 + ", " + is_deleted + " FROM " + TABLE_NAME + " ORDER BY id DESC", null);

        int is_Deleted = c.getColumnIndex(is_deleted);
        int B1 = c.getColumnIndex(b1);
        int ID = c.getColumnIndex(ID_COL);
        int Sortname = c.getColumnIndex(barcodeSortName);
        int time = c.getColumnIndex(currentTime);

        if (c.moveToFirst()) {
            do {
                BarcodeModel barcodeModel = new BarcodeModel();
                int value = Integer.parseInt(c.getString(B1));
                boolean value_1 = value > 0;

                int isdeleted = Integer.parseInt(c.getString(is_Deleted));
                if (isdeleted == 0) {
                    barcodeModel.setId(Integer.parseInt(c.getString(ID)));
                    barcodeModel.setResultValue(c.getString(2));
                    barcodeModel.setBarcodeSortName(c.getString(Sortname));
                    SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    Date date = null;
                    try {
                        date = inputSDF.parse(c.getString(time));
                    } catch (ParseException e) {
                        e.getMessage();
                    }
                    barcodeModel.setScanDate(date);
                    barcodeModel.setScanned(false);
                    barcodeModel.setFav(value_1);
                    barcodeModelslist.add(barcodeModel);
                }
            } while (c.moveToNext());
        }
        return barcodeModelslist;
    }

    public ArrayList<BarcodeModel> readFile1() {
        barcodeModelslist = new ArrayList<>();
        ArrayList<BarcodeModel> strings = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                BarcodeModel barcodeModel = new BarcodeModel();
                @SuppressLint("Range") int value = Integer.parseInt(c.getString(c.getColumnIndex(b1)));
                boolean value_1 = value > 0;

                int isdeleted = Integer.parseInt(c.getString(c.getColumnIndex(is_deleted)));
                Log.e("TAG123", "readFile:deleted " + isdeleted);
                if (isdeleted == 0) {
                    Log.e("TAG123", "deleted " + isdeleted);
                    barcodeModel.setId(Integer.parseInt(c.getString(c.getColumnIndex(ID_COL))));
                    String column3 = c.getString(2);
                    barcodeModel.setResultValue(column3);
                    barcodeModel.setBarcodeSortName(c.getString(c.getColumnIndex(barcodeSortName)));
                    barcodeModel.setBarcodeTypeName(c.getString(c.getColumnIndex(barcodeTypeName)));
                    byte[] image = c.getBlob(1);

                    barcodeModel.setImage(image);
                    barcodeModel.setResultType(Integer.parseInt(c.getString(c.getColumnIndex(valueType))));
                    barcodeModel.setResultFormat(Integer.parseInt(c.getString(c.getColumnIndex(format))));

                    SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.getDefault());
                    SimpleDateFormat outputSDF = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                    Date formattedDate = null;
                    try {
                        Date date = inputSDF.parse(c.getString(c.getColumnIndex(currentTime)));
                        String formattedDateString = outputSDF.format(date);
                        Log.e("TAGGG", "formattedDateString: " + formattedDateString);
                        formattedDate = outputSDF.parse(formattedDateString);
                        Log.e("TAGGG", "formattedDate: " + formattedDate);
                    } catch (ParseException e) {
                        e.getMessage();
                        Log.e("TAGGG", "errror: " + e.getMessage());
                    }
                    barcodeModel.setScanDate(formattedDate);
                    barcodeModel.setScanned(false);
                    barcodeModel.setFav(value_1);

                    strings.add(barcodeModel);
                    barcodeModelslist.addAll(strings);
                }

                // Do something Here with values
            } while (c.moveToNext());
        }
        return strings;
    }


    @SuppressLint("Range")
    public ArrayList<BarcodeModelCopy> readFileDateWise() {
        String currentDate = null;
        ArrayList<BarcodeModelCopy> barcodeModelslist = new ArrayList<>();
        ArrayList<BarcodeModelCopy> strings = new ArrayList<>();
        ArrayList<BarcodeModel> barcodelist = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY currentTime DESC", null);
        if (c.moveToFirst()) {
            do {
                BarcodeModel barcodeModel = new BarcodeModel();
                @SuppressLint("Range") int value = Integer.parseInt(c.getString(c.getColumnIndex(b1)));
                Log.e("TAG", "readFAVFile: " + value);

                if (value == 1) {
                    barcodeModel.setId(Integer.parseInt(c.getString(c.getColumnIndex(ID_COL))));
                    String column3 = c.getString(2);
                    barcodeModel.setResultValue(column3);
                    barcodeModel.setBarcodeSortName(c.getString(c.getColumnIndex(barcodeSortName)));
                    barcodeModel.setBarcodeTypeName(c.getString(c.getColumnIndex(barcodeTypeName)));
                    byte[] image = c.getBlob(1);

                    barcodeModel.setImage(image);
                    barcodeModel.setResultType(Integer.parseInt(c.getString(c.getColumnIndex(valueType))));
                    barcodeModel.setResultFormat(Integer.parseInt(c.getString(c.getColumnIndex(format))));

                    SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.getDefault());
                    SimpleDateFormat outputSDF = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                    Date formattedDate = null;
                    try {
                        Date date = inputSDF.parse(c.getString(c.getColumnIndex(currentTime)));
                        String formattedDateString = outputSDF.format(date);
                        Log.e("TAGGG", "formattedDateString: " + formattedDateString);
                        formattedDate = outputSDF.parse(formattedDateString);
                        Log.e("TAGGG", "formattedDate: " + formattedDate);
                    } catch (ParseException e) {
                        e.getMessage();
                        Log.e("TAGGG", "errror: " + e.getMessage());
                    }
                    barcodeModel.setScanDate(formattedDate);
                    barcodeModel.setScanned(false);
                    barcodeModel.setFav(true);

                    String imageDate = barcodeModel.getScanDate() + "";

                    if (currentDate == null || !currentDate.equals(imageDate)) {
                        if (currentDate != null) {
                            // Add the images for the previous date to the grouped data
                            barcodeModelslist.add(new BarcodeModelCopy(currentDate, barcodelist));
                        }

                        // Initialize for the new date
                        currentDate = imageDate;
                        barcodelist = new ArrayList<>();
                    }

                    barcodelist.add(barcodeModel);
                }

                if (currentDate != null) {
                    barcodeModelslist.add(new BarcodeModelCopy(currentDate, barcodelist));
                }
            } while (c.moveToNext());
        }
        return barcodeModelslist;
    }

    public void deleteHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
        db.close();
    }

    public void deleteCourse(String courseName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "rawValue=?", new String[]{courseName});
        db.close();
    }

    public void deletenew(String date1) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "currentTime=?", new String[]{date1});
        db.close();
    }

    public void deletefavbydate(Date date1) {
        SQLiteDatabase db = this.getWritableDatabase();

        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);

        db.delete(TABLE_NAME3, "currentTime=?", new String[]{date});
        db.close();
    }

    public void deletefavbyID(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME3, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteByID(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteByDate(Date date1) {
        SQLiteDatabase db = this.getWritableDatabase();
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String date = dateFormat2.format(date1);
        db.delete(TABLE_NAME, "currentTime=?", new String[]{date});
        db.close();
    }

    public void deleteDeleted() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME2, null, null);
        db.close();
    }

    public void updateData(String date1, byte[] convertBitmapToByteArray, String rawValue, String barcodeTypeName,
                           String barcodeSortName, int valueType, int format, Date currentTime,
                           boolean b, boolean b1) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBHandler.convertBitmapToByteArray, convertBitmapToByteArray);
        values.put(DBHandler.rawValue, rawValue);
        values.put(DBHandler.barcodeTypeName, barcodeTypeName);
        values.put(DBHandler.barcodeSortName, barcodeSortName);
        values.put(DBHandler.valueType, valueType);
        values.put(DBHandler.format, format);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        values.put(DBHandler.currentTime, dateFormat.format(currentTime));
        int flag = (b) ? 1 : 0;
        int flag2 = (b1) ? 1 : 0;

        values.put(DBHandler.b, flag);
        values.put(DBHandler.b1, flag2);

        db.update(TABLE_NAME, values, "currentTime=?", new String[]{date1});
        db.close();
    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> His_Short(ArrayList<String> arr_sorted) {

        ArrayList<BarcodeModel> arrayList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        if (arr_sorted.size() > 0) {
            for (int i = 0; i < arr_sorted.size(); i++) {

                String select = "SELECT * FROM " + TABLE_NAME + " WHERE " + barcodeSortName + "=?" + " ORDER BY id DESC";

                Cursor cursorCourses = db.rawQuery(select, new String[]{arr_sorted.get(i)});

                if (cursorCourses.moveToFirst()) {
                    do {
                        AppConstant.NNHISTORY.clear();

                        BarcodeModel barcodeModel = new BarcodeModel();
                        int isdeleted = Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(is_deleted)));
                        if (isdeleted == 0) {
                            barcodeModel.setId(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(ID_COL))));

                            byte[] image = cursorCourses.getBlob(1);
                            barcodeModel.setImage(image);

                            barcodeModel.setResultValue(cursorCourses.getString(cursorCourses.getColumnIndex(rawValue)));
                            barcodeModel.setBarcodeTypeName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeTypeName)));
                            barcodeModel.setBarcodeSortName(cursorCourses.getString(cursorCourses.getColumnIndex(barcodeSortName)));
                            barcodeModel.setResultType(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(valueType))));
                            barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));
//                barcodeModel.setScanDate(cursorCourses.getString(cursorCourses.getColumnIndex(currentTime)));

                            barcodeModel.setFav(Boolean.parseBoolean(cursorCourses.getString(cursorCourses.getColumnIndex(b1))));
                            barcodeModel.setResultFormat(Integer.parseInt(cursorCourses.getString(cursorCourses.getColumnIndex(format))));

                            SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            Date convertedDate = new Date();
                            String date;
                            Date finalDate = new Date();

                            try {

                                convertedDate = dateForm.parse(cursorCourses.getString(cursorCourses.getColumnIndex(currentTime)));

                                SimpleDateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss aa");

                                date = dateFormat2.format(convertedDate);
                                finalDate = dateFormat2.parse(date);

                                System.out.println(">>>>>>>>>>finalDate:: " + finalDate);
                                System.out.println(":::::::::  data  :: " + cursorCourses.getString(cursorCourses.getColumnIndex(barcodeSortName)));

                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            barcodeModel.setScanDate(finalDate);
                            System.out.println(">>>>>>>>>>bool:: " + convertedDate);

                            arrayList.add(barcodeModel);
                        }


                    } while (cursorCourses.moveToNext());
                }

            }
        }

        System.out.println(">>>>>>>>>>ARRAYDB: " + arrayList.size());
        AppConstant.NNHISTORY.addAll(arrayList);

        return arrayList;

    }


    @SuppressLint("Range")
    public ArrayList<BarcodeModel> HisAllDate(String arr_sorted) {

        ArrayList<BarcodeModel> arrayList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        AppConstant.NNHISTORY = new ArrayList<>();
        AppConstant.NNHISTORY.clear();

        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC", null);

        int is_Deleted = c.getColumnIndex(is_deleted);
        int B1 = c.getColumnIndex(b1);
        int ID = c.getColumnIndex(ID_COL);
        int Sortname = c.getColumnIndex(barcodeSortName);
        int TypeName = c.getColumnIndex(barcodeTypeName);
        int valuetype = c.getColumnIndex(valueType);
        int formate = c.getColumnIndex(format);
        int time = c.getColumnIndex(currentTime);

        if (c.moveToFirst()) {
            do {
                AppConstant.NNHISTORY.clear();

                String afterCursor = c.getString(c.getColumnIndex(currentTime));
                String[] words = afterCursor.split(" ");
                String beforeCursor = afterCursor.replace(words[words.length - 1], "");

                if (arr_sorted.equals(beforeCursor.trim())) {
                    BarcodeModel barcodeModel = new BarcodeModel();

                    int isdeleted = Integer.parseInt(c.getString(is_Deleted));
                    if (isdeleted == 0) {
                        int value = Integer.parseInt(c.getString(B1));
                        boolean value_1 = value > 0;

                        barcodeModel.setId(Integer.parseInt(c.getString(ID)));
                        barcodeModel.setResultValue(c.getString(2));
                        barcodeModel.setBarcodeSortName(c.getString(Sortname));
                        barcodeModel.setBarcodeTypeName(c.getString(TypeName));
                        byte[] image = c.getBlob(1);

                        barcodeModel.setImage(image);
                        barcodeModel.setResultType(Integer.parseInt(c.getString(valuetype)));
                        barcodeModel.setResultFormat(Integer.parseInt(c.getString(formate)));

                        SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                        Date date = null;
                        try {
                            //here you get Date object from string
                            date = inputSDF.parse(c.getString(time));
                        } catch (ParseException e) {
                            e.getMessage();
                        }
                        barcodeModel.setScanDate(date);
                        barcodeModel.setScanned(false);
                        barcodeModel.setFav(value_1);

                        arrayList.add(barcodeModel);
                    }
                }
            } while (c.moveToNext());
        }
        AppConstant.NNHISTORY.addAll(arrayList);

        return AppConstant.NNHISTORY;

    }

    @SuppressLint("Range")
    public ArrayList<BarcodeModel> BatchAllDate(String arr_sorted, int limit) {

        ArrayList<BarcodeModel> arrayList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        AppConstant.NNHISTORY = new ArrayList<>();
        AppConstant.NNHISTORY.clear();

        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC" + " LIMIT " + limit, null);
        if (c.moveToFirst()) {
            do {
                AppConstant.NNHISTORY.clear();

                System.out.println(">>>>>>>>>>cursor_arr_sorted:" + c.getString(c.getColumnIndex(currentTime)));

                String afterCursor = c.getString(c.getColumnIndex(currentTime));
                String[] words = afterCursor.split(" ");
                String beforeCursor = afterCursor.replace(words[words.length - 1], "");

                if (arr_sorted.equals(beforeCursor.trim())) {
                    BarcodeModel barcodeModel = new BarcodeModel();

                    int isdeleted = Integer.parseInt(c.getString(c.getColumnIndex(is_deleted)));
                    if (isdeleted == 0) {
                        System.out.println("-------------IFFFFF: ");

                        barcodeModel.setId(Integer.parseInt(c.getString(c.getColumnIndex(ID_COL))));
                        @SuppressLint("Range") int value = Integer.parseInt(c.getString(c.getColumnIndex(b1)));
                        boolean value_1 = value > 0;

                        String column3 = c.getString(2);
                        barcodeModel.setResultValue(column3);
                        barcodeModel.setBarcodeSortName(c.getString(c.getColumnIndex(barcodeSortName)));
                        barcodeModel.setBarcodeTypeName(c.getString(c.getColumnIndex(barcodeTypeName)));
                        byte[] image = c.getBlob(1);

                        System.out.println("-------------STRING: " + c.getString(c.getColumnIndex(barcodeTypeName)));


                        barcodeModel.setImage(image);
                        barcodeModel.setResultType(Integer.parseInt(c.getString(c.getColumnIndex(valueType))));
                        barcodeModel.setResultFormat(Integer.parseInt(c.getString(c.getColumnIndex(format))));

                        SimpleDateFormat dateForm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


                        SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                        SimpleDateFormat outputSDF = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

                        Date date = null;
                        try {
                            //here you get Date object from string
                            date = inputSDF.parse(c.getString(c.getColumnIndex(currentTime)));
                            outputSDF.format(date);
                            System.out.println("-------------datedatedatedateoo: " + outputSDF.format(date));
                        } catch (ParseException e) {
                            e.getMessage();
                        }

                        barcodeModel.setScanDate(date);
                        barcodeModel.setScanned(false);
                        barcodeModel.setFav(value_1);

                        arrayList.add(barcodeModel);
                    }
                }


            } while (c.moveToNext());
        }
        AppConstant.NNHISTORY.addAll(arrayList);
        return AppConstant.NNHISTORY;
    }

    public void deleteEntriesWithIsDeleteOne() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "is_deleted = ?", new String[] {"1"});
        db.close();
    }

    public Cursor getAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }


    public void updateItemOrder(List<BarcodeModel> barcodeModelListSort, int fromPosition, int toPosition) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();
            for (int i = 0; i < barcodeModelListSort.size(); i++) {
                ContentValues values = new ContentValues();
                values.put(ORDER_COL, i);
                int id = barcodeModelListSort.get(i).getId(); // Replace with the actual method to get the item ID
                db.update(TABLE_NAME3, values, ID_COL + "=?", new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void removeFromDatabase(int itemId) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.delete(TABLE_NAME3, ID_COL + "=?", new String[]{String.valueOf(itemId)});
        } finally {
            db.close();
        }
    }
}