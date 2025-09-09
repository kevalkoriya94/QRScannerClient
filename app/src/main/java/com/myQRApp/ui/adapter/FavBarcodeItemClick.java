package com.myQRApp.ui.adapter;

import com.myQRApp.database.model.BarcodeModel;

import java.util.List;

public interface FavBarcodeItemClick {
    /**
     * @noinspection EmptyMethod
     */
    void barcodeClick(BarcodeModel barcodeModel);

    /**
     * @noinspection EmptyMethod
     */
    void barcodeClickEdit(BarcodeModel barcodeModel);

    void barcodeClickDelete(BarcodeModel barcodeModel);

    void barcodeClickUnfav(BarcodeModel barcodeModel, int position);

    /**
     * @noinspection EmptyMethod
     */
    void barcodeClickInsert(List<BarcodeModel> barcodeModel, int position, boolean fav);

    void barcodeClickRename(BarcodeModel barcodeModel);
}
