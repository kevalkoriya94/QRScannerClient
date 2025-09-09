package com.myQRApp.action;

import android.content.Intent;
import android.icu.util.Calendar;
import android.os.Build;
import android.provider.CalendarContract;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.google.mlkit.vision.barcode.common.Barcode;



public class CalendarEventAction {
    /**
     * @noinspection DataFlowIssue, DataFlowIssue, RedundantSuppression
     */
    public static Intent getCalendarEventIntent(Barcode.CalendarEvent calendarEvent) {
        Intent intent = new Intent(Intent.ACTION_INSERT);
        try {
            //noinspection DataFlowIssue
            intent.setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, getTime(calendarEvent.getStart()))
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, getTime(calendarEvent.getEnd()))
                    .putExtra(CalendarContract.Events.TITLE, calendarEvent.getSummary())
                    .putExtra(CalendarContract.Events.DESCRIPTION, calendarEvent.getDescription())
                    .putExtra(CalendarContract.Events.EVENT_LOCATION, calendarEvent.getLocation())
                    .putExtra(CalendarContract.Events.ORGANIZER, calendarEvent.getOrganizer())
                    .putExtra(CalendarContract.Events.STATUS, calendarEvent.getStatus());
        } catch (NullPointerException e) {
            Log.w("getCalendarEventIntent", e);
        }
        return intent;
    }

    private static long getTime(Barcode.CalendarDateTime calendarDateTime) {
        Calendar calendar = Calendar.getInstance();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            calendar.set(
                    calendarDateTime.getYear(),
                    calendarDateTime.getMonth() - 1,
                    calendarDateTime.getDay(),
                    calendarDateTime.getHours(),
                    calendarDateTime.getMinutes(),
                    calendarDateTime.getSeconds()
            );
        }
        return calendar.getTime().getTime();
    }

}
