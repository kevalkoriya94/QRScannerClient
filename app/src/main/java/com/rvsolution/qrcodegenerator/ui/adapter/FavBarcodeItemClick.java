package com.rvsolution.qrcodegenerator.ui.adapter;

import com.rvsolution.qrcodegenerator.database.model.BarcodeModel;
import java.util.List;

public interface FavBarcodeItemClick {
    void barcodeClick(BarcodeModel barcodeModel);

    void barcodeClickEdit(BarcodeModel barcodeModel);

    void barcodeClickDelete(BarcodeModel barcodeModel);
    void barcodeClickUnfav(BarcodeModel barcodeModel, int position);

    void barcodeClickInsert(List<BarcodeModel> barcodeModel, int position, boolean fav);

    void barcodeClickRename(BarcodeModel barcodeModel);
}
