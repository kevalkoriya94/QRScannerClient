/*
 * Copyright 2020. Huawei Technologies Co., Ltd. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.rvsolution.qrcodegenerator.action;

import android.content.Intent;
import android.net.Uri;

import com.google.mlkit.vision.barcode.common.Barcode;


public class SMSAction {

    public static Intent getSMSInfo(Barcode.Sms smsContent) {
        Uri uri  = Uri.parse("smsto:" + smsContent.getPhoneNumber());
        Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
        intent.putExtra("sms_body", smsContent.getMessage());
        return intent;
    }
}
