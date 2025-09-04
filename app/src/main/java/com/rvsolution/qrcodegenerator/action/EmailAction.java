
package com.rvsolution.qrcodegenerator.action;

import android.content.Intent;
import android.net.Uri;

import com.google.mlkit.vision.barcode.common.Barcode;

public class EmailAction {

    public static Intent getEmailInfo(Barcode.Email emailContent) {

//        Uri uri = Uri.parse("mailto:" + emailContent.getAddress());
//        String[] tos = {emailContent.getAddress()};
//        Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
//        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        intent.putExtra(Intent.EXTRA_EMAIL, tos);
//        intent.putExtra(Intent.EXTRA_SUBJECT, emailContent.getSubject());
//        intent.putExtra(Intent.EXTRA_TEXT, emailContent.getBody());
//
//


        Uri uri = Uri.parse("mailto:" + emailContent.getAddress());
        String[] tos = {emailContent.getAddress()};
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setType("message/rfc822");
        intent.setData(Uri.parse("mailto:"));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_EMAIL, tos);
        intent.putExtra(Intent.EXTRA_SUBJECT, emailContent.getSubject());
        intent.putExtra(Intent.EXTRA_TEXT, emailContent.getBody());

        return intent;
    }

    public static Intent getEmailInfo(String address, String sub, String body) {

//        Uri uri = Uri.parse("mailto:" + address);
//        String[] tos = {address};
//        Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
//        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        intent.putExtra(Intent.EXTRA_EMAIL, tos);
//        intent.putExtra(Intent.EXTRA_SUBJECT, sub);
//        intent.putExtra(Intent.EXTRA_TEXT, body);
        
        Uri uri = Uri.parse("mailto:" + address);
        String[] tos = {address};
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setType("message/rfc822");
        intent.setData(Uri.parse("mailto:"));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_EMAIL, tos);
        intent.putExtra(Intent.EXTRA_SUBJECT, sub);
        intent.putExtra(Intent.EXTRA_TEXT, body);

        return intent;
    }
}
