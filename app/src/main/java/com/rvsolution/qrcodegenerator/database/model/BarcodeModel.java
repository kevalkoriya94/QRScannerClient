package com.rvsolution.qrcodegenerator.database.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;

public class BarcodeModel implements Serializable {
    private int id;
    private byte[] image;
    private String notes;
    private String resultValue;
    private String barcodeTypeName;
    private String barcodeSortName;
    private int resultType;
    private int resultFormat;
    private Date scanDate;
    private boolean isScanned;
    private boolean isFav;

    @Override
    public String toString() {
        return "BarcodeModel{" + "id=" + id + ", image=" + Arrays.toString(image) + ", notes='" + notes + '\'' + ", resultValue='" + resultValue + '\'' + ", barcodeTypeName='" + barcodeTypeName + '\'' + ", barcodeSortName='" + barcodeSortName + '\'' + ", resultType=" + resultType + ", resultFormat=" + resultFormat + ", scanDate=" + scanDate + ", isScanned=" + isScanned + ", isFav=" + isFav + '}';
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setResultValue(String resultValue) {
        this.resultValue = resultValue;
    }

    public void setBarcodeTypeName(String barcodeTypeName) {
        this.barcodeTypeName = barcodeTypeName;
    }

    public void setBarcodeSortName(String barcodeSortName) {
        this.barcodeSortName = barcodeSortName;
    }

    public void setResultType(int resultType) {
        this.resultType = resultType;
    }

    public void setResultFormat(int resultFormat) {
        this.resultFormat = resultFormat;
    }

    public void setScanDate(Date scanDate) {
        this.scanDate = scanDate;
    }

    public void setScanned(boolean scanned) {
        isScanned = scanned;
    }

    public void setFav(boolean fav) {
        isFav = fav;
    }

    public int getId() {
        return id;
    }

    public byte[] getImage() {
        return image;
    }

    public String getNotes() {
        return notes;
    }

    public String getResultValue() {
        return resultValue;
    }

    public String getBarcodeTypeName() {
        return barcodeTypeName;
    }

    public String getBarcodeSortName() {
        return barcodeSortName;
    }

    public int getResultType() {
        return resultType;
    }

    public int getResultFormat() {
        return resultFormat;
    }

    public Date getScanDate() {
        return scanDate;
    }

    public boolean isScanned() {
        return isScanned;
    }

    public boolean isFav() {
        return isFav;
    }
}
