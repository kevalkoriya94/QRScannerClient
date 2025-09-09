package com.myQRApp.database.model;

import java.util.List;


public class BarcodeModelCopy {
    private final List<BarcodeModel> barcodeModels;
    private final String date;

    public BarcodeModelCopy(String date, List<BarcodeModel> barcodeModels) {
        this.barcodeModels = barcodeModels;
        this.date = date;
    }

    public List<BarcodeModel> getBarcodeModels() {
        return barcodeModels;
    }

    public String getDate() {
        return date;
    }
}
