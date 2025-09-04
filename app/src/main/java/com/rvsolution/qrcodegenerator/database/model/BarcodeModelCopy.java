package com.rvsolution.qrcodegenerator.database.model;

import java.util.List;

public class BarcodeModelCopy {
    private List<BarcodeModel> barcodeModels;
    private String date;

    public BarcodeModelCopy(String date,List<BarcodeModel> barcodeModels) {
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
