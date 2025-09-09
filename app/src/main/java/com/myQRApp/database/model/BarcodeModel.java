package com.myQRApp.database.model;

import androidx.annotation.NonNull;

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

    @NonNull
    @Override
    public String toString() {
        return "BarcodeModel{" + "id=" + id + ", image=" + Arrays.toString(image) + ", notes='" + notes + '\'' + ", resultValue='" + resultValue + '\'' + ", barcodeTypeName='" + barcodeTypeName + '\'' + ", barcodeSortName='" + barcodeSortName + '\'' + ", resultType=" + resultType + ", resultFormat=" + resultFormat + ", scanDate=" + scanDate + ", isScanned=" + isScanned + ", isFav=" + isFav + '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getResultValue() {
        return resultValue;
    }

    public void setResultValue(String resultValue) {
        this.resultValue = resultValue;
    }

    public String getBarcodeTypeName() {
        return barcodeTypeName;
    }

    public void setBarcodeTypeName(String barcodeTypeName) {
        this.barcodeTypeName = barcodeTypeName;
    }

    public String getBarcodeSortName() {
        return barcodeSortName;
    }

    public void setBarcodeSortName(String barcodeSortName) {
        this.barcodeSortName = barcodeSortName;
    }

    public int getResultType() {
        return resultType;
    }

    public void setResultType(int resultType) {
        this.resultType = resultType;
    }

    public int getResultFormat() {
        return resultFormat;
    }

    public void setResultFormat(int resultFormat) {
        this.resultFormat = resultFormat;
    }

    public Date getScanDate() {
        return scanDate;
    }

    public void setScanDate(Date scanDate) {
        this.scanDate = scanDate;
    }

    public boolean isScanned() {
        return isScanned;
    }

    public void setScanned(boolean scanned) {
        isScanned = scanned;
    }

    public boolean isFav() {
        return isFav;
    }

    public void setFav(boolean fav) {
        isFav = fav;
    }
}
