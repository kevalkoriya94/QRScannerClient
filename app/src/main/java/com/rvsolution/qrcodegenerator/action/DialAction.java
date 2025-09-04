
package com.rvsolution.qrcodegenerator.action;

import android.content.Intent;
import android.net.Uri;

import com.google.mlkit.vision.barcode.common.Barcode;

public class DialAction {

    public static Intent getDialIntent(Barcode.Phone telPhoneNumber) {
        Uri uri = Uri.parse("tel:" + telPhoneNumber.getNumber());
        return new Intent(Intent.ACTION_DIAL, uri);
    }

    public static Intent getDialIntent(String telPhoneNumber) {
        Uri uri = Uri.parse("tel:" + telPhoneNumber);
        return new Intent(Intent.ACTION_DIAL, uri);
    }
}
