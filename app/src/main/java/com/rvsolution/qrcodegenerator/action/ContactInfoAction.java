package com.rvsolution.qrcodegenerator.action;

import android.content.ContentValues;
import android.content.Intent;
import android.provider.ContactsContract;
import android.util.Log;
import android.util.SparseArray;

import com.google.mlkit.vision.barcode.common.Barcode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;


public class ContactInfoAction {
    private static final SparseArray<Integer> addressMap = new SparseArray();
    private static final SparseArray<Integer> phoneMap = new SparseArray<>();
    private static final SparseArray<Integer> emailMap = new SparseArray<>();

    static {
//        addressMap.put(HmsScan.AddressInfo.OTHER_USE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
        addressMap.put(Barcode.Address.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
//        addressMap.put(HmsScan.AddressInfo.OFFICE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK);
        addressMap.put(Barcode.Address.TYPE_WORK, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_WORK);
//        addressMap.put(HmsScan.AddressInfo.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME);
        addressMap.put(Barcode.Address.TYPE_HOME, ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME);

        phoneMap.put(Barcode.Phone.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
//        phoneMap.put(HmsScan.TelPhoneNumber.OFFICE_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
        phoneMap.put(Barcode.Phone.TYPE_WORK, ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
//        phoneMap.put(HmsScan.TelPhoneNumber.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_HOME, ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        phoneMap.put(Barcode.Phone.TYPE_FAX, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER_FAX);
//        phoneMap.put(HmsScan.TelPhoneNumber.FAX_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER_FAX);
//        phoneMap.put(HmsScan.TelPhoneNumber.CELLPHONE_NUMBER_USE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        phoneMap.put(Barcode.Phone.TYPE_MOBILE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);

//        emailMap.put(HmsScan.EmailContent.OTHER_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
        emailMap.put(Barcode.Email.TYPE_UNKNOWN, ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
//        emailMap.put(HmsScan.EmailContent.OFFICE_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_WORK);
        emailMap.put(Barcode.Email.TYPE_WORK, ContactsContract.CommonDataKinds.Email.TYPE_WORK);
//        emailMap.put(HmsScan.EmailContent.RESIDENTIAL_USE_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_HOME);
        emailMap.put(Barcode.Email.TYPE_HOME, ContactsContract.CommonDataKinds.Email.TYPE_HOME);
    }

    public static Intent getContactInfoIntent(Barcode.ContactInfo contactInfo) {
        Intent intent = new Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI);
        try {
            intent.putExtra(ContactsContract.Intents.Insert.NAME, contactInfo.getName().getFirst());
            intent.putExtra(ContactsContract.Intents.Insert.JOB_TITLE, contactInfo.getTitle());
            intent.putExtra(ContactsContract.Intents.Insert.COMPANY, contactInfo.getOrganization());
            ArrayList<ContentValues> data = new ArrayList<>();
            data.addAll(getAddresses(contactInfo));
            data.addAll(getPhones(contactInfo));
            data.addAll(getEmails(contactInfo));
            data.addAll(getUrls(contactInfo));
            intent.putParcelableArrayListExtra(ContactsContract.Intents.Insert.DATA, data);
        } catch (NullPointerException e) {
            Log.w("getCalendarEventIntent", e);
        }
        return intent;
    }

    public static Intent getContactInfoIntent(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI);
        try {
//            intent.putExtra(ContactsContract.Intents.Insert.NAME, contactInfo.getName().getFirst());
//            intent.putExtra(ContactsContract.Intents.Insert.JOB_TITLE, contactInfo.getTitle());
//            intent.putExtra(ContactsContract.Intents.Insert.COMPANY, contactInfo.getOrganization());
            ArrayList<ContentValues> data = new ArrayList<>();

            ContentValues contentValues = new ContentValues();
            contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE);
            contentValues.put(ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber);

            data.addAll(Collections.singleton(contentValues));
//            data.addAll(getPhones(contactInfo));
//            data.addAll(getEmails(contactInfo));
//            data.addAll(getUrls(contactInfo));
            intent.putParcelableArrayListExtra(ContactsContract.Intents.Insert.DATA, data);
        } catch (NullPointerException e) {
            Log.w("getCalendarEventIntent", e);
        }
        return intent;
    }

    private static ArrayList<ContentValues> getAddresses(Barcode.ContactInfo contactInfo) {
        ArrayList<ContentValues> data = new ArrayList<>();
        if ((contactInfo.getAddresses() != null)) {
            for (Barcode.Address address : contactInfo.getAddresses()) {
                if (address.getAddressLines() != null) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE);
                    StringBuilder addressBuilder = new StringBuilder();
                    for (String addressLine : address.getAddressLines()) {
                        addressBuilder.append(addressLine);
                    }
                    contentValues.put(ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS, addressBuilder.toString());
                    Integer type = addressMap.get(address.getType());
                    contentValues.put(ContactsContract.CommonDataKinds.StructuredPostal.TYPE,
                            type != null ? type : ContactsContract.CommonDataKinds.StructuredPostal.TYPE_OTHER);
                    data.add(contentValues);
                }
            }
        }
        return data;
    }

    private static ArrayList<ContentValues> getPhones(Barcode.ContactInfo contactInfo) {
        ArrayList<ContentValues> data = new ArrayList<>();
        if ((contactInfo.getPhones() != null)) {
            for (Barcode.Phone phone : contactInfo.getPhones()) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE);
                contentValues.put(ContactsContract.CommonDataKinds.Phone.NUMBER, phone.getNumber());
                Integer type = phoneMap.get(phone.getType());
                contentValues.put(ContactsContract.CommonDataKinds.Phone.TYPE, type != null ? type : ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
                data.add(contentValues);
            }
        }
        return data;
    }

    private static ArrayList<ContentValues> getEmails(Barcode.ContactInfo contactInfo) {
        ArrayList<ContentValues> data = new ArrayList<>();
        if ((contactInfo.getEmails() != null)) {
            for (Barcode.Address email : contactInfo.getAddresses()) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE);
                contentValues.put(ContactsContract.CommonDataKinds.Email.ADDRESS, Arrays.toString(email.getAddressLines()));
                Integer type = emailMap.get(email.getType());
                contentValues.put(ContactsContract.CommonDataKinds.Email.TYPE, type != null ? type : ContactsContract.CommonDataKinds.Email.TYPE_OTHER);
                data.add(contentValues);
            }
        }
        return data;
    }

    private static ArrayList<ContentValues> getUrls(Barcode.ContactInfo contactInfo) {
        ArrayList<ContentValues> data = new ArrayList<>();
        if (contactInfo.getUrls() != null) {
            for (String url : contactInfo.getUrls()) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE);
                contentValues.put(ContactsContract.CommonDataKinds.Website.URL, url);
                data.add(contentValues);
            }
        }
        return data;
    }
}