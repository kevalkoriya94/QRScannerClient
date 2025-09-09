package com.myQRApp.action;

import android.content.Intent;
import android.net.Uri;

import com.google.mlkit.vision.barcode.common.Barcode;


public class SMSAction {

    public static Intent getSMSInfo(Barcode.Sms smsContent) {
        Uri uri = Uri.parse("smsto:" + smsContent.getPhoneNumber());
        Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
        intent.putExtra("sms_body", smsContent.getMessage());
        return intent;
    }
}
